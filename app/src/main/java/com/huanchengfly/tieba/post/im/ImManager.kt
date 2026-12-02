package com.huanchengfly.tieba.post.im

import android.util.Log
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.models.database.Account
import com.huanchengfly.tieba.post.models.database.ImMessage
import com.huanchengfly.tieba.post.models.database.ImSession
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.CuidUtils
import com.huanchengfly.tieba.post.utils.UIDUtil
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

sealed interface ImStatus {
    data object Idle : ImStatus
    data object Connecting : ImStatus
    data object Ready : ImStatus
    data class Error(val throwable: Throwable) : ImStatus
}

/** 私信业务编排：前台连接、鉴权、文本收发、增量拉取、已读和持久化。 */
object ImManager {
    private const val TAG = "ImManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val connection = ImConnection(scope)
    private val networkStatus by lazy { NetworkStatus(App.INSTANCE) }

    private val _imStatus = MutableStateFlow<ImStatus>(ImStatus.Idle)
    val imStatus: StateFlow<ImStatus> = _imStatus.asStateFlow()

    @Volatile
    private var privGid: Long = 0L
    private val gid2LastMsgId = ConcurrentHashMap<Long, Long>()

    @Volatile
    private var myUid: Long = 0L

    @Volatile
    private var accountUid: String = ""

    private var monitorJob: Job? = null
    private var accountEventJob: Job? = null
    private var networkEventJob: Job? = null

    /** App 启动钩子；直接跟随本项目 currentAccount，登录、切号和退出均无需额外事件。 */
    fun onAppStart() {
        AccountUtil.getLoginInfo()?.let { start(it) }
        if (accountEventJob?.isActive != true) {
            accountEventJob = scope.launch {
                AccountUtil.getInstance().currentAccount
                    .map { it?.uid }
                    .distinctUntilChanged()
                    .collect { AccountUtil.getLoginInfo()?.let(::start) ?: stop() }
            }
        }
        if (networkEventJob?.isActive != true) {
            networkEventJob = scope.launch {
                var wasOnline = networkStatus.online.value
                networkStatus.online.collect { online ->
                    if (online && !wasOnline && accountUid.isNotEmpty()) {
                        Log.i(TAG, "网络恢复，立即重连 IM")
                        connection.close()
                    }
                    wasOnline = online
                }
            }
        }
    }

    fun start(account: Account) {
        if (accountUid == account.uid.toString() && monitorJob?.isActive == true) return
        if (account.sToken.isEmpty()) {
            Log.w(TAG, "账号缺少 STOKEN，私信长连接不可用")
            _imStatus.value = ImStatus.Error(IllegalStateException("账号缺少 STOKEN"))
            return
        }
        stop()
        accountUid = account.uid.toString()
        myUid = account.uid
        monitorJob = scope.launch { monitorLoop(account) }
    }

    fun stop() {
        monitorJob?.cancel()
        monitorJob = null
        accountUid = ""
        myUid = 0L
        connection.close()
        privGid = 0L
        gid2LastMsgId.clear()
        _imStatus.value = ImStatus.Idle
    }

    private suspend fun monitorLoop(account: Account) {
        var backoff = ImConstants.RECONNECT_BASE_DELAY_MS
        while (currentCoroutineContext().isActive) {
            try {
                if (!networkStatus.online.value) {
                    _imStatus.value = ImStatus.Idle
                    networkStatus.online.first { it }
                }
                _imStatus.value = ImStatus.Connecting
                connection.connect()
                auth(account)
                _imStatus.value = ImStatus.Ready
                backoff = ImConstants.RECONNECT_BASE_DELAY_MS
                coroutineScope {
                    launch { connection.pushFlow.collect { frame -> onPush(frame) } }
                    connection.awaitSessionEnd()
                }
                Log.i(TAG, "IM 连接已断开，准备重连")
                _imStatus.value = ImStatus.Error(IllegalStateException("IM 连接已断开"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "IM 连接异常：${e.message}")
                _imStatus.value = ImStatus.Error(e)
            }
            connection.close()
            delay(backoff)
            backoff = minOf(backoff * 2, ImConstants.RECONNECT_MAX_DELAY_MS)
        }
    }

    private suspend fun auth(account: Account) {
        val secKey = connection.newSessionKey()
        val body = connection.request(
            ImConstants.CMD_UPDATE_CLIENT_INFO,
            ImApi.buildUpdateClientInfo(
                bduss = account.bduss,
                stoken = account.sToken,
                cuid = UIDUtil.newCUID,
                cuidGalaxy2 = CuidUtils.getNewCuid(),
                secKey = secKey,
            ),
            encrypt = false,
        )
        val groups = ImApi.parseUpdateClientInfo(body)
        privGid = groups.firstOrNull { it.groupType == ImConstants.GROUP_TYPE_PRIVATE_MSG }?.groupId ?: 0L
        groups.forEach { gid2LastMsgId[it.groupId] = it.lastMsgId }
        Log.i(TAG, "IM 鉴权成功：privGid=$privGid, groups=${groups.size}")
    }

    private suspend fun onPush(frame: ImFrame.Frame) {
        val notifies = try {
            ImApi.parsePushNotify(frame.payload)
        } catch (e: Exception) {
            Log.w(TAG, "推送解析失败", e)
            return
        }
        val gids = notifies.filter { it.third == ImConstants.GROUP_TYPE_PRIVATE_MSG }
            .map { it.first }.distinct()
        if (gids.isEmpty()) return
        runCatching { pullMessages(gids) }.onFailure { Log.w(TAG, "推送拉取失败", it) }
    }

    suspend fun pullMessages(groupIds: List<Long> = listOfNotNull(privGid.takeIf { it > 0L })) {
        if (accountUid.isEmpty() || groupIds.isEmpty()) return
        val pairs = groupIds.map { it to (gid2LastMsgId[it] ?: 0L) }
        val body = connection.request(ImConstants.CMD_GET_GROUP_MSG, ImApi.buildGetGroupMsg(UIDUtil.newCUID, pairs))
        persistPull(ImApi.parseGetGroupMsg(body))
    }

    private suspend fun persistPull(results: List<ImPullResult>) {
        for (result in results) {
            val gid = result.groupId.takeIf { it > 0L } ?: privGid
            var maxMsgId = gid2LastMsgId[gid] ?: 0L
            for (msg in result.messages) {
                maxMsgId = maxOf(maxMsgId, msg.msgId)
                val isMine = msg.fromUid == myUid
                when {
                    msg.msgType == ImConstants.MSG_TYPE_READED -> {
                        if (!isMine) {
                            ImStore.getSession(accountUid, msg.fromUid)?.let { session ->
                                if (msg.msgId > session.peerReadMsgId) {
                                    ImStore.upsertSession(session.copy(peerReadMsgId = msg.msgId))
                                }
                            }
                        }
                    }

                    msg.msgType == ImConstants.MSG_TYPE_TEXT -> {
                        val peerUid = if (isMine) msg.toUid else msg.fromUid
                        if (peerUid <= 0L) {
                            Log.w(TAG, "消息缺少归属会话，msgId=${msg.msgId}")
                            continue
                        }
                        val inserted = ImStore.insertMessages(
                            listOf(
                                ImMessage(
                                    uid = accountUid,
                                    peerUid = peerUid,
                                    groupId = gid,
                                    msgId = msg.msgId,
                                    msgType = msg.msgType,
                                    content = msg.content,
                                    createTime = msg.createTime,
                                    fromUid = msg.fromUid,
                                    isMine = isMine,
                                )
                            )
                        )
                        val isNew = inserted.any { it != -1L }
                        ImStore.getSession(accountUid, peerUid)?.let { session ->
                            ImStore.upsertSession(
                                session.copy(
                                    peerName = msg.fromName.ifEmpty { session.peerName },
                                    peerPortrait = msg.fromPortrait.ifEmpty { session.peerPortrait },
                                    lastMsgId = maxOf(session.lastMsgId, msg.msgId),
                                    lastMsgTime = maxOf(session.lastMsgTime, msg.createTime),
                                    lastMsgPreview = msg.content,
                                    lastMsgFromMe = isMine,
                                    unreadCount = if (isMine || !isNew) session.unreadCount else session.unreadCount + 1,
                                )
                            )
                        } ?: ImStore.upsertSession(
                            ImSession(
                                uid = accountUid,
                                peerUid = peerUid,
                                peerName = msg.fromName,
                                peerPortrait = msg.fromPortrait,
                                lastMsgId = msg.msgId,
                                lastMsgTime = msg.createTime,
                                lastMsgPreview = msg.content,
                                lastMsgFromMe = isMine,
                                unreadCount = if (isMine || !isNew) 0 else 1,
                            )
                        )
                    }
                }
            }
            gid2LastMsgId[gid] = maxMsgId
        }
    }

    suspend fun sendMessage(toUid: Long, content: String): Long {
        check(_imStatus.value == ImStatus.Ready) { "私信服务未连接" }
        check(privGid > 0L) { "私信会话未初始化" }
        val recordId = (gid2LastMsgId[privGid] ?: 0L) * 100 + 1
        val body = connection.request(
            ImConstants.CMD_COMMIT_PERSONAL_MSG,
            ImApi.buildCommitPersonalMsg(toUid, content, recordId),
        )
        val msgId = ImApi.parseCommitPersonalMsg(body)
        val createTime = System.currentTimeMillis() / 1000
        if (msgId <= 0L) {
            Log.w(TAG, "发送成功但未返回 msgId，等待下次拉取")
            return msgId
        }
        gid2LastMsgId[privGid] = maxOf(gid2LastMsgId[privGid] ?: 0L, msgId)
        ImStore.insertMessages(
            listOf(
                ImMessage(
                    uid = accountUid,
                    peerUid = toUid,
                    groupId = privGid,
                    msgId = msgId,
                    msgType = ImConstants.MSG_TYPE_TEXT,
                    content = content,
                    createTime = createTime,
                    fromUid = myUid,
                    isMine = true,
                )
            )
        )
        ImStore.getSession(accountUid, toUid)?.let { session ->
            ImStore.upsertSession(
                session.copy(
                    lastMsgId = maxOf(session.lastMsgId, msgId),
                    lastMsgTime = maxOf(session.lastMsgTime, createTime),
                    lastMsgPreview = content,
                    lastMsgFromMe = true,
                )
            )
        } ?: ImStore.upsertSession(
            ImSession(
                uid = accountUid,
                peerUid = toUid,
                lastMsgId = msgId,
                lastMsgTime = createTime,
                lastMsgPreview = content,
                lastMsgFromMe = true,
            )
        )
        return msgId
    }

    suspend fun markRead(peerUid: Long, msgId: Long) {
        if (_imStatus.value != ImStatus.Ready || privGid <= 0L || msgId <= 0L) return
        runCatching {
            val body = connection.request(
                ImConstants.CMD_COMMIT_RECEIVED_PMSG,
                ImApi.buildCommitReceivedPmsg(privGid, peerUid, msgId),
            )
            ImApi.parseCommitReceivedPmsg(body)
            ImStore.clearUnread(accountUid, peerUid)
        }.onFailure { Log.w(TAG, "标记已读失败", it) }
    }
}
