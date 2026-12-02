package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LikeForumResponse(
    @SerialName("error_code")
    val errorCode: Int,
    val error: ErrorInfo,
    val info: Info? = null,
    @SerialName("user_perm") val userPerm: UserPerm? = null,
) {

    @Serializable
    data class UserPerm(
        @SerialName("level_id") val levelId: String? = null,
        @SerialName("level_name") val levelName: String? = null,
    )

    @Serializable
    data class Info(
        @SerialName("is_black") val isBlack: String? = null,
        @SerialName("like_num") val likeNum: String? = null,
        @SerialName("level_id") val levelId: String? = null,
        @SerialName("level_name") val levelName: String? = null,
        @SerialName("member_sum") val memberSum: String? = null,
        @SerialName("cur_score") val curScore: String? = null,
        @SerialName("levelup_score") val levelUpScore: String? = null,
    )

    @Serializable
    data class ErrorInfo(
        val errno: String,
        val errmsg: String,
        val usermsg: String
    )
}