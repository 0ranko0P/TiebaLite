package com.huanchengfly.tieba.post.ui.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.window.core.layout.WindowSizeClass
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo

/**
 * 打开帖子：宽屏进右侧分栏宿主，窄屏沿用根导航的整页跳转。
 *
 * 所有帖子入口（帖子流、搜索、消息、历史、收藏、吧内、话题、帖内原帖卡）都经过这里，
 * 否则分栏只对一部分入口生效。
 */
val LocalThreadOpener = staticCompositionLocalOf<(Destination.Thread) -> Unit> {
    { error("No thread opener is available") }
}

/**
 * 分栏右栏单独测量的窗口尺寸类。右栏只有半个窗口宽，按真实窗口判断会误用宽屏布局
 * （例如帖子页会在半栏里再切一次左右双栏）。不在分栏里时为 null。
 */
val LocalPaneWindowSizeClass = staticCompositionLocalOf<WindowSizeClass?> { null }

/** 当前可见容器对应的尺寸类：分栏里取右栏的，其余取窗口的。 */
@ReadOnlyComposable
@Composable
fun currentWindowSizeClass(): WindowSizeClass =
    LocalPaneWindowSizeClass.current ?: LocalWindowAdaptiveInfo.current.windowSizeClass
