package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastFirstOrNull
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.MacrobenchmarkConstant
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.theme.LikeRed
import com.huanchengfly.tieba.post.ui.common.FadedVisibility
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.LikeZero
import com.huanchengfly.tieba.post.ui.models.PostData
import com.huanchengfly.tieba.post.ui.models.SimpleForum
import com.huanchengfly.tieba.post.ui.page.Destination.Forum
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.threadstore.ThreadStoreUiEvent

import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.GlassFabMenu

import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixScaffoldBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.StickyHeaderOverlay
import com.huanchengfly.tieba.post.ui.widgets.compose.StrongBox
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeToDismissSnackbarHost
import com.huanchengfly.tieba.post.ui.widgets.compose.fixedTopBarPadding
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.PreferenceRowMinHeight
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.preferenceIconTint
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.useStickyHeaderWorkaround
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.trace
import kotlinx.coroutines.Job
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import kotlinx.coroutines.launch
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import com.huanchengfly.tieba.post.ui.page.currentWindowSizeClass
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixEnterAlwaysScrollBehavior
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar
import top.yukonga.miuix.kmp.blur.Backdrop
import com.huanchengfly.tieba.post.ui.common.AppNavigator

/**
 * 底部余量，避免最后一条回复被右下角的 FAB 压住（FAB 60dp + 16dp 外边距 + 阴影）。
 * */
private val ThreadFabClearance = 88.dp

const val ThreadResultKey = "THREAD_PAGE"

private fun createResult(threadId: Long, like: Like?, markedPostId: Long?): ThreadResult? {
    return if (like != null) {
        ThreadResult(threadId, liked = like.liked, likes = like.count, markedPostId = markedPostId)
    } else {
        null
    }
}

private fun LazyListState.middleVisiblePost(uiState: ThreadUiState): PostData? = layoutInfo.run {
    var postItem = visibleItemsInfo.getOrNull(visibleItemsInfo.size / 2)
    if (postItem == null || postItem.contentType !== Type.Post) {
        // Not found, search last visible post
        postItem = visibleItemsInfo.lastOrNull { it.contentType === Type.Post } ?: return uiState.firstPost
    }
    // item key is Post ID
    val postId = postItem.key as Long
    return uiState.data.fastFirstOrNull { p -> p.id == postId } ?: uiState.firstPost
}

@Composable
fun ThreadPage(
    threadId: Long,
    postId: Long = 0,
    extra: ThreadFrom? = null,
    navigator: AppNavigator,
    viewModel: ThreadViewModel,
) = trace(MacrobenchmarkConstant.TRACE_THREAD) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = rememberSnackbarHostState()
    val useStickyHeader = LocalHabitSettings.current.stickyHeader
    val useStickyHeaderWorkaround = useStickyHeaderWorkaround()

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Renders the tapped feed card in place while the first page is loading, so the shared card
    // transition has a target even on a cold start.
    val previewThread = remember(threadId) { ThreadPreviewCache.take(threadId) }
    val isEmpty by remember {
        derivedStateOf {
            state.data.isEmpty() && state.firstPost == null && previewThread == null
        }
    }

    val lazyListState = rememberLazyListState()
    // Wide windows split the page into post + replies (ITGSA 3.6.2). The reply pane gets its own
    // state so both panes scroll independently; medium windows keep the single stacked list.
    val isTwoPane = currentWindowSizeClass()
        .isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)
    val replyListState = rememberLazyListState()
    val leftScrollState = rememberScrollState()
    val activeListState = if (isTwoPane) replyListState else lazyListState
    // 首楼滚出列表后，它那个共享 key 跟着 item 一起被回收了，退场就退化成普通淡出。
    // 这时把 key 交给整块内容区兜底，让当前看到的内容整体缩回 feed 卡片。
    val firstPostScrolledAway by remember(lazyListState) {
        derivedStateOf {
            val info = lazyListState.layoutInfo
            info.totalItemsCount > 0 && info.visibleItemsInfo.none { it.key == Type.FirstPost.key }
        }
    }
    val topAppBarScrollBehavior = if (useStickyHeader) {
        rememberMiuixPinnedScrollBehavior()
    } else {
        rememberMiuixEnterAlwaysScrollBehavior()
    }

    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    val openBottomSheet: () -> Unit = { showBottomSheet = true }
    val closeBottomSheet: () -> Unit = { showBottomSheet = false }

    viewModel.uiEvent.collectUiEventWithLifecycle {
        val message = when (it) {
            is CommonUiEvent.Toast -> it.message.toString()

            is CommonUiEvent.NavigateUp -> navigator.navigateUp()

            is ThreadUiEvent.DeletePostFailed -> getString(R.string.toast_delete_failure, it.message)

            is ThreadUiEvent.DeletePostSuccess -> getString(R.string.toast_delete_success)

            is ThreadUiEvent.ScrollToFirstReply -> {
                if (isTwoPane) replyListState.scrollToItem(0) else lazyListState.scrollToItem(1)
            }

            is ThreadUiEvent.ScrollToLatestReply -> {
                if (isTwoPane) {
                    val lastIndex = replyListState.layoutInfo.totalItemsCount - 1
                    if (lastIndex >= 0) replyListState.animateScrollToItem(lastIndex) else Unit
                } else if (state.sortType != ThreadSortType.BY_DESC) {
                    lazyListState.animateScrollToItem(2 + state.data.size)
                } else {
                    lazyListState.animateScrollToItem(1)
                }
            }

            // Workaround for broken scroll position preservation
            is ThreadUiEvent.LoadPreviousSuccess -> {
                if (isTwoPane) {
                    // Reply pane layout: ThreadHeader + (DESC latest posts + tip) + LoadPrevious
                    // precede the reply data, so the data-relative index needs that prefix.
                    val latestPosts = state.latestPosts
                    val headerCount = if (state.thread != null) 1 else 0
                    val descLatestCount = if (state.sortType == ThreadSortType.BY_DESC &&
                        !latestPosts.isNullOrEmpty()
                    ) {
                        latestPosts.size + 1
                    } else 0
                    val loadPreviousCount = if (state.pageData.hasPrevious) 1 else 0
                    replyListState.scrollToItem(
                        headerCount + descLatestCount + loadPreviousCount + it.previousIndex,
                        it.offset,
                    )
                } else {
                    val nonDataItems = if (state.pageData.hasPrevious) 3 else 2 // FirstPost + StickyHeader + PreviousButton
                    lazyListState.scrollToItem(nonDataItems + it.previousIndex, it.offset)
                }
            }

            is ThreadUiEvent.LoadSuccess -> {
                if (isTwoPane) {
                    if (it.postId != 0L || it.page > 1) {
                        replyListState.animateScrollToItem(0)
                    } else if (state.sortType != ThreadSortType.BY_DESC) {
                        val lastIndex = replyListState.layoutInfo.totalItemsCount - 1
                        if (lastIndex >= 0) replyListState.animateScrollToItem(lastIndex) else Unit
                    } else {
                        replyListState.animateScrollToItem(0)
                    }
                } else if (it.postId != 0L || it.page > 1) {
                    lazyListState.animateScrollToItem(1)
                } else {
                    // Scroll to bottom when sorting by DESC
                    val index = if (state.sortType != ThreadSortType.BY_DESC) 1 else 2 + state.data.size
                    lazyListState.animateScrollToItem(index)
                }
            }

            is ThreadUiEvent.ToReplyDestination -> navigator.navigateDebounced(it.direction)

            is ThreadUiEvent.ToSubPostsDestination -> navigator.navigateDebounced(it.direction)

            is ThreadLikeUiEvent -> it.toMessage(context)

            is ThreadStoreUiEvent -> it.toMessage(context)

            else -> Unit
        }
        if (message is String) {
            snackbarHostState.newestSnackbarData()?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    onGlobalEvent<GlobalEvent.ReplySuccess>(filter = { it.threadId == threadId }) { event ->
        viewModel.requestLoadMyLatestReply(event.newPostId)
    }

    if (extra != null && extra is ThreadFrom.Store && extra.maxPid != postId) {
        CollectionsUpdatedSnack(snackbarHostState, extra) {
            viewModel.requestLoad(page = 0, postId = extra.maxPid)
        }
    }

    var newMarkedCollectionPost: PostData? by remember { mutableStateOf(null) }


    val jumpToPageDialogState = rememberDialogState()
    var jumpText by remember { mutableStateOf("") }
    LaunchedEffect(jumpToPageDialogState.show) {
        if (jumpToPageDialogState.show) jumpText = ""
    }
    val jumpTextError by remember {
        derivedStateOf {
            jumpText.isEmpty() || (jumpText.toIntOrNull() ?: -1) !in 1..state.pageData.total
        }
    }
    val jumpFocusRequester = remember { FocusRequester() }
    val jumpKeyboardController = LocalSoftwareKeyboardController.current

    state.thread?.let { thread ->
        LaunchedEffect(thread.like, thread.collectMarkPid, newMarkedCollectionPost?.id) {
            val markedPostId = newMarkedCollectionPost?.id ?: thread.collectMarkPid
            navigator.setResult(ThreadResultKey, createResult(threadId, thread.like, markedPostId))
        }
    }

    val onBackPressedCallback: () -> Unit = {
        if (showBottomSheet) {
            closeBottomSheet()
        } else {
            val lastVisiblePost = activeListState.middleVisiblePost(state)
            // 更新收藏楼层
            val collectMarkPid: Long? = state.thread?.collectMarkPid
            val newCollectMarkPid: Long? = lastVisiblePost?.id
            if (collectMarkPid != null && collectMarkPid != newCollectMarkPid) {
                // Show CollectionsUpdateDialog now
                newMarkedCollectionPost = lastVisiblePost
            } else {
                navigator.navigateUp()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val lastVisiblePost = activeListState.middleVisiblePost(state)
            viewModel.onSaveHistory(lastVisiblePost)
        }
    }

    state.thread?.collectMarkPid?.let { collectMarkPid ->
        StrongBox {
            val interceptBack by remember {
                derivedStateOf {
                    showBottomSheet || collectMarkPid != activeListState.middleVisiblePost(state)?.id
                }
            }
            BackHandler(enabled = interceptBack, onBack = onBackPressedCallback)
        }
    }

    val onRefreshClicked: () -> Unit = {
        viewModel.requestLoad(0, postId)
    }

    StateScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        isEmpty =  isEmpty,
        // Keep the page composed when a preview card is available; only the replies are loading.
        isLoading = state.isRefreshing && state.firstPost == null && previewThread == null,
        error = state.error,
        onReload = onRefreshClicked,
    ) {
        MyScaffold(
            topBar = {
                // Miuix standard: backdrop is read inside the topBar slot, where MyScaffold has
                // already published the page capture. GlassTopAppBar owns the progressive band,
                // button material and shadow — no custom blur layer or extra recordings.
                val barBackdrop = rememberMiuixScaffoldBackdrop()
                val scrollToTopVisible by remember {
                    derivedStateOf {
                        activeListState.canScrollBackward || (isTwoPane && leftScrollState.value > 0)
                    }
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    GlassTopAppBar(
                        title = "",
                        expandable = false,
                        // Programmatic reply jumps do not update the scroll behavior's contentOffset.
                        // Use the list's actual overlap state so the progressive band stays visible.
                        isContentScrolled = activeListState.canScrollBackward ||
                            (isTwoPane && leftScrollState.value > 0),
                        progressiveBlur = true,
                        backdrop = barBackdrop,
                        scrollBehavior = topAppBarScrollBehavior,
                        navigationIcon = {
                            GlassIconButton(onClick = onBackPressedCallback) {
                                Icon(
                                    imageVector = AppIcons.ChevronBackward,
                                    contentDescription = stringResource(id = R.string.button_back),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                        },
                        actions = {
                            if (scrollToTopVisible) {
                                GlassIconButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            if (isTwoPane) {
                                                replyListState.scrollToItem(0)
                                                leftScrollState.animateScrollTo(0)
                                            } else {
                                                lazyListState.scrollToItem(0)
                                            }
                                        }
                                        topAppBarScrollBehavior.state.contentOffset = 0f
                                    }
                                ) {
                                    Icon(
                                        imageVector = AppIcons.PageUp,
                                        contentDescription = stringResource(id = R.string.btn_back_to_top),
                                        tint = MiuixTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        },
                        bottomContent = {
                            if (useStickyHeaderWorkaround && !isTwoPane && state.thread?.replyNum != null) {
                                StickyHeaderOverlay(state = lazyListState) {
                                    ThreadHeader(uiState = state, viewModel = viewModel)
                                }
                            }
                        },
                    )
                    // The forum chip is a custom title pill: GlassTopAppBar's title slot is String-only,
                    // so overlay it in the centred title row instead of pushing it into bottomContent.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .height(56.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val forum = state.forum ?: previewThread?.simpleForum
                        forum?.let {
                            ForumTitleChip(forum = it, backdrop = barBackdrop) {
                                navigator.navigateDebounced(route = Forum(forumName = it.second))
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                ThreadFabMenu(
                    // 列表在滚（拖动或惯性）时把 FAB 收起来，停下再回来：它正好压在最后一条回复上。
                    // 预览期间不放出来：菜单里的点赞会在 state.thread 为空时抛 NPE，把整页换成错误态；
                    // 回复也拿不到吧名。它不占列表空间，晚一点淡入不影响排版稳定。
                    visible = state.thread != null &&
                            !activeListState.isScrollInProgress &&
                            !(isTwoPane && leftScrollState.isScrollInProgress),
                    onClickReply = viewModel::onReplyThread.takeUnless { viewModel.hideReply },
                    onClickMore = openBottomSheet,
                    onJumpPage = jumpToPageDialogState::show,
                    like = state.thread?.like ?: LikeZero,
                    onLiked = viewModel::onThreadLikeClicked,
                )
            },
            snackbarHostState = snackbarHostState,
            snackbarHost = { SwipeToDismissSnackbarHost(hostState = snackbarHostState) },
            backgroundColor = Color.Transparent,
        ) { padding ->

        // 弹窗必须组合在 Scaffold 内部：GlassDialog 走 Scaffold 提供的 LocalDialogStates 渲染通道，
        // 放在 Scaffold 之外会注册进无人渲染的孤儿列表（点击「跳页」等全部静默无反应）。
    newMarkedCollectionPost?.let {
        CollectionsUpdateDialog(
            markedPost = it,
            onUpdate = viewModel::updateCollections,
            onBack = navigator::navigateUp
        )
    }

    val markedDeletionPost: PostData? by viewModel.deletePost.collectAsStateWithLifecycle()
    ThreadOrPostDeleteDialog(
        deletePost = markedDeletionPost,
        firstPost = state.firstPost,
        onConfirm = viewModel::onDeleteConfirmed,
        onCancel = viewModel::onDeleteCancelled
    )

    GlassDialog(
        show = jumpToPageDialogState.show,
        onDismissRequest = { jumpToPageDialogState.show = false },
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(id = R.string.title_jump_page),
    ) {
        MiuixText(text = stringResource(R.string.tip_jump_page, state.pageData.current, state.pageData.total))
        MiuixTextField(
            value = jumpText,
            onValueChange = { jumpText = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    jumpKeyboardController?.hide()
                    if (!jumpTextError) {
                        jumpToPageDialogState.show = false
                        viewModel.requestLoad(jumpText.toInt())
                    }
                }
            ),
            modifier = Modifier
                .focusRequester(jumpFocusRequester)
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
        LaunchedEffect(jumpToPageDialogState.show) {
            if (jumpToPageDialogState.show) jumpFocusRequester.requestFocus()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = { jumpToPageDialogState.show = false },
                modifier = Modifier.weight(1f),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    viewModel.requestLoad(jumpText.toInt())
                    jumpToPageDialogState.show = false
                },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                enabled = !jumpTextError,
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_sure),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }

            // Ignore Scaffold padding top changes if workaround enabled
            // 底部原来由 bottomBar 的工具栏占位；换成 FAB 后 Scaffold 不再为它留高度，
            // 这里补一段等同于 FAB 的余量，否则最后一条回复会被 FAB 压住。
            val contentPadding = padding.fixedTopBarPadding() + PaddingValues(bottom = ThreadFabClearance)

            // The blur capture must be FULL WIDTH.
            //
            // `Container` narrows its child to a centred column on wide screens (75% once the window
            // is at least `WIDTH_DP_EXPANDED_LOWER_BOUND` — i.e. any landscape phone). The app bar's
            // progressive-blur band, on the other hand, spans the whole screen width. Attaching the
            // capture to `ThreadContent` therefore made the captured layer narrower than the blur
            // band, and `progressiveTextureBlur`'s shader clamps every out-of-bounds sample to the
            // capture's edge (`clamp(xy, 0.5, in_maxCoord)`): the column's edge colour got smeared
            // across both side margins as flat slabs with hard vertical seams. Portrait was never
            // affected because the fraction there is 1f and the two widths agree.
            // The capture also needs to own the page background: on wide screens `Container` leaves
            // the side margins empty, and a capture with nothing in them makes the blur band's tint
            // the only thing drawn there — a tonal step against the blurred content right at the
            // column edge. Painting the page's own surface into the capture gives the band a real
            // background to blur in the margins, so the ramp stays continuous across the width.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                ProvideNavigator(navigator = navigator) {
                    if (isTwoPane) {
                        ThreadTwoPaneContent(
                            modifier = Modifier
                                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                            viewModel = viewModel,
                            replyListState = replyListState,
                            leftScrollState = leftScrollState,
                            contentPadding = contentPadding,
                            topAppBarScrollBehavior = topAppBarScrollBehavior,
                            previewThread = previewThread,
                        )
                    } else {
                        Container(modifier = Modifier.clipToBounds()) {
                            ThreadContent(
                                modifier = Modifier
                                    .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                                viewModel = viewModel,
                                lazyListState = lazyListState,
                                contentPadding = contentPadding,
                                topAppBarScrollBehavior = topAppBarScrollBehavior,
                                useStickyHeader = useStickyHeader && !useStickyHeaderWorkaround,
                                previewThread = previewThread,
                            )
                        }
                        // 首楼滚出列表后，item 连同它的共享 key 一起被回收，返回就退化成一
                        // 次普通淡出。在内容区上方留一份离屏的首楼卡接住这个 key：返回时它
                        // 从顶部飞回 feed 卡片，内容和高宽都对得上。
                        if (firstPostScrolledAway) {
                            state.firstPost?.let { post ->
                                ScrolledAwayFirstPostHolder(post = post, threadId = threadId)
                            }
                        }
                    }
                }
            }

            val isMyThread by remember(state.lz) {
                derivedStateOf { state.user != null && state.lz?.id == state.user?.id }
            }
            val isDesc by remember { derivedStateOf { state.sortType == ThreadSortType.BY_DESC } }

            // 官方 GlassBottomSheet 定义：玻璃材质/拖拽把手/遮罩/预测式返回全按其契约内置，
            // 不再手拼 OverlayBottomSheet + glassBottomSheetSurface。
            GlassBottomSheet(
                show = showBottomSheet,
                onDismissRequest = closeBottomSheet,
                backdrop = LocalLiquidGlassPopupBackdrop.current,
            ) {
                ThreadMenu(
                    isSeeLz = state.seeLz,
                    isCollected = state.thread?.collected == true,
                    isImmersiveMode = viewModel.isImmersiveMode,
                    isDesc = isDesc,
                    onSeeLzClick = viewModel::onSeeLzChanged,
                    onCollectClick = {
                        if (state.user == null) {
                            context.toastShort(R.string.title_not_logged_in)
                        } else if (state.thread!!.collected) {
                            viewModel.removeFromCollections()
                        } else {
                            activeListState.middleVisiblePost(state)?.let { post ->
                                viewModel.updateCollections(markedPost = post)
                            }
                        }
                    },
                    onImmersiveModeClick = {
                        if (!viewModel.isImmersiveMode && !state.seeLz) {
                            viewModel.onSeeLzChanged()
                        }
                        viewModel.onImmersiveModeChanged()
                    },
                    onDescClick = {
                        val notDesc = state.sortType != ThreadSortType.BY_DESC
                        val sortType = if (notDesc) ThreadSortType.BY_DESC else ThreadSortType.DEFAULT
                        viewModel.onSortChanged(sortType)
                    },
                    onShareClick = viewModel::onShareThread,
                    onCopyLinkClick = viewModel::onCopyThreadLink,
                    onReportClick = {
                        coroutineScope.launch {
                            TiebaUtil.reportPost(context, navigator, state.firstPost!!.id.toString())
                        }
                    },
                    onDeleteClick = viewModel::onDeleteThread.takeIf { isMyThread },
                    closeMenu = closeBottomSheet,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ForumTitleChip(
    forum: SimpleForum,
    backdrop: Backdrop?,
    onForumClick: () -> Unit,
) {
    GlassFloatingToolbar(
        backdrop = backdrop,
        outSidePadding = PaddingValues(0.dp),
    ) {
        Row(
            modifier = Modifier
                .height(intrinsicSize = IntrinsicSize.Min)
                .clickable(onClick = onForumClick)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = forum.second
                }
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(
                data = forum.third,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f),
            )

            val forumStyle = MaterialTheme.typography.titleMedium
            MiuixText(
                text = stringResource(id = R.string.title_forum, forum.second),
                modifier = Modifier.padding(horizontal = 8.dp),
                autoSize = TextAutoSize.StepBased(8.sp, forumStyle.fontSize),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = forumStyle,
            )
        }
    }
}

/**
 * 首楼滚出列表后接住共享 key 的离屏副本：布局时整张卡被摆到可视区上方，什么也看不见，
 * 只有在返回动画里才以共享元素的身份从顶部飞回 feed 卡片。
 */
@Composable
private fun ScrolledAwayFirstPostHolder(post: PostData, threadId: Long) {
    Box(
        modifier = Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                placeable.place(0, -placeable.height)
            }
        }
    ) {
        PostCard(
            post = post,
            sharedCardKey = threadId,
            onMenuCopyClick = {},
        )
    }
}

@Composable
private fun ThreadMenu(
    isSeeLz: Boolean,
    isCollected: Boolean,
    isImmersiveMode: Boolean,
    isDesc: Boolean,
    onSeeLzClick: () -> Unit,
    onCollectClick: () -> Unit,
    onImmersiveModeClick: () -> Unit,
    onDescClick: () -> Unit,
    onShareClick: () -> Unit,
    onCopyLinkClick: () -> Unit,
    onReportClick: () -> Unit,
    onDeleteClick: (() -> Unit)?,
    closeMenu: () -> Unit,
    modifier: Modifier = Modifier,
    ) {
    Column(
        modifier = modifier.padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 卡面规范：整组行放进 Miuix 的 Card —— 卡面颜色、squircle 圆角、以及按下高光都由 Card 统一
        // （Miuix 的 Indication 画的是矩形遮罩，必须由卡片的 clip 收成卡片轮廓，否则就是一整条硬边矩形），
        // 行本身用官方组件：开关行 SwitchPreference、动作行 BasicComponent，不再让行自绘透明卡、
        // 也不再把开关外挂到行尾。
        Card(
            colors = CardDefaults.defaultColors(color = Color.Transparent),
        ) {
            ThreadMenuSwitch(
                title = R.string.title_see_lz,
                icon = AppIcons.Filter,
                checked = isSeeLz,
                onClick = onSeeLzClick,
            )
            ThreadMenuSwitch(
                title = if (isCollected) R.string.title_collected else R.string.title_uncollected,
                icon = AppIcons.FavoriteOutline,
                checked = isCollected,
                onClick = onCollectClick,
            )
            ThreadMenuSwitch(
                title = R.string.title_pure_read,
                icon = AppIcons.NotesOutline,
                checked = isImmersiveMode,
                onClick = onImmersiveModeClick,
            )
            ThreadMenuSwitch(
                title = R.string.title_sort,
                icon = AppIcons.Sort,
                checked = isDesc,
                onClick = onDescClick,
            )
        }
        Card(
            colors = CardDefaults.defaultColors(color = Color.Transparent),
        ) {
            ThreadMenuAction(
                title = R.string.title_share,
                icon = AppIcons.Share,
                onClick = {
                    closeMenu()
                    onShareClick()
                },
            )
            ThreadMenuAction(
                title = R.string.title_copy_link,
                icon = AppIcons.Copy,
                onClick = {
                    closeMenu()
                    onCopyLinkClick()
                },
            )
            ThreadMenuAction(
                title = R.string.title_report,
                icon = AppIcons.Report,
                onClick = {
                    closeMenu()
                    onReportClick()
                },
            )
            if (onDeleteClick != null) {
                ThreadMenuAction(
                    title = R.string.title_delete,
                    icon = AppIcons.Delete,
                    onClick = {
                        closeMenu()
                        onDeleteClick()
                    },
                )
            }
        }
    }
}

/**
 * 开关型菜单项：整行 + 开关由 miuix-preference 的 [SwitchPreference] 一个组件完成 ——
 * 图标槽、标题基线、开关尺寸和它到行尾的间距都由组件自己排。
 *
 * 之前是把一个 Miuix Switch 以外挂 trailingContent 的方式塞进设置页的行组件（SegmentedPreference）
 * 里，行按 60dp 高、开关按自己的 28dp 尺寸各算各的，看上去像「文字行 + 一颗独立开关」两件拼起来。
 */
@Composable
private fun ThreadMenuSwitch(
    @StringRes title: Int,
    icon: ImageVector,
    checked: Boolean,
    onClick: () -> Unit,
) {
    SwitchPreference(
        checked = checked,
        onCheckedChange = { onClick() },
        title = stringResource(id = title),
        startAction = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = preferenceIconTint(enabled = true),
                modifier = Modifier.size(24.dp),
            )
        },
    )
}

@Composable
private fun ThreadMenuAction(
    @StringRes title: Int,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    BasicComponent(
        modifier = Modifier.heightIn(min = PreferenceRowMinHeight),
        title = stringResource(id = title),
        startAction = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = preferenceIconTint(enabled = true),
                modifier = Modifier.size(24.dp),
            )
        },
        onClick = onClick,
    )
}

@Composable
private fun CollectionsUpdatedSnack(
    snackbarHostState: SnackbarHostState,
    extra: ThreadFrom.Store,
    onLoadLatest: () -> Unit
    ) {
    var showed by rememberSaveable { mutableStateOf(false) }
    if (showed) return // Display only once

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val result = snackbarHostState.showSnackbar(
            context.getString(R.string.message_store_thread_update, extra.maxFloor),
            context.getString(R.string.button_load_new),
            true,
            SnackbarDuration.Long
        )
        if (result == SnackbarResult.ActionPerformed) {
            onLoadLatest()
        }
        showed = true
    }
}

@Composable
private fun CollectionsUpdateDialog(markedPost: PostData, onUpdate: (PostData) -> Unit, onBack: () -> Unit) {
    val updateCollectMarkDialogState = rememberDialogState()
    LaunchedEffect(markedPost) {
        updateCollectMarkDialogState.show()
    }

    GlassDialog(
        show = updateCollectMarkDialogState.show,
        onDismissRequest = { updateCollectMarkDialogState.show = false },
        onDismissFinished = onBack,
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        summary = stringResource(R.string.message_update_collect_mark, markedPost.floor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = { updateCollectMarkDialogState.show = false },
                modifier = Modifier.weight(1f),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    onUpdate(markedPost)
                    updateCollectMarkDialogState.show = false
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

@Composable
private fun ThreadOrPostDeleteDialog(
    deletePost: PostData?,
    firstPost: PostData?,
    onConfirm: () -> Job,
    onCancel: () -> Unit
    ) {
    val dialogState = rememberDialogState()
    LaunchedEffect(deletePost) {
        if (deletePost != null) dialogState.show()
    }

    var deleting by remember { mutableStateOf(false) }

    // 旧弹窗是模态（dismissOnBackPress/dismissOnClickOutside 均 false），onDismissRequest 置空实现。
    GlassDialog(
        show = dialogState.show && firstPost != null,
        onDismissRequest = {},
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(R.string.title_delete),
    ) {
        if (deletePost == null || firstPost == null || deleting) {
            MiuixText(text = stringResource(id = R.string.dialog_content_wait))
        } else {
            val postType = if (deletePost.id == firstPost.id) {
                stringResource(id = R.string.this_thread)
            } else {
                stringResource(R.string.tip_post_floor, deletePost.floor)
            }
            MiuixText(text = stringResource(id = R.string.message_confirm_delete, postType))
        }
        AnimatedVisibility(visible = !deleting) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassDialogButton(
                    onClick = {
                        dialogState.show = false
                        onCancel()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    MiuixText(
                        text = stringResource(id = R.string.button_cancel),
                        style = MiuixTheme.textStyles.button,
                    )
                }
                GlassDialogButton(
                    onClick = {
                        deleting = true
                        onConfirm().invokeOnCompletion {
                            dialogState.show = false
                            deleting = false
                        }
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
}

/**
 * 帖子页右下角的 miuix glass FAB：点开是「评论 / 跳页 / 点赞 / 更多」四项。
 *
 * 触发器与菜单分别使用官方 GlassFloatingActionButton / GlassIconDropdownMenu；
 * 展开、返回键、收起生命周期与 + → × 旋转由共享 [GlassFabMenu] 统一处理。
 */
@Composable
private fun ThreadFabMenu(
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    onClickReply: (() -> Unit)? = null,
    onClickMore: () -> Unit = {},
    onJumpPage: () -> Unit = {},
    like: Like = LikeZero,
    onLiked: () -> Unit = {},
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    val items = buildList {
        if (onClickReply != null) {
            add(
                DropdownItem(
                    text = stringResource(id = R.string.tip_reply_thread),
                    icon = { iconModifier ->
                        Icon(
                            imageVector = AppIcons.Reply,
                            contentDescription = null,
                            modifier = iconModifier,
                        )
                    },
                    onClick = onClickReply,
                )
            )
        }
        add(
            DropdownItem(
                text = stringResource(id = R.string.title_jump_page),
                icon = { iconModifier ->
                    Icon(
                        imageVector = AppIcons.Rocket,
                        contentDescription = null,
                        modifier = iconModifier,
                    )
                },
                onClick = onJumpPage,
            )
        )
        add(
            DropdownItem(
                text = stringResource(id = R.string.button_like).let { likeLabel ->
                    if (like.count > 0) "$likeLabel " + like.count.getShortNumString() else likeLabel
                },
                icon = { iconModifier ->
                    Icon(
                        imageVector = if (like.liked) {
                            AppIcons.FavoriteFill
                        } else {
                            AppIcons.FavoriteOutline
                        },
                        contentDescription = null,
                        tint = if (like.liked) LikeRed else LocalContentColor.current,
                        modifier = iconModifier,
                    )
                },
                onClick = onLiked,
            )
        )
        add(
            DropdownItem(
                text = stringResource(id = R.string.btn_more),
                icon = { iconModifier ->
                    Icon(
                        imageVector = AppIcons.More,
                        contentDescription = null,
                        modifier = iconModifier,
                    )
                },
                onClick = onClickMore,
            )
        )
    }

    GlassFabMenu(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        visible = visible,
        contentDescription = stringResource(id = R.string.tip_reply_thread),
        items = items,
        // Hide/show motion is owned by GlassFabMenu so every FAB behaves identically.
        modifier = modifier,
    )
}
