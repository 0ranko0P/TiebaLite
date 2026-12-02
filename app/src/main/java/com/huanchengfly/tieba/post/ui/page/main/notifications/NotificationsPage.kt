package com.huanchengfly.tieba.post.ui.page.main.notifications

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.ui.miuix.MiuixBlurNavigationBarPlaceHolder
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop as kyantLayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop as kyantRememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.chat.ChatListPage
import com.huanchengfly.tieba.post.ui.page.main.MainDestination
import com.huanchengfly.tieba.post.ui.page.main.MainNavigationSuiteType.Companion.isFloatingNavigationBar
import com.huanchengfly.tieba.post.ui.page.main.OnMainNavigationScrollTopEvent
import com.huanchengfly.tieba.post.ui.page.main.bottomNavigationPlaceholder
import com.huanchengfly.tieba.post.ui.page.main.LocalMainTopBarTitleHidden
import com.huanchengfly.tieba.post.ui.page.main.RailPagerSync
import com.huanchengfly.tieba.post.ui.page.main.calculateMainNavigationSuiteType
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsListPage
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsType
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBarPaged
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.AppSegmentedTabRow
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerListStates
import kotlinx.coroutines.launch
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixEnterAlwaysScrollBehavior
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator

@Composable
fun NotificationsPage(
    initialPage: NotificationsType = NotificationsType.ReplyMe,
    fromHome: Boolean = false,
    navigator: AppNavigator = currentAppNavigator
) {
    val pages = NotificationsType.entries
    val pagerState = rememberPagerState(initialPage = initialPage.ordinal, pageCount = { pages.size })
    // Rail 次级导航 ⇆ 页面 Pager 双向同步：Rail 点击翻页，手动翻页回写 Rail 选中。
    LaunchedEffect(pagerState, initialPage) {
        // 进入页面先把 Rail 选中对齐到 pager 初始页。
        RailPagerSync.notificationSelected = pagerState.currentPage
        snapshotFlow { pagerState.currentPage }.collect { page ->
            RailPagerSync.notificationSelected = page
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { RailPagerSync.notificationSelected }.collect { index ->
            if (index in pages.indices && pagerState.currentPage != index) {
                pagerState.animateScrollToPage(index)
            }
        }
    }
    val listStates = rememberPagerListStates(pages.size)
    val scrollBehavior = rememberMiuixEnterAlwaysScrollBehavior()
    val onOverscrollOffsetChanged: (Float) -> Unit = remember(scrollBehavior) {
        { offset -> scrollBehavior.state.overscrollOffset = offset }
    }
    val coroutineScope = rememberCoroutineScope()

    OnMainNavigationScrollTopEvent<MainDestination.Notification>(
        coroutineScope = coroutineScope,
        topAppBarState = scrollBehavior.state,
        listState = { listStates.getOrNull(pagerState.currentPage) }
    )
    // Feeds the liquid glass fill of the tab row's pills
    val tabBackdrop = rememberMiuixBarBackdrop()
    // 底栏同款液态玻璃走 Kyant 捕获：只包内容区，顶栏在外面采样。
    val glassBackdrop = if (isRuntimeShaderSupported()) kyantRememberLayerBackdrop() else null

    MyScaffold(
        useMD2Layout = true,
        topBar = {
            // 与动态页同一条 TopAppBarPaged 渐进模糊链：pager 捕获列表，scrollBehavior 驱动。
            NotificationsToolBar(
                navigator = navigator,
                fromHome = fromHome,
                scrollBehavior = scrollBehavior,
                canScrollBackward = {
                    listStates[pagerState.currentPage].canScrollBackward
                },
                backdrop = tabBackdrop,
            ) {
                // 官方 miuix-glass GlassSegmentedTabRow（与动态页同款，34dp）；AGSL 不可用
                // 的设备回退官方 miuix-ui TabRow 的平面形态（backdrop 非空是玻璃版的前置）
                val notificationTabs = pages.map { type ->
                    stringResource(
                        when (type) {
                            NotificationsType.ReplyMe -> R.string.title_reply_me

                            NotificationsType.AtMe -> R.string.title_at_me
                            NotificationsType.AgreeMe -> R.string.title_agree_me
                            NotificationsType.Chat -> R.string.title_private_messages
                        }
                    )
                }
                if (!LocalMainTopBarTitleHidden.current) {
                    // 四个页签要挤在顶栏一行里：「回复我的 / 提到我的」放不下会被省略成「回复…」，
                    // 所以窄屏退到「回复 / 提到」，宽屏仍显示完整文案。
                    val compactTabs = pages.map { type ->
                        stringResource(
                            when (type) {
                                NotificationsType.ReplyMe -> R.string.title_reply_me_short
                                NotificationsType.AtMe -> R.string.title_at_me_short
                                NotificationsType.AgreeMe -> R.string.title_agree_me
                                NotificationsType.Chat -> R.string.title_private_messages
                            }
                        )
                    }
                    AppSegmentedTabRow(
                        tabs = notificationTabs,
                        selectedIndex = pagerState.currentPage,
                        onSelect = { index ->
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        backdrop = tabBackdrop,
                        compactTabs = compactTabs,
                    )
                }
            }
        },
        bottomBar = {
            if (fromHome) bottomNavigationPlaceholder else MiuixBlurNavigationBarPlaceHolder(tabBackdrop)
        },
        bottomBarAtop = calculateMainNavigationSuiteType().isFloatingNavigationBar,
    ) { contentPadding ->
        ProvideNavigator(navigator = navigator) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .miuixLayerBackdrop(tabBackdrop)
                    .then(
                        if (glassBackdrop != null) {
                            Modifier.kyantLayerBackdrop(glassBackdrop)
                        } else {
                            Modifier
                        }
                    ),
                key = { pages[it] }
            ) {
                if (pages[it] == NotificationsType.Chat) {
                    ChatListPage(
                        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                        listState = listStates[pagerState.currentPage],
                        contentPadding = contentPadding,
                    )
                } else {
                    NotificationsListPage(
                        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                        type = pages[it],
                        listState = listStates[pagerState.currentPage],
                        onOverscrollOffsetChanged = onOverscrollOffsetChanged,
                        contentPadding = contentPadding
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationsToolBar(
    navigator: AppNavigator,
    fromHome: Boolean,
    scrollBehavior: ScrollBehavior?,
    canScrollBackward: () -> Boolean,
    backdrop: LayerBackdrop? = null,
    // Occupies the title slot so the tab row shares the first row with the search action, rather
    // than rendering on a second row below it. The page name is intentionally dropped.
    content: @Composable () -> Unit
) {
    if (fromHome) {
        TopAppBarPaged(
            title = content,
            // Keep the tab row centred like it was in the `content` slot: that slot rendered inside
            // a Column with horizontalAlignment = CenterHorizontally, but the title slot defaults
            // to CenterStart.
            titleHorizontalAlignment = Alignment.CenterHorizontally,
            navigationIcon = {},
            actions = {},
            scrollBehavior = scrollBehavior,
            canScrollBackward = canScrollBackward,
            backdrop = backdrop,
        )
    } else {
        TopAppBarPaged(
            title = content,
            titleHorizontalAlignment = Alignment.CenterHorizontally,
            navigationIcon = {
                BackNavigationIcon(onBackPressed = navigator::navigateUp)
            },
            scrollBehavior = scrollBehavior,
            canScrollBackward = canScrollBackward,
            backdrop = backdrop,
        )
    }
}
