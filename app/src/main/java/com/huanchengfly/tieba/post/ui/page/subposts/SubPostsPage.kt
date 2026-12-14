package com.huanchengfly.tieba.post.ui.page.subposts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.animateFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.arch.isFullyCollapsed
import com.huanchengfly.tieba.post.arch.isOverlapping
import com.huanchengfly.tieba.post.core.designsystem.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.core.navigation.LocalBackButtonState
import com.huanchengfly.tieba.post.core.navigation.Navigator
import com.huanchengfly.tieba.post.core.ui.animation.FadedVisibility
import com.huanchengfly.tieba.post.core.ui.animation.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.core.ui.component.ActionItem
import com.huanchengfly.tieba.post.core.ui.component.FavoriteButton
import com.huanchengfly.tieba.post.core.ui.component.PlainTooltipBox
import com.huanchengfly.tieba.post.core.ui.context.LocalHabitSettings
import com.huanchengfly.tieba.post.core.ui.layout.AdaptiveThreadContainer
import com.huanchengfly.tieba.post.core.ui.modifier.clickableNoIndication
import com.huanchengfly.tieba.post.core.ui.modifier.withNonNull
import com.huanchengfly.tieba.post.core.ui.util.isPostExitAniRunning
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.PostData
import com.huanchengfly.tieba.post.ui.models.SubPostItemData
import com.huanchengfly.tieba.post.ui.models.UserData
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.Destination.CopyText
import com.huanchengfly.tieba.post.ui.page.Destination.Reply
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsViewModel.Companion.SubPostsVmFactory
import com.huanchengfly.tieba.post.ui.page.thread.PostCard
import com.huanchengfly.tieba.post.ui.page.thread.PostClickListeners
import com.huanchengfly.tieba.post.ui.page.thread.PostContainerPadding
import com.huanchengfly.tieba.post.ui.page.thread.ThreadAvatarSize
import com.huanchengfly.tieba.post.ui.page.thread.ThreadLikeUiEvent
import com.huanchengfly.tieba.post.ui.page.thread.ThreadStickyAvatarState
import com.huanchengfly.tieba.post.ui.page.user.sharedUserAvatar
import com.huanchengfly.tieba.post.ui.utils.rememberScrollOrientationConnection
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.BlurScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.CenterAlignedTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.Dialog
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogNegativeButton
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.SharedTransitionUserName
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.AnyPopDialogProperties
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.DirectionState
import com.huanchengfly.tieba.post.ui.widgets.compose.fixedTopBarPadding
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.DateTimeUtils.getRelativeTimeString
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val PostContentType = 0
// SubpostContentType use Null by default

@Composable
fun SubPostsPage(
    navKey: Destination.SubPosts,
    navigator: Navigator,
    viewModel: SubPostsViewModel = hiltViewModel<SubPostsViewModel, SubPostsVmFactory> { factory ->
        factory.create(navKey)
    },
) {
    val threadId: Long = navKey.threadId
    val isSheet: Boolean = navKey.isSheet
    val animatedContentScope = LocalNavAnimatedContentScope.current
    val context = LocalContext.current
    val useStickyHeader = LocalHabitSettings.current.stickyHeader
    val account = LocalAccount.current
    val myUid = account?.uid
    val canReply = account != null && !LocalHabitSettings.current.hideReply

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoadingMore = uiState.isLoadingMore
    val hasMore = uiState.page.hasMore
    val forumName = uiState.forumName
    val forumId = viewModel.forumId
    val postId = uiState.post?.id ?: navKey.postId

    val lazyListState = rememberLazyListState()
    val threadStickyAvatarState = remember(lazyListState) {
        ThreadStickyAvatarState(lazyListState)
    }

    viewModel.uiEvent.collectUiEventWithLifecycle {
        when (it) {
            is ThreadLikeUiEvent -> toastShort(text = it.toMessage(context))

            is CommonUiEvent.Toast -> toastShort(text = it.message)

            is SubPostsUiEvent.ScrollToSubPosts -> {
                lazyListState.animateScrollToItem(it.index)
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

//    onGlobalEvent<GlobalEvent.ReplySuccess>(
//        filter = { it.threadId == threadId && it.postId == postId }
//    ) { event ->
//        viewModel.send(
//            SubPostsUiIntent.Load(
//                forumId,
//                threadId,
//                postId,
//                subPostId.takeIf { loadFromSubPost } ?: 0L
//            )
//        )
//    }

    StateScreen(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        isEmpty = uiState.subPosts.isEmpty(),
        isLoading = uiState.isRefreshing,
        error = uiState.error,
        onReload = viewModel::onRefresh,
    ) {
        val coroutineScope = rememberCoroutineScope()
        val topAppBarScrollBehavior = if (useStickyHeader) {
            TopAppBarDefaults.pinnedScrollBehavior()
        } else {
            TopAppBarDefaults.enterAlwaysScrollBehavior()
        }
        val scrollOrientationConnection = rememberScrollOrientationConnection()

        val onScrollToTopClicked: () -> Unit = {
            coroutineScope.launch { lazyListState.scrollToItem(0) }
            topAppBarScrollBehavior.state.contentOffset = 0f
        }

        // Initialize nullable click listeners:
        val onReplySubPostClickedListener: ((SubPostItemData) -> Unit)? = { item: SubPostItemData ->
            navigator.navigate(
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
            navigator.navigate(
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
            navigator.navigate(key = Destination.Thread(threadId, forumId, postId = postId))
        }

        // non-nullable, initialize here for convenience
        val onCopyClickedListener: (String) -> Unit = { navigator.navigate(CopyText(it)) }

        BlurScaffold(
            topHazeBlock = {
                blurEnabled = !topAppBarScrollBehavior.isFullyCollapsed &&
                        !animatedContentScope.isPostExitAniRunning &&
                        (lazyListState.canScrollBackward || topAppBarScrollBehavior.isOverlapping)
            },
            topBar = {
                TitleBar(
                    post = uiState.post,
                    postNum = uiState.page.postCount,
                    onBack = navigator::navigateUp,
                    onOpenThread = onOpenThreadClickedListener.takeIf { !isSheet },
                    onScrollToTop = onScrollToTopClicked.takeIf { lazyListState.canScrollBackward && canReply },
                    scrollBehavior = topAppBarScrollBehavior
                )
            },
            bottomBar = {
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            },
            bottomHazeBlock = { blurEnabled = false },
            floatingActionButton = {
                if (forumName.isNullOrEmpty()) return@BlurScaffold
                val fabVisible by remember {
                    computedStateOf {
                        if (canReply) {
                            !lazyListState.canScrollBackward || scrollOrientationConnection.isScrollingForward
                        } else {
                            lazyListState.canScrollBackward && scrollOrientationConnection.isScrollingForward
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

            AdaptiveThreadContainer {
            SwipeUpLazyLoadColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollOrientationConnection)
                    .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                state = lazyListState,
                contentPadding = contentPadding,
                isLoading = isLoadingMore,
                onLazyLoad = viewModel::onLoadMore.takeIf { hasMore },
                bottomIndicator = defaultBottomIndicator,
            ) {
                val postItem = uiState.post ?: return@SwipeUpLazyLoadColumn
                item(key = "Post$postId", contentType = PostContentType) {
                    CompositionLocalProvider(LocalSharedTransitionScope provides null) {
                        Column {
                            PostCard(
                                post = postItem,
                                clickListeners = PostClickListeners(
                                    onUserClick = {
                                        navigator.navigate(Destination.UserProfile(postItem.author))
                                    },
                                    onReplyClick = onReplyPostClickedListener,
                                    onMenuCopyClick = onCopyClickedListener,
                                    onMenuDeleteClick = { _: PostData ->
                                        viewModel.onDeletePost()
                                    }.takeIf { postItem.author.id == myUid } // Check is my Post
                                ),
                            )
                            HorizontalDivider(thickness = 2.dp)
                        }
                    }
                }

                items(items = uiState.subPosts, key = { subPost -> subPost.id }) { item ->
                    SubPostItem(
                        item = item,
                        threadStickyAvatarState = threadStickyAvatarState,
                        onUserClick = { user ->
                            val transitionKey = item.id.toString()
                            navigator.navigate(key = Destination.UserProfile(user, transitionKey))
                        },
                        onAgree = viewModel::onSubPostLikeClicked,
                        onMenuReplyClick = onReplySubPostClickedListener,
                        onMenuCopyClick = onCopyClickedListener,
                        onMenuReportClick = {
                            navigator.navigate(key = Destination.Report(postId = it.id))
                        },
                        onMenuDeleteClick = viewModel::onDeleteSubPost.takeIf { item.authorId == myUid } // Check is my SubPost
                    )
                }
            } } // End of Adaptive Container
        }
    }
}

@Composable
private fun TitleBar(
    post: PostData?,
    postNum: Int,
    onBack: () -> Unit,
    onOpenThread: (() -> Unit)? = null,
    onScrollToTop: (() -> Unit)? = null,
    isSheet: Boolean = onOpenThread != null,
    scrollBehavior: TopAppBarScrollBehavior?,
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (post != null) {
                        stringResource(id = R.string.title_sub_posts, post.floor)
                    } else {
                        stringResource(id = R.string.title_sub_posts_default)
                    }
                )
                if (postNum > 0) {
                    Text(
                        text = stringResource(R.string.title_sub_posts_header, postNum),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        },
        navigationIcon = {
            if (!isSheet && !LocalBackButtonState.current) return@CenterAlignedTopAppBar
            ActionItem(
                icon = if (isSheet) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = R.string.btn_close,
                onClick = onBack
            )
        },
        actions = {
            FadedVisibility(visible = onScrollToTop != null) {
                ActionItem(
                    icon = Icons.Rounded.VerticalAlignTop,
                    contentDescription = R.string.btn_back_to_top,
                    onClick = onScrollToTop ?: {}
                )
            }

            if (onOpenThread != null) {
                ActionItem(
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = R.string.btn_open_origin_thread,
                    onClick = onOpenThread
                )
            }
        },
        scrollBehavior = scrollBehavior,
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
    val icon = if (canReply) Icons.Rounded.Edit else Icons.Rounded.VerticalAlignTop

    PlainTooltipBox(
        modifier = modifier,
        contentDescription = tip,
    ) {
        FloatingActionButton(
            modifier = Modifier.animateFloatingActionButton(visible, alignment = Alignment.Center),
            onClick = if (canReply) onReply else onScrollToTop
        ) {
            Icon(imageVector = icon, contentDescription = tip)
        }
    }
}

@Composable
private fun SubPostItem(
    item: SubPostItemData,
    threadStickyAvatarState: ThreadStickyAvatarState? = null,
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
        var floorHeight by remember { mutableIntStateOf(0) }

        Column(
            modifier = Modifier
                .padding(PostContainerPadding)
                .onSizeChanged { floorHeight = it.height },
        ) {
            val author = item.author
            UserHeader(
                modifier = Modifier.fillMaxWidth(),
                avatar = {
                    Avatar(
                        data = author.avatarUrl,
                        size = ThreadAvatarSize,
                        modifier = Modifier
                            .size(ThreadAvatarSize)
                            .withNonNull(threadStickyAvatarState) {
                                Modifier.offsetSubPostAvatar(key = item.id, floorHeight)
                            }
                            .sharedUserAvatar(uid = author.id, extraKey = item.id)
                            .clickableNoIndication(onClick = { onUserClick(author) })
                    )
                },
                name = {
                    SharedTransitionUserName(
                        name = item.author.userShowBothName ?: item.author.nameShow,
                        userLevel = author.levelId,
                        isLz = author.isLz,
                        bawuType = author.bawuType,
                        extraKey = item.id
                    )
                },
                desc = {
                    Text(text = remember { getRelativeTimeString(context, item.time) })
                },
            ) {
                PostLikeButton(like = item.like, onClick = { onAgree(item) })
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 44.dp, top = 8.dp)
            ) {
                item.content!!.fastForEach { it.Render() }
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

    if (!dialogState.show) return

    var deleting by remember { mutableStateOf(false) }

    Dialog(
        dialogState = dialogState,
        dialogProperties = AnyPopDialogProperties(
            direction = DirectionState.CENTER,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text(text = stringResource(R.string.title_delete)) },
        buttons = {
            AnimatedVisibility(visible = !deleting) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    DialogNegativeButton(text = stringResource(R.string.button_cancel), onClick = onCancel)

                    Button(
                        onClick = {
                            deleting = true
                            onConfirm().invokeOnCompletion {
                                dismiss()
                                deleting = false
                            }
                        },
                        content = { Text(text = stringResource(R.string.button_sure)) }
                    )
                }
            }
        }
    ) {
        if (deleteTarget == null || deleting) {
            Text(text = stringResource(id = R.string.dialog_content_wait))
        } else {
            val type = if (deleteTarget is PostData) {
                stringResource(R.string.tip_post_floor, deleteTarget.floor)
            } else {
                stringResource(R.string.this_reply)
            }
            Text(text = stringResource(R.string.message_confirm_delete, type))
        }
    }
}

@NonRestartableComposable
@Composable
private fun SubPostBlockedTip(modifier: Modifier = Modifier) {
    BlockTip(modifier = modifier) {
        Text(
            text = stringResource(id = R.string.tip_blocked_sub_post),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@NonRestartableComposable
@Composable
fun PostLikeButton(like: Like, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FavoriteButton(modifier, iconSize = 18.dp, favorite = like.liked, onClick = onClick) {
        if (like.count > 0) {
            Text(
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
