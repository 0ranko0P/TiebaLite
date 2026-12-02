package com.huanchengfly.tieba.post.ui.page.subposts

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.huanchengfly.tieba.post.ui.widgets.compose.PbContentRenderList
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.FadedVisibility
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.PostData
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.models.SubPostItemData
import com.huanchengfly.tieba.post.ui.models.UserData
import com.huanchengfly.tieba.post.ui.page.Destination.CopyText
import com.huanchengfly.tieba.post.ui.page.Destination.Reply
import com.huanchengfly.tieba.post.ui.page.Destination.SubPosts
import com.huanchengfly.tieba.post.ui.page.Destination.Thread
import com.huanchengfly.tieba.post.ui.page.Destination.UserProfile
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.thread.PostCard
import com.huanchengfly.tieba.post.ui.page.thread.SubPostsPreviewCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadLikeUiEvent
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPreviewCache
import com.huanchengfly.tieba.post.ui.page.thread.toPreviewPostData
import com.huanchengfly.tieba.post.ui.utils.rememberScrollOrientationConnection
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.CenterAlignedTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.FavoriteButton
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.SharedTransitionUserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.StickyHeaderOverlay
import com.huanchengfly.tieba.post.ui.widgets.compose.ListItemCard
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.MiuixLoadingIndicator
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import com.huanchengfly.tieba.post.ui.widgets.compose.fixedTopBarPadding
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.scrollToItemWithHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.stickyHeaderBackground
import com.huanchengfly.tieba.post.ui.widgets.compose.useStickyHeaderWorkaround
import com.huanchengfly.tieba.post.utils.DateTimeUtils.getRelativeTimeString
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixEnterAlwaysScrollBehavior
import com.huanchengfly.tieba.post.ui.miuix.GlassTopBarScrollIcon
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalTopBarScrolled
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator


@NonRestartableComposable
@Composable
fun SubPostsSheetPage(
    params: SubPosts,
    navigator: AppNavigator,
    viewModel: SubPostsViewModel
) {
    ProvideNavigator(navigator) {
        with(params) {
            SubPostsContent(viewModel, threadId, postId, true, navigator::navigateUp)
        }
    }
}

@NonRestartableComposable
@Composable
fun SubPostsPage(
    params: SubPosts,
    navigator: AppNavigator,
    viewModel: SubPostsViewModel
) {
    ProvideNavigator(navigator) {
        with(params) {
            SubPostsContent(viewModel, threadId, postId, isSheet = false, navigator::navigateUp)
        }
    }
}

private const val PostContentType = 0
private val HeaderContentType = Unit
// SubpostContentType use Null by default

@Composable
private fun SubPostsContent(
    viewModel: SubPostsViewModel,
    threadId: Long,
    postId: Long,
    isSheet: Boolean = false,
    onNavigateUp: () -> Unit = {},
) {
    val context = LocalContext.current
    val navigator = currentAppNavigator
    val openThread = LocalThreadOpener.current
    val habitSettings = LocalHabitSettings.current
    val useStickyHeader = habitSettings.stickyHeader
    val routePostId = postId
    var previewParentPost by remember(threadId, routePostId) {
        mutableStateOf(SubPostsPreviewCache.take(threadId, routePostId))
    }
    var previewThread by remember(threadId) { mutableStateOf(ThreadPreviewCache.take(threadId)) }
    val previewPost = remember(previewParentPost, previewThread, habitSettings.imageLoadType) {
        previewParentPost ?: previewThread?.toPreviewPostData(habitSettings.imageLoadType)
    }
    val useStickyHeaderWorkaround = useStickyHeaderWorkaround()
    val account = LocalAccount.current
    val myUid = account?.uid
    val canReply = account != null && !LocalHabitSettings.current.hideReply

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // 预览只用于首屏加载；真实数据到达后丢弃，后续下拉刷新不能重新显示旧预览。
    LaunchedEffect(uiState.post) {
        if (uiState.post != null) {
            previewParentPost = null
            previewThread = null
        }
    }
    val isLoadingMore = uiState.isLoadingMore
    val hasMore = uiState.page.hasMore
    val forumName = uiState.forumName
    val forumId = viewModel.forumId
    val postId = uiState.post?.id ?: routePostId

    val lazyListState = rememberLazyListState()

    viewModel.uiEvent.collectUiEventWithLifecycle {
        when (it) {
            is ThreadLikeUiEvent -> toastShort(text = it.toMessage(context))

            is CommonUiEvent.Toast -> toastShort(text = it.message)

            is SubPostsUiEvent.ScrollToSubPosts -> {
                val index = 2 + it.index // Post + Sticky Header + Subpost index
                if (useStickyHeaderWorkaround) {
                    lazyListState.scrollToItemWithHeader(index) { item ->
                        item.contentType == HeaderContentType
                    }
                } else {
                    lazyListState.animateScrollToItem(index)
                }
            }

            is SubPostsUiEvent.DeletePostFailed -> toastShort(R.string.toast_delete_failure, it.message)

            else -> toastShort(it::class.java.simpleName) // or throw
        }
    }

    val deleteTarget by viewModel.delete.collectAsStateWithLifecycle()
    DeletePostSubPostDialog(
        deleteTarget = deleteTarget,
        onCancel = viewModel::onDeleteCancelled,
        onConfirm = viewModel::onDeleteConfirmed
    )


    StateScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        // 有点击预览时直接组合父楼内容，避免接口返回前只显示整页 Loading。
        isEmpty = uiState.subPosts.isEmpty() && previewPost == null,
        isLoading = uiState.isRefreshing && previewPost == null,
        error = uiState.error,
        onReload = viewModel::onRefresh,
    ) {
        val coroutineScope = rememberCoroutineScope()
        val topAppBarScrollBehavior = if (useStickyHeader) {
            rememberMiuixPinnedScrollBehavior()
        } else {
            rememberMiuixEnterAlwaysScrollBehavior()
        }
        val scrollOrientationConnection = rememberScrollOrientationConnection()

        val onScrollToTopClicked: () -> Unit = {
            coroutineScope.launch { lazyListState.scrollToItem(0) }
            topAppBarScrollBehavior.state.contentOffset = 0f
        }

        // Initialize nullable click listeners:
        val onReplySubPostClickedListener: ((SubPostItemData) -> Unit)? = { item: SubPostItemData ->
            navigator.navigateDebounced(
                Reply(
                    forumId = forumId,
                    forumName = forumName.orEmpty(),
                    threadId = threadId,
                    postId = postId,
                    subPostId = item.id,
                    replyUserId = item.author.id,
                    replyUserName = item.author.nameShow,
                    replyUserPortrait = item.author.portrait,
                )
            )
        }.takeIf { canReply && forumId > 0 }

        val onReplyPostClickedListener: ((PostData) -> Unit)? =  { it: PostData ->
            navigator.navigateDebounced(
                Reply(
                    forumId = forumId,
                    forumName = forumName.orEmpty(),
                    threadId = threadId,
                    postId = postId,
                    replyUserId = it.author.id,
                    replyUserName = it.author.nameShow,
                    replyUserPortrait = it.author.portrait
                )
            )
        }.takeIf { canReply && forumId > 0 }

        val onOpenThreadClickedListener: () -> Unit = {
            openThread(Thread(threadId, forumId, postId = postId))
        }

        // non-nullable, initialize here for convenience
        val onCopyClickedListener: (String) -> Unit = { navigator.navigate(CopyText(it)) }

        // 页面级捕获：必须由**静态**容器录制（见下方 Box）——录在滚动节点上时，
        // band 会采到错帧/被回弹位移截断的内容，表现为“顶栏渐进模糊消失”。
        val barBackdrop = rememberMiuixBarBackdrop()

        MyScaffold(
            topBar = {
                TitleBar(
                    post = uiState.post ?: previewPost,
                    onBack = onNavigateUp,
                    onOpenThread = onOpenThreadClickedListener.takeIf { !isSheet },
                    onScrollToTop = onScrollToTopClicked.takeIf { lazyListState.canScrollBackward && canReply },
                    scrollBehavior = topAppBarScrollBehavior,
                    backdrop = barBackdrop,
                    isContentScrolled = { lazyListState.canScrollBackward },
                ) {
                    if (useStickyHeaderWorkaround) {
                        StickyHeaderOverlay(state = lazyListState) {
                            SubPostsHeader(postNum = uiState.page.postCount)
                        }
                    }
                }
            },
            bottomBar = {
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            },
            floatingActionButton = {
                if (forumName.isNullOrEmpty()) return@MyScaffold
                // Same rule as every other floating button: hide while the list scrolls,
                // show once it settles. The back-to-top variant additionally needs something
                // above to scroll back to.
                val fabVisible by remember {
                    derivedStateOf {
                        if (canReply) {
                            !lazyListState.isScrollInProgress
                        } else {
                            lazyListState.canScrollBackward && !lazyListState.isScrollInProgress
                        }
                    }
                }
                SubpostsFAB(
                    visible = fabVisible,
                    onScrollToTop = onScrollToTopClicked,
                    onReply = {
                        if (uiState.post != null && onReplyPostClickedListener != null) {
                            onReplyPostClickedListener(uiState.post!!)
                        }
                    }.takeIf { canReply }
                )
            },
            backgroundColor = Color.Transparent,
        ) { padding ->
            val contentPadding = padding.fixedTopBarPadding()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // 静态捕获：不透明底色 + 整页录制，顶栏 band 采样这一层。
                    .background(MaterialTheme.colorScheme.surface)
                    .miuixLayerBackdrop(barBackdrop),
            ) {
                SwipeUpLazyLoadColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(scrollOrientationConnection)
                        .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                    state = lazyListState,
                    contentPadding = contentPadding + PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    isLoading = isLoadingMore,
                    onLazyLoad = viewModel::onLoadMore.takeIf { hasMore },
                    bottomIndicator = defaultBottomIndicator,
                ) {
                    val postItem = uiState.post ?: previewPost ?: return@SwipeUpLazyLoadColumn
                    // 父楼 item key 始终稳定，网络数据到达后只更新内容，不重建列表项。
                    item(key = "Post$threadId", contentType = PostContentType) {
                        PostCard(
                            post = postItem,
                            // Search deep links have no parent id yet; retain their old thread-card fallback.
                            sharedCardKey = threadId.takeIf { routePostId <= 0L },
                            sharedUserHeader = false,
                            onUserClick = {
                                navigator.navigateDebounced(UserProfile(postItem.author))
                            },
                            // 真实父楼未返回前不能回复或删除（此时路由 postId 可能还是 0）。
                            onReplyClick = onReplyPostClickedListener.takeIf { uiState.post != null },
                            onMenuCopyClick = onCopyClickedListener,
                            onMenuDeleteClick = viewModel::onDeletePost.takeIf {
                                uiState.post != null && postItem.author.id == myUid
                            } // Check is my Post
                        )
                    }

                    if (uiState.post == null && previewPost != null && uiState.isRefreshing) {
                        item(key = "PreviewLoading", contentType = "PreviewLoading") {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                MiuixLoadingIndicator()
                            }
                        }
                    }

                    // 预览数据没有回复总数，等真实父楼到达后再插入标题，避免先显示一次“0 条回复”。
                    if (uiState.post != null) {
                        if (!useStickyHeader || useStickyHeaderWorkaround) {
                            item(contentType = HeaderContentType) {
                                SubPostsHeader(postNum = uiState.page.postCount)
                            }
                        } else {
                            stickyHeader(contentType = HeaderContentType) {
                                val appbarState = topAppBarScrollBehavior.state
                                val colors = TiebaLiteTheme.topAppBarColors
                                SubPostsHeader(
                                    modifier = Modifier.stickyHeaderBackground(appbarState, colors, lazyListState),
                                    postNum = uiState.page.postCount
                                )
                            }
                        }
                    }

                    items(items = uiState.subPosts, key = { subPost -> subPost.id }) { item ->
                        ListItemCard {
                            SubPostItem(
                                item = item,
                                onUserClick = {
                                    navigator.navigateDebounced(
                                        route = UserProfile(user = it, transitionKey = item.id.toString())
                                    )
                                },
                                onAgree = viewModel::onSubPostLikeClicked,
                                onMenuReplyClick = onReplySubPostClickedListener,
                                onMenuCopyClick = onCopyClickedListener,
                                onMenuReportClick = {
                                    coroutineScope.launch {
                                        TiebaUtil.reportPost(context, navigator, postId = it.id.toString())
                                    }
                                },
                                onMenuDeleteClick = viewModel::onDeleteSubPost.takeIf { item.authorId == myUid } // Check is my SubPost
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TitleBar(
    post: PostData?,
    onBack: () -> Unit,
    onOpenThread: (() -> Unit)? = null,
    onScrollToTop: (() -> Unit)? = null,
    isSheet: Boolean = onOpenThread != null,
    scrollBehavior: ScrollBehavior?,
    backdrop: LayerBackdrop? = null,
    // 列表真实可回滚信号：页面可能一进来就已经滚到回复区（contentOffset 仍为 0），
    // 只靠 offset ramp 时顶栏渐进模糊要等用户滑一下才出现。
    isContentScrolled: (() -> Boolean)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    CenterAlignedTopAppBar(
        title = {
            MiuixText(
                text = if (post != null) {
                    stringResource(id = R.string.title_sub_posts, post.floor)
                } else {
                    stringResource(id = R.string.title_sub_posts_default)
                }
            )
        },
        navigationIcon = {
            GlassTopBarScrollIcon(
                onClick = onBack,
                isContentScrolled = LocalTopBarScrolled.current,
                backdrop = LocalLiquidGlassBackdrop.current,
            ) {
                Icon(
                    imageVector = if (isSheet) AppIcons.Close else AppIcons.ChevronBackward,
                    contentDescription = stringResource(R.string.btn_close),
                    tint = MiuixTheme.colorScheme.onSurface,
                )
            }
        },
        actions = {
            FadedVisibility(visible = onScrollToTop != null) {
                GlassTopBarScrollIcon(
                    onClick = onScrollToTop ?: {},
                    isContentScrolled = LocalTopBarScrolled.current,
                    backdrop = LocalLiquidGlassBackdrop.current,
                ) {
                    Icon(
                        imageVector = AppIcons.PageUp,
                        contentDescription = stringResource(R.string.btn_back_to_top),
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }

            if (onOpenThread != null) {
                GlassTopBarScrollIcon(
                    onClick = onOpenThread,
                    isContentScrolled = LocalTopBarScrolled.current,
                    backdrop = LocalLiquidGlassBackdrop.current,
                ) {
                    Icon(
                        imageVector = AppIcons.OpenWithOtherApp,
                        contentDescription = stringResource(R.string.btn_open_origin_thread),
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        },
        backdrop = backdrop,
        scrollBehavior = scrollBehavior,
        isContentScrolled = isContentScrolled,
        content = content
    )
}

@Composable
private fun SubpostsFAB(
    modifier: Modifier = Modifier,
    visible: Boolean,
    onScrollToTop: () -> Unit,
    onReply: (() -> Unit)?,
) {
    val canReply = onReply != null
    val tip = stringResource(if (canReply) R.string.tip_reply_thread else R.string.btn_back_to_top)
    val icon = if (canReply) AppIcons.Edit else AppIcons.PageUp

    TooltipBox(
        text = tip,
        modifier = modifier,
        positioning = TooltipAnchorPosition.Above,
    ) {
        AnimatedVisibility(
            visible = visible,
            // Same hide/show motion as every floating button: fade plus a short vertical travel.
            enter = fadeIn(animationSpec = GlassMotion.default()) +
                slideInVertically(animationSpec = GlassMotion.default()) { it / 2 },
            exit = fadeOut(animationSpec = GlassMotion.default()) +
                slideOutVertically(animationSpec = GlassMotion.default()) { it / 2 },
        ) {
            GlassFloatingActionButton(
                onClick = if (canReply) onReply else onScrollToTop,
                backdrop = LocalLiquidGlassBackdrop.current,
                size = 60.dp,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tip,
                    tint = MiuixTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun SubPostItem(
    item: SubPostItemData,
    onUserClick: (UserData) -> Unit = {},
    onAgree: (SubPostItemData) -> Unit = {},
    onMenuReplyClick: ((SubPostItemData) -> Unit)?,
    onMenuCopyClick: ((String) -> Unit)? = null,
    onMenuReportClick: (SubPostItemData) -> Unit = {},
    onMenuDeleteClick: ((SubPostItemData) -> Unit)? = null,
) =
    BlockableContent(
        blocked = item.blocked,
        blockedTip = {
            SubPostBlockedTip(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        },
        hideBlockedContent = false,
    )
{
    val context = LocalContext.current

    LongClickMenu(
        indication = null,
        menuContent = {
            if (onMenuReplyClick != null) {
                TextMenuItem(text = stringResource(id = R.string.btn_reply)) {
                    onMenuReplyClick(item)
                }
            }

            if (onMenuCopyClick != null) {
                TextMenuItem(text = stringResource(id = R.string.menu_copy)) {
                    onMenuCopyClick(item.plainText)
                }
            }

            TextMenuItem(text = stringResource(id = R.string.title_report)) {
                onMenuReportClick(item)
            }

            if (onMenuDeleteClick != null) {
                TextMenuItem(text = stringResource(id = R.string.title_delete)) {
                    onMenuDeleteClick(item)
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            SharedTransitionUserHeader(
                author = item.author,
                desc = remember { getRelativeTimeString(context, item.time) },
                extraKey = item.id,
                onClick = { onUserClick(item.author) }
            ) {
                PostLikeButton(like = item.like, onClick = { onAgree(item) })
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 44.dp, top = 8.dp)
            ) {
                PbContentRenderList(item.content!!)
            }
        }
    }
}

@Composable
private fun DeletePostSubPostDialog(
    dialogState: DialogState = rememberDialogState(),
    deleteTarget: Any?, // Post or Subpost
    onCancel: () -> Unit,
    onConfirm: () -> Job
) {
    LaunchedEffect(deleteTarget) {
        if (deleteTarget != null) dialogState.show()
    }

    var deleting by remember { mutableStateOf(false) }

    // 旧弹窗是模态（dismissOnBackPress/dismissOnClickOutside 均 false），onDismissRequest 置空实现。
    GlassDialog(
        show = dialogState.show,
        onDismissRequest = {},
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(R.string.title_delete),
    ) {
        if (deleteTarget == null || deleting) {
            MiuixText(text = stringResource(id = R.string.dialog_content_wait))
        } else {
            val type = if (deleteTarget is PostData) {
                stringResource(R.string.tip_post_floor, deleteTarget.floor)
            } else {
                stringResource(R.string.this_reply)
            }
            MiuixText(text = stringResource(R.string.message_confirm_delete, type))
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

@NonRestartableComposable
@Composable
private fun SubPostsHeader(modifier: Modifier = Modifier, postNum: Int) {
    MiuixText(
        text = stringResource(R.string.title_sub_posts_header, postNum),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        style = MaterialTheme.typography.titleMedium
    )
}

@NonRestartableComposable
@Composable
private fun SubPostBlockedTip(modifier: Modifier = Modifier) {
    BlockTip(modifier = modifier) {
        MiuixText(
            text = stringResource(id = R.string.tip_blocked_sub_post),
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}

@NonRestartableComposable
@Composable
fun PostLikeButton(like: Like, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FavoriteButton(modifier, iconSize = 18.dp, favorite = like.liked, onClick = onClick) {
        if (like.count > 0) {
            MiuixText(
                text = remember(like.count) { like.count.getShortNumString() },
                modifier = Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Preview("PostFavoriteButton")
@Composable
private fun PostAgreeBtnPreview() = TiebaLiteTheme {
    PostLikeButton(like = Like(true, 99999), onClick = {})
}
