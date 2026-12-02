package com.huanchengfly.tieba.post.core.network.model

import com.huanchengfly.tieba.post.core.network.model.MessageListBean.FeedItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonTransformingSerializer

@Serializable
data class MessageListBean(
    @SerialName("error_code")
    val errorCode: String? = null,

    @Serializable(with = FeedItemsSerializer::class)
    @SerialName("reply_list")
    val replyList: List<FeedItem> = emptyList(),

    @Serializable(with = FeedItemsSerializer::class)
    @SerialName("at_list")
    val atList: List<FeedItem> = emptyList(),
    val page: Page? = null,
) {

    @Serializable
    data class FeedItem(
        @SerialName("is_floor")
        val isFloor: String? = null,
        val title: String? = null,
        val content: String? = null,
        /** 有时候会引用的回复楼，有时候引用的楼中楼 */
        @SerialName("quote_content")
        val quoteContent: String? = null,
        val replyer: User? = null,
        @SerialName("thread_id")
        val threadId: String? = null,

        @SerialName("post_id")
        val postId: String? = null,
        val time: String? = null,

        @SerialName("fname")
        val forumName: String? = null,

        @SerialName("quote_pid")
        val quotePid: String? = null,

        @SerialName("thread_type")
        val threadType: String? = null,
    ) {

        @Serializable
        data class User(
            val id: String? = null,
            val name: String? = null,
            @SerialName("name_show")
            val nameShow: String? = null,
            val portrait: String? = null,
            @SerialName("is_friend")
            val isFriend: String? = null,
            @SerialName("is_fans")
            val isFans: String? = null,
        )
    }

    @Serializable
    data class Page(
        @SerialName("current_page")
        val currentPage: String? = null,
        @SerialName("has_more")
        val hasMore: String? = null,
        @SerialName("has_prev")
        val hasPrev: String? = null,
    )
}

/** An empty list comes as an empty string rather than an empty array. */
internal object FeedItemsSerializer : JsonTransformingSerializer<List<FeedItem>>(ListSerializer(FeedItem.serializer())) {
    override fun transformDeserialize(element: JsonElement): JsonElement = element as? JsonArray ?: JsonArray(emptyList())
}