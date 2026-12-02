package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SignResultBean(
    @SerialName("user_info")
    val userInfo: UserInfo? = null,
    @SerialName("error_code")
    val errorCode: String? = null,
    @SerialName("error_msg")
    val errorMsg: String? = null,
    val time: Long? = null
) {

    @Serializable
    data class UserInfo(
        @SerialName("user_id")
        val userId: String? = null,
        @SerialName("is_sign_in")
        val isSignIn: Int? = null,
        @SerialName("cont_sign_num")
        val contSignNum: Int? = null,
        @SerialName("user_sign_rank")
        val userSignRank: Int? = null,
        @SerialName("sign_time")
        val signTime: String? = null,
        @SerialName("sign_bonus_point")
        val signBonusPoint: Int? = null,
        @SerialName("level_name")
        val levelName: String? = null,
        @SerialName("levelup_score")
        val levelUpScore: String? = null,
        @SerialName("all_level_info")
        val allLevelInfo: List<LevelInfo> = emptyList(),
    )

    @Serializable
    data class LevelInfo(
        val id: String,
        val name: String,
        val score: String,
    )
}