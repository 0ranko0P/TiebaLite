package com.huanchengfly.tieba.post.ui.page.main.notifications.likes

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.api.models.protos.plainText
import com.huanchengfly.tieba.post.arch.LoadStatus
import com.huanchengfly.tieba.post.arch.Page
import com.huanchengfly.tieba.post.arch.PagerState
import com.huanchengfly.tieba.post.arch.pager
import com.huanchengfly.tieba.post.core.common.Dispatcher
import com.huanchengfly.tieba.post.core.common.TbDispatchers.Default
import com.huanchengfly.tieba.post.core.data.repository.user.NotificationRepository
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeItem
import com.huanchengfly.tieba.post.ui.models.message.Like
import com.huanchengfly.tieba.post.ui.models.message.ReplyUser
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.utils.StringUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

/** The likes on one post on one day: who liked it, newest first, and the newest like. */
@Immutable
data class LikeGroup(
    val latest: Like,
    val likers: List<ReplyUser>,
) {
    val key: String get() = "${latest.postId}_${latest.time}"
}

/**
 * Groups [this] (newest first) by post and day, each group where its newest like is, so one post
 * liked by many people takes one row. Someone who liked the same post twice counts once.
 */
private fun List<Like>.groupedByPostAndDay(zone: TimeZone = TimeZone.getDefault()): List<LikeGroup> {
    val calendar = Calendar.getInstance(zone)
    val groups = LinkedHashMap<Pair<Long, Int>, MutableList<Like>>()
    for (like in this) {
        calendar.timeInMillis = like.time * 1000
        val day = calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR)
        groups.getOrPut(like.postId to day) { mutableListOf() } += like
    }
    return groups.values.map { likes ->
        LikeGroup(latest = likes.first(), likers = likes.map { it.liker }.distinctBy { it.id }.toImmutableList())
    }
}

/** The likes on the user's posts, grouped by post and day, a page of likes at a time. */
@HiltViewModel
class ReceivedLikesViewModel @Inject constructor(
    @param:Dispatcher(Default) private val dispatcher: CoroutineDispatcher,
    private val repo: NotificationRepository,
) : ViewModel() {
    private val pager = pager(initialKey = 0L, itemKey = { like: Like -> like.id }, load = ::likesPaged)

    val state: StateFlow<PagerState<LikeGroup>> = pager.state.map { list ->
        PagerState(
            items = list.items.groupedByPostAndDay().toImmutableList(),
            refresh = list.refresh,
            append = list.append,
            hasMore = list.hasMore,
            loaded = list.loaded,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, PagerState(refresh = LoadStatus.Loading))

    /**
     * A page of the likes on the user's posts, newest first; [after] is the last like's id from the
     * page before, 0 for the first page.
     */
    private suspend fun likesPaged(after: Long): Page<Long, Like> {
        val (hasMore, data) = repo.likes(after)
        val likes = withContext(dispatcher) {
            data.mapNotNull { it.toLike() }
        }
        return Page(likes, next = likes.lastOrNull()?.id?.takeIf { hasMore })
    }

    fun refresh() = pager.refresh()

    fun loadMore() = pager.loadMore()
}

// AgreeItem to UI Model
private fun AgreeItem.toLike(): Like? {
    val thread = thread_info ?: return null
    val post = post_info ?: return null
    val liker = agreeer ?: return null
    if (thread.id == 0L || post.id == 0L) return null
    return Like(
        id = id,
        threadId = thread.id,
        postId = post.id,
        inPost = type == 2,
        threadTitle = thread.title,
        forumName = thread.forumName,
        threadPicture = thread.media.firstOrNull()?.bigPic?.takeIf { it.isNotEmpty() },
        content = if (is_del == 0) post.content.plainText?.emoticonString else null,
        deleted = is_del == 1,
        liker = liker.run {
            ReplyUser(
                id = id,
                nameShow = StringUtil.getUserNameString(false, name, nameShow),
                avatarUrl = if (portrait.isEmpty()) null else StringUtil.getAvatarUrl(portrait),
                isFans = false,
            )
        },
        time = time.toLong(),
    )
}
