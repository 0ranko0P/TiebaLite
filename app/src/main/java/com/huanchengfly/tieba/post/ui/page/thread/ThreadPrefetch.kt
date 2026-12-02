package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.di.RepositoryEntryPoint
import com.huanchengfly.tieba.post.repository.PbPageUiResponse
import com.huanchengfly.tieba.post.ui.page.Destination
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async

/**
 * Everything the first-page request is built from, so a prefetch is only reused by the exact
 * request the thread page would have made. [Destination.Thread.scrollToReply] is deliberately
 * absent: it changes scrolling, not the request.
 */
data class ThreadPrefetchKey(
    val threadId: Long,
    val forumId: Long?,
    val postId: Long,
    val seeLz: Boolean,
    val sortType: Int,
    val fromTag: String?,
)

fun Destination.Thread.prefetchKey() = ThreadPrefetchKey(
    threadId = threadId,
    forumId = forumId,
    postId = postId,
    seeLz = seeLz,
    sortType = sortType,
    fromTag = from?.tag,
)

/**
 * Fires the first-page request on click instead of waiting for the thread page's ViewModel.
 *
 * Creating the ViewModel costs the navigation plus the first composition, so the request used to
 * start only after the shared card transition was already running. Starting it at click time makes
 * the real data land during the transition, which is what hides the preview → post swap (the feed
 * only carries an abstract, so a long first post is genuinely taller than its preview).
 *
 * Entries are consumed once and expire, so a click that never reaches the page cannot serve stale
 * content to a later visit.
 */
object ThreadPrefetchCache {

    private const val TTL_MILLIS = 15_000L

    private class Entry(val deferred: Deferred<PbPageUiResponse>, val createdAt: Long)

    // Click handlers and ViewModel init both run on the main thread, so no locking is needed.
    private val entries = mutableMapOf<ThreadPrefetchKey, Entry>()

    fun prefetch(route: Destination.Thread) {
        prune()
        val key = route.prefetchKey()
        if (entries.containsKey(key)) return

        val repository = EntryPointAccessors
            .fromApplication<RepositoryEntryPoint>(App.INSTANCE)
            .pbPageRepository()
        entries[key] = Entry(
            deferred = App.AppBackgroundScope.async {
                repository.pbPage(
                    threadId = key.threadId,
                    page = 0,
                    postId = key.postId,
                    forumId = key.forumId,
                    seeLz = key.seeLz,
                    sortType = key.sortType,
                    from = key.fromTag?.takeIf { it == FROM_STORE }.orEmpty(),
                )
            },
            createdAt = System.currentTimeMillis(),
        )
    }

    /** The in-flight (or finished) request for [key], removed so it is never served twice. */
    fun consume(key: ThreadPrefetchKey): Deferred<PbPageUiResponse>? {
        prune()
        return entries.remove(key)?.deferred
    }

    private fun prune() {
        val now = System.currentTimeMillis()
        val iterator = entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next().value
            if (now - entry.createdAt > TTL_MILLIS) {
                entry.deferred.cancel()
                iterator.remove()
            }
        }
    }
}
