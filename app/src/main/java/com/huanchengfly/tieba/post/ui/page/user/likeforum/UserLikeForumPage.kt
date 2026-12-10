package com.huanchengfly.tieba.post.ui.page.user.likeforum

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.arch.LoadStatus
import com.huanchengfly.tieba.post.core.network.exception.TiebaNotLoggedInException
import com.huanchengfly.tieba.post.ui.models.user.UserLikeForum
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.user.likeforum.UserLikeForumViewModel.Companion.UserLikeForumVmFactory
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.ErrorScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen

@Composable
fun UserLikeForumPage(
    uid: Long,
    fluid: Boolean = false,
    lazyListState: LazyListState = rememberLazyListState(),
    onNavigate: (navKey: Destination) -> Unit = {},
    viewModel: UserLikeForumViewModel = hiltViewModel<UserLikeForumViewModel, UserLikeForumVmFactory>(
        key = uid.toString(),
        creationCallback = { it.create(uid) }
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing = state.refresh == LoadStatus.Loading
    val error = (state.refresh as? LoadStatus.Error)?.error

    StateScreen(
        isEmpty = state.items.isEmpty(),
        isLoading = isRefreshing,
        isError = error != null,
        onReload = viewModel::refresh,
        errorScreen = {
            error?.let { ErrorScreen(it, showReload = it !is TiebaNotLoggedInException) }
        },
        screenPadding = PaddingValues.Zero,
    ) {
        Container(fluid = fluid) {
            SwipeUpLazyLoadColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                isLoading = isRefreshing,
                onLazyLoad = viewModel::loadMore.takeIf { state.hasMore },
                bottomIndicator = defaultBottomIndicator,
            ) {
                items(items = state.items, key = { it.id }) { forum ->
                    UserLikeForumItem(Modifier.fillMaxWidth(), item = forum) {
                        onNavigate(Destination.Forum(forumName = forum.name))
                    }
                }
            }
        }
    }
}

@Composable
private fun UserLikeForumItem(
    modifier: Modifier = Modifier,
    item: UserLikeForum,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Avatar(
            data = item.avatar,
            size = Sizes.Medium,
            contentDescription = item.name
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = item.name, style = MaterialTheme.typography.titleMedium)
            if (item.slogan != null) {
                Text(
                    text = item.slogan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}