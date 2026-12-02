package com.huanchengfly.tieba.post.ui.page.main.notifications.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.PaddingNone
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.Error
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorCode
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.widgets.compose.BasicPbContentText
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.models.Author
import com.huanchengfly.tieba.post.ui.models.SimpleForum
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.models.message.MessageItemData
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPrefetchCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPreviewCache
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsListViewModel.Companion.NotificationsListVmFactory
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.LocalAccount
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.squircle.squircleClip
import java.util.Objects
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator
import com.huanchengfly.tieba.post.ui.common.threadExpansionSource
import kotlinx.collections.immutable.toImmutableList
import java.util.Calendar
import java.util.TimeZone

@Composable
fun NotificationsListPage(
    modifier: Modifier = Modifier,
    type: NotificationsType,
    listState: LazyListState = rememberLazyListState(),
    onOverscrollOffsetChanged: ((Float) -> Unit)? = null,
    contentPadding: PaddingValues = PaddingNone,
    viewModel: NotificationsListViewModel = hiltViewModel<NotificationsListViewModel, NotificationsListVmFactory>(
        key = Objects.hash(type.name, LocalAccount.current?.uid).toString()
    ) {
        it.create(type)
    }
) {
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(NotificationsListUiIntent.Refresh)
        viewModel.initialized = true
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val error = uiState.error

    val onRefresh: () -> Unit = {
        viewModel.send(NotificationsListUiIntent.Refresh)
    }

    StateScreen(
        isLoading = uiState.isRefreshing,
        isEmpty = uiState.data.isEmpty(),
        error = error,
        onReload = onRefresh.takeIf { error?.getErrorCode() != Error.ERROR_NOT_LOGGED_IN },
        screenPadding = contentPadding,
    ) {
        val hideBlocked by viewModel.hideBlocked.collectAsStateWithLifecycle()

        NotificationsListContent(
            modifier = modifier,
            type = type,
            listState = listState,
            onOverscrollOffsetChanged = onOverscrollOffsetChanged,
            hideBlocked = hideBlocked,
            contentPadding = contentPadding,
            uiState = uiState,
            onRefresh = onRefresh,
            onLoadMore = {
                if (uiState.hasMore && uiState.data.isNotEmpty()) {
                    viewModel.send(
                        NotificationsListUiIntent.LoadMore(
                            page = uiState.currentPage + 1,
                            after = uiState.nextLikeId,
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun NotificationsListContent(
    modifier: Modifier = Modifier,
    type: NotificationsType,
    listState: LazyListState = rememberLazyListState(),
    onOverscrollOffsetChanged: ((Float) -> Unit)? = null,
    hideBlocked: Boolean = false,
    contentPadding: PaddingValues = PaddingNone,
    uiState: NotificationsListUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
) {
    val navigator = currentAppNavigator
    val openThread = LocalThreadOpener.current
    val context = LocalContext.current
    val isLoadingMore = uiState.isLoadingMore
    val displayData = remember(uiState.data, type) {
        if (type == NotificationsType.AgreeMe) uiState.data.groupLikesByPostAndDay() else uiState.data
    }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        val blockedTip: @Composable BoxScope.() -> Unit = {
            BlockTip { Text(text = stringResource(id = R.string.tip_blocked_message)) }
        }

        SwipeUpLazyLoadColumn(
            modifier = modifier.fillMaxSize(),
            state = listState,
            onOverscrollOffsetChanged = onOverscrollOffsetChanged,
            // Card items need breathing room of their own: the scaffold padding only reserves the
            // bar's height, so the first card would otherwise touch the tab row.
            contentPadding = contentPadding + PaddingValues(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            isLoading = isLoadingMore,
            onLazyLoad = onLoadMore.takeIf { uiState.hasMore },
            bottomIndicator = defaultBottomIndicator,
        ) {
            items(items = displayData, key = { it.lazyListItemKey }) { info ->
                // 一镜到底：点击这一刻注入首楼预览并发首屏请求，帖子页首帧才有共享目标。
                val openWithPreview: (Destination.Thread) -> Unit = { route ->
                    ThreadPreviewCache.put(info.toPreviewThreadItem())
                    ThreadPrefetchCache.prefetch(route)
                    openThread(route)
                }
                BlockableContent(
                    blocked = info.isBlocked,
                    blockedTip = blockedTip,
                    hideBlockedContent = hideBlocked
                ) {
                    // Same Miuix card surface the feed items use. The outer 16dp supplies the gutter
                    // while the inner padding below keeps the content at a FeedCard's inset.
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .then(
                                if (!info.isFloor && !info.deleted) {
                                    Modifier.threadExpansionSource(
                                        Destination.Thread(threadId = info.threadId, postId = info.postId)
                                    )
                                } else {
                                    Modifier
                                }
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                // Card's inner Column hands children minWidth = 0, so the content
                                // has to fill explicitly or it collapses to its intrinsic width.
                                .fillMaxWidth()
                                .clickable(enabled = !info.deleted) {
                                    val route = if (info.isFloor) {
                                        Destination.SubPosts(
                                            threadId = info.threadId,
                                            //quotePid引用不确定，可能为postId，也可能未subPostId,导致子楼加载失败或者子回复异常
                                            //先传0，在子楼页面获取正确的postId
                                            postId = 0,
                                            subPostId = info.postId,
                                            isSheet = false,
                                        )
                                    } else {
                                        Destination.Thread(threadId = info.threadId, postId = info.postId)
                                    }
                                    if (route is Destination.Thread) {
                                        openWithPreview(route)
                                    } else {
                                        navigator.navigateDebounced(route)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val timeDesc = remember(info.time) {
                                DateTimeUtils.getRelativeTimeString(context, info.time)
                            }
                            val likeCount = info.likeUsers?.size ?: 1
                            UserHeader(
                                name = info.replyUser.nameShow,
                                avatar = info.replyUser.avatarUrl,
                                onClick = {
                                    navigator.navigateDebounced(Destination.UserProfile(info.replyUser.id))
                                },
                                desc = when {
                                    type == NotificationsType.AgreeMe && likeCount > 1 ->
                                        stringResource(R.string.text_likes_me, likeCount, timeDesc)
                                    type == NotificationsType.AgreeMe ->
                                        stringResource(R.string.text_liked_one, timeDesc)
                                    else -> timeDesc
                                }
                            )

                            if (type != NotificationsType.AgreeMe && info.content != null) {
                                BasicPbContentText(text = info.content)
                            }

                            val quoteText = when {
                                type == NotificationsType.AgreeMe && info.deleted ->
                                    AnnotatedString(stringResource(R.string.text_liked_deleted))
                                type == NotificationsType.AgreeMe ->
                                    info.likedContent?.takeIf { it.isNotEmpty() } ?: info.title
                                type == NotificationsType.ReplyMe && info.isFloor -> info.quoteContent
                                else -> info.title
                            }
                            if (quoteText.isNullOrEmpty()) return@Column

                            BasicPbContentText(
                                text = quoteText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .squircleClip(SquircleCornerRadius.Small)
                                    .clickable(enabled = !info.deleted) {
                                        val route = if (info.isFloor) {
                                            Destination.SubPosts(
                                                threadId = info.threadId,
                                                postId = info.quotePid ?: 0,
                                                subPostId = info.postId,
                                                isSheet = false,
                                            )
                                        } else {
                                            Destination.Thread(info.threadId)
                                        }
                                        if (route is Destination.Thread) {
                                        openWithPreview(route)
                                    } else {
                                        navigator.navigateDebounced(route)
                                    }
                                    }
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(8.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 消息模型 → 首楼预览：共享卡片过渡的目标首帧数据（同 ThreadStore 的最小构造）。 */
private fun MessageItemData.toPreviewThreadItem(): ThreadItem = ThreadItem(
    id = threadId,
    firstPostId = postId,
    author = Author(replyUser.id, replyUser.nameShow, replyUser.avatarUrl ?: ""),
    title = title?.text ?: "",
    content = likedContent ?: content,
    lastTimeMill = time,
    simpleForum = SimpleForum(-1L, forumName ?: "", null),
)

/** Same Oolong rule: group likes for one post within the same local day. */
private fun List<MessageItemData>.groupLikesByPostAndDay(): List<MessageItemData> {
    val calendar = Calendar.getInstance(TimeZone.getDefault())
    val groups = LinkedHashMap<Pair<Long, Int>, MutableList<MessageItemData>>()
    forEach { item ->
        calendar.timeInMillis = item.time
        val day = calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR)
        groups.getOrPut(item.postId to day) { mutableListOf() }.add(item)
    }
    return groups.values.map { likes ->
        val latest = likes.first()
        val users = likes
            .flatMap { it.likeUsers.orEmpty() }
            .distinctBy { it.id }
            .ifEmpty { listOf(latest.replyUser) }
            .toImmutableList()
        latest.copy(likeUsers = users)
    }
}