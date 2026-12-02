package com.huanchengfly.tieba.post.ui.page.search.user

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectCommonUiEventWithLifecycle
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.ui.models.search.SearchUser
import com.huanchengfly.tieba.post.ui.page.Destination.UserProfile
import com.huanchengfly.tieba.post.ui.page.user.sharedUserAvatar
import com.huanchengfly.tieba.post.ui.page.user.sharedUserNickname
import com.huanchengfly.tieba.post.ui.page.user.sharedUsername
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.widgets.compose.ListItemCard
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource

@Composable
fun SearchUserPage(
    modifier: Modifier = Modifier,
    keyword: String,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
    viewModel: SearchUserViewModel = hiltViewModel(),
) {

    LaunchedEffect(keyword) {
        viewModel.onKeywordChanged(keyword)
    }

    viewModel.uiEvent.collectCommonUiEventWithLifecycle()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StateScreen(
        isEmpty = uiState.isEmpty,
        // 刷新只驱动 PullToRefresh 指示器；仅"还没有任何结果的首载"才占满 loading 屏，
        // 否则刷新已有结果时会整屏清掉（Miuix PullToRefresh：刷新期间保留内容）
        isLoading = uiState.isRefreshing && uiState.isEmpty,
        error = uiState.error,
        onReload = viewModel::onRefresh,
        screenPadding = contentPadding,
    ) {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = viewModel::onRefresh,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            val navigator = currentAppNavigator
            val headerContentType = Integer.MAX_VALUE

            val onUserClickedListener: (SearchUser) -> Unit = { user ->
                val transitionKey = user.id.toString()
                val route = user.run { UserProfile(id, avatar, nickname, username, transitionKey) }
                navigator.navigateDebounced(route)
            }

            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val exactMatchUser = uiState.exactMatch
            val fuzzyMatchUsers = uiState.fuzzyMatch

            MyLazyColumn(
                modifier = modifier.fillMaxSize(),
                state = listState,
                // Same gutters and card rhythm as the feed / forum thread / history lists.
                contentPadding = contentPadding + PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (exactMatchUser != null) {
                    item(key = "ExactMatchHeader", contentType = headerContentType) {
                        Chip(
                            text = stringResource(id = R.string.title_exact_match),
                            modifier = Modifier.padding(vertical = 8.dp),
                            invertColor = true
                        )
                    }

                    item(key = exactMatchUser.id) {
                        ListItemCard(
                            modifier = Modifier.navTransitionSource(
                                route = exactMatchUser.run {
                                    UserProfile(id, avatar, nickname, username, id.toString())
                                },
                                cornerRadius = Sizes.CornerRadius,
                                sourceKey = "search-user-exact-${exactMatchUser.id}",
                            )
                        ) {
                            SearchUserItem(user = exactMatchUser, onClick = onUserClickedListener)
                        }
                    }
                }

                if (fuzzyMatchUsers.isNotEmpty()) {
                    item(key = "FuzzyMatchHeader", contentType = headerContentType) {
                        Chip(
                            text = stringResource(id = R.string.title_fuzzy_match_user),
                            // 水平内边距交给列表的 contentPadding gutter，与上方分区标题和卡片左边线对齐
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                    items(fuzzyMatchUsers, key = { it.id }) {
                        ListItemCard(
                            modifier = Modifier.navTransitionSource(
                                route = it.run { UserProfile(id, avatar, nickname, username, id.toString()) },
                                cornerRadius = Sizes.CornerRadius,
                                sourceKey = "search-user-${it.id}",
                            )
                        ) {
                            SearchUserItem(user = it, onClick = onUserClickedListener)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchUserItem(user: SearchUser, onClick: (SearchUser) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(user) }
            .semantics(mergeDescendants = true) {
                role = Role.DropdownList
                contentDescription = user.nickname
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val extraKey = user.id
        Avatar(
            modifier = Modifier.sharedUserAvatar(uid = user.id, extraKey = extraKey),
            data = user.avatar,
            size = Sizes.Medium
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = user.nickname,
                    modifier = Modifier.sharedUserNickname(user.nickname, extraKey = extraKey),
                    style = MaterialTheme.typography.titleMedium
                )

                if (!user.username.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = remember { "(${user.username})" },
                        modifier = Modifier.sharedUsername(user.username, extraKey = extraKey),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            if (!user.intro.isNullOrEmpty()) {
                Text(
                    text = user.intro,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}