package com.huanchengfly.tieba.post.ui.page.forum

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.FrsTabInfo
import com.huanchengfly.tieba.post.arch.unsafeLazy
import com.huanchengfly.tieba.post.ui.models.settings.ForumSortType
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.Options
import kotlin.math.abs
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults

const val TAB_FORUM_LATEST = 0
const val TAB_FORUM_GOOD = 1

val TabSortTypes: Options<Int> by unsafeLazy {
    persistentMapOf(
        ForumSortType.BY_REPLY to R.string.title_sort_by_reply,
        ForumSortType.BY_SEND to R.string.title_sort_by_send
    )
}

@Composable
fun ForumTab(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    tabs: List<FrsTabInfo>,
    backdrop: Backdrop? = null,
) {
    val currentPage = pagerState.currentPage
    val coroutineScope = rememberCoroutineScope()

    val onSelect: (Int) -> Unit = { index ->
        if (index != currentPage) {
            coroutineScope.launch {
                if (abs(currentPage - index) > 1) {
                    pagerState.scrollToPage(index)
                } else {
                    pagerState.animateScrollToPage(index)
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // 与动态页同款：GlassSegmentedTabRow 整条玻璃滑轨 + 滑动胶囊指示器，34dp 高、
        // 垂直 6dp 内边距；AGSL 不可用的设备回退官方 miuix-ui TabRow 平面形态。
        // 等宽滑轨自身不滚动：tab 多时按"最小槽宽"摊开总宽横向滚动，文字多的 tab
        // 不被挤没。排序按钮已上移到顶栏 actions。
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) {
            val tabScrollState = rememberScrollState()
            val minSlotWidth = 96.dp
            val naturalWidth = tabs.size * minSlotWidth +
                GlassSegmentedTabRowDefaults.TabGap * (tabs.size - 1).coerceAtLeast(0)
            val rowWidth = if (naturalWidth > maxWidth) naturalWidth else maxWidth

            // 选中 tab 不在可视区时自动滚入（滚到该槽的中心）。
            val density = LocalDensity.current
            LaunchedEffect(currentPage, rowWidth, maxWidth) {
                if (rowWidth > maxWidth && tabs.isNotEmpty()) {
                    val slot = (rowWidth - GlassSegmentedTabRowDefaults.TabGap * (tabs.size - 1)) / tabs.size
                    val target = ((currentPage + 0.5f) * slot - maxWidth / 2)
                        .coerceIn(0.dp, rowWidth - maxWidth)
                    tabScrollState.animateScrollTo(with(density) { target.roundToPx() })
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    // 横滑视口右缘默认方切：用滑轨同半径胶囊 clip，右端保持圆帽。
                    .clip(GlassSegmentedTabRowDefaults.shape(GlassSegmentedTabRowDefaults.Height))
                    .horizontalScroll(tabScrollState),
            ) {
                val rowModifier = Modifier.width(rowWidth)
                if (backdrop != null) {
                    GlassSegmentedTabRow(
                        tabs = tabs.map { it.tabName },
                        selectedIndex = currentPage,
                        onSelect = onSelect,
                        backdrop = backdrop,
                        surfaceAlpha = 1f,
                        // 高度走 miuix 默认（GlassSegmentedTabRowDefaults.Height = 40dp）
                        modifier = rowModifier,
                    )
                } else {
                    TabRow(
                        tabs = tabs.map { it.tabName },
                        selectedTabIndex = currentPage,
                        onTabSelected = onSelect,
                        modifier = rowModifier,
                    )
                }
            }
        }
    }
}
