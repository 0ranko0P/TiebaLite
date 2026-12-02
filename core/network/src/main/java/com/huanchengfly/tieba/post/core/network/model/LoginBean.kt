package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginBean(
    val anti: Anti,
    @SerialName("error_code")
    val errorCode: String,
    val logid: Long,
    val time: Long,
    val user: User
) {
    @Serializable
    data class Anti(
        val tbs: String = ""
    )

    @Serializable
    data class User(
        val id: String,
        val name: String,
        val portrait: String
    )
}