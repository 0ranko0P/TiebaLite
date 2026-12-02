package com.huanchengfly.tieba.post.ui.page.forum.searchpost

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.ui.models.SimpleForum
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.models.search.SearchThreadInfo
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPrefetchCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPreviewCache
import com.huanchengfly.tieba.post.ui.page.Destination.SubPosts
import com.huanchengfly.tieba.post.ui.page.Destination.Thread
import com.huanchengfly.tieba.post.ui.page.Destination.UserProfile
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.search.SearchHistoryList
import com.huanchengfly.tieba.post.ui.page.search.SearchUiEvent
import com.huanchengfly.tieba.post.ui.widgets.compose.SortMenuButton
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.ListItemCard
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.MiuixSearchTopBar
import com.huanchengfly.tieba.post.ui.widgets.compose.SearchThreadItem
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadStaggeredGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.Options
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberMenuState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import kotlinx.collections.immutable.persistentMapOf
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import com.huanchengfly.tieba.post.ui.common.threadExpansionSource
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource


@Composable
fun ForumSearchPostPage(
    forumName: String,
    navigator: AppNavigator,
    viewModel: ForumSearchPostViewModel,
) {
    val context = LocalContext.current
    val snackbarHostState = rememberSnackbarHostState()
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()
    // 结果瀑布流的状态外提：滚动位置跨重组稳定（刷新/翻页不丢位）。
    val gridState = rememberLazyStaggeredGridState()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    viewModel.uiEvent.collectUiEventWithLifecycle {
        snackbarHostState.newestSnackbarData()?.dismiss()
        when (it) {
            is SearchUiEvent -> snackbarHostState.showSnackbar(message = it.toMessage(context))
            else -> {/* Unknown UI Event */}
        }
    }

    var inputKeyword by rememberSaveable { mutableStateOf(viewModel.initialKeyword) }
    // 覆盖层带入的词：进场即提交（搜索结果 + 历史），搜索框同步预填
    LaunchedEffect(viewModel.initialKeyword) {
        if (viewModel.initialKeyword.isNotBlank()) viewModel.onSubmitKeyword(viewModel.initialKeyword)
    }

    val currentSortType by viewModel.uiState.collectPartialAsState(
        prop1 = ForumSearchPostUiState::sortType,
        initial = ForumSearchPostSortType.NEWEST
    )
    val currentFilterType by viewModel.uiState.collectPartialAsState(
        prop1 = ForumSearchPostUiState::filterType,
        initial = ForumSearchPostFilterType.ALL
    )

    // Submitted search keyword
    val isKeywordNotEmpty by viewModel.uiState.collectPartialAsState(
        prop1 = ForumSearchPostUiState::isKeywordNotEmpty,
        initial = false
    )

    // Input search keyword
    val isInputKeywordNotEmpty by remember {
        derivedStateOf { inputKeyword.isNotEmpty() && inputKeyword.isNotBlank() }
    }

    val onKeywordSubmit: (String) -> Unit = {
        val newKeyword = it.trim()
        viewModel.onSubmitKeyword(newKeyword)
        keyboardController?.hide()
        if (inputKeyword != newKeyword) inputKeyword = newKeyword
        focusManager.clearFocus()
        scrollBehavior.state.contentOffset = 0f // reset
    }

    val openThread = LocalThreadOpener.current

    // 一镜到底：点击这一刻注入首楼预览并发首屏请求，帖子页首帧才有共享目标。
    val openWithPreview: (SearchThreadInfo, Thread) -> Unit = { item, route ->
        ThreadPreviewCache.put(item.toPreviewThreadItem())
        ThreadPrefetchCache.prefetch(route)
        openThread(route)
    }

    val threadRoute: (SearchThreadInfo) -> Destination = {
        when {
            it.postInfoContent != null -> SubPosts(threadId = it.tid, subPostId = it.cid)

            it.mainPostTitle != null -> Thread(threadId = it.tid, postId = it.pid, scrollToReply = true)

            else -> Thread(threadId = it.tid)
        }
    }

    val threadClickListener: (SearchThreadInfo) -> Unit = {
        val route = threadRoute(it)
        if (route is Thread) {
            openWithPreview(it, route)
        } else {
            // 楼中楼也要在导航前放入父楼预览；否则目标页首帧只有整页 Loading，
            // 搜索卡已经注册的 sharedThreadCard 找不到目标，只能退化成普通页面滑动。
            ThreadPreviewCache.put(it.toPreviewThreadItem(forSubPosts = true))
            navigator.navigateDebounced(route)
        }
    }

    val expansionSource: (NavKey, String) -> Modifier = { route, key ->
        Modifier.navTransitionSource(
            route = route,
            cornerRadius = SquircleCornerRadius.Small,
            corners = top.yukonga.miuix.kmp.nav.transition.NavTransitionCorners(SquircleCornerRadius.Small),
            shape = SquircleShape(SquircleCornerRadius.Small),
            sourceKey = key,
        )
    }

    val barBackdrop = rememberMiuixBarBackdrop()

    MyScaffold(
        topBar = {
            TopAppBar(
                title = {
                    MiuixSearchTopBar(
                        keyword = inputKeyword,
                        onKeywordChange = { inputKeyword = it },
                        onKeywordSubmit = onKeywordSubmit,
                        onBack = navigator::navigateUp,
                        // 与覆盖层字段同一外边距规格（顶栏已提供水平 12dp，这里只留垂直 4dp 呼吸位）
                        modifier = Modifier.padding(vertical = 4.dp),
                        label = stringResource(R.string.hint_search_in_ba, forumName),
                        // 内容区已用 miuixLayerBackdrop 录制，胶囊据此透出并模糊背后的结果列表。
                        backdrop = barBackdrop,
                    )
                },
                scrollBehavior = scrollBehavior,
                backdrop = barBackdrop,
            ) {
                AnimatedVisibility(visible = isInputKeywordNotEmpty && isKeywordNotEmpty) {
                    SortToolBar(
                        modifier = Modifier.fillMaxWidth(),
                        sortType = { currentSortType },
                        filterType = { currentFilterType },
                        onSortTypeChanged = viewModel::onSortTypeChanged,
                        onFilterTypeChanged = viewModel::onFilterTypeChanged,
                        backdrop = barBackdrop,
                    )
                }
            }
        },
        snackbarHostState = snackbarHostState
    ) { contentPadding ->
        Box(modifier = Modifier.fillMaxSize().miuixLayerBackdrop(barBackdrop)) {
        var isSearchHistoryExpanded by rememberSaveable { mutableStateOf(false) }

        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val error = uiState.error
        val isLoadingMore = uiState.isLoadingMore
        val hasMore = uiState.hasMore
        val data = uiState.data

        if (!isInputKeywordNotEmpty) {
            Container(
                modifier = Modifier.padding(contentPadding)
            ) {
                val history by viewModel.searchHistories.collectAsStateWithLifecycle()
                SearchHistoryList(
                    history = history,
                    onHistoryClick = onKeywordSubmit,
                    expanded = { isSearchHistoryExpanded },
                    onToggleExpand = { isSearchHistoryExpanded = !isSearchHistoryExpanded },
                    onDelete = viewModel::onDeleteHistory,
                    onClear = viewModel::onClearHistory
                )
            }
        } else if (isKeywordNotEmpty) {
            StateScreen(
                isEmpty = data.isEmpty(),
                isLoading = uiState.isRefreshing,
                error = error,
                onReload = viewModel::onRefresh,
                screenPadding = contentPadding,
            ) {
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = viewModel::onRefresh,
                    contentPadding = contentPadding
                ) {
                    ProvideNavigator(navigator = navigator) {
                        SwipeUpLazyLoadStaggeredGrid(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(scrollBehavior.nestedScrollConnection),
                            state = gridState,
                            columns = StaggeredGridCells.Adaptive(320.dp),
                            contentPadding = contentPadding + PaddingValues(horizontal = 16.dp),
                            verticalItemSpacing = 16.dp,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            isLoading = isLoadingMore,
                            onLazyLoad = viewModel::onLoadMore.takeIf { hasMore },
                            bottomIndicator = defaultBottomIndicator
                        ) {
                            itemsIndexed(data) { _, item ->
                                // Same treatment as the global 搜贴 tab: Miuix card surface
                                // instead of a flat row plus a divider line.
                                val quoteRoute = Thread(
                                    threadId = item.tid,
                                    postId = item.pid,
                                    scrollToReply = true,
                                )
                                val mainRoute = Thread(threadId = item.tid)
                                ListItemCard(
                                    modifier = when (val route = threadRoute(item)) {
                                        is Thread -> Modifier.threadExpansionSource(route)
                                        is SubPosts -> Modifier.navTransitionSource(
                                            route = route,
                                            sourceKey = "search-subposts-${item.lazyListKey}",
                                        )
                                        else -> Modifier
                                    }
                                ) {
                                    SearchThreadItem(
                                        item = item,
                                        onClick = threadClickListener,
                                        onValidUserClick = {
                                            val transitionKey = item.lazyListKey.toString()
                                            navigator.navigateDebounced(
                                                UserProfile(item.author, transitionKey)
                                            )
                                        },
                                        onForumClick = null, // Hide forum info
                                        onQuotePostClick = {
                                            openWithPreview(
                                                item,
                                                quoteRoute
                                            )
                                        },
                                        onMainPostClick = {
                                            openWithPreview(item, mainRoute)
                                        },
                                        quotePostModifier = expansionSource(
                                            quoteRoute,
                                            "search-quote-${item.lazyListKey}",
                                        ),
                                        mainPostModifier = expansionSource(
                                            mainRoute,
                                            "search-main-${item.lazyListKey}",
                                        ),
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
}

@Composable
private fun SortToolBar(
    modifier: Modifier = Modifier,
    sortType: () -> Int,
    filterType: () -> Int,
    onSortTypeChanged: (type: Int) -> Unit,
    onFilterTypeChanged: (type: Int) -> Unit,
    backdrop: Backdrop? = null,
) {
    val sortTypes: Options<Int> = remember {
        persistentMapOf(
            ForumSearchPostSortType.NEWEST to R.string.title_search_post_sort_by_time,
            ForumSearchPostSortType.RELATIVE to R.string.title_search_post_sort_by_relevant,
        )
    }

    val filterTypes: List<Int> = remember {
        listOf(
            ForumSearchPostFilterType.ALL,
            ForumSearchPostFilterType.ONLY_THREAD
        )
    }
    val filterLabels = filterTypes.map { type ->
        stringResource(
            id = when (type) {
                ForumSearchPostFilterType.ALL -> R.string.title_search_filter_all

                ForumSearchPostFilterType.ONLY_THREAD -> R.string.title_search_filter_only_thread

                else -> throw RuntimeException("Invalid type: $type")
            }
        )
    }

    // 不要 height(IntrinsicSize.Min)：它会触发子项的 intrinsic 测量，而 GlassSegmentedTabRow
    // 内部是带 weight(1f) 的 Row——intrinsic 查询的无限宽约束会把宽度算成 Int.MAX_VALUE，
    // 在 Size 校验处崩溃（Size(2147483647 x 32767) is out of range）。组件自带 40dp
    // 固定高度，垂直居中由 verticalAlignment 负责，效果不变。
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        SortMenuButton(
            sortTypes = sortTypes,
            currentSortType = sortType,
            onSortTypeChanged = onSortTypeChanged,
        )
        Spacer(modifier = Modifier.weight(1f))

        // 过滤切换：官方 miuix GlassSegmentedTabRow（与吧页顶部 tab 同款）。宽度按官方默认
        // 槽内边距/间隙实测标签后收短，保持贴行右端；没有可用采样层时用实色底片兜底，
        // 轨道、滑动选中块与描边动画都保留。
        val tabMeasurer = rememberTextMeasurer()
        val tabTextStyle = MiuixTheme.textStyles.subtitle
        val tabDensity = LocalDensity.current
        val filterTabWidth = remember(filterLabels, tabTextStyle, tabDensity) {
            val maxLabel = filterLabels.maxOf {
                tabMeasurer.measure(it, style = tabTextStyle, maxLines = 1).size.width
            }
            val slot = maxLabel + with(tabDensity) {
                (GlassSegmentedTabRowDefaults.TabPaddingHorizontal * 2).roundToPx()
            }
            val total = slot * filterLabels.size + with(tabDensity) {
                (GlassSegmentedTabRowDefaults.TabGap * (filterLabels.size - 1).coerceAtLeast(0) +
                    GlassSegmentedTabRowDefaults.TrackPadding * 2).roundToPx()
            }
            with(tabDensity) { total.toDp() }
        }
        val surfaceColor = MiuixTheme.colorScheme.surface
        val solidBackdrop = rememberLayerBackdrop {
            drawRect(surfaceColor)
        }
        GlassSegmentedTabRow(
            tabs = filterLabels,
            selectedIndex = filterTypes.indexOf(filterType()),
            onSelect = { onFilterTypeChanged(filterTypes[it]) },
            backdrop = backdrop ?: solidBackdrop,
            surfaceAlpha = 1f,
            modifier = Modifier.width(filterTabWidth),
        )
    }
}

/** 搜贴模型 → 共享卡片过渡的目标首帧数据（同 ThreadStore 的最小构造）。 */
internal fun SearchThreadInfo.toPreviewThreadItem(forSubPosts: Boolean = false): ThreadItem = ThreadItem(
    id = tid,
    firstPostId = pid,
    author = author,
    // 楼中楼目标展示父楼，不应先闪一遍主贴标题；接口返回后再替换为完整父楼。
    title = if (forSubPosts) "" else (mainPostTitle ?: content).text,
    content = if (forSubPosts) postInfoContent ?: content else mainPostContent ?: content,
    lastTimeMill = 0L,
    simpleForum = SimpleForum(-1L, forumInfo.forumName, forumInfo.avatar),
)
