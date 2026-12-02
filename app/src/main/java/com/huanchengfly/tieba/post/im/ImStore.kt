package com.huanchengfly.tieba.post.im

import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.models.database.ImMessage
import com.huanchengfly.tieba.post.models.database.ImSession
import com.huanchengfly.tieba.post.models.database.TbLiteDatabase
import kotlinx.coroutines.flow.Flow

/** 私信本地持久化入口，所有查询均按当前账号 uid 隔离。 */
object ImStore {
    private val database: TbLiteDatabase by lazy { TbLiteDatabase.getInstance(App.INSTANCE) }

    fun getSessionFlow(uid: String): Flow<List<ImSession>> = database.imSessionDao().getFlowByUid(uid)

    fun getUnreadCountFlow(uid: String): Flow<Int?> = database.imSessionDao().getUnreadCountFlow(uid)

    fun getMessageFlow(uid: String, peerUid: Long): Flow<List<ImMessage>> =
        database.imMessageDao().getFlowByPeer(uid, peerUid)

    suspend fun getSession(uid: String, peerUid: Long): ImSession? =
        database.imSessionDao().getByPeerUid(uid, peerUid)

    suspend fun upsertSession(session: ImSession) = database.imSessionDao().upsert(session)

    suspend fun clearUnread(uid: String, peerUid: Long) = database.imSessionDao().clearUnread(uid, peerUid)

    suspend fun insertMessages(messages: List<ImMessage>): List<Long> =
        database.imMessageDao().insertAll(messages)

    suspend fun getLatestMessage(uid: String, peerUid: Long): ImMessage? =
        database.imMessageDao().getLatestByPeer(uid, peerUid)
}
