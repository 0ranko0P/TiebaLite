package com.huanchengfly.tieba.post.ui.page.thread

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.core.designsystem.theme.BebasFamily
import com.huanchengfly.tieba.post.core.ui.animation.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.core.ui.component.Chip
import com.huanchengfly.tieba.post.core.ui.modifier.clickableNoIndication
import com.huanchengfly.tieba.post.core.ui.modifier.withNonNull
import com.huanchengfly.tieba.post.ui.models.PostData
import com.huanchengfly.tieba.post.ui.models.SubPostItemData
import com.huanchengfly.tieba.post.ui.page.subposts.PostLikeButton
import com.huanchengfly.tieba.post.ui.page.user.sharedUserAvatar
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockTip
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.LongClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MenuScope
import com.huanchengfly.tieba.post.ui.widgets.compose.PbContentText
import com.huanchengfly.tieba.post.ui.widgets.compose.SharedTransitionUserName
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil

/** The column left of a floor that holds its author's avatar, floor number and rule. */
private val Gutter = 46.dp
internal val ThreadAvatarSize = Sizes.Small
internal val FloorBadgePaddingTop = 8.dp

internal val PostContainerPadding = PaddingValues(16.dp)

private val SubPostHorizontalPadding = 12.dp

@Immutable
internal class PostClickListeners(
    val onUserClick: (PostData) -> Unit,
    val onLikeClick: ((PostData) -> Unit)? = null,
    val onReplyClick: ((PostData) -> Unit)? = null,
    val onSubPostReplyClick: ((PostData, SubPostItemData) -> Unit)? = null,
    val onOpenSubPosts: ((PostData, subPostId: Long) -> Unit)? = null,
    val onMenuCopyClick: (String) -> Unit,
    val onMenuFavoriteClick: ((PostData) -> Unit)? = null,
    val onMenuDeleteClick: ((PostData) -> Unit)? = null,
    val onMenuReportClick: ((postId: Long) -> Unit)? = null,
)

private fun PostClickListeners.postMenuItems(
    post: PostData,
    isCollected: Boolean,
): @Composable MenuScope.() -> Unit = {
    if (onReplyClick != null) {
        TextMenuItem(text = R.string.btn_reply, onClick = { onReplyClick(post) })
    }

    TextMenuItem(text = R.string.menu_copy) {
        onMenuCopyClick(if (post.floor == 1) post.title + "\n" + post.plainText else post.plainText)
    }

    if (onMenuReportClick != null) {
        TextMenuItem(text = R.string.title_report, onClick = { onMenuReportClick(post.id) })
    }

    if (onMenuFavoriteClick != null) {
        TextMenuItem(
            text = if (isCollected) R.string.title_collect_on else R.string.title_collect_floor,
            onClick = { onMenuFavoriteClick(post) }
        )
    }
    if (onMenuDeleteClick != null && post.author.id == LocalAccount.current?.uid) {
        TextMenuItem(text = R.string.title_delete, onClick = { onMenuDeleteClick(post) })
    }
}

@Composable
internal fun PostCard(
    post: PostData,
    immersiveMode: Boolean = false,
    isCollected: Boolean = false,
    clickListeners: PostClickListeners,
) {
    val context = LocalContext.current
    val hasPadding = post.floor > 1 && !immersiveMode
    val paddingModifier = if (hasPadding) Modifier.padding(start = ThreadAvatarSize + 8.dp) else Modifier
    val author = post.author

    BlockableContent(
        blocked = post.blocked,
        modifier = Modifier.fillMaxWidth(),
        blockedTip = {
            BlockTip {
                Text(stringResource(id = R.string.tip_blocked_post, post.floor))
            }
        },
        hideBlockedContent = immersiveMode,
    ) {
        LongClickMenu(
            menuContent = remember(post, isCollected) {
                clickListeners.postMenuItems(post, isCollected)
            },
            indication = null,
        ) {
            var floorHeight by remember { mutableIntStateOf(0) }
            Column(
                modifier = Modifier
                    .padding(PostContainerPadding)
                    .onSizeChanged { floorHeight = it.height },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!immersiveMode) {
                    UserHeader(
                        modifier = Modifier,
                        avatar = {
                            FloorBadge(post = post, floorHeight = floorHeight) {
                                clickListeners.onUserClick(post)
                            }
                        },
                        name = {
                            SharedTransitionUserName(
                                name = author.userShowBothName ?: author.nameShow,
                                userLevel = author.levelId,
                                isLz = author.isLz,
                                bawuType = author.bawuType,
                                extraKey = post.id,
                            )
                        },
                        desc = { Text(text = remember { post.getDescText(context) }) },
                    ) {
                        if (post.floor > 1 && clickListeners.onLikeClick != null) {
                            PostLikeButton(like = post.like) {
                                clickListeners.onLikeClick(post)
                            }
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = paddingModifier.fillMaxWidth(),
                ) {
                    if (!post.title.isNullOrEmpty() && post.floor == 1) {
                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 15.sp
                        )
                    }

                    AnimatedVisibility(isCollected) {
                        Chip(
                            text = stringResource(id = R.string.title_collected_floor),
                            invertColor = true,
                            prefixIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }

                    post.contentRenders.fastForEach {
                        it.Render()
                    }

                    if (!post.subPosts.isNullOrEmpty() && !immersiveMode) {
                        SubPostContent(post, clickListeners, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

/**
 * The avatar with the floor number on a tab across its lower edge.
 */
@Composable
private fun FloorBadge(modifier: Modifier = Modifier, post: PostData, floorHeight: Int, onClick: () -> Unit) {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val threadStickyAvatarState = if (post.floor > 1) LocalThreadStickyAvatarState.current else null

    Box(
        modifier = modifier
            .withNonNull(threadStickyAvatarState) {
                Modifier.offsetAvatar(key = post.id, floorHeight)
            }
            .sharedUserAvatar(uid = post.author.id, extraKey = post.id),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Avatar(
            modifier = Modifier
                .size(ThreadAvatarSize)
                .clickableNoIndication(onClick = onClick),
            data = StringUtil.getAvatarUrl(post.author.portrait),
            // It opens the author's profile, so it reads as the author
            contentDescription = post.author.nameShow.ifEmpty { post.author.name },
        )

        // Outside the avatar's clip, so it can be wider than the avatar
        Box(
            modifier = Modifier
                .graphicsLayer {
                    sharedTransitionScope?.run {
                        alpha = if (isTransitionActive) 0f else 1f // Hide on avatar transition
                    }
                    translationY = FloorBadgePaddingTop.toPx()
                }
                .widthIn(max = Gutter)
                .background(MaterialTheme.colorScheme.surface, CircleShape)
                .padding(2.dp)
                .background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape)
                .padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = "${post.floor}L",
                style = TextStyle(
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontFamily = BebasFamily,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                ),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 12.sp, stepSize = 0.5.sp),
            )
        }
    }
}

@Composable
private fun SubPostContent(
    post: PostData,
    clickListeners: PostClickListeners,
    modifier: Modifier = Modifier,
) {
    if (post.subPosts.isNullOrEmpty() || clickListeners.onOpenSubPosts == null) return

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            post.subPosts.fastForEach { item ->
                BlockableContent(
                    blocked = item.blocked,
                    blockedTip = {
                        Text(
                            text = stringResource(id = R.string.tip_blocked_sub_post),
                            modifier = Modifier
                                .padding(horizontal = SubPostHorizontalPadding)
                                .fillMaxWidth(),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    hideBlockedContent = false // filtered in repository
                ) {
                    SubPostItem(
                        subPost = item,
                        modifier = Modifier.padding(horizontal = SubPostHorizontalPadding),
                        onReplyClick = clickListeners.onSubPostReplyClick?.let {
                            { it.invoke(post, item) }
                        },
                        onOpenSubPosts = { subPostId ->
                            clickListeners.onOpenSubPosts(post, subPostId)
                        },
                        onMenuCopyClick = clickListeners.onMenuCopyClick
                    )
                }
            }

            if (post.subPostNumber <= post.subPosts.size) return@Column
            Text(
                text = stringResource(R.string.open_all_sub_posts, post.subPostNumber),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        clickListeners.onOpenSubPosts(post, 0)
                    }
                    .padding(vertical = 2.dp, horizontal = SubPostHorizontalPadding),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun SubPostItem(
    subPost: SubPostItemData,
    modifier: Modifier = Modifier,
    onReplyClick: (() -> Unit)? = null,
    onOpenSubPosts: (Long) -> Unit = {},
    onMenuCopyClick: (String) -> Unit = {},
    onMenuReportClick: ((subPostId: Long) -> Unit)? = null,
) {
    LongClickMenu(
        menuContent = {
            if (onReplyClick != null) {
                TextMenuItem(text = R.string.title_reply, onClick = onReplyClick)
            }
            TextMenuItem(text = R.string.menu_copy) {
                onMenuCopyClick(subPost.plainText)
            }
            if (onMenuReportClick != null) {
                TextMenuItem(text = R.string.title_report) {
                    onMenuReportClick(subPost.id)
                }
            }
        },
        onClick = { onOpenSubPosts(subPost.id) },
    ) {
        PbContentText(
            text = subPost.abstractContent!!,
            modifier = modifier.fillMaxWidth(),
            overflow = TextOverflow.Ellipsis,
            maxLines = 4,
            lineSpacing = 0.4.sp,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
