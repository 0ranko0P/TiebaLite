package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FollowBean(
    @SerialName("error_code")
    val errorCode: Int = 0,
    val status: String = "0",
    val info: Info? = null,
) {
    @Serializable
    data class Info(
        @SerialName("toast_text")
        val toastText: String? = null,
        @SerialName("is_toast")
        val isToast: String? = null,
    )
}
