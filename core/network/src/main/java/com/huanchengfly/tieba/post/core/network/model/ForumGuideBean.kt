package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ForumGuideBean(
    @SerialName("like_forum_has_more") val likeForumHasMore: Boolean = false,
    @SerialName("error_code") val errorCode: Int = 0,
    @SerialName("error_msg") val errorMsg: String = "",
    @SerialName("is_login") val isLogin: Int = 1,
    @SerialName("like_forum") val likeForum: List<LikeForum> = emptyList(),
    @SerialName("like_priv_sets") val likePrivSets: Int = 0
) {

    @Serializable
    data class LikeForum(
        @SerialName("forum_name") val forumName: String = "",
        @SerialName("level_name") val levelName: String = "",
        @SerialName("level_id") val levelId: Int = 0,
        @SerialName("forum_id") val forumId: Long = 0,
        var avatar: String = "",
        @SerialName("is_sign") val isSign: Int = -1,
        @SerialName("is_forbidden") val isForbidden: Int = 0,
    )

}
