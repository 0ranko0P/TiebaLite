package com.huanchengfly.tieba.post.ui.page.main.explore.hot

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.MacrobenchmarkConstant
import com.huanchengfly.tieba.post.MacrobenchmarkConstant.testColumn
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectCommonUiEventWithLifecycle
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.theme.OrangeA700
import com.huanchengfly.tieba.post.theme.RedA700
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.theme.YellowA700
import com.huanchengfly.tieba.post.ui.ForumAvatarSharedBoundsKey
import com.huanchengfly.tieba.post.ui.ForumTitleSharedBoundsKey
import com.huanchengfly.tieba.post.ui.common.localSharedBounds
import com.huanchengfly.tieba.post.ui.common.theme.compose.BebasFamily
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.common.threadExpansionSource
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.models.explore.ForumMeasure
import com.huanchengfly.tieba.post.ui.models.explore.RankedForum
import com.huanchengfly.tieba.post.ui.models.explore.ThreadMeasure
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.main.explore.ConsumeThreadPageResult
import com.huanchengfly.tieba.post.ui.page.main.explore.LaunchedFabStateEffect
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.main.explore.createThreadClickListeners
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import top.yukonga.miuix.kmp.glass.GlassTabRow
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.squircle.squircleBackground
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.states.MiuixLoadingIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.ProvideContentColor
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.trace
import com.huanchengfly.tieba.post.ui.common.AppNavigator

private enum class HotType {
    TopicHeader, TopicList, ThreadTabs, ThreadListTip, Thread, PlaceHolder, ForumHeader, Forum
}

@Composable
fun HotPage(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
    navigator: AppNavigator,
    onHideFab: (Boolean) -> Unit,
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

    LaunchedFabStateEffect(listState, onHideFab, isRefreshing, isError)

    val openThread = LocalThreadOpener.current
    val threadClickListeners = remember(navigator, openThread) {
        createThreadClickListeners(
            onNavigate = navigator::navigateDebounced,
            onOpenThread = openThread,
        )
    }

    ConsumeThreadPageResult<Destination.Main>(navigator, viewModel::onThreadResult)

    StateScreen(
        isLoading = isRefreshing,
        error = error,
        onReload = viewModel::onRefresh,
        screenPadding = contentPadding
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::onRefresh,
            contentPadding = contentPadding
        ) {
            val colorScheme = MaterialTheme.colorScheme
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val topicList = uiState.topics
            val threadList = uiState.threads

            LazyColumn(
                modifier = modifier.fillMaxSize().overScrollVertical().testColumn(),
                state = listState,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (topicList.isNotEmpty()) {
                    // One Miuix card for the whole 话题榜 block, sized like the feed cards below (the
                    // list's contentPadding already supplies the 16dp gutter, so no extra horizontal
                    // padding here). The divider that used to close this section is gone: the card
                    // boundary separates the two groups on its own.
                    item(key = HotType.TopicHeader, contentType = HotType.TopicHeader) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, top = 12.dp, end = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Chip(text = stringResource(id = R.string.hot_topic_rank))
                                Spacer(modifier = Modifier.weight(1f))
                                ProvideContentColor(color = colorScheme.secondary) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .clickableNoIndication(onClick = threadClickListeners.onNavigateHotTopicList)
                                            .padding(vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.tip_more_topic),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = AppIcons.ChevronForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                topicList.take(5).forEachIndexed { index, (topicId, topicName, topicTag) ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                navigator.navigateDebounced(Destination.HotTopicDetail(topicId, topicName))
                                            }
                                            .padding(vertical = 8.dp)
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
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = HotType.ThreadTabs, contentType = HotType.ThreadTabs) {
                    // 独立胶囊 tabrow 直接铺在列表里，不再包卡片框（列表自带 16dp 边距与 12dp 间距）。
                    MeasureChips(
                        labels = ThreadMeasure.entries.map { stringResource(it.labelRes) },
                        selectedIndex = ThreadMeasure.entries.indexOf(uiState.threadMeasure),
                        onSelect = { viewModel.onThreadMeasureSelected(ThreadMeasure.entries[it]) },
                    )
                }

                if (threadList == null) {
                    // One centred ring instead of four shimmer cards (see ForumThreadsPlaceholder).
                    item(contentType = { HotType.PlaceHolder }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            MiuixLoadingIndicator()
                        }
                    }
                } else {
                    itemsIndexed(
                        items = threadList,
                        key = { _, ranked -> ranked.thread.id },
                        contentType = { _, _ -> HotType.Thread }
                    ) { _, ranked ->
                        trace(MacrobenchmarkConstant.TRACE_FEED_CARD) {
                            // One Miuix group card per feed item, no divider lines between them
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .threadExpansionSource(ranked.thread)
                                    .threadExpansionSource(ranked.thread, scrollToReply = true)
                            ) {
                                FeedCard(
                                    thread = ranked.thread,
                                    onClick = threadClickListeners.onClicked,
                                    onLike = { viewModel.onThreadLikeClicked(ranked) },
                                    onClickReply = threadClickListeners.onReplyClicked,
                                    onClickUser = threadClickListeners.onAuthorClicked,
                                    onClickForum = threadClickListeners.onForumClicked,
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        HotRankText(rank = ranked.rank, hotNum = ranked.thread.hotNum)
                                        if (ranked.reason.isNotEmpty()) {
                                            Text(
                                                text = ranked.reason,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 贴吧日榜（Oolong forumbang 同款）
                item(key = HotType.ForumHeader, contentType = HotType.ForumHeader) {
                    MeasureChips(
                        labels = ForumMeasure.entries.map { stringResource(it.labelRes) },
                        selectedIndex = ForumMeasure.entries.indexOf(uiState.forumMeasure),
                        onSelect = { viewModel.onForumMeasureSelected(ForumMeasure.entries[it]) },
                    )
                }

                val forumList = uiState.forums
                if (forumList == null) {
                    item(contentType = { HotType.PlaceHolder }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            MiuixLoadingIndicator()
                        }
                    }
                } else {
                    itemsIndexed(
                        items = forumList,
                        key = { _, forum -> forum.id },
                        contentType = { _, _ -> HotType.Forum }
                    ) { _, forum ->
                        ForumRankRow(
                            forum = forum,
                            onFollow = viewModel::onFollowForum,
                            onClick = {
                                navigator.navigateDebounced(Destination.Forum(forum.name, forum.avatar))
                            },
                        )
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
            .squircleBackground(
                if (isHot) RedA700 else OrangeA700,
                SquircleCornerRadius.ExtraSmall
            )
            .padding(vertical = 2.dp, horizontal = 4.dp)
    )
}

@Composable
private fun MeasureChips(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 官方 GlassTabRow：每个 tab 独立胶囊（miuix uitest「Sound / Haptics」同款），
    // 选中项主色填充，无游标动画；backdrop=null 用静息填充（平色胶囊）。
    GlassTabRow(
        tabs = labels,
        selectedIndex = selectedIndex,
        onSelect = onSelect,
        backdrop = null,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun ForumRankRow(
    forum: RankedForum,
    onFollow: (RankedForum) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = forum.rank.toString(),
                fontWeight = FontWeight.Bold,
                fontFamily = BebasFamily,
                color = when (forum.rank) {
                    1 -> RedA700
                    2 -> OrangeA700
                    3 -> YellowA700
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            // 与首页吧列表、ForumPage 顶栏使用同一组 key；路由的 transitionKey 也是 null。
            Avatar(
                data = forum.avatar,
                size = Sizes.Small,
                modifier = Modifier.localSharedBounds(
                    key = ForumAvatarSharedBoundsKey(forum.name, null)
                ),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = forum.name,
                    modifier = Modifier.localSharedBounds(
                        key = ForumTitleSharedBoundsKey(forum.name, null)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(id = R.string.hot_member_count, forum.members) +
                        (if (forum.reason.isNotEmpty()) " · ${forum.reason}" else ""),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = { onFollow(forum) },
                colors = if (forum.liked) {
                    ButtonDefaults.buttonColors()
                } else {
                    ButtonDefaults.buttonColorsPrimary()
                },
            ) {
                Text(
                    text = stringResource(id = if (forum.liked) R.string.text_followed else R.string.button_follow),
                    color = if (forum.liked) {
                        MiuixTheme.colorScheme.onSecondaryVariant
                    } else {
                        MiuixTheme.colorScheme.onPrimary
                    },
                    style = MiuixTheme.textStyles.button,
                )
            }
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
