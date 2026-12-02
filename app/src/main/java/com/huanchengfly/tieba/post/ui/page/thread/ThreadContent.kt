package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.util.fastMap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.MacrobenchmarkConstant.testColumn
import com.huanchengfly.tieba.post.PaddingNone
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.PollOption
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.widgets.compose.PbContentRenderList
import com.huanchengfly.tieba.post.ui.widgets.compose.PbContentText
import com.huanchengfly.tieba.post.ui.common.LocalAnimatedVisibilityScope
import com.huanchengfly.tieba.post.ui.common.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.models.PostData
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.models.SubPostItemData
import com.huanchengfly.tieba.post.ui.models.ThreadPollInfo
import com.huanchengfly.tieba.post.ui.page.Destination.CopyText
import com.huanchengfly.tieba.post.ui.page.Destination.Thread
import com.huanchengfly.tieba.post.ui.page.Destination.UserProfile
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.subposts.PostLikeButton
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.widgets.compose.ListItemCard
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.OriginThreadCard
import com.huanchengfly.tieba.post.ui.widgets.compose.OutlinedIconTextButton
import com.huanchengfly.tieba.post.ui.widgets.compose.ProvideContentColor
import com.huanchengfly.tieba.post.ui.widgets.compose.SharedTransitionUserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.DefaultEmptyScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.states.MiuixLoadingIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreenScope
import com.huanchengfly.tieba.post.ui.widgets.compose.stickyHeaderBackground
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.TiebaUtil
import kotlinx.coroutines.launch
import java.text.NumberFormat
import kotlin.time.Instant
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.squircle.squircleBackground
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator

sealed class Type(val key: String) {
    object FirstPost: Type("FirstPost")
    object Header: Type("ThreadHeader")
    object LoadPrevious: Type("LoadPreviousBtn")
    object Post: Type("") // Use PostData.id as item key
}

/**
 * Get [LazyListItemInfo.offset] of first visible post.
 *
 * @see ThreadViewModel.requestLoadPrevious
 * */
private fun LazyListState.firstVisiblePostOffset(): Int {
    val postItem = layoutInfo.visibleItemsInfo.firstOrNull { it.contentType === Type.Post }
    return postItem?.offset ?: 0
}

@Composable
private fun PollOption(
    title: String,
    percentage: String,
    num: Long,
    total: Long,
    polled: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val optionColor = colorScheme.background.copy(0.3f)
    val progressColor = if (polled) colorScheme.primaryContainer else colorScheme.background

    Row(
        modifier = Modifier
            .border(width = 1.5.dp, color = progressColor, shape = CircleShape)
            .clip(shape = CircleShape)
            .onNotNull(onClick) { clickable(onClick = it) }
            .drawBehind {
                drawRect(color = optionColor)
                if (num > 0) {
                    drawRect(
                        color = progressColor,
                        size = size.copy(width = size.width * num / total.toFloat()),
                    )
                }
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(polled) {
            Icon(
                imageVector = AppIcons.Ok,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp).size(14.dp),
                tint = colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = title,
            modifier = Modifier.weight(1.0f),
            color = if (polled) colorScheme.onPrimaryContainer else LocalContentColor.current,
            maxLines = 1,
            style = MaterialTheme.typography.labelLarge,
        )

        Text(text = percentage, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ThreadPoll(modifier: Modifier = Modifier, info: ThreadPollInfo, onPull: ((List<Int>) -> Unit)? = null) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val percentages = remember(info.options) {
        val numberFormat = NumberFormat.getNumberInstance()
        numberFormat.maximumFractionDigits = 0
        info.options.fastMap {
            "${numberFormat.format(it.num / info.totalPoll.toDouble() * 100)}%"
        }
    }
    // ID of polled option
    val polledIds = remember(info.polledValue) {
        mutableStateSetOf<Int>().apply {
            if (!info.polledValue.isNullOrEmpty()) addAll(info.polledValue)
        }
    }
    val pollEnabled = !info.isPolled && onPull != null && !info.isTimeExpired

    // Miuix card, same as the other cards in this thread list. Miuix's `Card` ships with a
    // zero `insideMargin`, so the 16dp content inset is set explicitly here.
    MiuixCard(
        modifier = modifier,
        insideMargin = PaddingValues(16.dp),
    ) {
        Column {
            Text(
                text = info.title ?: stringResource(R.string.text_poll_title),
                style = MaterialTheme.typography.titleMedium
            )
            Row {
                if (info.totalPoll > 0) {
                    Text(
                        text = stringResource(R.string.text_poll_votes, info.totalPoll),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Text(
                    text = stringResource(if (info.isMulti) R.string.text_poll_multi else R.string.text_poll_single),
                    modifier = Modifier.padding(horizontal = 6.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                info.options.fastForEachIndexed { i, it ->
                    PollOption(
                        title = it.text,
                        percentage = percentages[i],
                        num = it.num,
                        total = info.totalPoll,
                        polled = polledIds.contains(it.id),
                        onClick = {
                            if (!pollEnabled || info.isLoading) return@PollOption
                            if (polledIds.contains(it.id)) {
                                polledIds -= it.id
                            } else {
                                if (!info.isMulti) polledIds.clear()
                                polledIds += it.id
                            }
                        },
                    )
                }
            }

            if (info.endTime > 0) {
                val endTime = remember {
                    DateTimeUtils.getRelativeTimeString(context, info.endTime)
                }
                ProvideContentColor(color = colorScheme.onSurfaceVariant) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(AppIcons.ClockOutline, null, modifier = Modifier.size(14.dp))

                        Text(
                            text = stringResource(R.string.text_poll_end_time, endTime),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            if (pollEnabled) {
                AnimatedVisibility(
                    visible = remember { derivedStateOf { polledIds.isNotEmpty() } }.value,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    OutlinedIconTextButton(
                        onClick = { onPull(polledIds.toList()) },
                        modifier = Modifier.padding(top = 8.dp),
                        enabled = !info.isLoading,
                        icon = {
                            if (info.isLoading) {
                                CircularProgressIndicator()
                            } else {
                                Icon(AppIcons.DigitalStatistics, contentDescription = null)
                            }
                        },
                    ) {
                        Text(
                            text = stringResource(id = R.string.text_poll_title),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StateScreenScope.ThreadContent(
    modifier: Modifier = Modifier,
    viewModel: ThreadViewModel,
    lazyListState: LazyListState,
    contentPadding: PaddingValues = PaddingNone,
    topAppBarScrollBehavior: ScrollBehavior,
    useStickyHeader: Boolean, // Bug: StickyHeader doesn't respect content padding
    previewThread: ThreadItem? = null,
) {
    val navigator = currentAppNavigator
    val openThread = LocalThreadOpener.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val collectPid = state.thread?.collectMarkPid ?: -1
    val isLoadingMore = state.isLoadingMore
    val hasMore = state.pageData.hasMore
    val localUid = state.user?.id
    val screenScope = this

    val onSwipeUpRefresh: (() -> Unit)? = viewModel::requestLoadLatestPosts.takeIf {
        state.data.isNotEmpty() && state.sortType == ThreadSortType.BY_ASC
    }

    // Container {
        // MIUI/HyperOS 双击状态栏回到顶部：列表必须响应全局 ScrollToTop 事件，
    // 与 MyLazyColumn / MyLazyVerticalGrid 的行为保持一致。
    onGlobalEvent<GlobalEvent.ScrollToTop> {
        lazyListState.animateScrollToItem(0)
    }

    SwipeUpLazyLoadColumn(
            modifier = modifier
                .fillMaxSize()
                .testColumn(),
            state = lazyListState,
            // Gutters and card rhythm match the other card lists.
            contentPadding = contentPadding + PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            isLoading = isLoadingMore,
            onLoad = onSwipeUpRefresh,
            onLazyLoad = viewModel::requestLoadMore.takeIf { hasMore && state.data.isNotEmpty() },
            bottomIndicator = {
                if (onSwipeUpRefresh == null) {
                    defaultBottomIndicator(this, it)
                } else {
                    LoadMoreIndicator(noMore = !hasMore, onThreshold = it)
                }
            }
        ) {
            item(key = Type.FirstPost.key, contentType = Type.FirstPost) {
                val firstPost = state.firstPost
                val transitionActive = LocalSharedTransitionScope.current?.isTransitionActive == true
                Column(
                    // Same rhythm as the list itself: 12dp between cards. The gutter already comes
                    // from the list's contentPadding, so these cards must NOT inset themselves again.
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (previewThread == null) {
                        firstPost?.let { post ->
                            PostCardItem(
                                viewModel = viewModel,
                                post = post,
                                localUid = localUid,
                                collectPid = collectPid,
                                sharedCardKey = state.thread?.id,
                            )
                        }
                    } else {
                        // Preview → loaded post cross-fade, held until the shared card transition
                        // ends. The preview keeps the shared key until the fade starts, otherwise
                        // the target has no shared element on the first frames and the one-take
                        // transition silently falls back to a plain page change.
                        val showLoadedPost = firstPost != null && !transitionActive
                        Crossfade(
                            targetState = showLoadedPost,
                            modifier = Modifier.animateContentSize(),
                            animationSpec = tween(200),
                            label = "first-post",
                        ) { showReal ->
                            if (showReal && firstPost != null) {
                                PostCardItem(
                                    viewModel = viewModel,
                                    post = firstPost,
                                    localUid = localUid,
                                    collectPid = collectPid,
                                    sharedCardKey = state.thread?.id,
                                )
                            } else {
                                PreviewFirstPostCard(
                                    thread = previewThread,
                                    sharedCardKey = if (showLoadedPost) null else previewThread.id,
                                )
                            }
                        }
                    }

                    if (firstPost != null && !transitionActive) {
                        state.thread?.originThreadInfo?.let { info ->
                            OriginThreadCard(originThreadInfo = info) {
                                val threadId = info.item.tid.toLong()
                                openThread(Thread(threadId, forumId = info.get { fid }))
                            }
                        }

                        state.thread?.pollInfo?.let { pollInfo ->
                            ThreadPoll(
                                info = pollInfo,
                                onPull = viewModel::requestPollPost.takeIf { localUid != null },
                            )
                        }
                    }
                }
            }

            threadReplies(
                screenScope = screenScope,
                state = state,
                viewModel = viewModel,
                localUid = localUid,
                collectPid = collectPid,
                useStickyHeader = useStickyHeader,
                topAppBarScrollBehavior = topAppBarScrollBehavior,
                listState = lazyListState,
                previewThread = previewThread,
            )
        }
    // }
}

/**
 * Wide-window form of the thread page (ITGSA 3.6.2): the original post stays in a left pane while
 * replies scroll independently on the right. Used from [WIDTH_DP_EXPANDED_LOWER_BOUND] up, where
 * each pane keeps a comfortable 280–600.dp width; medium windows keep the stacked list.
 */
@Composable
fun StateScreenScope.ThreadTwoPaneContent(
    modifier: Modifier = Modifier,
    viewModel: ThreadViewModel,
    replyListState: LazyListState,
    leftScrollState: ScrollState,
    contentPadding: PaddingValues,
    topAppBarScrollBehavior: ScrollBehavior,
    previewThread: ThreadItem? = null,
) {
    val navigator = currentAppNavigator
    val openThread = LocalThreadOpener.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val collectPid = state.thread?.collectMarkPid ?: -1
    val localUid = state.user?.id
    val isLoadingMore = state.isLoadingMore
    val hasMore = state.pageData.hasMore
    val coroutineScope = rememberCoroutineScope()
    val screenScope = this

    val onSwipeUpRefresh: (() -> Unit)? = viewModel::requestLoadLatestPosts.takeIf {
        state.data.isNotEmpty() && state.sortType == ThreadSortType.BY_ASC
    }

    onGlobalEvent<GlobalEvent.ScrollToTop> {
        replyListState.animateScrollToItem(0)
        coroutineScope.launch { leftScrollState.animateScrollTo(0) }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(
                top = contentPadding.calculateTopPadding(),
                start = 16.dp,
                end = 16.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight()
                .overScrollVertical()
                .verticalScroll(leftScrollState)
                .padding(top = 12.dp, bottom = contentPadding.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val firstPost = state.firstPost
            val transitionActive = LocalSharedTransitionScope.current?.isTransitionActive == true
            if (previewThread == null) {
                firstPost?.let { post ->
                    PostCardItem(
                        viewModel = viewModel,
                        post = post,
                        localUid = localUid,
                        collectPid = collectPid,
                        sharedCardKey = state.thread?.id,
                    )
                }
            } else {
                val showLoadedPost = firstPost != null && !transitionActive
                Crossfade(
                    targetState = showLoadedPost,
                    modifier = Modifier.animateContentSize(),
                    animationSpec = tween(200),
                    label = "first-post-pane",
                ) { showReal ->
                    if (showReal && firstPost != null) {
                        PostCardItem(
                            viewModel = viewModel,
                            post = firstPost,
                            localUid = localUid,
                            collectPid = collectPid,
                            sharedCardKey = state.thread?.id,
                        )
                    } else {
                        PreviewFirstPostCard(
                            thread = previewThread,
                            sharedCardKey = if (showLoadedPost) null else previewThread.id,
                        )
                    }
                }
            }

            if (firstPost != null && !transitionActive) {
                state.thread?.originThreadInfo?.let { info ->
                    OriginThreadCard(originThreadInfo = info) {
                        val threadId = info.item.tid.toLong()
                        openThread(Thread(threadId, forumId = info.get { fid }))
                    }
                }

                state.thread?.pollInfo?.let { pollInfo ->
                    ThreadPoll(
                        info = pollInfo,
                        onPull = viewModel::requestPollPost.takeIf { localUid != null },
                    )
                }
            }
        }

        VerticalDivider(
            modifier = Modifier.fillMaxHeight(),
            thickness = 1.dp,
            color = MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.6f),
        )

        Box(modifier = Modifier.weight(0.58f).fillMaxHeight()) {
            SwipeUpLazyLoadColumn(
                modifier = Modifier.fillMaxSize(),
                state = replyListState,
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = contentPadding.calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                isLoading = isLoadingMore,
                onLoad = onSwipeUpRefresh,
                onLazyLoad = viewModel::requestLoadMore.takeIf { hasMore && state.data.isNotEmpty() },
                bottomIndicator = {
                    if (onSwipeUpRefresh == null) {
                        defaultBottomIndicator(this, it)
                    } else {
                        LoadMoreIndicator(noMore = !hasMore, onThreshold = it)
                    }
                }
            ) {
                threadReplies(
                    screenScope = screenScope,
                    state = state,
                    viewModel = viewModel,
                    localUid = localUid,
                    collectPid = collectPid,
                    useStickyHeader = false,
                    topAppBarScrollBehavior = topAppBarScrollBehavior,
                    listState = replyListState,
                    previewThread = previewThread,
                )
            }
        }
    }
}

@Composable
private fun PreviewFirstPostCard(thread: ThreadItem, sharedCardKey: Long? = thread.id) {
    val habit = LocalHabitSettings.current
    val preview = remember(thread, habit.imageLoadType) {
        thread.toPreviewPostData(habit.imageLoadType)
    }
    // Same PostCard layout as the loaded first post, built from the tapped feed item (the demo's
    // "render the detail from the passed data" pattern). Only page-API fields such as the level
    // badge land later, so the swap changes text instead of restructuring the card.
    PostCard(
        post = preview,
        sharedCardKey = sharedCardKey,
        onUserClick = {},
        onLikeClick = {},
        onReplyClick = {},
        onSubPostReplyClick = { _, _ -> },
        onOpenSubPosts = {},
        onMenuCopyClick = {},
    )
}

private fun LazyListScope.threadReplies(
    screenScope: StateScreenScope,
    state: ThreadUiState,
    viewModel: ThreadViewModel,
    localUid: Long?,
    collectPid: Long,
    useStickyHeader: Boolean,
    topAppBarScrollBehavior: ScrollBehavior,
    listState: LazyListState,
    previewThread: ThreadItem? = null,
) {
    val latestPosts = state.latestPosts

    // 回复数先从点击时带来的预览数据取：这一行如果等接口回来才插入，会把下面的回复整体推一次。
    val headerReplyNum = state.thread?.replyNum ?: previewThread?.replyNum
    if (headerReplyNum != null) {
        // 预览期间只占排版、不接回调：此时 requestLoadFirstPage 会被 isRefreshing 挡掉，
        // 点了只会翻动开关状态而不重新请求，反而对不上随后到达的数据。
        val interactive = state.thread != null
        val onSortTypeChanged: (Int) -> Unit = { if (interactive) viewModel.onSortChanged(it) }
        val onSeeLzChanged: () -> Unit = { if (interactive) viewModel.onSeeLzChanged() }

        if (useStickyHeader) {
            stickyHeader(key = Type.Header.key, contentType = Type.Header) {
                // 固定模式下这一行曾铺顶栏的 surfaceContainer 灰底，与页面 surface 白底之间多出一条
                // 灰带（回复数 + 正序/倒序那条横条）。玻璃胶囊自带的静态底片已经足够，
                // 所以这里按页面底色绘制，让功能栏与内容无缝相连。
                val stickyBackground = MaterialTheme.colorScheme.surface
                ThreadHeader(
                    modifier = Modifier.stickyHeaderBackground(stickyBackground),
                    replyNum = headerReplyNum,
                    sortType = state.sortType,
                    onSortTypeChanged = onSortTypeChanged,
                )
            }
        } else {
            item(key = Type.Header.key, contentType = Type.Header) {
                ThreadHeader(
                    replyNum = headerReplyNum,
                    sortType = state.sortType,
                    onSortTypeChanged = onSortTypeChanged,
                )
            }
        }
    }

    if (state.sortType == ThreadSortType.BY_DESC && !latestPosts.isNullOrEmpty()) {
        items(items = latestPosts, key = { post -> "LatestPost_${post.id}" }) { post ->
            PostCardItem(viewModel, post, localUid, collectPid)
        }
        postTipItem(isDesc = true)    // DESC tip on bottom
    }

    if (state.pageData.hasPrevious) {
        item(key = Type.LoadPrevious.key, contentType = Type.LoadPrevious) {
            LoadPreviousButton(isLoading = state.isLoadingMore) {
                viewModel.requestLoadPrevious(offset = listState.firstVisiblePostOffset())
            }
        }
    }

    if (state.data.isEmpty()) {
        if (state.isRefreshing) {
            // Preview mode: the first post is on screen, the reply page is still in flight.
            item(key = "ReplyLoadingTip") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MiuixLoadingIndicator(modifier = Modifier.size(24.dp))
                }
            }
        } else {
            item(key = "EmptyTip") {
                with(screenScope) {
                    DefaultEmptyScreen(
                        modifier = Modifier.fillParentMaxHeight(fraction = 0.9f),
                        titleRes = if (state.seeLz) R.string.title_lz_empty else R.string.title_empty,
                        messageRes = R.string.message_turn_off_see_lz.takeIf { state.seeLz },
                    )
                }
            }
        }
    } else {
        items(items = state.data, key = { it.id }, contentType = { Type.Post }) { item ->
            PostCardItem(viewModel, item, localUid, collectPid)
        }
    }

    if (state.sortType != ThreadSortType.BY_DESC && !latestPosts.isNullOrEmpty()) {
        postTipItem(isDesc = false)  // ASC Tip on top
        items(items = latestPosts, key = { post -> "LatestPost_${post.id}" }) { post ->
            PostCardItem(viewModel, post, localUid, collectPid)
        }
    }
}

@Composable
private fun LoadPreviousButton(isLoading: Boolean, onClick: () -> Unit) {
    MiuixButton(
        onClick = onClick,
        enabled = !isLoading,
        cornerRadius = SquircleCornerRadius.ExtraSmall,
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    size = 16.dp,
                    strokeWidth = 2.5.dp
                )
            } else {
                Icon(
                    imageVector = AppIcons.PageUp,
                    contentDescription = stringResource(id = R.string.btn_load_previous),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(id = R.string.btn_load_previous),
                style = MiuixTheme.textStyles.button,
            )
        }
    }
}

private fun LazyListScope.postTipItem(isDesc: Boolean) = this.item("LatestPostsTip") {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), thickness = 1.dp)
        Text(
            text = stringResource(if (isDesc) R.string.above_is_latest_post else R.string.below_is_latest_post),
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodySmall,
        )
        HorizontalDivider(modifier = Modifier.weight(1f), thickness = 1.dp)
    }
}

@Composable
private fun PostCardItem(
    viewModel: ThreadViewModel,
    post: PostData,
    localUid: Long?,
    collectPid: Long,
    sharedCardKey: Long? = null,
) {
    val navigator = currentAppNavigator
    val openThread = LocalThreadOpener.current
    val loggedIn = localUid != null
    val onUserClickedListener: () -> Unit = {
        navigator.navigateDebounced(
            route = UserProfile(user = post.author, transitionKey = post.id.toString())
        )
    }

    if (loggedIn) {
        PostCard(
            post = post,
            sharedCardKey = sharedCardKey,
            immersiveMode = viewModel.isImmersiveMode,
            isCollected = post.id == collectPid,
            onUserClick = onUserClickedListener,
            onLikeClick = viewModel::onPostLikeClicked,
            onReplyClick = viewModel::onReplyClicked.takeUnless { viewModel.hideReply },
            onSubPostReplyClick = viewModel::onReplySubPost.takeUnless { viewModel.hideReply },
            onOpenSubPosts = { subPostId ->
                viewModel.onOpenSubPost(post, subPostId)
            },
            onMenuCopyClick = {
                navigator.navigate(CopyText(it))
            },
            onMenuFavoriteClick = {
                val isPostCollected = post.id == collectPid
                if (isPostCollected) {
                    viewModel.removeFromCollections()
                } else {
                    viewModel.updateCollections(markedPost = post)
                }
            },
            onMenuDeleteClick = { viewModel.onDeletePost(post) }.takeIf { post.author.id == localUid }
        )
    } else {
        PostCard(
            post = post,
            sharedCardKey = sharedCardKey,
            immersiveMode = viewModel.isImmersiveMode,
            onUserClick = onUserClickedListener,
            onLikeClick = viewModel::onPostLikeClicked,
            onOpenSubPosts = { subPostId -> viewModel.onOpenSubPost(post, subPostId) },
            onMenuCopyClick = {
                navigator.navigate(CopyText(it))
            }
        )
    }
}

@Composable
fun ThreadHeader(
    modifier: Modifier = Modifier,
    replyNum: Int,
    @ThreadSortType sortType: Int = ThreadSortType.BY_ASC,
    onSortTypeChanged: (Int) -> Unit = {},
) {
    // 正序/倒序：官方 miuix-glass GlassSegmentedTabRow（滑动选中胶囊）。
    // 这一行位于被页面捕获的列表项内部，采样页面层会 RenderNode 自引用（prepareTree 无限
    // 递归栈溢出）；玻璃基底用静态底片——白底上轨道、描边和阴影才看得见。
    val sortLabels = listOf(
        stringResource(R.string.title_asc),
        stringResource(R.string.title_desc),
    )
    val tabMeasurer = rememberTextMeasurer()
    val tabTextStyle = MiuixTheme.textStyles.subtitle
    val tabDensity = LocalDensity.current
    val sortTabWidth = remember(sortLabels, tabTextStyle, tabDensity) {
        val maxLabel = sortLabels.maxOf {
            tabMeasurer.measure(it, style = tabTextStyle, maxLines = 1).size.width
        }
        val slot = maxLabel + with(tabDensity) {
            (GlassSegmentedTabRowDefaults.TabPaddingHorizontal * 2).roundToPx()
        }
        val total = slot * sortLabels.size + with(tabDensity) {
            (GlassSegmentedTabRowDefaults.TabGap * (sortLabels.size - 1).coerceAtLeast(0) +
                GlassSegmentedTabRowDefaults.TrackPadding * 2).roundToPx()
        }
        with(tabDensity) { total.toDp() }
    }
    // 底片用页面自身的底色（MaterialTheme.surface），不能用 MiuixTheme.surface：后者比页面深一档。
    // 底片此前是 matchParentSize 铺满整行的 Spacer，那层底色就是功能栏底下的大灰条；
    // 现在底片只铺在轨道这一块下面，既给玻璃提供录制源，又不会在整行留下色带。
    val trackBase = MaterialTheme.colorScheme.surface
    val sortBackdrop = rememberLayerBackdrop { drawRect(trackBase) }

    Row(
        // 不用 height(IntrinsicSize.Min)：组件内部是带 weight 的 Row，intrinsic 查询的
        // 无限宽约束会算成 Int.MAX_VALUE 并在 Size 校验处崩溃；组件自带固定高度，
        // 垂直居中由 verticalAlignment 负责。
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReplyCountPill(count = replyNum)

        Spacer(modifier = Modifier.weight(1f))

        Box(modifier = Modifier.width(sortTabWidth)) {
            // 玻璃基底：把页面底色录进底片，范围限定在轨道自身，绘制在玻璃行之前。
            // 录制方是玻璃行的兄弟且绘制在它之前，两边互不包含，不会触发 RenderNode 自引用。
            // 注意：没有录制节点时 LayerBackdrop 的坐标为空，glass 材质整层不绘制，
            // 轨道就只剩一块选中指示色——正是"玻璃背景没有"的成因。
            // 必须按轨道同样的胶囊裁剪：底片铺满的是矩形，若不裁剪，胶囊四角外侧就会露出
            // 一块比轨道更方的底色（盖住下面的帖子内容），也就是"tabrow 下面的方块"。
            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(trackBase)
                    .layerBackdrop(sortBackdrop),
            )

            GlassSegmentedTabRow(
                tabs = sortLabels,
                selectedIndex = if (sortType == ThreadSortType.BY_ASC) 0 else 1,
                onSelect = { index ->
                    onSortTypeChanged(if (index == 0) ThreadSortType.BY_ASC else ThreadSortType.BY_DESC)
                },
                backdrop = sortBackdrop,
                surfaceAlpha = 1f,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** 回复数胶囊：与正序/倒序同款悬浮胶囊，文字居中，随主题色变化。 */
@Composable
private fun ReplyCountPill(
    count: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(32.dp)
            .squircleBackground(
                color = MiuixTheme.colorScheme.secondaryVariant,
                cornerRadius = 16.dp,
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.title_thread_header, count.toString()),
            style = MiuixTheme.textStyles.subtitle,
            color = MiuixTheme.colorScheme.onSecondaryVariant,
            maxLines = 1,
        )
    }
}
@NonRestartableComposable
@Composable
fun ThreadHeader(
    modifier: Modifier = Modifier,
    uiState: ThreadUiState,
    viewModel: ThreadViewModel,
) {
    ThreadHeader(
        modifier = modifier,
        replyNum = uiState.thread?.replyNum ?: 0,
        sortType = uiState.sortType,
        onSortTypeChanged = viewModel::onSortChanged,
    )
}

@NonRestartableComposable
@Composable
private fun SubPostBlockedTip(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(id = R.string.tip_blocked_sub_post),
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelLarge,
    )
}

@Composable
fun PostCard(
    post: PostData,
    immersiveMode: Boolean = false,
    isCollected: Boolean = false,
    sharedCardKey: Long? = null,
    sharedUserHeader: Boolean = true,
    onUserClick: () -> Unit = {},
    onLikeClick: ((PostData) -> Unit)? = null,
    onReplyClick: ((PostData) -> Unit)? = null,
    onSubPostReplyClick: ((PostData, SubPostItemData) -> Unit)? = null,
    onOpenSubPosts: (subPostId: Long) -> Unit = {},
    onMenuCopyClick: (String) -> Unit,
    onMenuFavoriteClick: (() -> Unit)? = null,
    onMenuDeleteClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val navigator = currentAppNavigator
    val openThread = LocalThreadOpener.current
    val coroutineScope = rememberCoroutineScope()

    val hasPadding = post.floor > 1 && !immersiveMode
    val paddingModifier = if (hasPadding) Modifier.padding(start = Sizes.Small + 8.dp) else Modifier
    val author = post.author
    val showTitle = post.title != null && post.floor <= 1

    BlockableContent(
        blocked = post.blocked,
        modifier = Modifier.fillMaxWidth(),
        blockedTip = {
            BlockTip {
                Text(stringResource(id = R.string.tip_blocked_post, post.floor))
            }
        },
        hideBlockedContent = immersiveMode,
    ) {
        LongClickMenu(
            shape = SquircleShape(SquircleCornerRadius.Medium),
            menuContent = {
                if (onReplyClick != null) {
                    TextMenuItem(text = R.string.btn_reply) {
                        onReplyClick(post)
                    }
                }
                TextMenuItem(text = R.string.menu_copy) {
                    onMenuCopyClick(if (post.floor == 1) post.title + "\n" + post.plainText else post.plainText)
                }
                TextMenuItem(text = R.string.title_report) {
                    coroutineScope.launch {
                        TiebaUtil.reportPost(context, navigator, post.id.toString())
                    }
                }
                if (onMenuFavoriteClick != null) {
                    TextMenuItem(
                        text = if (isCollected) R.string.title_collect_on else R.string.title_collect_floor,
                        onClick = onMenuFavoriteClick
                    )
                }
                if (onMenuDeleteClick != null) {
                    TextMenuItem(text = R.string.title_delete, onClick = onMenuDeleteClick)
                }
            }
        ) {
            // `ListItemCard` is the app's shared wrapper around Miuix's `Card`, so this floor gets
            // a real card surface and a 16dp squircle clip.
            //
            // The legacy `widgets.compose.Card` this used to nest inside is gone: it contributed
            // only padding (it relied on a theme-level modifier hook that nothing installs any
            // more, so it painted no background of its own), which made it look like a card
            // container while actually being a no-op shell. Its insets are reproduced below so the
            // rendered layout is unchanged:
            //   * outer: 16dp vertical + 16dp horizontal (the shell's `padding(vertical)` +
            //     `padding(contentPadding)`, folded into one `padding`)
            //   * header, then a content column with 8dp top padding and 8dp item spacing
            // Note Miuix `Card`'s `insideMargin` defaults to 0dp, hence the explicit padding here.
            ListItemCard(
                modifier = if (sharedCardKey != null) {
                    Modifier
                } else {
                    Modifier
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                ) {
                    if (!immersiveMode) {
                        CompositionLocalProvider(
                            LocalAnimatedVisibilityScope provides
                                LocalAnimatedVisibilityScope.current.takeIf { sharedUserHeader }
                        ) {
                            SharedTransitionUserHeader(
                                author = author,
                                desc = remember { post.getDescText(context) },
                                extraKey = post.id.toString(),
                                onClick = onUserClick
                            ) {
                                if (post.floor > 1 && onLikeClick != null) {
                                    PostLikeButton(like = post.like, onClick = { onLikeClick(post) })
                                }
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = paddingModifier.fillMaxWidth()
                        ) {
                            if (showTitle) {
                                Text(
                                    text = post.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (isCollected) {
                                Chip(
                                    text = stringResource(id = R.string.title_collected_floor),
                                    invertColor = true,
                                    prefixIcon = {
                                        Icon(
                                            imageVector = AppIcons.StarFill,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }

                            PbContentRenderList(post.contentRenders)
                        }

                        if (post.subPosts != null && post.subPostNumber > 0 && !immersiveMode) {
                            Surface(
                                modifier = paddingModifier.fillMaxWidth(),
                                // A nested card inside the 16dp floor card: half its radius keeps
                                // the corners concentric, and secondaryContainer provides the
                                // visible inset-well tone used by the notification quote card.
                                shape = SquircleShape(Sizes.CornerRadius / 2),
                                color = MiuixTheme.colorScheme.secondaryContainer,
                                contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    post.subPosts.fastForEach { item ->
                                        BlockableContent(
                                            blocked = item.blocked,
                                            blockedTip = {
                                                SubPostBlockedTip(modifier = Modifier.padding(horizontal = 12.dp))
                                            },
                                            hideBlockedContent = false // filtered in repository
                                        ) {
                                            SubPostItem(
                                                subPost = item,
                                                modifier = Modifier
                                                    .padding(horizontal = 12.dp)
                                                    .fillMaxWidth(),
                                                onReplyClick = onSubPostReplyClick?.let {
                                                    { onSubPostReplyClick(post, item) }
                                                },
                                                onOpenSubPosts = onOpenSubPosts,
                                                onMenuCopyClick = onMenuCopyClick
                                            )
                                        }
                                    }

                                    if (post.subPostNumber <= post.subPosts.size) return@Column
                                    Text(
                                        text = stringResource(R.string.open_all_sub_posts, post.subPostNumber),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenSubPosts(0) }
                                            .padding(vertical = 2.dp, horizontal = 12.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubPostItem(
    subPost: SubPostItemData,
    modifier: Modifier = Modifier,
    onReplyClick: (() -> Unit)?,
    onOpenSubPosts: (Long) -> Unit,
    onMenuCopyClick: (String) -> Unit,
) {
    val context = LocalContext.current
    val navigator = currentAppNavigator
    val openThread = LocalThreadOpener.current
    val coroutineScope = rememberCoroutineScope()
    val menuState = rememberMenuState()

    LongClickMenu(
        menuState = menuState,
        menuContent = {
            if (onReplyClick != null) {
                TextMenuItem(text = R.string.title_reply, onClick = onReplyClick)
            }
            TextMenuItem(text = R.string.menu_copy) {
                onMenuCopyClick(subPost.plainText)
            }
            TextMenuItem(text = R.string.title_report) {
                coroutineScope.launch {
                    TiebaUtil.reportPost(context, navigator, subPost.id.toString())
                }
            }
        },
        indication = null,
        onClick = { onOpenSubPosts(subPost.id) }
    ) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Avatar(
                data = subPost.author.avatarUrl,
                size = Sizes.Tiny,
                contentDescription = subPost.author.nameShow,
            )
            PbContentText(
                text = subPost.abstractContent!!,
                modifier = Modifier.weight(1f),
                overflow = TextOverflow.Ellipsis,
                maxLines = 4,
                lineSpacing = 0.4.sp,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview("LoadPreviousButton")
@Composable
private fun LoadPreviousButtonPreview() {
    TiebaLiteTheme {
        Column {
            LoadPreviousButton(isLoading = false, onClick = {})
            LoadPreviousButton(isLoading = true, onClick = {})
        }
    }
}

@Preview("PostTipItem")
@Composable
private fun PostTipItemPreview() {
    TiebaLiteTheme {
        LazyColumn {
            postTipItem(true)
        }
    }
}

@Preview("ThreadHeader")
@Composable
private fun ThreadHeaderPreview() {
    TiebaLiteTheme {
        ThreadHeader(replyNum = 999)
    }
}

@Preview("ThreadPoll")
@Composable
private fun ThreadPollPreview() = TiebaLiteTheme {
    ThreadPoll(
        info = ThreadPollInfo(
            title = "来投票",
            totalPoll = 173,
            options = listOf(
                PollOption(id = 0, num=143, text="Test 1"),
                PollOption(id = 1, num=25, text="Test 2"),
                PollOption(id = 2, num=5, text="Test 3"),
            ),
            endTime = Instant.parse("2020-08-30T18:00:00Z").toEpochMilliseconds(),
            polledValue = listOf(0, 2),
        ),
    )
}
