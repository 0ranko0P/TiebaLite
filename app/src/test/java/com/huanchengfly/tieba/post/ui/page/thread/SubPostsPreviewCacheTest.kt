package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.ui.models.PostData
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class SubPostsPreviewCacheTest {
    @Test
    fun `take returns the exact parent only once`() {
        val parent = post(id = 9L)
        SubPostsPreviewCache.put(threadId = 100L, post = parent)

        assertSame(parent, SubPostsPreviewCache.take(threadId = 100L, postId = 9L))
        assertNull(SubPostsPreviewCache.take(threadId = 100L, postId = 9L))
    }

    @Test
    fun `wrong thread or parent does not consume the preview`() {
        val parent = post(id = 9L)
        SubPostsPreviewCache.put(threadId = 100L, post = parent)

        assertNull(SubPostsPreviewCache.take(threadId = 101L, postId = 9L))
        assertNull(SubPostsPreviewCache.take(threadId = 100L, postId = 10L))
        assertSame(parent, SubPostsPreviewCache.take(threadId = 100L, postId = 9L))
    }

    @Test
    fun `unresolved search route does not consume a thread preview`() {
        val parent = post(id = 9L)
        SubPostsPreviewCache.put(threadId = 100L, post = parent)

        assertNull(SubPostsPreviewCache.take(threadId = 100L, postId = 0L))
        assertSame(parent, SubPostsPreviewCache.take(threadId = 100L, postId = 9L))
    }

    @Test
    fun `a newer click replaces the previous parent preview`() {
        val previous = post(id = 8L)
        val current = post(id = 9L)
        SubPostsPreviewCache.put(threadId = 100L, post = previous)
        SubPostsPreviewCache.put(threadId = 100L, post = current)

        assertNull(SubPostsPreviewCache.take(threadId = 100L, postId = 8L))
        assertSame(current, SubPostsPreviewCache.take(threadId = 100L, postId = 9L))
    }

    private fun post(id: Long): PostData = mockk<PostData>().also { parent ->
        every { parent.id } returns id
    }
}
