package com.huanchengfly.tieba.post.ui.page.main.home

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.google.accompanist.placeholder.PlaceholderDefaults
import com.huanchengfly.tieba.post.LocalUISettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.retrofit.exception.TiebaNotLoggedInException
import com.huanchengfly.tieba.post.arch.isOverlapping
import com.huanchengfly.tieba.post.models.database.History
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.ForumAvatarSharedBoundsKey
import com.huanchengfly.tieba.post.ui.ForumTitleSharedBoundsKey
import com.huanchengfly.tieba.post.ui.common.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.ui.common.localSharedBounds
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.models.LikedForum
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.main.MainDestination
import com.huanchengfly.tieba.post.ui.page.main.MainNavigationSuiteType.Companion.isFloatingNavigationBar
import com.huanchengfly.tieba.post.ui.page.main.OnMainNavigationScrollTopEvent
import com.huanchengfly.tieba.post.ui.page.main.bottomNavigationPlaceholder
import com.huanchengfly.tieba.post.ui.page.main.calculateMainNavigationSuiteType
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.widgets.compose.ListItemCard
import com.huanchengfly.tieba.post.ui.widgets.compose.MiuixTopBarRowHeight
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyVerticalGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TipScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.color
import com.huanchengfly.tieba.post.ui.widgets.compose.placeholder
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.MiuixLoadingIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.TiebaUtil
import kotlin.random.Random
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixEnterAlwaysScrollBehavior
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource

private val FORUM_AVATAR_SIZE = 40.dp

@Composable
private fun Header(text: String, modifier: Modifier = Modifier, invert: Boolean = false) {
    Box(modifier = modifier) {
        Chip(text = text, modifier = Modifier.padding(start = 16.dp), invertColor = invert)
    }
}

@Composable
private fun ForumItemPlaceholder(showAvatar: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val placeholderColor = PlaceholderDefaults.color()

        if (showAvatar) {
            Box(
                modifier = Modifier
                    .size(FORUM_AVATAR_SIZE)
                    .placeholder(color = placeholderColor, shape = CircleShape),
            )
            Spacer(modifier = Modifier.width(14.dp))
        }

        MiuixText(
            text = "",
            modifier = Modifier
                .weight(1.0f)
                .placeholder(color = placeholderColor),
            fontSize = 15.sp,
        )

        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .width(54.dp)
                .padding(vertical = 4.dp)
                .placeholder(color = placeholderColor)
        ) {
            MiuixText(text = "0", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun HistoryItem(
    modifier: Modifier = Modifier,
    title: String,
    avatar: @Composable RowScope.() -> Unit,
    color: Color,
    contentColor: Color,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .clip(shape = CircleShape)
            .background(color = color)
            .clickable(onClick = onClick)
            .padding(start = 4.dp, top = 4.dp, end = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        avatar()
        MiuixText(text = title, color = contentColor, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun HistoryRow(modifier: Modifier = Modifier, history: List<History>, onClick: (History) -> Unit) {
    var expandHistoryForum by rememberSaveable { mutableStateOf(true) }

    val degrees by animateFloatAsState(
        targetValue = if (expandHistoryForum) 90f else 0f,
        label = "ExpandRotateAnim"
    )
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickableNoIndication { expandHistoryForum = !expandHistoryForum }
                .padding(vertical = 8.dp)
                .padding(end = 16.dp)
        ) {
            Header(text = stringResource(id = R.string.title_history_forum))

            Spacer(modifier = Modifier.weight(1f))

            Icon(
                imageVector = AppIcons.ChevronForward,
                contentDescription = stringResource(id = R.string.desc_show),
                modifier = Modifier.graphicsLayer {
                    rotationZ = degrees
                }
            )
        }

        AnimatedVisibility(visible = expandHistoryForum) {
            LazyRow(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(items = history, key = { it.id }) {
                    HistoryItem(
                        title = it.name,
                        avatar = { Avatar(data = it.avatar, size = Sizes.Tiny) },
                        color = colorScheme.surfaceContainer,
                        contentColor = colorScheme.onSurface,
                        onClick = { onClick(it) }
                    )
                }
            }
        }
    }
}

@NonRestartableComposable
@Composable
private fun ForumItemContent(forum: LikedForum, showAvatar: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // Inset of the content inside the card. Independent from the grid's contentPadding,
            // which only controls the gap between the card and the screen edge — dropping this
            // left the name flush against the card border and the 54.dp level badge colliding with
            // the corner radius.
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showAvatar) {
            Avatar(
                data = forum.avatar,
                modifier = Modifier
                    .padding(end = 14.dp)
                    .size(FORUM_AVATAR_SIZE)
                    .localSharedBounds(key = ForumAvatarSharedBoundsKey(forum.name, null)),
            )
        }

        Box(modifier = Modifier.weight(1.0f)) {  // Boxing for transition animation
            MiuixText(
                text = forum.name,
                modifier = Modifier.onCase(showAvatar) { // Enable transition on List Mode (showAvatar)
                    localSharedBounds(key = ForumTitleSharedBoundsKey(forum.name, null))
                },
                overflow = TextOverflow.MiddleEllipsis,
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall
            )
        }

        Surface(
            modifier = Modifier.width(54.dp),
            // Half the enclosing card's radius, so the badge's corners stay concentric with it.
            shape = SquircleShape(Sizes.CornerRadius / 2),
            color = MiuixTheme.colorScheme.secondary,
            contentColor = MiuixTheme.colorScheme.onSecondary,
        ) {
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiuixText(text = forum.level, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                if (forum.signed) {
                    Spacer(modifier = Modifier.width(4.dp))

                    Icon(
                        imageVector = AppIcons.Ok,
                        contentDescription = stringResource(id = R.string.tip_signed),
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

private fun LazyGridScope.forumItems(
    forums: LazyPagingItems<LikedForum>,
    isTopPinnedForum: Boolean,
    showAvatar: Boolean,
    onClick: (forum: LikedForum) -> Unit,
    onUnfollow: (forum: LikedForum) -> Unit,
    onPinnedForumChanged: (forum: LikedForum, isTop: Boolean) -> Unit,
) {
    val contentType: (index: Int) -> Any? = forums.itemContentType {
        if (showAvatar) ForumType.ListItem else ForumType.GridItem
    }

    items(count = forums.itemCount, key = forums.itemKey { it.id }, contentType = contentType) {
        val context = LocalContext.current
        val forum = forums[it]
        if (forum != null) {
            ListItemCard(
                modifier = Modifier
                    .navTransitionSource(
                        route = Destination.Forum(forumName = forum.name, avatar = forum.avatar),
                        cornerRadius = Sizes.CornerRadius,
                        sourceKey = "forum-${forum.id}",
                    )
                    .animateItem(
                        placementSpec = ForumReflowPlacementSpec,
                        fadeInSpec = ForumReflowFadeInSpec,
                        fadeOutSpec = ForumReflowFadeOutSpec,
                    )
            ) {
                LongClickMenu(
                    menuContent = {
                        TextMenuItem(text = if (isTopPinnedForum) R.string.menu_top_del else R.string.menu_top) {
                            onPinnedForumChanged(forum, !isTopPinnedForum)
                        }
                        TextMenuItem(text = R.string.title_copy_forum_name) {
                            TiebaUtil.copyText(context, forum.name)
                        }
                        TextMenuItem(text = R.string.button_unfollow) {
                            onUnfollow(forum)
                        }
                    },
                    onClick = { onClick(forum) }
                ) {
                    ForumItemContent(forum, showAvatar)
                }
            }
        } else {
            ListItemCard {
                ForumItemPlaceholder(showAvatar)
            }
        }
    }
}

/**
 * Column-count reflow motion for the forum grid.
 *
 * Miuix ships no dedicated single/multi-column transition component — its only grid-related class
 * is an internal `LazyGridAdapter` for scrollbars. The HyperOS launcher effect people recognise is
 * Compose's item placement animation: when [MyLazyVerticalGrid]'s `gridCells` changes, every item
 * gets a new slot, and `Modifier.animateItem` tweens each item from its old offset to the new one
 * with a short cross-fade layered on top.
 *
 * Two things this needs to actually run, both of which were previously wrong:
 *  - `animateItem` must sit on the **item root**. It used to be applied to `LongClickMenu`, a nested
 *    child, so the placement tween never applied and the grid snapped instead of sliding.
 *  - the fade specs must not be null. They were `fadeInSpec = null, fadeOutSpec = null`, so the
 *    cross-fade half of the effect was silently disabled.
 *
 * Durations follow HyperOS motion: ~220 ms decelerate on enter, ~120 ms accelerate on exit, and a
 * soft spring for the positional move so items settle rather than stop dead.
 */
private val ForumReflowPlacementSpec = spring<IntOffset>(
    stiffness = Spring.StiffnessMediumLow,
)

private val ForumReflowFadeInSpec = tween<Float>(
    durationMillis = 220,
    easing = FastOutSlowInEasing,
)

private val ForumReflowFadeOutSpec = tween<Float>(
    durationMillis = 120,
    easing = FastOutLinearInEasing,
)

private val DefaultGridSpan: LazyGridItemSpanScope.() -> GridItemSpan = {
    GridItemSpan(maxLineSpan)
}

private sealed interface ForumType {
    object Header: ForumType
    object History: ForumType
    object ListItem: ForumType
    object GridItem: ForumType
}

// Note: Obtain Root AnimatedVisibilityScope by LocalAnimatedVisibilityScope.current
@Composable
fun AnimatedVisibilityScope.HomePage(
    viewModel: HomeViewModel = hiltViewModel<HomeViewModel>(),
    onOpenExplore: () -> Unit = {},
) {
    val loggedIn = LocalAccount.current != null
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val context = LocalContext.current
    val navigator = currentAppNavigator
    val gridState = rememberLazyGridState()
    val scrollBehavior = rememberMiuixEnterAlwaysScrollBehavior()
    val onOverscrollOffsetChanged: (Float) -> Unit = remember(scrollBehavior) {
        { offset -> scrollBehavior.state.overscrollOffset = offset }
    }

    var unfollowForum by remember { mutableStateOf<LikedForum?>(null) }
    val confirmUnfollowDialog = rememberDialogState()

    // Read once, above the scaffold: the toggle lives in the top bar while the grid lives in the
    // content lambda, and both need the same value to stay in sync.
    val listSingle = LocalUISettings.current.homeForumList

    MyScaffold(
        topBar = {
            // Both glass surfaces in this bar sample the **Scaffold's** full-screen capture, read
            // here inside the `topBar` slot: `MyScaffold` provides `LocalLiquidGlassBackdrop` around
            // the Miuix Scaffold, so a read in the page body always comes back null.
            //
            // The page used to keep its own `rememberMiuixBarBackdrop()` capture, recorded by a Box
            // inside `StateScreen`'s content lambda. `StateScreen` composes exactly one of error /
            // loading / empty / content, so on the initial load and on every refresh that Box left
            // the composition and the layer stayed unrecorded. `textureBlur` samples the layer
            // unconditionally and blurring an unrecorded layer yields transparent black, so the 42%
            // light tint composited over it rendered the search entry as a flat dark slab while
            // refreshing. The Scaffold's capture is recorded on every frame and — because Miuix's
            // Scaffold lays the body out from (0, 0) — also covers the strip the bar floats over,
            // including the pull-to-refresh container's displaced content.
            val glassBackdrop = LocalLiquidGlassBackdrop.current
            val contentScrolled by remember {
                derivedStateOf {
                    sharedTransitionScope?.isTransitionActive != true &&
                        !transition.isRunning && gridState.canScrollBackward
                }
            }
            // Use the official non-progressive action-bar material path. With progressiveBlur=false
            // GlassTopAppBar gives child buttons rawBackdrop + ActionBarMask directly; progressive
            // mode instead routes them through the separately recorded band without that underlay.
            // The former is independent of whether the pixels behind the actions are one large card
            // or two narrow cards, so both list modes render the same capsule and cannot lose the
            // capsule to the progressive band's capture gating.
            GlassTopAppBar(
                title = "",
                isContentScrolled = contentScrolled,
                expandable = false,
                progressiveBlur = false,
                backdrop = glassBackdrop,
                scrollBehavior = scrollBehavior,
                actions = {
                    if (loggedIn) {
                        val isSinging by viewModel.isOkSignWorkerRunning.collectAsStateWithLifecycle(true)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassIconButton(
                                onClick = { if (!isSinging) TiebaUtil.startSign(context) },
                            ) {
                                Icon(
                                    imageVector = AppIcons.Ok,
                                    contentDescription = stringResource(R.string.title_oksign),
                                    tint = if (isSinging) {
                                        MiuixTheme.colorScheme.disabledOnSecondaryVariant
                                    } else {
                                        MiuixTheme.colorScheme.onSurface
                                    },
                                )
                            }

                            GlassIconButton(
                                onClick = viewModel::onListModeChanged,
                            ) {
                                // Icon doubles as the state indicator: list view while in single-column
                                // mode, grid view while in two-column mode.
                                Icon(
                                    imageVector = if (listSingle) AppIcons.ListView else AppIcons.GridView,
                                    contentDescription = stringResource(R.string.title_switch_list_single),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                },
            )
        },
        bottomBar = bottomNavigationPlaceholder, // MainPage BottomNavBar placeholder
        bottomBarAtop = calculateMainNavigationSuiteType().isFloatingNavigationBar,
    ) { contentPaddings ->

        // GlassDialog 必须组合在 Scaffold 内部（Scaffold 提供 LocalDialogStates 渲染通道），
        // 否则注册进孤儿列表、永远不渲染。
    unfollowForum?.let {
        GlassDialog(
            show = confirmUnfollowDialog.show,
            onDismissRequest = { confirmUnfollowDialog.show = false },
            onDismissFinished = { unfollowForum = null },
            backdrop = LocalLiquidGlassPopupBackdrop.current,
            title = stringResource(R.string.button_unfollow),
            summary = stringResource(R.string.title_dialog_unfollow_forum, it.name),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassDialogButton(
                    onClick = { confirmUnfollowDialog.show = false },
                    modifier = Modifier.weight(1f),
                ) {
                    MiuixText(
                        text = stringResource(id = R.string.button_cancel),
                        style = MiuixTheme.textStyles.button,
                    )
                }
                GlassDialogButton(
                    onClick = {
                        viewModel.onDislikeForum(forum = it)
                        confirmUnfollowDialog.show = false
                    },
                    modifier = Modifier.weight(1f),
                    role = GlassDialogButtonRole.Primary,
                ) {
                    MiuixText(
                        text = stringResource(id = R.string.button_sure),
                        style = MiuixTheme.textStyles.button,
                    )
                }
            }
        }
    }

        val coroutineScope = rememberCoroutineScope()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val forums = viewModel.forums.collectAsLazyPagingItems()
        val pinnedForums = viewModel.pinnedForums.collectAsLazyPagingItems()
        val historyForums by viewModel.historyFlow.collectAsStateWithLifecycle()

        val isEmpty = pinnedForums.itemCount == 0 && forums.itemCount == 0
        val isPinnedNotEmpty = pinnedForums.itemCount > 0
        val isLoading = uiState.isLoading || historyForums == null

        val gridCells = remember(listSingle) {
            // Fixed(2), not Adaptive(180.dp): the content column is only ~308.dp wide on a 360.dp
            // phone, so a 180.dp minimum yields floor(308 / 180) = 1 column — identical to the
            // single-column layout, which is why toggling appeared to do nothing.
            if (listSingle) GridCells.Fixed(1) else GridCells.Fixed(2)
        }

        // Initialize click listeners now
        val onForumClickedListener: (LikedForum) -> Unit = {
            navigator.navigateDebounced(route = Destination.Forum(forumName = it.name, avatar = it.avatar))
        }
        val onHistoryClickedListener: (History) -> Unit = {
            navigator.navigateDebounced(route = Destination.Forum(forumName = it.name))
        }

        val onUnfollow: (LikedForum) -> Unit = {
            unfollowForum = it
            confirmUnfollowDialog.show()
        }

        OnMainNavigationScrollTopEvent<MainDestination.Home>(
            coroutineScope = coroutineScope,
            topAppBarState = scrollBehavior.state,
            gridState = gridState,
            listState = { null }
        )

        StateScreen(
            isEmpty = isEmpty,
            isError = uiState.error != null,
            isLoading = uiState.isLoading,
            onReload = viewModel::onRefresh.takeIf { loggedIn },
            emptyScreen = {
                EmptyScreen(onExploreClicked = onOpenExplore)
            },
            loadingScreen = {
                HomePageSkeletonScreen(modifier = Modifier.fillMaxSize())
            },
            errorScreen = {
                if (uiState.error is TiebaNotLoggedInException) {
                    GuestScreen(onExploreClicked = onOpenExplore) {
                        navigator.navigateDebounced(Destination.Login)
                    }
                } else  {
                    ErrorScreen(error = uiState.error)
                }
            },
            screenPadding = contentPaddings
        ) {
            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = viewModel::onRefresh,
                contentPadding = contentPaddings
            ) {
                MyLazyVerticalGrid(
                    columns = gridCells,
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    state = gridState,
                    onOverscrollOffsetChanged = onOverscrollOffsetChanged,
                    // Gutters and rhythm match the other card lists; the item's own horizontal
                    // padding was removed so the cards line up with them.
                    contentPadding = contentPaddings + PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    historyForums?.takeUnless { it.isEmpty() }?.let {
                        item(key = ForumType.History.hashCode(), DefaultGridSpan, { ForumType.History }) {
                            HistoryRow(history = it, onClick = onHistoryClickedListener)
                        }
                    }

                    if (isPinnedNotEmpty) {
                        item(key = R.string.title_top_forum, DefaultGridSpan, { ForumType.Header }) {
                            Header(
                                text = stringResource(id = R.string.title_top_forum),
                                modifier = Modifier.padding(vertical = 8.dp),
                                invert = true
                            )
                        }
                        forumItems(
                            forums = pinnedForums,
                            isTopPinnedForum = true,
                            showAvatar = listSingle,
                            onClick = onForumClickedListener,
                            onUnfollow = onUnfollow,
                            onPinnedForumChanged = viewModel::onPinnedForumChanged,
                        )
                    }

                    if (!historyForums.isNullOrEmpty() || isPinnedNotEmpty) {
                        item(key = R.string.forum_list_title, DefaultGridSpan, { ForumType.Header }) {
                            Header(text = stringResource(id = R.string.forum_list_title))
                        }
                    }
                    forumItems(
                        forums = forums,
                        isTopPinnedForum = false,
                        showAvatar = listSingle,
                        onClick = onForumClickedListener,
                        onUnfollow = onUnfollow,
                        onPinnedForumChanged = viewModel::onPinnedForumChanged,
                    )
                }
            }
        }

        ReportDrawnWhen { !uiState.isLoading }
    }
}

@NonRestartableComposable
@Composable
private fun ExploreButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    // Miuix 默认胶囊（secondaryVariant）：和主操作（primary）区分层级的安静按钮。
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(),
    ) {
        MiuixText(
            text = stringResource(R.string.button_go_to_explore),
            color = MiuixTheme.colorScheme.onSecondaryVariant,
            style = MiuixTheme.textStyles.button,
        )
    }
}

@Composable
private fun HomePageSkeletonScreen(modifier: Modifier = Modifier) {
    // Was a 24-cell grid of shimmer placeholders; now the shared Miuix ring, centred in the same
    // area. The parameters went away with the grid — the ring does not care about column count.
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        MiuixLoadingIndicator()
    }
}

@Composable
private fun GuestScreen(
    modifier: Modifier = Modifier,
    onExploreClicked: () -> Unit,
    onLoginClicked: () -> Unit
) {
    // 无插画：HyperOS 的未登录态用纯文字承载，宇航员动画只保留给登录后的空列表页。
    TipScreen(
        title = {
            MiuixText(text = stringResource(id = R.string.title_not_logged_in))
        },
        modifier = modifier,
        message = {
            MiuixText(text = stringResource(R.string.home_empty_login), textAlign = TextAlign.Center)
        },
        actions = {
            Button(
                onClick = onLoginClicked,
                colors = ButtonDefaults.buttonColorsPrimary(),
            ) {
                MiuixText(
                    text = stringResource(R.string.button_login),
                    color = MiuixTheme.colorScheme.onPrimary,
                    style = MiuixTheme.textStyles.button,
                )
            }

            ExploreButton(onClick = onExploreClicked)
        }
    )
}

@Composable
private fun EmptyScreen(modifier: Modifier = Modifier, onExploreClicked: () -> Unit) {
    TipScreen(
        title = {
            MiuixText(text = stringResource(id = R.string.title_empty))
        },
        modifier = modifier,
        image = {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_astronaut))
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f)
            )
        },
        actions = { ExploreButton(modifier = Modifier.fillMaxWidth(), onClick = onExploreClicked) },
    )
}

@Preview("HomePageSkeletonScreen")
@Composable
private fun HomePageSkeletonScreenPreview() = TiebaLiteTheme {
    Surface {
        HomePageSkeletonScreen()
    }
}

@Preview("ForumItemContent")
@Composable
private fun ForumItemContentPreview() = TiebaLiteTheme {
    val forums = (0..15).map { i ->
        LikedForum(id = i.toLong(), name = "Forum $i", level = "Lv.${Random.nextInt(1, 99)}")
    }
    Surface {
        Column {
            forums.forEach {
                ForumItemContent(it, showAvatar = false)
            }
        }
    }
}