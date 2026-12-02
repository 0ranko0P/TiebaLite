package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InitNickNameBean(
    @SerialName("error_code")
    val errorCode: String,
    val logid: Long,
    @SerialName("user_info")
    val userInfo: UserInfo
) {
    @Serializable
    data class UserInfo(
        @SerialName("name_show")
        val nameShow: String,
        @SerialName("tieba_uid")
        val tiebaUid: String,
        @SerialName("user_name")
        val userName: String,
        @SerialName("user_nickname")
        val userNickname: String
    )
}