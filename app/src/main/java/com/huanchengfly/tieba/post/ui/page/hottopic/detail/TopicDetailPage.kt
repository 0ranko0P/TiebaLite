package com.huanchengfly.tieba.post.ui.page.hottopic.detail

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.transformations
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.TopicInfoBean
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.components.coil.BlurTransformation
import com.huanchengfly.tieba.post.components.imageProcessor.ImageProcessor
import com.huanchengfly.tieba.post.components.imageProcessor.RenderEffectImageProcessor
import com.huanchengfly.tieba.post.components.imageProcessor.RenderScriptImageProcessor
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.theme.isTranslucent
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.common.threadExpansionSource
import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixScaffoldBackdrop
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.hottopic.detail.TopicDetailViewModel.Companion.feedId
import com.huanchengfly.tieba.post.ui.page.main.explore.ConsumeThreadPageResult
import com.huanchengfly.tieba.post.ui.page.main.explore.createThreadClickListeners
import com.huanchengfly.tieba.post.ui.page.main.explore.hot.TopicTag
import com.huanchengfly.tieba.post.ui.page.thread.ThreadLikeUiEvent
import com.huanchengfly.tieba.post.ui.utils.rememberScrollOrientationConnection
import com.huanchengfly.tieba.post.ui.widgets.compose.BlockableContent
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.DefaultBackToTopFAB
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadStaggeredGrid
import com.huanchengfly.tieba.post.ui.widgets.compose.ThreadBlockedTip
import com.huanchengfly.tieba.post.ui.widgets.compose.defaultBottomIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TopicDetailPage(
    navigator: AppNavigator,
    viewModel: TopicDetailViewModel,
) {
    val gridState = rememberLazyStaggeredGridState()
    val coroutineScope = rememberCoroutineScope()
    val isWideWindow = LocalWindowAdaptiveInfo.current.windowSizeClass
        .isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    viewModel.uiEvent.collectUiEventWithLifecycle {
        when (it) {
            is TopicDetailUiEvent.RefreshSuccess -> coroutineScope.launch {
                gridState.scrollToItem(0, 0)
            }

            is ThreadLikeUiEvent -> toastShort(it.toMessage(context = this))

            is CommonUiEvent.ToastError -> toastShort(R.string.toast_exception, it.message)
        }
    }

    ConsumeThreadPageResult<Destination.HotTopicDetail>(navigator, viewModel::onThreadResult)

    // The Miuix bar is fixed and owns only navigation + progressive material. The artwork and
    // topic identity live in the scrolling list, exactly like the reference page; neither the
    // thumbnail nor the description can leak into the pinned bar.
    val scrollBehavior = MiuixScrollBehavior()
    val scrollOrientationConnection = rememberScrollOrientationConnection()

    val openThread = LocalThreadOpener.current
    val threadClickListeners = remember(navigator, openThread) {
        createThreadClickListeners(
            onNavigate = navigator::navigateDebounced,
            onOpenThread = openThread,
        )
    }

    val hideBlockedContent by viewModel.hideBlockedContent.collectAsStateWithLifecycle()
    val topicInfo = uiState.topicInfo

    MyScaffold(
        topBar = {
            val barBackdrop = rememberMiuixScaffoldBackdrop()
            GlassTopAppBar(
                title = "",
                expandable = false,
                isContentScrolled = gridState.canScrollBackward,
                progressiveBlur = true,
                backdrop = barBackdrop,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    GlassIconButton(onClick = navigator::navigateUp) {
                        Icon(
                            imageVector = AppIcons.ChevronBackward,
                            contentDescription = stringResource(id = R.string.button_back),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            val fabVisible by remember {
                derivedStateOf { gridState.canScrollBackward && !gridState.isScrollInProgress }
            }
            DefaultBackToTopFAB(visible = fabVisible) {
                coroutineScope.launch {
                    gridState.animateScrollToItem(0)
                    scrollBehavior.state.contentOffset = 0f
                }
            }
        },
    ) { contentPadding ->
        StateScreen(
            modifier = Modifier.fillMaxSize(),
            isEmpty = uiState.isEmpty,
            isLoading = uiState.isRefreshing && uiState.isEmpty,
            error = uiState.error,
            onReload = viewModel::onRefresh,
            screenPadding = contentPadding,
        ) {
            val layoutDirection = LocalLayoutDirection.current
            // The header starts at the window top so its artwork also sits behind the transparent
            // status bar and GlassTopAppBar. Its foreground applies the bar inset separately.
            val feedPadding = PaddingValues(
                top = 0.dp,
                bottom = contentPadding.calculateBottomPadding(),
                start = contentPadding.calculateStartPadding(layoutDirection),
                end = contentPadding.calculateEndPadding(layoutDirection),
            )
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = viewModel::onRefresh,
                contentPadding = contentPadding,
            ) {
                Container(
                    fluid = isWideWindow,
                    modifier = Modifier
                        .nestedScroll(connection = scrollOrientationConnection)
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                ) {
                    ProvideNavigator(navigator) {
                        SwipeUpLazyLoadStaggeredGrid(
                            modifier = Modifier.fillMaxSize(),
                            state = gridState,
                            columns = StaggeredGridCells.Adaptive(320.dp),
                            contentPadding = feedPadding,
                            verticalItemSpacing = 16.dp,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            isLoading = uiState.isLoadingMore,
                            onLazyLoad = viewModel::onLoadMore.takeIf { uiState.hasMore },
                            bottomIndicator = defaultBottomIndicator,
                        ) {
                            item(key = "topic-header", span = StaggeredGridItemSpan.FullLine) {
                                TopicHeader(
                                    topicName = viewModel.topicName,
                                    topicInfo = topicInfo,
                                    topPadding = contentPadding.calculateTopPadding(),
                                )
                            }

                            itemsIndexed(
                                items = uiState.threads,
                                key = { _, item -> item.feedId },
                            ) { _, item ->
                                BlockableContent(
                                    blocked = item.blocked,
                                    blockedTip = { ThreadBlockedTip() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    hideBlockedContent = hideBlockedContent
                                ) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .threadExpansionSource(item)
                                            .threadExpansionSource(item, scrollToReply = true)
                                    ) {
                                        FeedCard(
                                            thread = item,
                                            onClick = threadClickListeners.onClicked,
                                            onLike = viewModel::onThreadLikeClicked,
                                            onClickReply = threadClickListeners.onReplyClicked,
                                            onClickUser = threadClickListeners.onAuthorClicked,
                                            onClickForum = threadClickListeners.onForumClicked,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val TopicHeaderImageSize = 104.dp

@Composable
private fun TopicHeader(
    topicName: String,
    topicInfo: TopicInfoBean?,
    topPadding: Dp,
) {
    val artworkUrl = topicInfo?.topicImage.orEmpty()
    val showArtwork = artworkUrl.isNotEmpty() && !TiebaLiteTheme.colorScheme.isTranslucent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.surface)
    ) {
        if (showArtwork) {
            TopicHeaderBackground(
                imageUrl = artworkUrl,
                modifier = Modifier.matchParentSize(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = topPadding + 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (showArtwork) {
                    TopicHeaderAvatar(
                        imageUrl = artworkUrl,
                        modifier = Modifier.size(TopicHeaderImageSize),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = topicInfo?.topicName ?: topicName,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    topicInfo?.let { info ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TopicTag(isHot = false)
                                Text(
                                    text = stringResource(id = R.string.topic_index, info.idxNum),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            Text(
                                text = stringResource(
                                    id = R.string.hot_num,
                                    info.discussNum.getShortNumString(),
                                ),
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            if (topicInfo?.topicDesc?.isNotEmpty() == true) {
                Text(
                    text = topicInfo.topicDesc,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** Blur is baked into the Coil result, avoiding live RenderEffect edges and black banding. */
@Composable
private fun TopicHeaderBackground(
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val imageProcessor = remember<ImageProcessor>(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            RenderEffectImageProcessor()
        } else {
            RenderScriptImageProcessor(context.applicationContext)
        }
    }
    DisposableEffect(imageProcessor) {
        onDispose(imageProcessor::cleanup)
    }
    val blurredRequest = remember(context, imageUrl, imageProcessor) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(false)
            .transformations(BlurTransformation(imageProcessor, radius = 12f))
            .build()
    }
    val surfaceColor = MiuixTheme.colorScheme.surface

    Box(modifier = modifier) {
        AsyncImage(
            model = blurredRequest,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to surfaceColor.copy(alpha = 0.10f),
                        0.58f to surfaceColor.copy(alpha = 0.30f),
                        1f to surfaceColor,
                    )
                )
        )
    }
}

@Composable
private fun TopicHeaderAvatar(
    imageUrl: String,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = imageUrl,
        contentDescription = null,
        modifier = modifier.squircleClip(SquircleCornerRadius.Medium),
        contentScale = ContentScale.Crop,
    )
}
