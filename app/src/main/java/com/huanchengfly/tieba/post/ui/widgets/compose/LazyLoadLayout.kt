package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animate
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollSource.Companion.UserInput
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.ui.widgets.compose.states.MiuixLoadingIndicator
import com.huanchengfly.tieba.post.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.pow

/**
 * Offset the indicator of [SwipeUpLazyLoadColumn]
 *
 * @param bottomPadding Bottom content padding of [SwipeUpLazyLoadColumn]
 * */
private fun Modifier.indicatorOffset(bottomPadding: Dp, connection: SwipeUpRefreshScrollConnection): Modifier =
    this then Modifier.graphicsLayer {
        // Check is visible (Use 4px instead of 0px for list overscroll effect)
        if (connection.position <= -4f) {
            translationY = size.height - (bottomPadding.value * density) + connection.position
            alpha = if (connection.isRefreshing) {
                1.0f
            } else {
                // Set minimum visibility when animating alpha
                FastOutLinearInEasing.transform((connection.progress + 0.2f).coerceIn(0f, 1.0f))
            }
        } else {
            translationY = size.height + connection.position
            alpha = 0f
        }
    }

private const val LoadMoreContentType = "LoadMore"

/**
 * LazyColumn with swipe-up-to-refresh behaviour
 *
 * @param   onLoad Called when user performed a swipe up refresh, set Null to disable this behaviour
 * @param   onLazyLoad Called when the colum scrolls on end
 *
 * @see SwipeUpRefreshScrollConnection
 * @see [LazyListState.canScrollForward]
 * */
@Composable
fun SwipeUpLazyLoadColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    onOverscrollOffsetChanged: ((Float) -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues.Zero,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    isLoading: Boolean,
    onLoad: (() -> Unit)? = null,
    onLazyLoad: (() -> Unit)? = null,
    bottomIndicator: @Composable BoxScope.(onThreshold: Boolean) -> Unit,
    items: LazyListScope.() -> Unit
) {
    val refreshState = rememberSwipeUpRefreshConnection(isLoading, onLoad)

    Box(
        modifier = Modifier.clipToBounds().nestedScroll(refreshState) then modifier
    ) {
        LazyColumn(
            modifier = Modifier
                .matchParentSize()
                // miuix 规范（官方 pageScrollModifiers 同款）：超出边界时的弹簧位移与回弹；
                // 可选回调把阻尼位移交给顶栏，驱动 GlassTopAppBar 的渐进模糊与玻璃材质。
                .overScrollVertical(onOffsetChanged = onOverscrollOffsetChanged)
                .graphicsLayer {
                    this.translationY = refreshState.position
                },
            state = state,
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
        ) {
            items()

            if (onLazyLoad != null) {
                item(key = LoadMoreContentType, contentType = LoadMoreContentType) {
                    // Was Material3's LoadingIndicator (the M3 Expressive blob). Miuix's ring
                    // replaces it; the visibility observer that fires onLazyLoad stays as-is.
                    Box(
                        modifier = Modifier
                            .onVisibilityChanged(minDurationMs = 300) { visible ->
                                if (visible && !isLoading && state.layoutInfo.visibleItemsInfo.size > 1) onLazyLoad()
                            }
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MiuixLoadingIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        OneTimeMeasurer(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { size ->
            Box(
                modifier = Modifier
                    .indicatorOffset(
                        bottomPadding = contentPadding.calculateBottomPadding(),
                        connection = refreshState
                    ),
                contentAlignment = Alignment.Center
            ) {
                val onThreshold by remember { derivedStateOf { refreshState.progress >= 1.0f } }
                // Loading feedback itself lives in the list item above (the Miuix ring), so this
                // overlay only carries the pull/hint state — one indicator at a time.
                if (!isLoading) {
                    bottomIndicator(onThreshold)
                }
            }

            LaunchedEffect(size) { // set indicator's height as threshold
                if (size == null) return@LaunchedEffect
                refreshState.setThreshold(size.height.toFloat())
            }
        }
    }
}

/**
 * Staggered-grid counterpart of [SwipeUpLazyLoadColumn]: same swipe-up refresh and bottom
 * indicator, but items flow into [columns] columns of independent height. With
 * [StaggeredGridCells.Adaptive] a phone in portrait stays single-column, while landscape and
 * tablet windows automatically get a waterfall.
 */
@Composable
fun SwipeUpLazyLoadStaggeredGrid(
    modifier: Modifier = Modifier,
    state: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    columns: StaggeredGridCells = StaggeredGridCells.Adaptive(320.dp),
    contentPadding: PaddingValues = PaddingValues.Zero,
    verticalItemSpacing: Dp = 16.dp,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(16.dp),
    isLoading: Boolean,
    onLoad: (() -> Unit)? = null,
    onLazyLoad: (() -> Unit)? = null,
    bottomIndicator: @Composable BoxScope.(onThreshold: Boolean) -> Unit,
    items: LazyStaggeredGridScope.() -> Unit
) {
    val refreshState = rememberSwipeUpRefreshConnection(isLoading, onLoad)

    Box(
        modifier = Modifier.clipToBounds().nestedScroll(refreshState) then modifier
    ) {
        LazyVerticalStaggeredGrid(
            columns = columns,
            modifier = Modifier
                .matchParentSize()
                .overScrollVertical()
                .graphicsLayer {
                    this.translationY = refreshState.position
                },
            state = state,
            contentPadding = contentPadding,
            verticalItemSpacing = verticalItemSpacing,
            horizontalArrangement = horizontalArrangement,
        ) {
            items()

            if (onLazyLoad != null) {
                item(
                    key = LoadMoreContentType,
                    contentType = LoadMoreContentType,
                    span = StaggeredGridItemSpan.FullLine,
                ) {
                    Box(
                        modifier = Modifier
                            .onVisibilityChanged(minDurationMs = 300) { visible ->
                                if (visible && !isLoading && state.layoutInfo.visibleItemsInfo.size > 1) onLazyLoad()
                            }
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        MiuixLoadingIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        OneTimeMeasurer(
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { size ->
            Box(
                modifier = Modifier
                    .indicatorOffset(
                        bottomPadding = contentPadding.calculateBottomPadding(),
                        connection = refreshState
                    ),
                contentAlignment = Alignment.Center
            ) {
                val onThreshold by remember { derivedStateOf { refreshState.progress >= 1.0f } }
                if (!isLoading) {
                    bottomIndicator(onThreshold)
                }
            }

            LaunchedEffect(size) { // set indicator's height as threshold
                if (size == null) return@LaunchedEffect
                refreshState.setThreshold(size.height.toFloat())
            }
        }
    }
}

private class SwipeUpRefreshScrollConnection(
    private val scope: CoroutineScope,
    threshold: Float,
    private var onRefresh: (() -> Unit)?
) : NestedScrollConnection {

    private var _refreshing = false
    private var _offset by mutableFloatStateOf(0f)
    private var _threshold by mutableFloatStateOf(threshold)

    private var _position by mutableFloatStateOf(0f)
    private val adjustedDistancePulled by derivedStateOf { _offset * 0.5f }

    val threshold: Float get() = _threshold
    val position: Float get() = _position
    val isRefreshing: Boolean get() = _refreshing

    /**
     * A float representing how far the user has pulled as a percentage of the [threshold].
     *
     * If the component has not been pulled at all, progress is zero. If the pull has reached
     * halfway to the threshold, progress is 0.5f. A value greater than 1 indicates that pull has
     * gone beyond the refreshThreshold - e.g. a value of 2f indicates that the user has pulled to
     * two times the refreshThreshold.
     */
    val progress: Float get() = abs(adjustedDistancePulled / threshold)

    private val mutatorMutex = MutatorMutex()

    fun setThreshold(threshold: Float) {
        _threshold = -threshold
    }

    fun setOnRefreshListener(onRefresh: (() -> Unit)?) {
        this.onRefresh = onRefresh
    }

    fun setRefreshing(refreshing: Boolean) {
        _refreshing = refreshing
        if (!refreshing && position < 0f) {
            animateIndicatorTo(0f)
        }
    }

    private fun animateIndicatorTo(offset: Float) = scope.launch {
        mutatorMutex.mutate {
            animate(initialValue = _position, targetValue = offset) { value, _ ->
                _position = value
            }
        }
    }

    private fun onSwipe(delta: Float): Float {
        val newOffset = (_offset + delta).coerceAtMost(0f)
        val dragConsumed = newOffset - _offset
        _offset = newOffset
        _position = calculateIndicatorPosition()
        return dragConsumed
    }

    private fun onRelease(velocity: Float): Float {
        if (adjustedDistancePulled < threshold) {
            if (!_refreshing && onRefresh != null) {
                onRefresh?.invoke()
                animateIndicatorTo(threshold)
            } else {
                animateIndicatorTo(0f)
            }
        } else {
            animateIndicatorTo(0f)
        }

        val consumed = when {
            // We are flinging without having dragged the pull refresh (for example a fling inside
            // a list) - don't consume
            _offset == 0f -> 0f
            // If the velocity is negative, the fling is upwards, and we don't want to prevent
            // the list from scrolling
            velocity < 0f -> 0f
            // We are showing the indicator, and the fling is downwards - consume everything
            else -> velocity
        }
        _offset = 0f
        return consumed
    }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset = when {
        source == UserInput && available.y > 0 -> Offset(0f, onSwipe(available.y)) // Swiping up
        else -> Offset.Zero
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset = when {
        source == UserInput && available.y < 0 -> Offset(0f, onSwipe(available.y)) // Pulling down
        else -> Offset.Zero
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        return Velocity(0f, onRelease(available.y))
    }

    private fun calculateIndicatorPosition(): Float = when {
        // If drag hasn't gone past the threshold, the position is the adjustedDistancePulled.
        adjustedDistancePulled >= threshold -> adjustedDistancePulled
        else -> {
            // How far beyond the threshold pull has gone, as a percentage of the threshold.
            val overshootPercent = progress - 1.0f
            // Limit the overshoot to 200%. Linear between 0 and 200.
            val linearTension = overshootPercent.coerceIn(0f, 2f)
            // Non-linear tension. Increases with linearTension, but at a decreasing rate.
            val tensionPercent = linearTension - linearTension.pow(2) / 4
            // The additional offset beyond the threshold.
            val extraOffset = threshold * tensionPercent
            threshold + extraOffset
        }
    }
}

@Composable
private fun rememberSwipeUpRefreshConnection(
    refreshing: Boolean,
    onRefresh: (() -> Unit)?,
    refreshThreshold: Dp = 80.dp
): SwipeUpRefreshScrollConnection {
    require(refreshThreshold > 0.dp) { "The refresh trigger must be greater than zero!" }

    val scope = rememberCoroutineScope()
    val thresholdPx: Float

    with(LocalDensity.current) {
        thresholdPx = refreshThreshold.toPx()
    }
    val state = remember(scope) {
        SwipeUpRefreshScrollConnection(scope, thresholdPx, onRefresh)
    }

    SideEffect {
        state.setThreshold(thresholdPx)
        state.setRefreshing(refreshing)
        state.setOnRefreshListener(onRefresh)
    }

    return state
}

@NonRestartableComposable
@Composable
private fun TextIndicator(
    modifier: Modifier = Modifier,
    indicatorText: String,
    loading: Boolean = false,
) {
    // MIUI 底部加载样式：发丝分割线 + Miuix 环形指示器 + 辅助文字。
    // 旧的「两条 2dp 粗线夹文字」换成了 Miuix 环；`loading` 时环必现（原来加载中什么都不显示）。
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f))

        if (loading) {
            MiuixLoadingIndicator(modifier = Modifier.size(24.dp))
        }

        Text(
            text = indicatorText,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onBackgroundVariant
        )

        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
fun LoadMoreIndicator(
    modifier: Modifier = Modifier,
    noMore: Boolean,
    onThreshold: Boolean,
) {
    TextIndicator(
        modifier = modifier.fillMaxWidth(),
        loading = !noMore,
        indicatorText = stringResource(
            id = when {
                onThreshold -> R.string.release_to_load
                noMore -> R.string.tip_load_end
                else -> R.string.pull_to_load
            }
        )
    )
}

val defaultBottomIndicator: @Composable BoxScope.(onThreshold: Boolean) -> Unit = { _ ->
    TextIndicator(
        modifier = Modifier.fillMaxWidth(),
        indicatorText = stringResource(R.string.tip_load_end)
    )
}
