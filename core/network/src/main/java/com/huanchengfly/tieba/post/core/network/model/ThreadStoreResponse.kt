package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A page of the threads the user stored. */
@Serializable
data class ThreadStoreResponse(
    val error: Error? = null,
    @SerialName("store_thread")
    val storeThread: List<ThreadStoreInfo> = emptyList(),
) {
    @Serializable
    data class Error(
        val errno: String? = null,
        val errmsg: String? = null,
    )

    @Serializable
    data class ThreadStoreInfo(
        @SerialName("thread_id")
        val threadId: Long,
        val title: String = "",
        @SerialName("forum_name")
        val forumName: String,
        val author: Author,
        @SerialName("is_deleted")
        val isDeleted: Int = 0,
        @SerialName("max_pid")
        val maxPid: String = "0",
        @SerialName("mark_pid")
        val markPid: String = "0",
        /** The floor of the newest post. */
        @SerialName("post_no")
        val postNo: Int = 0,
        /** How many posts came after the mark. */
        val count: Int = 0,
    )

    @Serializable
    data class Author(
        @SerialName("lz_uid") val lzUid: Long? = null,
        val name: String? = null,
        @SerialName("name_show") val nameShow: String? = null,
        @SerialName("user_portrait") val userPortrait: String? = null,
    )
}
