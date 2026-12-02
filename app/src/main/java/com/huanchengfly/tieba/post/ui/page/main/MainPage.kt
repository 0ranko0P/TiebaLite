package com.huanchengfly.tieba.post.ui.page.main

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.text.TextAutoSize
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteColors
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldState
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.huanchengfly.tieba.post.ui.miuix.GlassPopupHostOverlay
import com.huanchengfly.tieba.post.ui.miuix.GlassPopupHostState
import com.huanchengfly.tieba.post.ui.miuix.LocalGlassPopupHost
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.TopAppBarState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.util.fastMap
import androidx.compose.ui.util.lerp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle






import androidx.window.embedding.SplitAttributes.LayoutDirection
import com.huanchengfly.tieba.post.LocalUISettings
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.theme.isTranslucent
import com.huanchengfly.tieba.post.ui.common.LocalAnimatedVisibilityScope
import com.huanchengfly.tieba.post.ui.common.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.ui.common.animateEnterExit
import com.huanchengfly.tieba.post.ui.common.defaultVerticalEnterTransition
import com.huanchengfly.tieba.post.ui.common.defaultVerticalExitTransition
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop as miuixRememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassIconButton
import com.huanchengfly.tieba.post.ui.miuix.GlassSearchOverlay
import com.huanchengfly.tieba.post.ui.page.search.SearchPage
import com.huanchengfly.tieba.post.ui.miuix.miuixFallbackGlassShadow
import com.huanchengfly.tieba.post.ui.miuix.glassSearchBarTransition
import com.huanchengfly.tieba.post.ui.miuix.rememberGlassSearchBarAlpha
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationRail
import top.yukonga.miuix.kmp.glass.GlassNavigationRailDefaults
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewer
import com.huanchengfly.tieba.post.ui.page.settings.TabletSettingsNavState
import com.huanchengfly.tieba.post.ui.page.main.MainNavigationSuiteType.Companion.isFloatingNavigationBar
import com.huanchengfly.tieba.post.ui.utils.calculateNavigationPosition
import com.huanchengfly.tieba.post.ui.utils.calculateNavigationType
import com.huanchengfly.tieba.post.ui.widgets.compose.AccountNavIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.DefaultBackToTopFAB
import com.huanchengfly.tieba.post.ui.widgets.compose.NavigationBarHeight
import com.huanchengfly.tieba.post.ui.widgets.compose.NavigationSuiteScaffoldLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TallNavigationBarHeight
import com.huanchengfly.tieba.post.ui.widgets.compose.isNavigationBar
import com.huanchengfly.tieba.post.ui.widgets.compose.navigationSuiteScaffoldConsumeWindowInsets
import com.huanchengfly.tieba.post.utils.DeviceUtils.vibrateOneShot
import com.huanchengfly.tieba.post.utils.LocalAccount
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.NavigationRailDefaults
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.basic.NavigationRailState
import top.yukonga.miuix.kmp.basic.NavigationRailValue
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.utils.springAnimateToPage
import top.yukonga.miuix.kmp.basic.Badge as MiuixBadge
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.staticCompositionLocalOf
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import androidx.compose.runtime.mutableStateListOf
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.main.home.HomePage
import com.huanchengfly.tieba.post.ui.page.main.explore.ExplorePage
import com.huanchengfly.tieba.post.ui.page.main.notifications.NotificationsPage
import com.huanchengfly.tieba.post.ui.page.main.user.UserPage

val LocalMainTopBarTitleHidden = staticCompositionLocalOf { false }

@Stable
val MainDestination.titleRes: Int
    @StringRes get() = when(this) {
        MainDestination.Home -> R.string.title_main
        MainDestination.Explore -> R.string.title_explore
        MainDestination.Notification -> R.string.title_notifications
        MainDestination.User -> R.string.title_user
    }

/**
 * Rail 次级导航区的页内页签（官方 GlassNavigationRailDemo 的 secondaryItems 形态）。
 *
 * 动态页：关注/推荐/热榜；消息页：回复我的/提到我的。选中态与页面 Pager 双向同步：
 * Rail 点击写入 [RailPagerSync]，页面翻页时回写，两边始终一致。
 */
object RailPagerSync {
    var exploreSelected: Int by mutableIntStateOf(-1)
    var notificationSelected: Int by mutableIntStateOf(-1)
}

@Composable
internal fun RailExploreTabs(): List<GlassNavigationItem> {
    val loggedIn = LocalAccount.current != null
    val tabs = listOfNotNull(
        GlassNavigationItem(AppIcons.FavoriteOutline, stringResource(R.string.title_concern), stringResource(R.string.title_concern))
            .takeIf { loggedIn },
        GlassNavigationItem(AppIcons.LikeSelected, stringResource(R.string.title_personalized), stringResource(R.string.title_personalized)),
        GlassNavigationItem(AppIcons.Hotspot, stringResource(R.string.title_hot), stringResource(R.string.title_hot)),
    )
    return tabs
}

@Composable
internal fun RailNotificationTabs(): List<GlassNavigationItem> {
    return listOf(
        GlassNavigationItem(AppIcons.ReplyAll, stringResource(R.string.title_reply_me), stringResource(R.string.title_reply_me)),
        GlassNavigationItem(AppIcons.Smile, stringResource(R.string.title_at_me), stringResource(R.string.title_at_me)),
        GlassNavigationItem(AppIcons.LikeSelected, stringResource(R.string.title_agree_me), stringResource(R.string.title_agree_me)),
        GlassNavigationItem(AppIcons.NotesOutline, stringResource(R.string.title_private_messages), stringResource(R.string.title_private_messages)),
    )
}

/**
 * Animated vector drawables for the main destinations.
 *
 * Currently unused: the rail/drawer branch of [MainNavigationItems] renders [miuixIcon] instead, so
 * that the landscape rail and the portrait bottom bars share one icon set. Kept as the source of
 * record for the animated assets.
 * */
@Stable
val MainDestination.iconRes: Int
    @DrawableRes get() = when(this) {
        MainDestination.Home -> R.drawable.ic_animated_rounded_inventory_2
        MainDestination.Explore -> R.drawable.ic_animated_toy_fans
        MainDestination.Notification -> R.drawable.ic_animated_rounded_notifications
        MainDestination.User -> R.drawable.ic_animated_rounded_person
    }

/** HyperOS style icons (miuix-icons) used by every navigation surface, bars and rail alike. */
val MainDestination.miuixIcon: ImageVector
    get() = when(this) {
        MainDestination.Home -> AppIcons.HomeFill
        MainDestination.Explore -> AppIcons.All
        MainDestination.Notification -> AppIcons.NotificationFill
        MainDestination.User -> AppIcons.ContactsCircle
    }

val bottomNavigationPlaceholder: @Composable () -> Unit = {
    val navigationSuiteType = calculateMainNavigationSuiteType()
    if (navigationSuiteType.isNavigationBar) {
        when (navigationSuiteType) {
            MainNavigationSuiteType.FloatingNavigationBar,
            MainNavigationSuiteType.FloatingNavigationBarCompact ->
                // The official glass bar lifts itself above the navigation-bar inset — its
                // `defaultWindowInsetsPadding` already contains the inset plus a floating margin
                // (16.dp + inset for gesture nav, 32.dp for 3-button, per GlassNavigationBar), so
                // the placeholder mirrors that formula exactly.
                Spacer(
                    modifier = Modifier.height(
                        GlassNavigationBarDefaults.Height +
                                WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() +
                                if (WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() == 0.dp) {
                                    32.dp
                                } else {
                                    16.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                                }
                    )
                )

            else ->
                Spacer(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .height(
                            when (navigationSuiteType) {
                                MainNavigationSuiteType.ShortNavigationBarCompact -> NavigationBarHeight
                                else -> TallNavigationBarHeight
                            }
                        )
                )
        }
    } else {
        Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
fun MainPage(
    navigator: AppNavigator,
    /** 显式指定起始页；为 `null` 时用设置里的「启动首选页」。 */
    startDestination: MainDestination? = null,
    /**
     * 主页面是否处于稳定态（根栈顶就是它）。底栏靠这个信号在页面转场期间让位；
     * miuix-nav 的宿主不再向子页面暴露每个目的地的 AnimatedContent 状态，所以由宿主传入。
     */
    transitionSettled: Boolean = true,
    vm: MainPageViewModel = hiltViewModel()
) {
    val coroutineScope = rememberCoroutineScope()
    // Tabs are a local switch, not a navigation stack: keep one selected tab and keep every
    // visited tab composed so its scroll/remember state survives switching.
    // Persist only the ordinal: MainDestination is not Parcelable, and rememberSaveable would throw
    // on save. -1 means "use the resolved start destination".
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(-1) }
    val selectedTab: MainDestination? = MainDestinationOrder.getOrNull(selectedTabIndex)
    val scaffoldState = rememberNavigationSuiteScaffoldState()
    val uiSettings = LocalUISettings.current
    val windowAdaptiveInfo = LocalWindowAdaptiveInfo.current
    val navigationSuiteType = calculateMainNavigationSuiteType()

    val loggedIn = LocalAccount.current != null
    val destinations = remember(loggedIn, uiSettings.hideExplore) {
        listOfNotNull(
            MainDestination.Home,
            MainDestination.Explore.takeUnless { uiSettings.hideExplore },
            MainDestination.Notification.takeIf { loggedIn },
            MainDestination.User,
        )
    }

    // 启动首选页：设置里存的是 [MainDestinationOrder] 的下标。当前不可见的入口（隐藏了「动态」、
    // 未登录时的「消息」）不能当起始页——那样 NavHost 的起始目的地不在本次构建的图里——此时回退首页。
    val resolvedStartDestination: MainDestination = startDestination
        ?: remember(uiSettings.defaultStartPage, destinations) {
            MainDestinationOrder.getOrNull(uiSettings.defaultStartPage)
                ?.takeIf { candidate -> destinations.any { it === candidate } }
                ?: MainDestination.Home
        }

    // 平板设置页左侧导航栏点过来的主 tab：消费一次并切过去。
    // 镜像参考实现的 `TabletNavSideState.pendingMainTab`——那边的外壳也是「先记下待切 tab、回到主页后消费」。
    LaunchedEffect(Unit) {
        val pending = TabletSettingsNavState.pendingMainTab
        if (pending >= 0) {
            TabletSettingsNavState.pendingMainTab = -1
            MainDestinationOrder.getOrNull(pending)
                ?.takeIf { dest -> destinations.any { it === dest } }
                ?.let { dest -> selectedTabIndex = MainDestinationOrder.indexOf(dest) }
        }
    }

    val blurEffect = !MaterialTheme.colorScheme.isTranslucent
    val navigationSuiteColors = mainNavigationSuiteColors(uiSettings.bottomNavFloating, blurEffect)

    val currentTab: MainDestination = selectedTab?.takeIf { it in destinations } ?: resolvedStartDestination
    val selectedPagerPage = destinations.indexOf(currentTab).coerceAtLeast(0)
    val pagerState = rememberPagerState(
        initialPage = selectedPagerPage,
        pageCount = { destinations.size },
    )
    // Keep the official pager's visual position separate from the requested destination. The
    // latter updates immediately so GlassNavigationBar starts its own indicator spring at the
    // same time as the content spring, exactly as the Miuix Example's MainPagerState does.
    val visitedTabs = remember { mutableStateListOf(currentTab) }
    LaunchedEffect(currentTab) {
        if (currentTab !in visitedTabs) visitedTabs.add(currentTab)
    }
    LaunchedEffect(pagerState, selectedPagerPage) {
        if (pagerState.currentPage != selectedPagerPage || pagerState.currentPageOffsetFraction != 0f) {
            pagerState.springAnimateToPage(selectedPagerPage)
        }
    }
    val messageCount by vm.messageCountFlow.collectAsStateWithLifecycle()

    // 官方 glass 搜索：底栏搜索钮展开页内覆盖层（GlassSearchOverlay），不走路由过渡。
    // 展开期间底层脚手架按官方 glassSearchBarTransition 淡出 + 缩小 + 模糊，只剩搜索框。
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    val searchBarAlpha = rememberGlassSearchBarAlpha(searchExpanded)

    Box(modifier = Modifier.fillMaxSize()) {
    MainNavigationSuiteScaffold(
        modifier = Modifier.glassSearchBarTransition(searchExpanded) { searchBarAlpha.value },
        state = scaffoldState,
        destinations = destinations,
        isSelected = { dest -> dest === currentTab },
        onSelect = { dest ->
            selectedTabIndex = MainDestinationOrder.indexOf(dest)
            if (dest == MainDestination.Notification) vm.onNavigateNotification()
        },
        onReSelect = { dest ->
            coroutineScope.emitGlobalEvent(GlobalEvent.ScrollToTop(dest))
        },
        messageCount = { messageCount },
        onSearchClick = { searchExpanded = true },
        onRailExpandedChange = vm::setRailExpanded,
        currentDestination = currentTab,
        mainNavSuiteType = navigationSuiteType,
        navigationSuiteColors = navigationSuiteColors,
        transitionSettled = transitionSettled,
        navigationVerticalArrangement = calculateNavigationPosition(windowAdaptiveInfo),
        primaryActionContent = {
            val onLoginClicked: () -> Unit = { navigator.navigate(Destination.Login) }
            when (navigationSuiteType) {
                // Both rail variants use the same header: the rail's own item axis is what the
                // avatar is aligned to (see MiuixRailNavigationSuite). A second expand/collapse
                // toggle is deliberately not drawn here — Miuix's NavigationRail already has one
                // above the header.
                MainNavigationSuiteType.WideNavigationRailCollapsed,
                MainNavigationSuiteType.WideNavigationRailExpanded,
                MainNavigationSuiteType.NavigationRail -> AccountNavIcon(onLoginClicked)

                MainNavigationSuiteType.NavigationDrawer -> TbDrawerNavigationAction(onLoginClicked)

                MainNavigationSuiteType.FloatingNavigationBarCompact -> {
                    if (uiSettings.hideExplore) return@MainNavigationSuiteScaffold
                    ExplorePrimaryAction(visible = MainDestination.Explore === currentTab) {
                        coroutineScope.emitGlobalEvent(GlobalEvent.ScrollToTop(MainDestination.Explore))
                    }
                }

                else -> Unit // NavigationBar or None
            }
        }
    ) {
        // Official Miuix Example pattern: bottom navigation drives a HorizontalPager through
        // springAnimateToPage. Touch swiping stays disabled because the app's main tabs were
        // click-controlled before; nested pagers in Explore/Notifications keep their own gestures.
        // Retaining every page slot is intentional: unvisited destinations are cheap placeholders,
        // while every visited page remains composed with its scroll and remember state intact.
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false,
            beyondViewportPageCount = destinations.lastIndex.coerceAtLeast(0),
            verticalAlignment = Alignment.Top,
        ) { page ->
            val tab = destinations[page]
            key(tab) {
                if (tab in visitedTabs) {
                    // Home/Explore are AnimatedVisibilityScope extensions (they attach shared
                    // transitions); a permanently-visible AnimatedVisibility supplies the scope
                    // without ever disposing the tab.
                    AnimatedVisibility(
                        visible = true,
                        enter = EnterTransition.None,
                        exit = ExitTransition.None,
                    ) {
                        CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                            ProvideNavigator(navigator) {
                                when (tab) {
                                    MainDestination.Home -> HomePage(
                                        onOpenExplore = {
                                            selectedTabIndex = MainDestinationOrder.indexOf(MainDestination.Explore)
                                        },
                                    )

                                    MainDestination.Explore -> {
                                        val loggedIn = LocalAccount.current != null
                                        key(loggedIn) { ExplorePage(loggedIn) }
                                    }

                                    MainDestination.Notification -> NotificationsPage(
                                        fromHome = true,
                                        navigator = navigator,
                                    )

                                    MainDestination.User -> UserPage()
                                }
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }

    BackHandler(currentTab !== resolvedStartDestination) {
        selectedTabIndex = MainDestinationOrder.indexOf(resolvedStartDestination)
    }

        val openSearchResults: (String) -> Unit = { keyword ->
            searchExpanded = false
            navigator.navigateDebounced(Destination.Search(keyword = keyword))
        }
        GlassSearchOverlay(
            expanded = searchExpanded,
            onDismissRequest = { searchExpanded = false },
            // Done → 关闭输入覆盖层并压入真正的结果页；从帖子返回时由导航栈恢复上一页。
            onSearch = openSearchResults,
            content = { query ->
                // 覆盖层只承载历史与联想；键盘 Done、历史和建议都统一进入结果路由。
                SearchPage(
                    navigator = navigator,
                    hideTopBar = true,
                    controlledKeyword = query,
                    onOpenResults = openSearchResults,
                )
            },
        )
    }
}

/**
 * Landscape rail built on Miuix's own [NavigationRail].
 *
 * Preferred over the M3 adaptive rail because Miuix animates the icon→icon+label expansion inside
 * the component: [NavigationRailState] drives the width, the item labels and their alpha together,
 * which is the transition shown in the miuix-ui demo.
 */
@Composable
internal fun MiuixRailNavigationSuite(
    mainNavigationSuiteType: MainNavigationSuiteType,
    modifier: Modifier = Modifier,
    destinations: List<MainDestination>,
    isSelected: (MainDestination) -> Boolean,
    onSelect: (MainDestination) -> Unit,
    onReSelect: (MainDestination) -> Unit,
    messageCount: () -> String?,
    primaryActionContent: @Composable (() -> Unit) = {},
    onExpandedChange: (Boolean) -> Unit = {},
    backdrop: Backdrop? = null,
    state: top.yukonga.miuix.kmp.glass.GlassNavigationRailState? = null,
    onSearchClick: () -> Unit = {},
    railTabs: (@Composable () -> List<GlassNavigationItem>)? = null,
    onRailTabSelected: (Int) -> Unit = {},
) {
    if (state != null) {
        val selectedIndex = destinations.indexOfFirst { isSelected(it) }
        val collapsedTop = GlassNavigationRailDefaults.CollapsedTop
        // 页内页签（动态/消息）：官方示例的次级导航区形态，分割线与主导航隔开；
        // 收起为胶囊时次级行跟随主导航行一起飞入槽位，展开时列于分割线下方。
        // currentDestination 变化时这里重组合，Composable 工厂读 RailPagerSync 状态保持选中。
        val secondaryItems = railTabs?.invoke().orEmpty()
        // 组件把次级行的全局下标 items.size + secondaryPosition 传给同一个 onSelect
        // （分割线不占回调下标，见 GlassNavigationRail 的 globalIndex 计算）：
        // 越过主导航范围的回调全部转给页内页签（onRailTabSelected）。
        val secondaryGlobalStart = destinations.size + 1
        key(destinations, secondaryItems.map { it.icon }) {
            GlassNavigationRail(
                    items = buildList {
                    destinations.forEach { destination ->
                        add(
                            GlassNavigationItem(
                                icon = destination.miuixIcon,
                                label = stringResource(destination.titleRes),
                                contentDescription = stringResource(destination.titleRes),
                                badge = destination.miuixNotificationBadge(messageCount),
                            )
                        )
                    }
                    // 展开面板时搜索做进主导航条（末位）；收起胶囊由下方独立圆钮承载，
                    // 与底部玻璃导航的 trailing action 形态对应。
                    add(
                        GlassNavigationItem(
                            icon = AppIcons.Search,
                            label = stringResource(R.string.title_search),
                            contentDescription = stringResource(R.string.title_search),
                        )
                    )
                },
                selectedIndex = selectedIndex,
                onSelect = { index ->
                    if (index == destinations.size) {
                        // 主导航末位的搜索项：打开搜索覆盖层，不改变选中目的地。
                        onSearchClick()
                        return@GlassNavigationRail
                    }
                    val secondaryIndex = index - secondaryGlobalStart
                    if (secondaryIndex >= 0 && secondaryIndex < secondaryItems.size) {
                        onRailTabSelected(secondaryIndex)
                    } else {
                        destinations.getOrNull(index)?.let { destination ->
                            if (index == selectedIndex) onReSelect(destination) else onSelect(destination)
                        }
                    }
                },
            secondaryItems = secondaryItems,
            backdrop = backdrop,
            state = state,
            // 描边走组件默认（GlassEdgeStrokes.forTheme 几何光源 rim：顶部亮、侧缘反光）。
            // 之前的"黑竖线"根因是采样层透明（边缘把透明像素折射成暗色），捕获层已铺
            // surface 底色，恢复描边不会再出现黑线。shadow 仍关闭（浅色页面上过重）。
            modifier = modifier,
            collapsedTop = collapsedTop,
            expandContentDescription = "展开导航侧栏",
            collapseContentDescription = "收起导航侧栏",
        )
        }
        return
    }
    val uiSettings = LocalUISettings.current
    val expanded = uiSettings.railExpanded &&
            mainNavigationSuiteType != MainNavigationSuiteType.NavigationRail
    val railState = remember {
        NavigationRailState(
            if (expanded) NavigationRailValue.Expanded else NavigationRailValue.Collapsed
        )
    }

    // Settings are the single source of truth (persisted across rotation); the rail state follows.
    LaunchedEffect(expanded) {
        if (expanded) railState.expand() else railState.collapse()
    }

    // Miuix's built-in toggle only moves the rail state, so mirror it back into settings — without
    // this the mode was lost on rotation. The guard keeps the two-way sync from looping.
    LaunchedEffect(railState, expanded) {
        snapshotFlow { railState.isExpanded }
            .collect { if (it != expanded) onExpandedChange(it) }
    }

    NavigationRail(
        state = railState,
        modifier = modifier,
        header = {
            // Align the avatar on the same vertical centre line as the nav item icons.
            //
            // Where the item icons actually sit (verified by decompiling
            // `NavigationRailItemExpandable` from the pinned miuix-ui artifact, and by measuring the
            // device screenshot):
            //
            //   collapsed rail (80.dp = MinWidth)
            //     item content is centred in the rail  -> icon centre = MinWidth / 2 = 40.dp
            //   expanded rail (240.dp = ExpandedWidth)
            //     horizontal margin 12.dp (ExpandedItemHorizontalMargin)
            //   + content padding  14.dp (ExpandedItemContentHorizontalPadding)
            //   + icon 28.dp        (IconSize)
            //                                      -> icon centre = 12 + 14 + 14 = 40.dp
            //
            // So the icon centre is 40.dp from the rail's left edge in BOTH states — the rail never
            // re-centres its items when it expands, it only grows to the right.
            //
            // Three things previously pushed the avatar off that line:
            //   1. the header content was wrapped in `Modifier.size(NavigationRailDefaults.IconSize)`
            //      (28.dp), so the 36.dp avatar was constrained down to 28.dp and shrank;
            //   2. it carried `padding(start = ExpandedItemContentHorizontalPadding)` (14.dp), which
            //      an item gets from its own container but the header does not;
            //   3. the slot was sized with `Modifier.width(MinWidth)` while the rail's internal
            //      Column centres its children, so in the 240.dp expanded rail the whole slot was
            //      centred (starting at 80.dp) instead of starting at 0 — this is what moved the
            //      avatar to ~99.dp expanded vs ~28.dp collapsed on device.
            //
            // The fix is a full-width child whose content is centred in a MinWidth-wide slot pinned
            // to the left. `fillMaxWidth()` removes any dependence on the parent Column's alignment,
            // so the 40.dp centre holds in both states.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier.width(NavigationRailDefaults.MinWidth),
                    contentAlignment = Alignment.Center,
                ) {
                    primaryActionContent()
                }
            }
        },
    ) {
        destinations.fastForEach { destination ->
            val selected = isSelected(destination)
            NavigationRailItem(
                selected = selected,
                onClick = { if (selected) onReSelect(destination) else onSelect(destination) },
                icon = destination.miuixIcon,
                label = stringResource(destination.titleRes),
                badge = destination.miuixNotificationBadge(messageCount),
            )
        }
    }
}

@Composable
private fun MainNavigationSuite(
    mainNavigationSuiteType: MainNavigationSuiteType,
    modifier: Modifier = Modifier,
    primaryActionContent: @Composable (() -> Unit) = {},
    destinations: List<MainDestination> = emptyList(),
    isSelected: (MainDestination) -> Boolean = { false },
    onSelect: (MainDestination) -> Unit = {},
    onReSelect: (MainDestination) -> Unit = {},
    messageCount: () -> String? = { null },
    onExpandedChange: (Boolean) -> Unit = {},
    backdrop: Backdrop? = null,
    navigationBarVisible: Boolean = true,
    onSearchClick: () -> Unit = {},
) {
    when {
        // HyperOS bottom bars (miuix): standard bottom bar and floating capsule bar
        mainNavigationSuiteType == MainNavigationSuiteType.FloatingNavigationBar ||
                mainNavigationSuiteType == MainNavigationSuiteType.FloatingNavigationBarCompact -> {
            MiuixFloatingNavigationSuite(
                mainNavigationSuiteType = mainNavigationSuiteType,
                destinations = destinations,
                isSelected = isSelected,
                onSelect = onSelect,
                onReSelect = onReSelect,
                messageCount = messageCount,
                backdrop = backdrop,
                visible = navigationBarVisible,
                onSearchClick = onSearchClick,
            )
        }

        mainNavigationSuiteType == MainNavigationSuiteType.ShortNavigationBarCompact ||
                mainNavigationSuiteType == MainNavigationSuiteType.ShortNavigationBarMedium ||
                mainNavigationSuiteType == MainNavigationSuiteType.NavigationBar -> {
            MiuixBottomNavigationSuite(
                modifier = modifier,
                destinations = destinations,
                isSelected = isSelected,
                onSelect = onSelect,
                onReSelect = onReSelect,
                messageCount = messageCount,
            )
        }

        // Landscape rail: Miuix's own NavigationRail, which animates the icon→icon+label
        // expansion inside the component (NavigationRailState.expand()/collapse()). The M3 adaptive
        // rail only animated the container width, so the items jumped — the missing transition.
        mainNavigationSuiteType == MainNavigationSuiteType.NavigationDrawer -> {
            MiuixRailNavigationSuite(
                mainNavigationSuiteType = mainNavigationSuiteType,
                modifier = modifier,
                destinations = destinations,
                isSelected = isSelected,
                onSelect = onSelect,
                onReSelect = onReSelect,
                messageCount = messageCount,
                primaryActionContent = primaryActionContent,
                onExpandedChange = onExpandedChange,
            )
        }

        else -> Unit
    }
}

/**
 * HyperOS floating glass bottom bar — the official miuix-glass [GlassNavigationBar].
 *
 * Floating glass capsule that samples the page behind it, with the library's own drag-follow
 * indicator, press feedback and show/hide transition. Replaces the previous self-built
 * `LiquidBottomTabs`; the official component has no badge slot, so the notification count rides
 * along in the item's [GlassNavigationItem.contentDescription] for accessibility instead.
 *
 * Placement per the library spec: full width with a 24.dp horizontal inset, the bar handling its
 * own navigation-bar inset and floating bottom margin (`defaultWindowInsetsPadding = true`).
 *
 * @param backdrop the miuix page capture the glass samples, recorded by `MainNavigationSuiteScaffold`.
 */
@Composable
private fun MiuixFloatingNavigationSuite(
    mainNavigationSuiteType: MainNavigationSuiteType,
    destinations: List<MainDestination>,
    isSelected: (MainDestination) -> Boolean,
    onSelect: (MainDestination) -> Unit,
    onReSelect: (MainDestination) -> Unit,
    messageCount: () -> String?,
    backdrop: Backdrop? = null,
    visible: Boolean = true,
    onSearchClick: () -> Unit = {},
) {
    val selectedIndex = destinations.indexOfFirst { isSelected(it) }.coerceAtLeast(0)
    // 官方 "Navigation search button"：玻璃胶囊外的独立圆钮（官方示例 = GlassIconButton +
    // 与底栏同源 backdrop、直径 = 栏高），点击进搜索页。
    // 导航回调由调用方显式传入：底栏槽不在 ProvideNavigator 的组合作用域内，
    // 这里读 LocalNavController 会在启动时抛 "No navigator is available"。
    //
    // 搜索入口只在「首页 / 动态」出现，「消息 / 我的」置为 null。按官方 demo
    // (GlassNavigationBarDemo) 的写法用 selectedIndex 增删 trailingAction：
    // GlassNavigationBarLayout 会以 GlassMotion.navShowHide() 一起动画按钮宽度、
    // ActionSpacing、缩放和透明度，退出期间保留旧按钮并屏蔽点击，动画结束后不再占位、
    // 胶囊平滑变宽。不要自己套 AnimatedVisibility，那会绕过官方布局的占位动画。
    // selectedDestination 为 null 时（首帧 / 二级页）保持显示，避免入场时闪一下。
    val selectedDestination = destinations.getOrNull(selectedIndex)
    val showSearchAction = selectedDestination == null ||
        selectedDestination === MainDestination.Home ||
        selectedDestination === MainDestination.Explore
    GlassNavigationBar(
        items = destinations.map { destination ->
            GlassNavigationItem(
                icon = destination.miuixIcon,
                label = stringResource(destination.titleRes),
                contentDescription = buildString {
                    append(stringResource(destination.titleRes))
                    if (destination === MainDestination.Notification) {
                        messageCount()?.let { count ->
                            append(", ")
                            append(count)
                        }
                    }
                },
            )
        },
        selectedIndex = selectedIndex,
        onSelect = { index ->
            destinations.getOrNull(index)?.let { destination ->
                if (index == selectedIndex) onReSelect(destination) else onSelect(destination)
            }
        },
        backdrop = backdrop,
        visible = visible,
        trailingAction = if (showSearchAction) {
            {
                GlassIconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.miuixFallbackGlassShadow(
                        size = GlassNavigationBarDefaults.Height,
                    ),
                    backdrop = backdrop,
                    size = GlassNavigationBarDefaults.Height,
                    shadow = null,
                ) {
                    Icon(
                        imageVector = AppIcons.Search,
                        contentDescription = stringResource(id = R.string.title_search),
                        modifier = Modifier.size(28.dp),
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        } else {
            null
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
    )
}

/** HyperOS standard bottom bar (miuix [NavigationBar]). */
@Composable
private fun MiuixBottomNavigationSuite(
    modifier: Modifier = Modifier,
    destinations: List<MainDestination>,
    isSelected: (MainDestination) -> Boolean,
    onSelect: (MainDestination) -> Unit,
    onReSelect: (MainDestination) -> Unit,
    messageCount: () -> String?,
) {
    NavigationBar(
        modifier = modifier,
        mode = NavigationBarDisplayMode.IconAndText,
    ) {
        destinations.forEach { destination ->
            val selected = isSelected(destination)
            NavigationBarItem(
                selected = selected,
                onClick = { if (selected) onReSelect(destination) else onSelect(destination) },
                icon = destination.miuixIcon,
                label = stringResource(destination.titleRes),
                badge = destination.miuixNotificationBadge(messageCount),
            )
        }
    }
}

private fun MainDestination.miuixNotificationBadge(messageCount: () -> String?): (@Composable () -> Unit)? {
    if (this !== MainDestination.Notification) return null
    return {
        messageCount()?.let { messageCountText ->
            MiuixBadge { Text(text = messageCountText) }
        }
    }
}

/**
 * [NavigationSuiteScaffold] with Haze blur support
 *
 * @see NavigationSuiteScaffoldLayout
 * @see Modifier.navigationSuiteScaffoldConsumeWindowInsets
 * */
@Composable
private fun MainNavigationSuiteScaffold(
    destinations: List<MainDestination>,
    isSelected: (MainDestination) -> Boolean,
    onSelect: (MainDestination) -> Unit,
    onReSelect: (MainDestination) -> Unit,
    messageCount: () -> String?,
    onRailExpandedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    mainNavSuiteType: MainNavigationSuiteType = calculateMainNavigationSuiteType(),
    navigationBarAtop: Boolean = true,
    /** Whether the hosting page is settled (nothing is being pushed/popped over it). */
    transitionSettled: Boolean = true,
    navigationSuiteColors: NavigationSuiteColors = NavigationSuiteDefaults.colors(),
    navigationVerticalArrangement: Arrangement.Vertical = NavigationSuiteDefaults.verticalArrangement,
    state: NavigationSuiteScaffoldState = rememberNavigationSuiteScaffoldState(),
    primaryActionContent: @Composable (() -> Unit) = {},
    primaryActionContentHorizontalAlignment: Alignment.Horizontal =
        NavigationSuiteScaffoldDefaults.primaryActionContentAlignment,
    onSearchClick: () -> Unit = {},
    currentDestination: MainDestination? = null,
    content: @Composable () -> Unit = {},
) {
    val navigationSuiteType = mainNavSuiteType.toNavigationSuiteType()
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    // Override navbar container color when there is ongoing transition
    val colorsOnTransition = if (navigationSuiteType.isNavigationBar && animatedVisibilityScope != null) {
        animatedVisibilityScope.navigationSuiteTransitionColors(mainNavSuiteType, navigationSuiteColors).value
    } else {
        null
    }
    // 浮动玻璃底栏使用上游 visible 契约：转场时缩放、淡出并模糊，页面稳定后再恢复。
    // 宿主（NavDisplay）不向内容暴露每个目的地的转场状态，改由 `transitionSettled` 传入：
    // 根栈顶不是主页面时立即收起，回到主页面后展开。
    val isPageTransitionSettled = transitionSettled
    // 看图是根窗口内的形变叠层，不改变导航 AnimatedVisibility 状态；单独把会话纳入
    // visible 条件，让底栏从图片展开的第一帧就躲避，并在收拢结束后恢复。
    val isPhotoViewerOpen = PhotoViewer.session != null
    // The glass bottom bar's backdrop (miuix `top.yukonga.miuix.kmp.blur.LayerBackdrop`).
    //
    // It is recorded HERE, around the pages, rather than inside the bar: the bar occupies a sibling
    // slot of this content, so a capture made here can never contain the bar itself (no feedback),
    // and it is recorded in every state (a backdrop nothing records blurs to transparent black).
    // `NavigationSuiteScaffoldLayout` places this content at
    // (0, 0) at full size, so the capture also covers the strip the bar floats over. Created only
    // when the device can run AGSL (API 33+); below that the bar falls back to its flat surface.
    val railSurfaceColor = MiuixTheme.colorScheme.surface
    val barBackdrop = if (isRuntimeShaderSupported()) {
        miuixRememberLayerBackdrop {
            // Rail 的独立采样层必须始终有底色：避让后右侧未覆盖区域不能采样成黑色。
            // 页面自身的 MyScaffold 捕获仍单独负责顶栏渐进模糊，不把模糊结果二次带入 Rail。
            drawRect(railSurfaceColor)
            drawContent()
        }
    } else null

    val isGlassRail = mainNavSuiteType == MainNavigationSuiteType.NavigationRail ||
        mainNavSuiteType == MainNavigationSuiteType.WideNavigationRailCollapsed ||
        mainNavSuiteType == MainNavigationSuiteType.WideNavigationRailExpanded
    val uiSettings = LocalUISettings.current
    val railState = rememberGlassNavigationRailState(initialExpanded = uiSettings.railExpanded)
    LaunchedEffect(uiSettings.railExpanded, isGlassRail) {
        railState.expanded = uiSettings.railExpanded
    }
    LaunchedEffect(railState, isGlassRail) {
        snapshotFlow { railState.expanded }.collect { expanded ->
            if (isGlassRail && expanded != uiSettings.railExpanded) onRailExpandedChange(expanded)
        }
    }

    NavigationSuiteScaffoldLayout(
        modifier = modifier,
        navigationSuite = {
            // 玻璃侧栏是覆盖层，由下方 content 内的组合负责绘制与内容避让；
            // 传统 Scaffold 的 rail 测量分支不再参与。
            if (!isGlassRail) {
            MainNavigationSuite(
                mainNavigationSuiteType = mainNavSuiteType,
                modifier = Modifier
                    .onNotNull(colorsOnTransition) {
                        animateEnterExit(
                            animatedVisibilityScope = animatedVisibilityScope,
                            sharedTransitionScope = LocalSharedTransitionScope.current,
                            enter = defaultVerticalEnterTransition(topToBottom = false),
                            exit = defaultVerticalExitTransition(topToBottom = false)
                        )
                    },
                primaryActionContent = primaryActionContent,
                destinations = destinations,
                isSelected = isSelected,
                onSelect = onSelect,
                onReSelect = onReSelect,
                messageCount = messageCount,
                onExpandedChange = onRailExpandedChange,
                backdrop = barBackdrop,
                navigationBarVisible = isPageTransitionSettled && !isPhotoViewerOpen,
                onSearchClick = onSearchClick,
            )
            }
        },
        state = state,
        navigationSuiteType = if (isGlassRail) NavigationSuiteType.None else navigationSuiteType,
        navigationBarAtop = navigationBarAtop,
        primaryActionContent = primaryActionContent,
        primaryActionContentHorizontalAlignment = primaryActionContentHorizontalAlignment,
        content = {
            // 官方 glass 契约：弹层必须常驻挂载，show=false 时组件自己 return。
            // 主页用的是 NavigationSuiteScaffold（不是 MyScaffold），此前没有这个宿主，
            // 推荐页等页面的 GlassPopupPortal 会退回 PopupLayout 按需挂载，首帧 show=true
            // 直接跳过 updateTransition 的开场 transform，胶囊/面板时序就乱了。
            val popupHost = remember { GlassPopupHostState() }
            CompositionLocalProvider(LocalGlassPopupHost provides popupHost) {
                Box(Modifier.fillMaxSize()) {
                    // 捕获层只包内容：覆盖层必须是它的兄弟节点，否则玻璃会采样到自己。
                    // 官方结构：layerBackdrop 常驻全屏录制（与官方 GlassNavigationRailDemo 一致），
                    // 页面内容让位交由页面自身的 MyScaffold/Container 完成，不再外层错位缩放。
                    Box(
                        Modifier
                            .fillMaxSize()
                            .layerBackdrop(barBackdrop ?: miuixRememberLayerBackdrop { })
                            .navigationSuiteScaffoldConsumeWindowInsets(
                                navigationSuiteType,
                                navigationBarAtop,
                                state,
                            ),
                    ) {
                        // 展开/收起动画期间按形变进度让位（官方 Demo 的 padding(start=250+24)
                        // 形态）：捕获层全屏录制、底色常驻，玻璃采样随每帧重录同步内容位移。
                        CompositionLocalProvider(
                            // 横屏下顶部 TabRow 已移进 Rail 次级导航区，整行隐藏。
                            LocalMainTopBarTitleHidden provides isGlassRail,
                        ) {
                            if (isGlassRail) {
                                Row(Modifier.fillMaxSize()) {
                                    Spacer(
                                        Modifier.layout { _, constraints ->
                                            val width = GlassRailExpandedContentInset.roundToPx() *
                                                railState.progress.coerceIn(0f, 1f)
                                            layout(width.toInt(), constraints.maxHeight) {}
                                        }
                                    )
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        content()
                                    }
                                }
                            } else {
                                content()
                            }
                        }
                    }
                    if (isGlassRail) {
                        MiuixRailNavigationSuite(
                            mainNavigationSuiteType = mainNavSuiteType,
                            destinations = destinations,
                            isSelected = isSelected,
                            onSelect = onSelect,
                            onReSelect = onReSelect,
                            messageCount = messageCount,
                            primaryActionContent = primaryActionContent,
                            onExpandedChange = onRailExpandedChange,
                            backdrop = barBackdrop,
                            state = railState,
                            onSearchClick = onSearchClick,
                            railTabs = {
                                val items: List<GlassNavigationItem> = when (currentDestination) {
                                    MainDestination.Explore -> RailExploreTabs()
                                    MainDestination.Notification -> RailNotificationTabs()
                                    else -> emptyList()
                                }
                                items
                            },
                            onRailTabSelected = { index ->
                                when (currentDestination) {
                                    MainDestination.Explore -> RailPagerSync.exploreSelected = index
                                    MainDestination.Notification -> RailPagerSync.notificationSelected = index
                                    else -> {}
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    GlassPopupHostOverlay(popupHost)
                }
            }
        },
    )
}

/**
 * 玻璃侧栏展开后页面让位的总宽度：面板宽 + 两侧边距（官方 Demo 的 250dp + 24dp 同构）。
 */
private val GlassRailExpandedContentInset: Dp =
    GlassNavigationRailDefaults.ExpandedWidth + GlassNavigationRailDefaults.Margin * 2



/**
 * @return [NavigationSuiteColors] for background blurring
 *  */
@Composable
private fun mainNavigationSuiteColors(floatingNavBar: Boolean, blur: Boolean): NavigationSuiteColors {
    return TiebaLiteTheme.extendedColorScheme.run {
        NavigationSuiteDefaults.colors(
            shortNavigationBarContainerColor = if (floatingNavBar) {
                colorScheme.vibrantFloatingNavigationBarColor.copy(
                    alpha = when {
                        colorScheme.isTranslucent -> 0.65f
                        blur -> if (darkTheme) 0.86f else 0.74f
                        else -> 1f
                    }
                )
            } else {
                navigationContainer
            },
            shortNavigationBarContentColor = if (floatingNavBar) {
                colorScheme.vibrantFloatingNavigationBarContentColor
            } else {
                MiuixTheme.colorScheme.onSurface
            },
            navigationBarContainerColor = navigationContainer
        )
    }
}

// Override navigation bar container color when there is ongoing transition
@Composable
private fun AnimatedVisibilityScope.navigationSuiteTransitionColors(
    navigationSuiteType: MainNavigationSuiteType,
    defaultColors: NavigationSuiteColors
): State<NavigationSuiteColors> {
    // Replace with NavigationSuiteColors.copy()!!
    val colorsInTransition = NavigationSuiteDefaults.colors(
        navigationBarContainerColor = MaterialTheme.colorScheme.surface,
        shortNavigationBarContainerColor = if (navigationSuiteType.isFloatingNavigationBar) {
            MaterialTheme.colorScheme.vibrantFloatingNavigationBarColor
        } else {
            MaterialTheme.colorScheme.surface
        },
    )
    return remember(defaultColors) {
        derivedStateOf { if (transition.isRunning) colorsInTransition else defaultColors }
    }
}

@Composable
private fun ExplorePrimaryAction(modifier: Modifier = Modifier, visible: Boolean, onClick: () -> Unit) {
    val isTransitionActive = LocalAnimatedVisibilityScope.current?.transition?.isRunning == true
    // Float the FAB alongside the lifted glass bar instead of hugging the screen edge. The bar's
    // own lift is `16.dp + navigationBarInset` for gesture nav, `32.dp` for 3-button
    // (GlassNavigationBar's `defaultWindowInsetsPadding`); mirror it here.
    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val screenOffset = if (navBarInset == 0.dp) 32.dp else 16.dp + navBarInset
    val visibilityAnimation by animateFloatAsState(
        targetValue = if (visible && !isTransitionActive) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )
    DefaultBackToTopFAB(
        modifier = modifier
            .graphicsLayer { // SlideIn vertically
                translationY = lerp(size.height * 2, -screenOffset.toPx(), visibilityAnimation)
            },
        visible = visible,
        size = NavigationBarHeight,
        onClick = onClick,
    )
}

// Common ScrollToTop event listener for main destinations
@Composable
inline fun <reified T: MainDestination> OnMainNavigationScrollTopEvent(
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    topAppBarState: TopAppBarState? = null,
    gridState: LazyGridState? = null,
    crossinline staggeredGridState: () -> LazyStaggeredGridState? = { null },
    crossinline listState: () -> LazyListState?,
) {
    val context = LocalContext.current
    onGlobalEvent<GlobalEvent.ScrollToTop>(coroutineScope, filter = { it.tag is T }) {
        val listState = listState()
        val staggeredState = staggeredGridState()
        if (listState?.canScrollBackward == true || gridState?.canScrollBackward == true ||
            staggeredState?.canScrollBackward == true
        ) {
            context.vibrateOneShot(milliseconds = 50)
            coroutineScope.launch {
                listState?.run {
                    if (firstVisibleItemIndex > 5) scrollToItem(0) else animateScrollToItem(0)
                }
                gridState?.animateScrollToItem(0)
                staggeredState?.animateScrollToItem(0)
            }
        }
        // Reset TopAppBarState
        topAppBarState?.contentOffset = 0f
        topAppBarState?.heightOffset = 0f
    }
}

/**
 * Creates a list of [TopAppBarState] that is remembered across compositions.
 * */
@Composable
fun rememberTopAppBarScrollBehaviors(
    size: Int,
    initialHeightOffsetLimit: Float = -Float.MAX_VALUE,
    init: @Composable (TopAppBarState) -> ScrollBehavior
): List<ScrollBehavior> {
    var result: List<ScrollBehavior> by remember(size) { mutableStateOf(emptyList()) }

    val stateList = rememberSaveable(size, initialHeightOffsetLimit, saver = Saver) {
        val states = mutableListOf<TopAppBarState>()
        repeat(size) {
            states.add(TopAppBarState(initialHeightOffsetLimit, 0f, 0f))
        }
        states.toImmutableList()
    }

    if (result.isEmpty()) {
        result = stateList.fastMap { init(it) }
    }
    return result
}

/** The default [Saver] implementation for list of [TopAppBarState]. */
@Suppress("UNCHECKED_CAST")
private val Saver: Saver<List<TopAppBarState>, *> = listSaver(
    save = {
        it.mapIndexed { i, it ->
            mutableListOf(it.heightOffsetLimit, it.heightOffset, it.contentOffset)
        }.reduce { rec, list ->
            rec.apply { addAll(list) }
        }
    },
    restore = {
        assert(it.isNotEmpty())
        val states = mutableListOf<TopAppBarState>()
        var trimList = it
        val saver = (TopAppBarState.Saver as Saver<TopAppBarState, List<Float>>)
        repeat(it.size / 3) { i ->
            trimList = it.subList(i * 3, it.size)
            val state = saver.restore(trimList)!!
            states.add(state)
        }
        states.toImmutableList()
    }
)

// Pager style enter transition

// Pager style exit transition

private val MAIN_TRANSITION_SPEC: FiniteAnimationSpec<IntOffset> =
    tween(durationMillis = 250, easing = FastOutSlowInEasing)

private val MAIN_FADE_IN_TRANSITION: EnterTransition =
    fadeIn(tween(durationMillis = 300, easing = FastOutSlowInEasing))

private val MAIN_FADE_OUT_TRANSITION: ExitTransition =
    fadeOut(tween(durationMillis = 300, easing = FastOutSlowInEasing))

@ReadOnlyComposable
@Composable
fun calculateMainNavigationSuiteType(): MainNavigationSuiteType {
    val uiSettings = LocalUISettings.current
    val type = MainNavigationSuiteType.fromNavigationSuiteType(
        type = calculateNavigationType(LocalWindowAdaptiveInfo.current),
        floating = uiSettings.bottomNavFloating,
    )
    // 横屏侧边栏显示模式：用户切到「图标+文字」时，把竖排导航轨升级为展开态宽轨。
    // 只在 rail 类型下生效，底栏类型不受影响。
    return if (uiSettings.railExpanded && (
            type == MainNavigationSuiteType.NavigationRail ||
                type == MainNavigationSuiteType.WideNavigationRailCollapsed
            )
    ) {
        MainNavigationSuiteType.WideNavigationRailExpanded
    } else {
        type
    }
}

private val MainNavigationSuiteType.isNavigationBar
    get() = when (this) {
        MainNavigationSuiteType.FloatingNavigationBar,
        MainNavigationSuiteType.FloatingNavigationBarCompact,
        MainNavigationSuiteType.ShortNavigationBarCompact,
        MainNavigationSuiteType.ShortNavigationBarMedium,
        MainNavigationSuiteType.NavigationBar -> true
        else -> false
    }

@Stable
private fun MainNavigationSuiteType.toNavigationSuiteType(): NavigationSuiteType = when (this) {
    MainNavigationSuiteType.FloatingNavigationBar,
    MainNavigationSuiteType.FloatingNavigationBarCompact,
    MainNavigationSuiteType.ShortNavigationBarCompact -> NavigationSuiteType.ShortNavigationBarCompact
    MainNavigationSuiteType.ShortNavigationBarMedium -> NavigationSuiteType.ShortNavigationBarMedium
    MainNavigationSuiteType.WideNavigationRailCollapsed -> NavigationSuiteType.WideNavigationRailCollapsed
    MainNavigationSuiteType.WideNavigationRailExpanded -> NavigationSuiteType.WideNavigationRailExpanded
    MainNavigationSuiteType.NavigationBar -> NavigationSuiteType.NavigationBar
    MainNavigationSuiteType.NavigationRail -> NavigationSuiteType.NavigationRail
    MainNavigationSuiteType.NavigationDrawer -> NavigationSuiteType.NavigationDrawer
    MainNavigationSuiteType.None -> NavigationSuiteType.None
}
