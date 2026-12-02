package com.huanchengfly.tieba.post.ui.page.threadstore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.models.Author
import com.huanchengfly.tieba.post.ui.models.SimpleForum
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.models.ThreadStore
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.Destination.Forum
import com.huanchengfly.tieba.post.ui.page.Destination.Thread
import com.huanchengfly.tieba.post.ui.page.Destination.UserProfile
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPrefetchCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPreviewCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadFrom
import com.huanchengfly.tieba.post.ui.page.thread.ThreadResult
import com.huanchengfly.tieba.post.ui.page.thread.ThreadResultKey
import com.huanchengfly.tieba.post.ui.page.thread.ThreadSortType
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import top.yukonga.miuix.kmp.basic.Card
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBarPaged
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import kotlinx.coroutines.launch
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator
import com.huanchengfly.tieba.post.ui.common.threadExpansionSource

@Composable
fun ThreadStorePage(
    navigator: AppNavigator,
    viewModel: ThreadStoreViewModel = hiltViewModel()
) {
    val barBackdrop = rememberMiuixBarBackdrop()
    val lazyListState = rememberLazyListState()
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()
    val coroutineScope = rememberCoroutineScope()

    MyScaffold(
        topBar = {
            TopAppBarPaged(
                title = {
                    Text(text = stringResource(id = R.string.title_my_collect))
                },
                titleHorizontalAlignment = Alignment.CenterHorizontally,
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = navigator::navigateUp)
                },
                // Counterweight matching the back button so the centered title stays on the
                // true screen center
                actions = {
                    Spacer(modifier = Modifier.width(48.dp))
                },
                backdrop = barBackdrop,
                scrollBehavior = scrollBehavior,
                canScrollBackward = { lazyListState.canScrollBackward },
            )
        },
    ) { contentPadding ->
        // FeedCard renders its body through PbContentText, which reads currentAppNavigator
        // to resolve @user / @url annotations. Without this provider the collection page throws
        // "No navigator is available" as soon as the first card is composed.
        ProvideNavigator(navigator = navigator) {
        val context = LocalContext.current
        val snackbarHostState = LocalSnackbarHostState.current

        val isRefreshing by viewModel.uiState.collectPartialAsState(
            prop1 = ThreadStoreUiState::isRefreshing,
            initial = false
        )
        val isEmpty by viewModel.uiState.collectPartialAsState(
            prop1 = ThreadStoreUiState::isEmpty,
            initial = true
        )

        val error by viewModel.uiState.collectPartialAsState(
            prop1 = ThreadStoreUiState::error,
            initial = null
        )

        viewModel.uiEvent.collectUiEventWithLifecycle { event ->
            when (event) {
                ThreadStoreUiEvent.RefreshSuccess -> coroutineScope.launch {
                    lazyListState.scrollToItem(0, 0)
                    scrollBehavior.state.contentOffset = 0f
                    scrollBehavior.state.heightOffset = 0f
                }

                else -> {
                    val message = when(event) {
                        is ThreadStoreUiEvent -> event.toMessage(context)

                        is CommonUiEvent.Toast -> event.message.toString()

                        else -> Unit
                    }
                    if (message is String) {
                        snackbarHostState.newestSnackbarData()?.dismiss()
                        snackbarHostState.showSnackbar(message)
                    }
                }
            }
        }

        StateScreen(
            isEmpty = isEmpty,
            // Keep the existing cards visible during pull-to-refresh, like the feed page.
            isLoading = isRefreshing && isEmpty,
            error = error,
            onReload = viewModel::onRefresh,
            screenPadding = contentPadding,
        ) {
            val isLoadingMore by viewModel.uiState.collectPartialAsState(
                prop1 = ThreadStoreUiState::isLoadingMore,
                initial = false
            )
            val hasMore by viewModel.uiState.collectPartialAsState(
                prop1 = ThreadStoreUiState::hasMore,
                initial = true
            )
            val data by viewModel.uiState.collectPartialAsState(
                prop1 = ThreadStoreUiState::data,
                initial = emptyList()
            )

            val habit = LocalHabitSettings.current
            val openThread = LocalThreadOpener.current

            // Initialize click listeners now
            val onUserClicked: (Author, String) -> Unit = { author, extraKey ->
                val route = author.run { UserProfile(id, avatarUrl, name, transitionKey = extraKey) }
                navigator.navigateDebounced(route)
            }

            val threadRoute: (ThreadStore) -> Thread = { thread ->
                Thread(
                    threadId = thread.id,
                    postId = thread.markPid,
                    seeLz = habit.favoriteSeeLz,
                    sortType = if (habit.favoriteDesc) ThreadSortType.BY_DESC else ThreadSortType.DEFAULT,
                    from = ThreadFrom.Store(maxPid = thread.maxPid, maxFloor = thread.postNo),
                )
            }
            val onThreadClicked: (Thread) -> Unit = { route ->
                ThreadPrefetchCache.prefetch(route)
                openThread(route)
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = viewModel::onRefresh,
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        // 静态整页捕获：录在滚动节点上时 band 会采到滚动层，顶部出现错位/重影。
                        // 不透明底色由 rememberMiuixBarBackdrop 的录制块提供；这里不能再画一层，
                        // 否则会盖住 PullToRefresh 的指示器文案，并把拉伸胶囊截成平口。
                        .miuixLayerBackdrop(barBackdrop),
                ) {
                    // 与信息流（ConcernPage / ForumThreadListPage / TopicDetailPage）同款列表。
                    // 不用 LazyVerticalStaggeredGrid：它在首页首帧会按"只有头部"的旧高度缓存第一项，
                    // 之后不重测，顶部就留下被裁开的半张卡（滚动一次才恢复正常）。
                    SwipeUpLazyLoadColumn(
                        // The blur layer only redraws while it observes scroll offsets. Without
                        // this connection it keeps an old card texture and cuts it off at the
                        // bottom of the blur band while the sharp list continues scrolling.
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                        state = lazyListState,
                        contentPadding = contentPadding + PaddingValues(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        isLoading = isLoadingMore,
                        onLoad = viewModel::onLoadMore,
                        onLazyLoad = viewModel::onLoadMore.takeIf { hasMore && !isRefreshing },
                        bottomIndicator = {
                            LoadMoreIndicator(noMore = !hasMore, onThreshold = it)
                        }
                    ) {
                        items(items = data, key = { it.id }) { info ->
                            // One Miuix group card per stored thread, rendered like a feed item
                            val threadItem = info.run {
                                ThreadItem(
                                    id = id,
                                    author = author,
                                    isDeleted = isDeleted,
                                    title = title,
                                    content = AnnotatedString(title),
                                    lastTimeMill = lastTimeMill,
                                    replyNum = count,
                                    simpleForum = SimpleForum(-1L, forumName, null),
                                )
                            }

                            Card(
                                // 不挂 sharedThreadCard：共享元素会按另一端（帖子页首楼卡）
                                // 的 bounds 重排，在本页顶部留下缩放过、被父级裁开的半张卡。
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .threadExpansionSource(threadRoute(info))
                            ) {
                                // LongClickMenu only supplies the long-press affordance here. Taps are
                                // owned by FeedCard's own Card, so passing onClick to both would fire
                                // onThreadClicked twice per tap.
                                LongClickMenu(
                                    menuContent = {
                                        TextMenuItem(
                                            text = R.string.title_collect_on,
                                            onClick = { viewModel.onDelete(info) }
                                        )
                                    }
                                ) {
                                    FeedCard(
                                        thread = threadItem,
                                        onClick = {
                                            ThreadPreviewCache.put(threadItem)
                                            onThreadClicked(threadRoute(info))
                                        },
                                        onLike = {},
                                        onClickReply = {
                                            ThreadPreviewCache.put(threadItem)
                                            onThreadClicked(threadRoute(info))
                                        },
                                        onClickUser = { onUserClicked(info.author, info.id.toString()) },
                                        onClickForum = {
                                            navigator.navigateDebounced(route = Forum(forumName = info.forumName))
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        LaunchedEffect(Unit) {
            (navigator.consumeResult(ThreadResultKey) as? ThreadResult)?.run {
                viewModel.onThreadResult(threadId, markedPostId)
            }
        }
        }
    }
}
