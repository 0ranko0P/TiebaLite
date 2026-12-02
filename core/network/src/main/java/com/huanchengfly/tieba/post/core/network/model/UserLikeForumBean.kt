package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserLikeForumBean(
    @SerialName("has_more")
    val hasMore: String = "0",

    @SerialName("forum_list")
    val forumList: ForumListBean? = null,
) {

    @Serializable
    data class ForumListBean(
        @SerialName("non-gconforum")
        val forums: List<ForumBean> = listOf(),
    )

    @Serializable
    data class ForumBean(
        val id: String = "",
        val name: String? = null,

        @SerialName("level_id")
        val levelId: String? = null,

        @SerialName("level_name")
        val levelName: String? = null,

        @SerialName("cur_score")
        val curScore: String? = null,

        @SerialName("levelup_score")
        val levelUpScore: String? = null,

        val avatar: String? = null,
        val slogan: String? = null,
    )
}
