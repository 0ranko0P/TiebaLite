package com.huanchengfly.tieba.post.models.database

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** 1v1 私信会话；底层多个会话共用一个 priv 消息组。 */
@Immutable
@Entity(
    tableName = "im_session",
    indices = [Index(value = ["uid", "peerUid"], unique = true)],
)
data class ImSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uid: String = "",
    val peerUid: Long = 0L,
    val peerName: String = "",
    val peerPortrait: String = "",
    val lastMsgId: Long = 0L,
    val lastMsgTime: Long = 0L,
    val lastMsgPreview: String = "",
    val lastMsgFromMe: Boolean = false,
    val unreadCount: Int = 0,
    val peerReadMsgId: Long = 0L,
)
