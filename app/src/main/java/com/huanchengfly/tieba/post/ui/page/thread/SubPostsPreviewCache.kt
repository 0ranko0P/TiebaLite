package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.ui.models.PostData

/**
 * One-slot bridge from a clicked thread floor to its full sub-reply page.
 *
 * The exact parent floor is rendered immediately while the first network request is loading.
 * Both thread and parent post ids are checked to prevent a stale preview opening another floor.
 * The entry is consumed once by the destination.
 */
object SubPostsPreviewCache {
    private data class Key(val threadId: Long, val postId: Long)

    private var key: Key? = null
    private var post: PostData? = null

    @Synchronized
    fun put(threadId: Long, post: PostData) {
        key = Key(threadId, post.id)
        this.post = post
    }

    @Synchronized
    fun take(threadId: Long, postId: Long): PostData? {
        if (postId <= 0L || key != Key(threadId, postId)) return null
        val result = post
        key = null
        post = null
        return result
    }
}
