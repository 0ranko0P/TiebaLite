package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AgreeBean(
    @SerialName("error_code")
    val errorCode: String? = null,
    @SerialName("error_msg")
    val errorMsg: String? = null,
    val data: AgreeDataBean? = null,
) {

    @Serializable
    data class AgreeDataBean(
        val agree: AgreeInfoBean? = null
    )

    @Serializable
    data class AgreeInfoBean(
        val score: String? = null
    )
}