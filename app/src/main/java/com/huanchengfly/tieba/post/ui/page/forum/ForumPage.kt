package com.huanchengfly.tieba.post.ui.page.forum

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.util.getOrDefault
import androidx.core.util.set
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.FrsTabInfo
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectCommonUiEventWithLifecycle
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.arch.isScrolling
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.ForumAvatarSharedBoundsKey
import com.huanchengfly.tieba.post.ui.ForumTitleSharedBoundsKey
import com.huanchengfly.tieba.post.ui.miuix.GlassTopBarScrollIcon
import com.huanchengfly.tieba.post.ui.miuix.GlassSearchOverlay
import com.huanchengfly.tieba.post.ui.miuix.glassSearchBarTransition
import com.huanchengfly.tieba.post.ui.miuix.rememberGlassSearchBarAlpha
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixScaffoldBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import com.huanchengfly.tieba.post.ui.common.localSharedBounds
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.models.forum.ForumData
import com.huanchengfly.tieba.post.ui.models.settings.ForumFAB
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.Destination.ForumDetail
import com.huanchengfly.tieba.post.ui.page.Destination.ForumSearchPost
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListPage
import com.huanchengfly.tieba.post.ui.page.forum.generaltablist.GeneralTabListUiEvent
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.ForumSearchHomeViewModel
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadList
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumThreadListUiEvent
import com.huanchengfly.tieba.post.ui.page.forum.threadlist.ForumType
import com.huanchengfly.tieba.post.ui.page.main.explore.createThreadClickListeners
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewActivity
import com.huanchengfly.tieba.post.ui.page.search.SearchHistoryList
import com.huanchengfly.tieba.post.ui.page.thread.ThreadLikeUiEvent
import com.huanchengfly.tieba.post.ui.utils.rememberScrollOrientationConnection
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar

import com.huanchengfly.tieba.post.ui.widgets.compose.SortMenuButton
import com.huanchengfly.tieba.post.ui.widgets.compose.GlassFabMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBarPaged
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.states.MiuixLoadingIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.LinearProgressIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeToDismissSnackbarHost
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.LocalMorphState
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.MorphAnchor
import com.huanchengfly.tieba.post.ui.widgets.compose.placeholder
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerStaggeredGridStates
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.scrollToTop
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.LocalAccount
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.ui.common.AppNavigator

/** Height of the identity card that scrolls as the first list item. */
private val ForumHeaderHeight: Dp = 92.dp

/** Space reserved in the list for the tab row while it follows the identity card. */
private val ForumTabRowHeight: Dp = 52.dp

/** The default subtitle enter transition of a Forum TopAppBar */
private val TopBarSubtitleEnterTransition: EnterTransition =
    fadeIn(animationSpec = tween(delayMillis = 50)) + expandVertically(animationSpec = tween(delayMillis = 50))

/** The default subtitle exit transition of a Forum TopAppBar */
private val TopBarSubtitleExitTransition: ExitTransition
    get() = ExitTransition.None

/** DefaultTabs(Latest, Good) + NavTab */
private fun Context.buildForumTabs(navTabInfo: List<FrsTabInfo>?): List<FrsTabInfo> {
    val defaultTabs = listOf(
        FrsTabInfo(tabId = TAB_FORUM_LATEST, tabName = getString(R.string.tab_forum_latest)),
        FrsTabInfo(tabId = TAB_FORUM_GOOD, tabName = getString(R.string.tab_forum_good)),
    )
    return if (navTabInfo.isNullOrEmpty()) defaultTabs else defaultTabs + navTabInfo
}

@Composable
private fun ForumAvatar(
    modifier: Modifier = Modifier,
    avatar: String?,
    forum: String,
    transitionKey: String?
) {
    if (avatar.isNullOrEmpty()) {
        Box(modifier = modifier.placeholder(shape = CircleShape))
    } else {
        val context = LocalContext.current
        val morphState = LocalMorphState.current
        var sourceBounds by remember(avatar) { mutableStateOf(Rect.Zero) }

        // 头像滚出组合或换图时撤销槽位，关闭大图不会飞向一个已经不存在的位置。
        DisposableEffect(morphState, avatar) {
            onDispose { morphState?.unregisterSlot(avatar) }
        }

        Avatar(
            data = avatar,
            modifier = modifier
                // 展开与收拢期间隐藏原头像，避免原图和飞行层同时绘制。
                .graphicsLayer {
                    alpha = if (morphState?.isSlotHidden(avatar) == true) 0f else 1f
                }
                .onGloballyPositioned { coords ->
                    val position = coords.positionInRoot()
                    sourceBounds = Rect(
                        left = position.x,
                        top = position.y,
                        right = position.x + coords.size.width,
                        bottom = position.y + coords.size.height,
                    )
                    val cornerRadiusPx = minOf(sourceBounds.width, sourceBounds.height) / 2f
                    morphState?.registerSlot(
                        url = avatar,
                        bounds = sourceBounds,
                        cornerRadiusPx = cornerRadiusPx,
                        ratio = 1f,
                    )
                }
                .clickable {
                    val cornerRadiusPx = minOf(sourceBounds.width, sourceBounds.height) / 2f
                    PhotoViewActivity.launchSinglePhoto(
                        context = context,
                        url = avatar,
                        morphState = morphState,
                        anchor = MorphAnchor(
                            url = avatar,
                            bounds = sourceBounds,
                            cornerRadiusPx = cornerRadiusPx,
                            ratio = 1f,
                            thumbUrl = avatar,
                        ),
                    )
                }
                .localSharedBounds(ForumAvatarSharedBoundsKey(forum, transitionKey)),
        )
    }
}

/**
 * Ordinary full-line list header. The following spacer reserves the exact height of the floating
 * tab row, so the row can follow this header and stop beneath the pinned navigation buttons.
 */
@Composable
private fun ForumScrollingHeader(
    forum: ForumData?,
    forumName: String,
    avatarUrl: String?,
    transitionKey: String?,
    onTitleClicked: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(ForumHeaderHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ForumAvatar(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                avatar = forum?.avatar ?: avatarUrl,
                forum = forumName,
                transitionKey = transitionKey,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                MiuixText(
                    text = stringResource(id = R.string.title_forum, forumName),
                    modifier = Modifier
                        .localSharedBounds(ForumTitleSharedBoundsKey(forumName, transitionKey))
                        .clickableNoIndication(enabled = forum != null, onClick = onTitleClicked),
                    color = MiuixTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                )
                AnimatedVisibility(
                    visible = forum != null,
                    modifier = Modifier.clickableNoIndication(
                        enabled = forum != null,
                        onClick = onTitleClicked,
                    ),
                    enter = TopBarSubtitleEnterTransition,
                    exit = TopBarSubtitleExitTransition,
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        LocalTextStyle provides MaterialTheme.typography.titleSmall,
                    ) {
                        forum?.let { ForumSubtitle(forum = it) }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(ForumTabRowHeight))
    }
}

@Composable
fun ForumPage(
    forumName: String,
    avatarUrl: String?,
    transitionKey: String?,
    navigator: AppNavigator,
    viewModel: ForumViewModel,
) {
    val context = LocalContext.current
    val loggedIn = LocalAccount.current != null
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = rememberSnackbarHostState()
    val onShowSnackbarShort: (CharSequence) -> Unit = {
        coroutineScope.launch {
            snackbarHostState.newestSnackbarData()?.dismiss()
            snackbarHostState.showSnackbar(message = it.toString())
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val forumData = uiState.forum
    val forumTabs: List<FrsTabInfo> by remember {
        derivedStateOf { context.buildForumTabs(uiState.forum?.navTabInfo) }
    }
    val forumSortTypes = viewModel.forumSortTypes
    val defaultSortType = LocalHabitSettings.current.forumSortType

    val pagerState = rememberPagerState { forumTabs.size }
    // Every forum tab is a thread feed, so the pager keeps staggered-grid states; landscape and
    // tablet windows then get the multi-column waterfall like the main feed.
    val gridStates by rememberUpdatedState(rememberPagerStaggeredGridStates(pagerState.pageCount))
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()
    val scrollOrientationConnection = rememberScrollOrientationConnection()

    viewModel.uiEvent.collectUiEventWithLifecycle {
        val message = when (it) {
            is ForumUiEvent.AddThread -> when {
                !loggedIn -> toastShort(R.string.title_not_logged_in)

                it.forumId != null -> navigator.navigateDebounced(
                    route = Destination.Reply(forumId = it.forumId, forumName, threadId = 0L)
                )

                else -> getString(R.string.toast_add_thread_failed)
            }

            is ForumUiEvent.SignIn.Success -> {
                getString(R.string.toast_sign_success, it.signBonusPoint, it.userSignRank)
            }

            is ForumUiEvent.SignIn.Failure -> getString(R.string.toast_sign_failed, it.errorMsg)

            is ForumUiEvent.Like.Success -> getString(R.string.toast_like_success, it.memberSum)

            is ForumUiEvent.Like.Failure -> getString(R.string.toast_like_failed, it.errorMsg)

            is ForumUiEvent.Dislike.Success -> getString(R.string.toast_unlike_success)

            is ForumUiEvent.Dislike.Failure -> getString(R.string.toast_unlike_failed, it.errorMsg)

            is ForumUiEvent.PinShortcut.Success -> getString(R.string.toast_send_to_desktop_success)

            is ForumUiEvent.PinShortcut.Failure -> getString(R.string.toast_send_to_desktop_failed, it.errorMsg)

            is ForumUiEvent.ScrollToTop -> {
                val index = forumTabs.indexOfFirst { tab -> tab.tabId == it.tabId}
                gridStates.getOrNull(index)?.scrollToTop(scrollBehavior)
            }

            else -> it.toString()
        }
        if (message is String) {
            onShowSnackbarShort(message)
        }
    }

    viewModel.uiEvent.collectCommonUiEventWithLifecycle(
        onToast = onShowSnackbarShort,
        onNavigateUp = navigator::navigateUp
    )

    onGlobalEvent<ThreadLikeUiEvent>(coroutineScope) {
        onShowSnackbarShort(it.toMessage(context))
    }

    val unlikeDialogState = rememberDialogState()

    val openThread = LocalThreadOpener.current
    val threadClickListeners = remember(navigator, openThread) {
        createThreadClickListeners(
            onNavigate = navigator::navigateDebounced,
            onOpenThread = openThread,
        )
    }
    val onTitleClicked: () -> Unit = { navigator.navigateDebounced(ForumDetail(forumName)) }
    val forumThreadPages = remember(threadClickListeners) {
        ForumType.entries.map { forumType ->
            movableContentOf<PaddingValues, ForumData, Int> { contentPadding, forum, initialSortType ->
                ForumThreadList(
                    threadClickListeners = threadClickListeners,
                    forumId = forum.id,
                    forumName = forum.name,
                    forumRuleTitle = forum.forumRuleTitle.takeUnless { forumType == ForumType.Good },
                    type = forumType,
                    contentPadding = contentPadding,
                    initialSortType = initialSortType,
                    gridState = gridStates[forumType.ordinal],
                    header = {
                        ForumScrollingHeader(
                            forum = forum,
                            forumName = forumName,
                            avatarUrl = avatarUrl,
                            transitionKey = transitionKey,
                            onTitleClicked = onTitleClicked,
                        )
                    },
                )
            }
        }
    }

    onGlobalEvent<GlobalEvent.AddThreadSuccess>(coroutineScope) {
        val tabId = forumTabs[pagerState.currentPage].tabId
        val event = if (tabId == TAB_FORUM_LATEST || tabId == TAB_FORUM_GOOD) {
            ForumThreadListUiEvent.Refresh(isGood = tabId == TAB_FORUM_GOOD)
        } else {
            GeneralTabListUiEvent.Refresh(tabId = tabId)
        }
        coroutineScope.emitGlobalEvent(event)
    }

    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    val onFabExpandChanged: (Boolean) -> Unit = {
        fabMenuExpanded = it
    }

    // 吧内搜索的官方 glass 覆盖层：FAB 搜索项展开，Done 有词进吧内搜索页。
    // 覆盖层必须组合在 MyScaffold 之外——glassSearchBarTransition 展开时整层 opacity=0
    // 直接不绘制，覆盖层若留在 Scaffold 内容里会随之一起消失（搜索框/历史不可见的根因）。
    var forumSearchExpanded by remember { mutableStateOf(false) }
    val forumSearchAlpha = rememberGlassSearchBarAlpha(forumSearchExpanded)
    val submitForumSearch: (String) -> Unit = { query ->
        forumSearchExpanded = false
        val forumId = forumData?.id
        if (forumId != null) {
            // 等覆盖层 400ms 退场动画播完再导航，避免新旧两层叠影
            coroutineScope.launch {
                delay(420)
                navigator.navigateDebounced(
                    ForumSearchPost(forumName, forumId, keyword = query.trim()),
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    MyScaffold(
        modifier = Modifier.glassSearchBarTransition(forumSearchExpanded) { forumSearchAlpha.value },
        topBar = {
            val barBackdrop = rememberMiuixScaffoldBackdrop()
            val headerHeightPx = with(LocalDensity.current) { ForumHeaderHeight.toPx() }
            var pinnedBarHeightPx by remember { mutableStateOf(0) }

            Box(modifier = Modifier.fillMaxWidth()) {
                TopAppBarPaged(
                    modifier = Modifier.onSizeChanged { pinnedBarHeightPx = it.height },
                    title = {},
                    navigationIcon = {
                        GlassTopBarScrollIcon(
                            onClick = navigator::navigateUp,
                            isContentScrolled = { scrollBehavior.state.contentOffset < 0f },
                            backdrop = barBackdrop,
                        ) {
                            val layoutDirection = LocalLayoutDirection.current
                            Icon(
                                imageVector = AppIcons.ChevronBackward,
                                contentDescription = stringResource(id = R.string.button_back),
                                tint = MiuixTheme.colorScheme.onSurface,
                                modifier = Modifier.graphicsLayer {
                                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                                },
                            )
                        }
                    },
                    actions = {
                        if (forumData != null) {
                            SortMenuButton(
                                sortTypes = TabSortTypes,
                                currentSortType = {
                                    val currentTabId = forumTabs[pagerState.currentPage].tabId
                                    forumSortTypes.getOrDefault(currentTabId, defaultSortType)
                                },
                                onSortTypeChanged = { newSortType ->
                                    val currentTabId = forumTabs[pagerState.currentPage].tabId
                                    viewModel.onSortTypeChanged(currentTabId, newSortType)
                                    forumSortTypes[currentTabId] = newSortType
                                },
                                enabled = pagerState.currentPage != TAB_FORUM_GOOD,
                                glassBackdrop = barBackdrop,
                                isContentScrolled = { scrollBehavior.state.contentOffset < 0f },
                            )

                            ClickMenu(
                                menuContent = {
                                    TextMenuItem(text = R.string.title_share, onClick = viewModel::shareForum)
                                    TextMenuItem(text = R.string.title_send_to_desktop) {
                                        viewModel.sendToDesktop(
                                            context.getString(R.string.title_forum, forumData.name)
                                        )
                                    }
                                    if (loggedIn && forumData.liked) {
                                        TextMenuItem(
                                            text = R.string.button_unfollow,
                                            onClick = unlikeDialogState::show,
                                        )
                                    }
                                },
                                glassBackdrop = barBackdrop,
                                isContentScrolled = { scrollBehavior.state.contentOffset < 0f },
                                content = {
                                    Icon(
                                        imageVector = AppIcons.More,
                                        contentDescription = stringResource(id = R.string.btn_more),
                                        tint = MiuixTheme.colorScheme.onSurface,
                                    )
                                },
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    canScrollBackward = { gridStates[pagerState.currentPage].canScrollBackward },
                    backdrop = barBackdrop,
                )

                // This is a visual sticky row, not a second scroll container. Until the identity
                // item has scrolled ForumHeaderHeight, it shares that item's exact translation;
                // afterwards it remains below the pinned 52dp navigation row.
                ForumTab(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (barBackdrop == null) MiuixTheme.colorScheme.surface else Color.Transparent
                        )
                        .graphicsLayer {
                            val gridState = gridStates[pagerState.currentPage]
                            val headerScroll = if (gridState.firstVisibleItemIndex == 0) {
                                gridState.firstVisibleItemScrollOffset.toFloat()
                            } else {
                                headerHeightPx
                            }
                            // The sibling tab row starts at the top of this Box. Offset it past
                            // the complete pinned bar (status bars + navigation row) first, then
                            // apply the identity item's remaining scroll distance.
                            translationY = pinnedBarHeightPx +
                                (headerHeightPx - headerScroll).coerceIn(0f, headerHeightPx)
                        },
                    pagerState = pagerState,
                    tabs = forumTabs,
                    backdrop = barBackdrop,
                )
            }
        },
        snackbarHostState = snackbarHostState,
        snackbarHost = { SwipeToDismissSnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (forumData == null) return@MyScaffold
            // FAB visibility: no error, and the list is at rest. `isScrollingForward` is a
            // direction, not an activity flag — keying on it kept the button visible for the whole
            // downward scroll. Hide while the current tab's grid is scrolling (drag or fling),
            // show again once it settles.
            val fabVisible by remember {
                derivedStateOf {
                    uiState.error == null &&
                        !pagerState.isScrolling &&
                        !gridStates[pagerState.currentPage].isScrollInProgress
                }
            }

            ForumFAB(
                expanded = fabMenuExpanded,
                onExpandChanged = onFabExpandChanged,
                visible = fabVisible,
                forum = forumData,
                loggedIn = loggedIn,
            ) { fab ->
                when (fab) {
                    // 签到/搜索从顶栏收进 FAB：搜索改为展开官方 glass 搜索覆盖层（与底栏同款），
                    // Done 提交词后进吧内搜索页；签到要区分关注态，都在页内分发。
                    ForumFAB.SEARCH -> forumSearchExpanded = true
                    ForumFAB.SIGN_IN -> if (forumData.liked) viewModel.onSignIn() else viewModel.onLikeForum()
                    else -> {
                        val currentPage = pagerState.currentPage
                        val currentTabId = forumTabs.getOrNull(currentPage)?.tabId ?: return@ForumFAB
                        viewModel.onFabClicked(fab, currentTabId)
                    }
                }
            }
        }
    ) { contentPadding ->

        // GlassDialog 必须组合在 Scaffold 内部（Scaffold 提供 LocalDialogStates 渲染通道），
        // 否则注册进孤儿列表、永远不渲染。
    GlassDialog(
        show = unlikeDialogState.show,
        onDismissRequest = { unlikeDialogState.show = false },
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(R.string.title_dialog_unfollow_forum, forumName),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = { unlikeDialogState.show = false },
                modifier = Modifier.weight(1f),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    viewModel.onDislikeForum()
                    unlikeDialogState.show = false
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

        StateScreen(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(connection = scrollOrientationConnection)
                .nestedScroll(connection = scrollBehavior.nestedScrollConnection),
            isLoading = forumData == null,
            error = uiState.error,
            loadingScreen = {
                Column(modifier = Modifier.fillMaxSize()) {
                    // The loaded grid owns 16dp side gutters. Mirror them here so the shared title
                    // keeps the same bounds while the thread list takes over the loading state.
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ForumScrollingHeader(
                            forum = null,
                            forumName = forumName,
                            avatarUrl = avatarUrl,
                            transitionKey = transitionKey,
                            onTitleClicked = onTitleClicked,
                        )
                    }
                    ForumThreadsPlaceholder(modifier = Modifier.weight(1f))
                }
            },
            screenPadding = contentPadding
        ) {
            if (forumData == null) return@StateScreen

            ProvideNavigator(navigator = navigator) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize(),
                    flingBehavior = PagerDefaults.flingBehavior(pagerState, snapPositionalThreshold = 0.75f),
                    key = { it },
                    verticalAlignment = Alignment.Top,
                ) { page ->
                    val currentTab = forumTabs[page]
                    val initialSortType = forumSortTypes.getOrDefault(key = currentTab.tabId, defaultSortType)
                    when (currentTab.tabId) {
                        TAB_FORUM_LATEST, TAB_FORUM_GOOD -> {
                            forumThreadPages[page](contentPadding, forumData, initialSortType)
                        }
                        else -> {
                            GeneralTabListPage(
                                forumId = forumData.id,
                                forumName = forumName,
                                initialSortType = initialSortType,
                                navTabInfo = currentTab,
                                threadClickListeners = threadClickListeners,
                                contentPadding = contentPadding,
                                gridState = gridStates[page],
                                header = {
                                    ForumScrollingHeader(
                                        forum = forumData,
                                        forumName = forumName,
                                        avatarUrl = avatarUrl,
                                        transitionKey = transitionKey,
                                        onTitleClicked = onTitleClicked,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

    }

    // 吧内搜索覆盖层：根级组合（在 MyScaffold 淡出图层之外），surface 底 + 吧内搜索历史
    GlassSearchOverlay(
        modifier = Modifier.background(MiuixTheme.colorScheme.surface),
        expanded = forumSearchExpanded,
        onDismissRequest = { forumSearchExpanded = false },
        label = stringResource(R.string.hint_search_in_ba, forumName),
        onSearch = submitForumSearch,
        content = { query ->
            if (query.isEmpty()) {
                forumData?.let { forum ->
                    val searchHomeViewModel: ForumSearchHomeViewModel = hiltViewModel()
                    val historyFlow = remember(forum.id) { searchHomeViewModel.histories(forum.id) }
                    val history by historyFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                    var isSearchHistoryExpanded by rememberSaveable { mutableStateOf(false) }
                    // 覆盖层页面全屏（搜索框浮层叠在上面）：顶部让出状态栏 + 搜索框行，
                    // 历史列表铺满其余区域（原 Column 内的 weight(1f) 随结构调整移除）。
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(top = 52.dp),
                    ) {
                        SearchHistoryList(
                            modifier = Modifier.fillMaxSize(),
                            history = history,
                            onHistoryClick = submitForumSearch,
                            expanded = { isSearchHistoryExpanded },
                            onToggleExpand = { isSearchHistoryExpanded = !isSearchHistoryExpanded },
                            onDelete = { searchHomeViewModel.deleteHistory(forum.id, it) },
                            onClear = { searchHomeViewModel.clearHistory(forum.id) },
                            windowed = true,
                        )
                    }
                }
            }
        },
    )
    }
}

@Composable
private fun ForumSubtitle(modifier: Modifier = Modifier, forum: ForumData) {
    Column(modifier = modifier) {
        AnimatedVisibility(
            visible = forum.liked,
            modifier = Modifier.fillMaxWidth(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            val progressAnimatable = remember { Animatable(forum.levelProgress) }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progressAnimatable.value },
                    modifier = Modifier
                        .height(6.dp)
                        .fillMaxWidth(0.75f)
                        .clip(CircleShape),
                )
                MiuixText(
                    text = stringResource(R.string.tip_forum_header_liked, forum.level, forum.levelName),
                    fontSize = 12.sp,
                )
            }

            if (forum.signed) {
                LaunchedEffect(Unit) {
                    if (forum.levelProgress != progressAnimatable.targetValue) { // Skip signed forum
                        progressAnimatable.snapTo(0f)
                        delay(AnimationConstants.DefaultDurationMillis.milliseconds)
                        progressAnimatable.animateTo(forum.levelProgress, spring(stiffness = Spring.StiffnessLow))
                    }
                }
            }
        }

        if (!forum.liked && !forum.slogan.isNullOrEmpty()) {
            MiuixText(text = forum.slogan, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private data class ForumFabItem(
    val id: Int,
    val icon: ImageVector?,
    val text: String,
    val enabled: Boolean = true,
)

@Composable
private fun ForumFAB(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandChanged: (Boolean) -> Unit,
    visible: Boolean,
    forum: ForumData,
    loggedIn: Boolean,
    onClick: (Int) -> Unit
) {
    // 签到项沿用原顶栏按钮的三态：未关注→关注、未签→签到、已签→天数状态（置灰不可点）。
    val items = listOfNotNull(
        ForumFabItem(ForumFAB.POST, AppIcons.Create, stringResource(R.string.btn_post)),
        ForumFabItem(ForumFAB.REFRESH, AppIcons.Refresh, stringResource(R.string.btn_refresh)),
        ForumFabItem(ForumFAB.BACK_TO_TOP, AppIcons.PageUp, stringResource(R.string.btn_back_to_top)),
        ForumFabItem(ForumFAB.SEARCH, AppIcons.Search, stringResource(R.string.btn_search_in_forum)),
        if (loggedIn) {
            ForumFabItem(
                id = ForumFAB.SIGN_IN,
                icon = when {
                    !forum.liked -> ImageVector.vectorResource(id = R.drawable.ic_favorite)
                    forum.signed -> null
                    else -> ImageVector.vectorResource(id = R.drawable.ic_oksign)
                },
                text = when {
                    !forum.liked -> stringResource(R.string.button_follow)
                    forum.signed -> stringResource(R.string.button_signed_in, forum.signedDays)
                    else -> stringResource(R.string.button_sign_in)
                },
                enabled = !forum.signed || !forum.liked,
            )
        } else {
            null
        },
    )

    GlassFabMenu(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = onExpandChanged,
        visible = visible,
        items = items.map { item ->
            DropdownItem(
                text = item.text,
                enabled = item.enabled,
                icon = item.icon?.let { icon ->
                    { iconModifier: Modifier ->
                        Icon(imageVector = icon, contentDescription = null, modifier = iconModifier)
                    }
                },
                onClick = { onClick(item.id) },
            )
        },
    )
}

@Composable
private fun ForumThreadsPlaceholder(modifier: Modifier = Modifier) {
    // Was `repeat(threadCount) { FeedCardPlaceholder() }`; a spinner is a single element, so the
    // whole block collapses into one centred ring rather than N of them.
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        MiuixLoadingIndicator()
    }
}