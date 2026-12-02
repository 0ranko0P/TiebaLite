package com.huanchengfly.tieba.post.models.database

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** 一条 1v1 私信文本消息，按账号、对端和服务端消息 ID 去重。 */
@Immutable
@Entity(
    tableName = "im_message",
    indices = [Index(value = ["uid", "peerUid", "msgId"], unique = true)],
)
data class ImMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uid: String = "",
    val peerUid: Long = 0L,
    val groupId: Long = 0L,
    val msgId: Long = 0L,
    val msgType: Int = 0,
    val content: String = "",
    /** 秒级时间戳。 */
    val createTime: Long = 0L,
    val fromUid: Long = 0L,
    val isMine: Boolean = false,
)
