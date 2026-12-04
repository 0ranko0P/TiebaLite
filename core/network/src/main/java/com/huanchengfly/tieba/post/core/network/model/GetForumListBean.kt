package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetForumListBean(
    @SerialName("error_code")
    val errorCode: String,
    val level: String,
    @SerialName("msign_step_num")
    val msignStepNum: String,
    @SerialName("forum_info")
    val forumInfo: List<ForumInfo> = emptyList(),
) {
    @Serializable
    data class ForumInfo(
        val avatar: String,
        @SerialName("cont_sign_num")
        val contSignNum: String,
        @SerialName("forum_id")
        val forumId: Long,
        @SerialName("forum_name")
        val forumName: String,
        @SerialName("is_sign_in")
        val isSignIn: Int,
        @SerialName("need_exp")
        val needExp: String,
        @SerialName("user_exp")
        val userExp: String,
        @SerialName("user_level")
        val userLevel: Int
    )
}