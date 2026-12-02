package com.huanchengfly.tieba.post.ui.page.search.thread

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.api.models.SearchThreadBean.ForumInfo
import com.huanchengfly.tieba.post.arch.collectCommonUiEventWithLifecycle
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.models.search.SearchThreadInfo
import com.huanchengfly.tieba.post.ui.page.Destination.Forum
import com.huanchengfly.tieba.post.ui.page.Destination.Thread
import com.huanchengfly.tieba.post.ui.page.Destination.UserProfile
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.toPreviewThreadItem
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPrefetchCache
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPreviewCache
import com.huanchengfly.tieba.post.ui.widgets.compose.ListItemCard
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.SearchThreadItem
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadStaggeredGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator
import com.huanchengfly.tieba.post.ui.common.threadExpansionSource

@Composable
fun SearchThreadPage(
    modifier: Modifier = Modifier,
    keyword: String,
    @SearchThreadSortType threadSortType: Int = SearchThreadSortType.NEWEST,
    contentPadding: PaddingValues,
    gridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    viewModel: SearchThreadViewModel = hiltViewModel(),
) {

    LaunchedEffect(keyword) {
        viewModel.onKeywordChanged(keyword)
    }

    LaunchedEffect(threadSortType) {
        viewModel.onSortTypeChanged(sortType = threadSortType)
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
        val navigator = currentAppNavigator
        val openThread = LocalThreadOpener.current

        val threadClickListener: (SearchThreadInfo) -> Unit = { item ->
            val route = Thread(threadId = item.tid)
            // 点击即提供首楼和首屏数据，详情首帧才能立即接住搜索卡的共享边界。
            ThreadPreviewCache.put(item.toPreviewThreadItem())
            ThreadPrefetchCache.prefetch(route)
            openThread(route)
        }
        val forumClickListener: (ForumInfo, String) -> Unit = { forum, transitionKey ->
            navigator.navigateDebounced(Forum(forum.forumName, forum.avatar, transitionKey))
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = viewModel::onRefresh,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isLoadingMore = uiState.isLoadingMore
            val onLazyLoad: () -> Unit = {
                if (uiState.hasMore && !uiState.isLoadingMore) viewModel.onLoadMore()
            }

            SwipeUpLazyLoadStaggeredGrid(
                modifier = modifier.fillMaxSize(),
                state = gridState,
                columns = StaggeredGridCells.Adaptive(320.dp),
                contentPadding = contentPadding + PaddingValues(horizontal = 16.dp),
                verticalItemSpacing = 16.dp,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                isLoading = isLoadingMore,
                onLoad = onLazyLoad,
                onLazyLoad = onLazyLoad.takeIf { uiState.hasMore },
                bottomIndicator = {
                    LoadMoreIndicator(noMore = !uiState.hasMore, onThreshold = it)
                }
            ) {
                itemsIndexed(uiState.data, key = { _, it -> it.lazyListKey }) { _, item ->
                    // The app's own Card is only a padded Column with no surface, so the search
                    // results rendered flat. Wrapping it in ListItemCard gives them the same Miuix
                    // surface, corner radius and spacing as the feed cards.
                    ListItemCard(modifier = Modifier.threadExpansionSource(Thread(threadId = item.tid))) {
                        SearchThreadItem(
                            item = item,
                            onClick = threadClickListener,
                            onValidUserClick = {
                                val transitionKey = item.lazyListKey.toString()
                                navigator.navigateDebounced(UserProfile(user = item.author, transitionKey))
                            },
                            onForumClick = forumClickListener
                        )
                    }
                }
            }
        }
    }
}
