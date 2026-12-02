package com.huanchengfly.tieba.post.core.network.model

import com.huanchengfly.tieba.post.core.network.util.entries
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class SearchUserBean(
    @SerialName("no")
    val errorCode: Int = 0,
    @SerialName("error")
    val errorMsg: String = "",
    val data: SearchUserDataBean? = null,
) {

    @Serializable
    data class SearchUserDataBean(
        val exactMatch: UserBean? = null,
        internal val fuzzyMatch: JsonElement? = null,
    ) {
        val fuzzyUsers: List<UserBean> get() = fuzzyMatch.entries()
    }

    @Serializable
    data class UserBean(
        val id: String? = null,
        val intro: String? = null,
        @SerialName("user_nickname")
        val userNickname: String? = null,
        @SerialName("show_nickname")
        val showNickname: String? = null,
        val name: String? = null,
        val portrait: String? = null,
        @SerialName("fans_num")
        val fansNum: String? = null,
        @SerialName("has_concerned")
        val hasConcerned: Int = 0,
    )
}