package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 官方 miuix-glass `GlassSegmentedTabRow`（动态页同款：轨道 + 滑动选中胶囊），滑轨不铺满
 * 整行：按最长标签实测宽度收短、居中，空间不够时才撑到可用宽度。
 *
 * 一律使用 glass 组件，不再回退 miuix-ui 的平面 TabRow：`backdrop == null`（API<33 或
 * 采样层不可用）时组件自身按 miuix 方式退化为实色胶囊 + 阴影，轨道与滑动动画保持。
 */
@Composable
fun AppSegmentedTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    // expand=false：不铺满父宽、按内容收短（用于行内右侧对齐的局部切换条，如吧内搜索
    // 的 全部/只看主题贴）。默认 true 保持既有调用点的整行居中形态。
    expand: Boolean = true,
    // 一行放不下时的短标签（例如「回复我的」→「回复」）：给定时先按完整标签量一次宽度，
    // 超出可用宽度才换短的，宽屏仍然显示完整文案。
    compactTabs: List<String>? = null,
) {
    // GlassSegmentedTabRow 的 backdrop 是非空参数：调用方没有可用采样层（例如列表项内部，
    // 采样包含自己的层会让 RenderNode 自引用并栈溢出）时，用一个只有 surface 底色的静态层
    // 兜底——不含任何内容（不 drawContent），因此永不产生自引用；表面呈实色玻璃胶囊，
    // 轨道、滑动选中胶囊与描边/阴影动画都保留。
    val surfaceColor = MiuixTheme.colorScheme.surface
    val solidBackdrop = rememberLayerBackdrop {
        drawRect(surfaceColor)
    }

    val measurer = rememberTextMeasurer()
    val textStyle = MiuixTheme.textStyles.subtitle
    val density = LocalDensity.current

    fun hugWidthOf(labels: List<String>): Dp {
        if (labels.isEmpty()) return 0.dp
        val maxLabel = labels.maxOf { measurer.measure(it, style = textStyle, maxLines = 1).size.width }
        val slot = maxLabel + with(density) {
            (GlassSegmentedTabRowDefaults.TabPaddingHorizontal * 2).roundToPx()
        }
        val total = slot * labels.size + with(density) {
            (GlassSegmentedTabRowDefaults.TabGap * (labels.size - 1).coerceAtLeast(0) +
                GlassSegmentedTabRowDefaults.TrackPadding * 2).roundToPx()
        }
        return with(density) { total.toDp() }
    }

    BoxWithConstraints(
        modifier = if (expand) modifier.fillMaxWidth() else modifier,
        contentAlignment = Alignment.Center,
    ) {
        // Tab 是等分的：完整标签量出来的总宽超过可用宽度时，每个槽位都会窄到放不下文字，
        // 表现为「回复…」。这里退到短标签，保证一行显示完整。
        val room = maxWidth
        val labels = remember(tabs, compactTabs, room, textStyle, density) {
            val short = compactTabs?.takeIf { it.size == tabs.size }
            if (short != null && hugWidthOf(tabs) > room) short else tabs
        }
        val hugWidth = remember(labels, textStyle, density) { hugWidthOf(labels) }

        GlassSegmentedTabRow(
            tabs = labels,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = backdrop ?: solidBackdrop,
            surfaceAlpha = 1f,
            // 高度走 miuix 默认（GlassSegmentedTabRowDefaults.Height = 40dp）
            modifier = Modifier.widthIn(max = hugWidth),
        )
    }
}