package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class MsgBean {
    val message: MessageBean? = null

    @Serializable
    data class MessageBean(
        val agree: Int = 0,
        @SerialName("replyme")
        val replyMe: Int = 0,
        @SerialName("atme")
        val atMe: Int = 0,
        val fans: Int = 0,
    )
}