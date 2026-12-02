package com.huanchengfly.tieba.post.ui.page.main.explore

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.isScrolling
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.huanchengfly.tieba.post.ui.common.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.Destination.HotTopicList
import com.huanchengfly.tieba.post.ui.page.ThreadResultSignal
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo
import com.huanchengfly.tieba.post.ui.page.main.MainDestination
import com.huanchengfly.tieba.post.ui.page.main.MainNavigationSuiteType
import com.huanchengfly.tieba.post.ui.page.main.MainNavigationSuiteType.Companion.isFloatingNavigationBar
import com.huanchengfly.tieba.post.ui.page.main.OnMainNavigationScrollTopEvent
import com.huanchengfly.tieba.post.ui.page.main.bottomNavigationPlaceholder
import com.huanchengfly.tieba.post.ui.page.main.LocalMainTopBarTitleHidden
import com.huanchengfly.tieba.post.ui.page.main.RailPagerSync
import com.huanchengfly.tieba.post.ui.page.main.calculateMainNavigationSuiteType
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernPage
import com.huanchengfly.tieba.post.ui.page.main.explore.hot.HotPage
import com.huanchengfly.tieba.post.ui.page.main.explore.personalized.PersonalizedPage
import com.huanchengfly.tieba.post.ui.page.thread.ThreadLikeUiEvent
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPrefetchCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPreviewCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadResult
import com.huanchengfly.tieba.post.ui.page.thread.ThreadResultKey
import com.huanchengfly.tieba.post.ui.utils.rememberScrollOrientationConnection
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBarPaged
import com.huanchengfly.tieba.post.ui.miuix.AppSegmentedTabRow
import top.yukonga.miuix.kmp.blur.Backdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerListStates
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerStaggeredGridStates
import com.huanchengfly.tieba.post.ui.widgets.compose.staticTopBarHeight
import com.huanchengfly.tieba.post.utils.BooleanBitSet
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import kotlinx.coroutines.launch
import kotlin.math.abs
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixEnterAlwaysScrollBehavior
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator

sealed class ExplorePageItem(val title: Int){
    object Concern : ExplorePageItem(R.string.title_concern)

    object Personalized : ExplorePageItem(R.string.title_personalized)

    object Hot : ExplorePageItem(R.string.title_hot)
}

/**
 * Common [ThreadItem] onClick listeners for [ConcernPage], [PersonalizedPage] and [HotPage]
 * */
@Immutable
class ThreadClickListeners(
    val onClicked: (ThreadItem) -> Unit,
    val onReplyClicked: (ThreadItem) -> Unit,
    val onAuthorClicked: (ThreadItem) -> Unit,
    val onForumClicked: (ThreadItem) -> Unit,
    val onNavigateHotTopicList: () -> Unit // Not a thread click listener, place here just for convenience
)

fun createThreadClickListeners(
    onNavigate: (Destination) -> Unit,
    onOpenThread: (Destination.Thread) -> Unit,
) = ThreadClickListeners(
    onClicked = { thread ->
        ThreadPreviewCache.put(thread)
        val (forumId, _, _) = thread.simpleForum
        val route = Destination.Thread(threadId = thread.id, forumId)
        // 首屏请求在点击这一刻就发出，别等详情页的 ViewModel 建好。
        ThreadPrefetchCache.prefetch(route)
        onOpenThread(route)
    },
    onReplyClicked = { thread ->
        ThreadPreviewCache.put(thread)
        val (forumId, _, _) = thread.simpleForum
        val route = Destination.Thread(threadId = thread.id, forumId, scrollToReply = true)
        ThreadPrefetchCache.prefetch(route)
        onOpenThread(route)
    },
    onAuthorClicked = { thread ->
        val route = thread.run {
            Destination.UserProfile(user = author, transitionKey = this.id.toString())
        }
        onNavigate(route)
    },
    onForumClicked = { thread ->
        val (_, forumName, forumAvatar) = thread.simpleForum
        val extraKey = thread.id.toString()
        onNavigate(Destination.Forum(forumName, forumAvatar, extraKey))
    },
    onNavigateHotTopicList = {
        onNavigate(HotTopicList)
    }
)

@Composable
private fun ExplorePageTab(
    pagerState: PagerState,
    pages: List<ExplorePageItem>,
    backdrop: Backdrop?,
) {
    val coroutineScope = rememberCoroutineScope()

    // 官方 miuix-glass GlassSegmentedTabRow：整条玻璃滑轨 + 滑动胶囊指示器（uitest 图二样式）。
    // AGSL 不可用的设备回退到官方 miuix-ui TabRow 的平面形态（GlassSegmentedTabRow 要求
    // backdrop 非空）。
    val exploreTabLabels = pages.map { stringResource(id = it.title) }
    AppSegmentedTabRow(
        tabs = exploreTabLabels,
        selectedIndex = pagerState.currentPage,
        onSelect = { index ->
            if (index != pagerState.currentPage) {
                coroutineScope.launch {
                    if (abs(pagerState.currentPage - index) > 1) {
                        pagerState.scrollToPage(index)
                    } else {
                        pagerState.animateScrollToPage(index)
                    }
                }
            }
        },
        backdrop = backdrop,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

// Note: Obtain Root AnimatedVisibilityScope by LocalAnimatedVisibilityScope.current
@Composable
fun AnimatedVisibilityScope.ExplorePage(loggedIn: Boolean) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val navigator = currentAppNavigator
    val navigationSuiteType = calculateMainNavigationSuiteType()
    // Hide FAB on FloatingNavigationBarCompact
    val isFloatingNavBarCompat = navigationSuiteType === MainNavigationSuiteType.FloatingNavigationBarCompact
    val sharedTransitionScope = LocalSharedTransitionScope.current

    val pages = remember(loggedIn) {
        listOfNotNull(
            ExplorePageItem.Concern.takeIf { loggedIn },
            ExplorePageItem.Personalized,
            ExplorePageItem.Hot
        )
    }
    val pagerState = rememberPagerState(initialPage = if (loggedIn) 1 else 0) { pages.size }
    // Rail 次级导航 ⇆ 页面 Pager 双向同步：Rail 点击翻页（带动画），手动翻页回写选中。
    // RailExploreTabs 与 pages 按同一登录态裁剪，下标一一对应。
    LaunchedEffect(pagerState, loggedIn) {
        // 进入页面先把 Rail 选中对齐到 pager 初始页（登录=推荐/未登录=推荐）。
        RailPagerSync.exploreSelected = pagerState.currentPage
        snapshotFlow { pagerState.currentPage }.collect { page ->
            RailPagerSync.exploreSelected = page
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { RailPagerSync.exploreSelected }.collect { index ->
            if (index in pages.indices && pagerState.currentPage != index) {
                pagerState.animateScrollToPage(index)
            }
        }
    }
    val listStates = rememberPagerListStates(pages.size)
    // The thread feeds are staggered grids so wide (landscape) windows get a waterfall; the
    // hot-tab content is a mixed list (topic board + threads) and keeps the plain LazyColumn.
    val gridStates = rememberPagerStaggeredGridStates(pages.size)

    fun usesStaggeredGrid(page: ExplorePageItem) = page !== ExplorePageItem.Hot

    fun currentPageCanScrollBackward(): Boolean {
        val page = pages[pagerState.currentPage]
        return if (usesStaggeredGrid(page)) gridStates[pagerState.currentPage].canScrollBackward
        else listStates[pagerState.currentPage].canScrollBackward
    }

    fun currentPageIsScrollInProgress(): Boolean {
        val page = pages[pagerState.currentPage]
        return if (usesStaggeredGrid(page)) gridStates[pagerState.currentPage].isScrollInProgress
        else listStates[pagerState.currentPage].isScrollInProgress
    }

    val scrollOrientationConnection = rememberScrollOrientationConnection()
    val scrollBehavior = rememberMiuixEnterAlwaysScrollBehavior()

    // FAB visibility of each page
    var fabHideStates by remember(pages) { mutableStateOf(BooleanBitSet()) }

    // Like event from explorePages
    onGlobalEvent<ThreadLikeUiEvent>(coroutineScope) {
        context.toastShort(it.toMessage(context))
    }

    OnMainNavigationScrollTopEvent<MainDestination.Explore>(
        coroutineScope = coroutineScope,
        topAppBarState = scrollBehavior.state,
        staggeredGridState = {
            if (pages.getOrNull(pagerState.currentPage) != ExplorePageItem.Hot) {
                gridStates.getOrNull(pagerState.currentPage)
            } else null
        },
        listState = {
            if (pages.getOrNull(pagerState.currentPage) == ExplorePageItem.Hot) {
                listStates.getOrNull(pagerState.currentPage)
            } else null
        }
    )

    // Feeds the liquid glass fill of the tab row's pills
    val tabBackdrop = rememberMiuixBarBackdrop()

    // On phone portrait `Container` is a no-op; once the window is medium/expanded (landscape
    // phone, tablet) the feed needs the full content width so the waterfall can fit two columns.
    val isWideWindow = LocalWindowAdaptiveInfo.current.windowSizeClass
        .isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)

    MyScaffold(
        useMD2Layout = true,
        topBar = {
            TopAppBarPaged(
                // Root navigation already supplies the page transition. A second enter/exit
                // modifier here made the top bar and TabRow fly independently of the page.
                modifier = Modifier,
                // The tab row takes over the title slot so it sits on the same row as the search
                // action instead of dropping to a second row. The page name is dropped: the tabs
                // already identify the page.
                title = {
                    // 顶部 GlassNavigationRail 胶囊与页签共用中央区域，胶囊出现时隐藏页签。
                    if (!LocalMainTopBarTitleHidden.current) {
                        ExplorePageTab(
                            pagerState = pagerState,
                            pages = pages,
                            backdrop = tabBackdrop,
                        )
                    }
                },
                // Keep the tab row centred like it was in the `content` slot: that slot rendered
                // inside a Column with horizontalAlignment = CenterHorizontally, but the title slot
                // defaults to CenterStart.
                titleHorizontalAlignment = Alignment.CenterHorizontally,
                actions = {},
                scrollBehavior = scrollBehavior,
                canScrollBackward = { // No transition running && canScrollBackward
                    sharedTransitionScope?.isTransitionActive != true && !transition.isRunning &&
                            currentPageCanScrollBackward()
                },
                backdrop = tabBackdrop,
            )
        },
        bottomBar = bottomNavigationPlaceholder, // MainPage BottomNavBar placeholder
        bottomBarAtop = navigationSuiteType.isFloatingNavigationBar,
    ) { contentPadding ->
        // The scaffold's padding is the *measured* top bar height, which can come back one status
        // bar short for a frame or two — the whole feed (and the refresh tip anchored on the same
        // padding) then slides up under the bar and snaps back. The bar's resting height is
        // deterministic, so hold the top inset at that value: a no-op while the measurement is
        // right, and no jump while it is not.
        val topBarHeight = staticTopBarHeight()
        val stableContentPadding =
            if (contentPadding.calculateTopPadding() >= topBarHeight) {
                contentPadding
            } else {
                PaddingValues(top = topBarHeight, bottom = contentPadding.calculateBottomPadding())
            }
        // Feed cards need their own screen margins; the scaffold padding is inset-only.
        // 8dp 顶隙 = SearchTabRow 的胶囊下间距规范（标题槽里的 TabRow 没有自带下 padding），
        // 补上后首卡与胶囊的空隙和卡间距（16dp）视觉对齐。
        val listContentPadding =
            stableContentPadding + PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp)
        // The blur capture must be FULL WIDTH — same rule as `ThreadPage`. `Container` narrows its
        // child to a centred column on wide screens (75% once the window is expanded, i.e. any
        // landscape phone), while the app bar's progressive-blur band spans the whole screen width.
        // A capture attached inside `Container` would be narrower than the band, and
        // `progressiveTextureBlur`'s shader clamps out-of-bounds samples to the capture's edge,
        // smearing the column's edge colour across the side margins as flat slabs with hard
        // vertical seams.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .miuixLayerBackdrop(tabBackdrop)
        ) {
            Container(fluid = isWideWindow) {
                HorizontalPager(
                    state = pagerState,
                    key = { pages[it].title },
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(scrollOrientationConnection),
                    verticalAlignment = Alignment.Top,
                    flingBehavior = PagerDefaults.flingBehavior(pagerState, snapPositionalThreshold = 0.75f)
                ) { index ->
                    // Attach ScrollBehavior connections
                    val modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    val onHideFab: (Boolean) -> Unit = { hideFab ->
                        fabHideStates = fabHideStates.set(index, hideFab)
                    }
                    val listState = listStates[index]
                    val gridState = gridStates[index]

                    when (pages[index]) {
                        ExplorePageItem.Concern -> {
                            ConcernPage(modifier, listContentPadding, gridState, navigator, onHideFab)
                        }

                        ExplorePageItem.Personalized -> {
                            PersonalizedPage(modifier, listContentPadding, gridState, navigator, onHideFab)
                        }

                        ExplorePageItem.Hot -> {
                            HotPage(modifier, listContentPadding, listState, navigator, onHideFab)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LaunchedFabStateEffect(
    listState: LazyListState,
    onHideFab: (Boolean) -> Unit,
    isRefreshing: Boolean,
    isError: Boolean
) {
    val noScrollBackward by remember { derivedStateOf { !listState.canScrollBackward } }

    LaunchedEffect(noScrollBackward, onHideFab, isRefreshing, isError) {
        onHideFab(noScrollBackward || isRefreshing || isError)
    }
}

@Composable
fun LaunchedFabStateEffect(
    gridState: LazyStaggeredGridState,
    onHideFab: (Boolean) -> Unit,
    isRefreshing: Boolean,
    isError: Boolean
) {
    val noScrollBackward by remember { derivedStateOf { !gridState.canScrollBackward } }

    LaunchedEffect(noScrollBackward, onHideFab, isRefreshing, isError) {
        onHideFab(noScrollBackward || isRefreshing || isError)
    }
}

@Composable
inline fun <reified Route : Any> ConsumeThreadPageResult(
    navigator: AppNavigator,
    crossinline onThreadResult: (threadId: Long, Like) -> Unit
) {
    val resultVersion = ThreadResultSignal.version
    LaunchedEffect(resultVersion) {
        (navigator.consumeResult(ThreadResultKey) as? ThreadResult)?.run {
            onThreadResult(threadId, Like(liked, likes))
        }
    }
}
