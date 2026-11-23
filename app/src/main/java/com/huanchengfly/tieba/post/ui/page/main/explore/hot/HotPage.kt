package com.huanchengfly.tieba.post.ui.page.main.explore.hot

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.MacrobenchmarkConstant
import com.huanchengfly.tieba.post.MacrobenchmarkConstant.testColumn
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectCommonUiEventWithLifecycle
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.core.designsystem.icon.TbIcons
import com.huanchengfly.tieba.post.core.designsystem.theme.BebasFamily
import com.huanchengfly.tieba.post.core.designsystem.theme.OrangeA700
import com.huanchengfly.tieba.post.core.designsystem.theme.RedA700
import com.huanchengfly.tieba.post.core.designsystem.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.core.designsystem.theme.YellowA700
import com.huanchengfly.tieba.post.core.ui.ProvideContentColor
import com.huanchengfly.tieba.post.core.ui.component.Chip
import com.huanchengfly.tieba.post.core.ui.component.FeedGridItemSpacing
import com.huanchengfly.tieba.post.core.ui.component.FeedLazyVerticalStaggeredGrid
import com.huanchengfly.tieba.post.core.ui.component.defaultGridCells
import com.huanchengfly.tieba.post.core.ui.component.isList
import com.huanchengfly.tieba.post.core.ui.component.singleLineItem
import com.huanchengfly.tieba.post.core.ui.layout.isWindowWidthCompact
import com.huanchengfly.tieba.post.core.ui.modifier.clickableNoIndication
import com.huanchengfly.tieba.post.core.ui.modifier.onCase
import com.huanchengfly.tieba.post.core.ui.modifier.onNotNull
import com.huanchengfly.tieba.post.ui.models.explore.HotTab
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.main.explore.LaunchedFabStateEffect
import com.huanchengfly.tieba.post.ui.page.main.explore.ThreadClickListeners
import com.huanchengfly.tieba.post.ui.page.main.explore.exploreFeedItemModifier
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCardPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.itemsIndexed
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.trace

private enum class HotType {
    TopicHeader, TopicList, ThreadTabs, Thread, PlaceHolder
}

@Composable
fun HotPage(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    gridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    threadClickListeners: ThreadClickListeners,
    onHideFab: (Boolean) -> Unit,
    onNavigateHotTopic: (Destination.HotTopicDetail) -> Unit,
    viewModel: HotViewModel = hiltViewModel()
) {
    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = HotUiState::isRefreshing,
        initial = true
    )

    val error by viewModel.uiState.collectPartialAsState(
        prop1 = HotUiState::error,
        initial = null
    )
    val isError = error != null

    viewModel.uiEvent.collectCommonUiEventWithLifecycle()

    LaunchedFabStateEffect(gridState, onHideFab, isRefreshing, isError)

    StateScreen(
        isLoading = isRefreshing,
        error = error,
        onReload = viewModel::onRefresh,
        screenPadding = contentPadding
    ) {
        val gridColumns = defaultGridCells()
        val useCardLayout = !gridColumns.isList
        PullToRefreshBox(
            modifier = Modifier.onCase(useCardLayout) {
                padding(horizontal = FeedGridItemSpacing)
            },
            isRefreshing = isRefreshing,
            onRefresh = viewModel::onRefresh,
            contentPadding = contentPadding
        ) {
            val colorScheme = MaterialTheme.colorScheme
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val topicList = uiState.topics
            val threadList = uiState.threads
            val itemPlacementSpec = if (useCardLayout) {
                MaterialTheme.motionScheme.slowSpatialSpec<IntOffset>()
            } else {
                null
            }
            val itemModifier = Modifier.exploreFeedItemModifier(useCardLayout)

            FeedLazyVerticalStaggeredGrid(
                columns = defaultGridCells(),
                state = gridState,
                modifier = modifier.fillMaxSize().testColumn(),
                contentPadding = contentPadding,
                verticalItemSpacing = Dp.Hairline
            ) {
                if (topicList.isNotEmpty()) {
                    singleLineItem(key = HotType.TopicHeader, contentType = HotType.TopicHeader) {
                        Text(
                            text = stringResource(id = R.string.hot_topic_rank),
                            modifier = Modifier.padding(
                                if (useCardLayout) {
                                    PaddingValues(top = 4.dp, bottom = 12.dp)
                                } else {
                                    PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                                }
                            ),
                            style = MaterialTheme.typography.titleSmallEmphasized
                        )
                    }

                    singleLineItem(key = HotType.TopicList, contentType = HotType.TopicList) {
                        VerticalGrid(
                            column = 2,
                            modifier = itemModifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            itemsIndexed(items = topicList) { index, (topicId, topicName, topicTag) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .padding(vertical = 8.dp)
                                        .clickable {
                                            onNavigateHotTopic(Destination.HotTopicDetail(topicId, topicName))
                                        }
                                ) {
                                    Text(
                                        text = (index + 1).toString(),
                                        fontWeight = FontWeight.Bold,
                                        color = when (index) {
                                            0 -> RedA700
                                            1 -> OrangeA700
                                            2 -> YellowA700
                                            else -> colorScheme.onSurfaceVariant
                                        },
                                        fontFamily = BebasFamily,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                    Text(
                                        text = topicName,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    when (topicTag) {
                                        2 -> TopicTag(isHot = true)

                                        1 -> TopicTag(isHot = false)

                                        // else ->
                                    }
                                }
                            }
                            item {
                                ProvideContentColor(color = colorScheme.secondary) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickableNoIndication(onClick = threadClickListeners.onNavigateHotTopicList)
                                            .padding(bottom = 8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.tip_more_topic),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = TbIcons.KeyboardArrowRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.tabs.isNotEmpty()) {
                    singleLineItem(key = HotType.ThreadTabs, contentType = HotType.ThreadTabs) {
                        Column(
                            modifier = Modifier.padding(
                                if (useCardLayout) {
                                    PaddingValues(top = FeedGridItemSpacing, bottom = 8.dp)
                                } else {
                                    PaddingValues(start = 16.dp, top = FeedGridItemSpacing, end = 16.dp, bottom = 4.dp)
                                }
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ThreadTabs(uiState.tabs, uiState.selectedTab, viewModel::onTabSelected)
                            Text(
                                text = stringResource(id = R.string.hot_thread_rank_rule),
                                color = colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                if (threadList.isNullOrEmpty()) {
                    items(12, contentType = { HotType.PlaceHolder }) {
                        FeedCardPlaceholder()
                    }
                    return@FeedLazyVerticalStaggeredGrid
                }

                itemsIndexed(
                    items = threadList,
                    key = { _, thread -> thread.id },
                    contentType = { _,_ -> HotType.Thread }
                ) { index, thread ->
                    trace(MacrobenchmarkConstant.TRACE_FEED_CARD) {
                        FeedCard(
                            modifier = Modifier
                                .onCase(useCardLayout) {
                                    padding(bottom = FeedGridItemSpacing)
                                }
                                .onNotNull(itemPlacementSpec) {
                                    animateItem(fadeInSpec = null, placementSpec = it, fadeOutSpec = null)
                                }
                                .then(itemModifier),
                            thread = thread,
                            onClick = threadClickListeners.onClicked,
                            onLike = viewModel::onThreadLikeClicked,
                            onClickReply = threadClickListeners.onReplyClicked,
                            onClickUser = threadClickListeners.onAuthorClicked,
                            onClickForum = threadClickListeners.onForumClicked,
                            onClickOriginThread = threadClickListeners.onOriginThreadClicked,
                        ) {
                            HotRankText(rank = index + 1, hotNum = thread.hotNum)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopicTag(modifier: Modifier = Modifier, isHot: Boolean) {
    Text(
        text = stringResource(id = if (isHot) R.string.topic_tag_hot else R.string.topic_tag_new),
        fontSize = 10.sp,
        color = Color.White,
        modifier = modifier
            .background(
                color = if (isHot) RedA700 else OrangeA700,
                shape = MaterialTheme.shapes.extraSmall
            )
            .padding(vertical = 2.dp, horizontal = 4.dp)
    )
}

@Composable
private fun ThreadTabs(
    tabs: List<HotTab>,
    selected: HotTab,
    onTabSelected: (HotTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isWindowWidthCompact()) {
            Arrangement.SpaceBetween
        } else {
            Arrangement.spacedBy(16.dp)
        },
    ) {
        items(items = tabs, key = { it.tabCode }) {
            Chip(
                // Default TAB has empty name, get name from resource
                text = it.name.ifEmpty { stringResource(id = R.string.tab_all_hot_thread) },
                invertColor = selected.tabCode == it.tabCode,
                onClick = { onTabSelected(it) }
            )
        }
    }
}

@Composable
private fun HotRankText(
    modifier: Modifier = Modifier,
    rank: Int,
    hotNum: Int
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val color = when (rank) {
            1 -> RedA700
            2 -> OrangeA700
            3 -> YellowA700
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Text(
            text = rank.toString(),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = stringResource(id = R.string.hot_num, hotNum.getShortNumString()),
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}

@Preview("HotRankText")
@Composable
private fun HotRankTextPreview() = TiebaLiteTheme {
    Surface {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            HotRankText(rank = 1, hotNum = 21000)
            HotRankText(rank = 2, hotNum = 19000)
            HotRankText(rank = 3, hotNum = 15000)
            HotRankText(rank = 4, hotNum = 12000)
        }
    }
}
