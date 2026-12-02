package com.huanchengfly.tieba.post.im

import com.huanchengfly.tieba.post.api.models.protos.im.CommitPersonalMsgReqIdl
import com.huanchengfly.tieba.post.api.models.protos.im.CommitPersonalMsgResIdl
import com.huanchengfly.tieba.post.api.models.protos.im.CommitReceivedPmsgReqIdl
import com.huanchengfly.tieba.post.api.models.protos.im.CommitReceivedPmsgResIdl
import com.huanchengfly.tieba.post.api.models.protos.im.GetGroupMsgReqIdl
import com.huanchengfly.tieba.post.api.models.protos.im.GetGroupMsgResIdl
import com.huanchengfly.tieba.post.api.models.protos.im.ImError
import com.huanchengfly.tieba.post.api.models.protos.im.ImUserInfo
import com.huanchengfly.tieba.post.api.models.protos.im.PushNotifyResIdl
import com.huanchengfly.tieba.post.api.models.protos.im.UpdateClientInfoReqIdl
import com.huanchengfly.tieba.post.api.models.protos.im.UpdateClientInfoResIdl
import okio.ByteString.Companion.toByteString
import org.json.JSONObject
import java.io.IOException

class ImException(val code: Long, message: String) : IOException("IM 错误[$code]: $message")

data class ImGroupInfo(val groupId: Long, val groupType: Int, val lastMsgId: Long)

data class ImPulledMessage(
    val msgId: Long,
    val msgType: Int,
    val content: String,
    val createTime: Long,
    val fromUid: Long,
    val fromName: String,
    val fromPortrait: String,
    val toUid: Long,
)

data class ImPullResult(val groupId: Long, val messages: List<ImPulledMessage>)

/** IM 指令层：Protobuf 请求编码、响应解码及服务端错误检查。 */
object ImApi {
    fun buildUpdateClientInfo(
        bduss: String,
        stoken: String,
        cuid: String,
        cuidGalaxy2: String,
        secKey: ByteArray,
    ): ByteArray {
        val device = JSONObject().apply {
            put("cuid", cuid)
            put("_client_version", ImConstants.CLIENT_VERSION)
            put("_msg_status", "1")
            put("cuid_galaxy2", cuidGalaxy2)
            put("_client_type", "2")
            put("timestamp", System.currentTimeMillis().toString())
        }
        return UpdateClientInfoReqIdl(
            cuid = "$cuid|${ImConstants.CUID_APP_ID}${ImConstants.CLIENT_VERSION}",
            data_ = UpdateClientInfoReqIdl.DataReq(
                bduss = bduss,
                device = device.toString(),
                secretKey = ImCrypto.wrapSecKey(secKey).toByteString(),
                stoken = stoken,
            ),
        ).encode()
    }

    fun parseUpdateClientInfo(body: ByteArray): List<ImGroupInfo> {
        val res = UpdateClientInfoResIdl.ADAPTER.decode(body)
        checkError(res.error)
        return res.data_?.groupInfo.orEmpty().map {
            ImGroupInfo(groupId = it.groupId, groupType = it.groupType, lastMsgId = it.lastMsgId)
        }
    }

    fun buildGetGroupMsg(cuid: String, groupMids: List<Pair<Long, Long>>): ByteArray =
        GetGroupMsgReqIdl(
            cuid = "$cuid|${ImConstants.CUID_APP_ID}${ImConstants.CLIENT_VERSION}",
            data_ = GetGroupMsgReqIdl.DataReq(
                groupMids = groupMids.map { (gid, lastId) ->
                    GetGroupMsgReqIdl.GroupMid(groupId = gid, lastMsgId = lastId)
                },
                gettype = ImConstants.GET_TYPE_DEFAULT.toString(),
            ),
        ).encode()

    fun parseGetGroupMsg(body: ByteArray): List<ImPullResult> {
        val res = GetGroupMsgResIdl.ADAPTER.decode(body)
        checkError(res.error)
        return res.data_?.groupInfo.orEmpty().map { group ->
            ImPullResult(
                groupId = group.groupInfo?.groupId ?: 0L,
                messages = group.msgList.orEmpty().map { it.toPulledMessage() },
            )
        }
    }

    fun parsePushNotify(body: ByteArray): List<Triple<Long, Long, Int>> =
        PushNotifyResIdl.ADAPTER.decode(body).multiMsg.orEmpty().mapNotNull { push ->
            val data = push.data_ ?: return@mapNotNull null
            Triple(data.groupId, data.msgId, data.groupType)
        }

    fun buildCommitPersonalMsg(toUid: Long, content: String, recordId: Long): ByteArray =
        CommitPersonalMsgReqIdl(
            data_ = CommitPersonalMsgReqIdl.DataReq(
                toUid = toUid,
                msgType = ImConstants.MSG_TYPE_TEXT,
                content = content,
                recordId = recordId,
            ),
        ).encode()

    fun parseCommitPersonalMsg(body: ByteArray): Long {
        val res = CommitPersonalMsgResIdl.ADAPTER.decode(body)
        checkError(res.error)
        val blockInfo = res.data_?.blockInfo
        if (blockInfo != null && blockInfo.blockErrno != 0) {
            throw ImException(blockInfo.blockErrno.toLong(), blockInfo.blockErrmsg.ifEmpty { "消息发送被屏蔽" })
        }
        return res.data_?.msgId ?: 0L
    }

    fun buildCommitReceivedPmsg(groupId: Long, toUid: Long, msgId: Long): ByteArray =
        CommitReceivedPmsgReqIdl(
            data_ = CommitReceivedPmsgReqIdl.DataReq(
                groupId = groupId,
                toUid = toUid,
                msgType = ImConstants.MSG_TYPE_READED,
                msgId = msgId,
            ),
        ).encode()

    fun parseCommitReceivedPmsg(body: ByteArray) {
        checkError(CommitReceivedPmsgResIdl.ADAPTER.decode(body).error)
    }

    private fun checkError(error: ImError?) {
        val err = error ?: return
        if (err.errorno != 0L) throw ImException(err.errorno, err.errmsg)
    }

    private fun GetGroupMsgResIdl.MsgInfo.toPulledMessage(): ImPulledMessage {
        val user: ImUserInfo = userInfo ?: ImUserInfo()
        return ImPulledMessage(
            msgId = msgId,
            msgType = msgType,
            content = content,
            createTime = createTime.toLong(),
            fromUid = user.userId,
            fromName = user.userName,
            fromPortrait = user.portrait,
            toUid = toUid,
        )
    }
}
