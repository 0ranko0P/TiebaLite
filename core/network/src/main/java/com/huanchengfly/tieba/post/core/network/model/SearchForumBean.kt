package com.huanchengfly.tieba.post.core.network.model

import com.huanchengfly.tieba.post.core.network.util.entries
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class SearchForumBean(
    @SerialName("no")
    val errorCode: Int = 0,
    @SerialName("error")
    val errorMsg: String = "",
    val data: DataBean? = null,
) {

    @Serializable
    data class ForumInfoBean(
        @SerialName("forum_id")
        val forumId: Long? = null,
        @SerialName("forum_name")
        val forumName: String? = null,
        @SerialName("forum_name_show")
        val forumNameShow: String? = null,
        val avatar: String? = null,
        @SerialName("post_num")
        val postNum: String = "0",
        @SerialName("concern_num")
        val concernNum: String = "0",
        @SerialName("has_concerned")
        val hasConcerned: Int = 0,
        val intro: String? = null,
        val slogan: String? = null,
    )

    @Serializable
    data class DataBean(
        val exactMatch: ForumInfoBean? = null,
        internal val fuzzyMatch: JsonElement? = null,
    ) {
        val fuzzyForums: List<ForumInfoBean> get() = fuzzyMatch.entries()
    }
}