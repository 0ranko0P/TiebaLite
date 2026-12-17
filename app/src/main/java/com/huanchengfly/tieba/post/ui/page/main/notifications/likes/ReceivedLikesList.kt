package com.huanchengfly.tieba.post.ui.page.main.notifications.likes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.LoadStatus
import com.huanchengfly.tieba.post.arch.PagerState
import com.huanchengfly.tieba.post.core.ui.modifier.clickableNoIndication
import com.huanchengfly.tieba.post.core.ui.modifier.onCase
import com.huanchengfly.tieba.post.ui.models.message.Like
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BasicPbContentText
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.cardBottomDivider
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.DateTimeUtils

/** The likes on the user's posts, one row per post and day. */
@Composable
fun ReceivedLikesListPage(
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues.Zero,
    onNavigate: (NavKey) -> Unit,
    viewModel: ReceivedLikesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReceivedLikesList(
        modifier = modifier,
        listState = listState,
        list = state,
        contentPadding = contentPadding,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onOpen = { like ->
            if (like.inPost) {
                onNavigate(Destination.SubPosts(threadId = like.threadId, subPostId = like.postId, isSheet = true))
            } else {
                onNavigate(Destination.Thread(threadId = like.threadId, postId = like.postId, scrollToReply = true))
            }
        },
        onOpenUser = { onNavigate(Destination.UserProfile(uid = it)) },
    )
}

@Composable
private fun ReceivedLikesList(
    listState: LazyListState,
    list: PagerState<LikeGroup>,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onOpen: (Like) -> Unit,
    onOpenUser: (Long) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val refreshing = list.refresh == LoadStatus.Loading
    val error = (list.refresh as? LoadStatus.Error)?.error

    StateScreen(
        modifier = modifier,
        isEmpty = list.items.isEmpty(),
        isLoading = refreshing,
        error = error,
        onReload = onRefresh,
    ) {
        Container {
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = onRefresh,
                contentPadding = contentPadding,
            ) {
                SwipeUpLazyLoadColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = contentPadding + PaddingValues(vertical = 4.dp),
                    state = listState,
                    isLoading = refreshing,
                    onLazyLoad = onLoadMore.takeIf { list.hasMore && list.append == LoadStatus.Idle },
                    bottomIndicator = defaultBottomIndicator,
                ) {
                    itemsIndexed(items = list.items, key = { _, group -> group.key }) { index, group ->
                        LikeRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onCase(index < list.items.lastIndex) {
                                    cardBottomDivider(color = DividerDefaults.color)
                                },
                            group = group,
                            onOpen = onOpen,
                            onOpenUser = onOpenUser
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LikeRow(
    modifier: Modifier = Modifier,
    group: LikeGroup,
    onOpen: (Like) -> Unit,
    onOpenUser: (Long) -> Unit,
) {
    val context = LocalContext.current
    val like = group.latest
    val colors = MaterialTheme.colorScheme
    val time = remember { DateTimeUtils.getRelativeTimeString(context, like.time) }

    Column(
        modifier = modifier
            .then(if (like.deleted) Modifier.alpha(0.55f) else Modifier.clickable { onOpen(like) })
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        UserHeader(
            avatar = {
                LikerAvatars(
                    modifier = Modifier.clickableNoIndication(onClick = { onOpenUser(like.liker.id) }),
                    group = group
                )
            },
            name = { Text(text = like.liker.nameShow) },
            desc = {
                Text(
                    text = if (group.likers.size > 1) {
                        pluralStringResource(id = R.plurals.text_likes_me, count = group.likers.size, group.likers.size, time)
                    } else {
                        stringResource(id = R.string.text_liked_one, time)
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = colors.onSurfaceVariant,
                )
            },
        )
        // What was liked, in the grey block replies quote in
        BasicPbContentText(
            text = remember {
                when {
                    like.deleted -> AnnotatedString(context.getString(R.string.text_liked_deleted))
                    like.content.isNullOrEmpty() -> AnnotatedString(like.threadTitle)
                    else -> like.content
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.secondaryContainer, MaterialTheme.shapes.medium)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            color = colors.onSecondaryContainer,
            fontSize = 14.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** One avatar, or for several likers the newest two, one over the other's corner. */
@Composable
private fun LikerAvatars(modifier: Modifier = Modifier, group: LikeGroup) {
    val likers = group.likers
    if (likers.size == 1) {
        Avatar(data = likers[0].avatarUrl, size = Sizes.Small, contentDescription = null)
        return
    }
    val small = 26.dp
    Box(modifier = modifier.size(Sizes.Small)) {
        Avatar(
            data = likers[1].avatarUrl,
            size = small,
            contentDescription = null,
            modifier = Modifier.padding(start = Sizes.Small - small, top = Sizes.Small - small),
        )
        Avatar(
            data = likers[0].avatarUrl,
            size = small,
            contentDescription = null,
            modifier = Modifier.border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
        )
    }
}