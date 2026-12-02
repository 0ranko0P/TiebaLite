package com.huanchengfly.tieba.post.ui.common.windowsizeclass

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import androidx.window.layout.WindowMetricsCalculator
import androidx.window.layout.adapter.computeWindowSizeClass
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo

@Composable
fun calculateWindowSizeClass(activity: Activity): WindowSizeClass {
    // Observe view configuration changes and recalculate the size class on each change. We can't
    // use Activity#onConfigurationChanged as this will sometimes fail to be called on different
    // API levels, hence why this function needs to be @Composable so we can observe the
    // ComposeView's configuration changes.
    LocalConfiguration.current
    val metrics = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity)
    return WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(metrics)
}

/**
 * Whether the current *window* is wider than tall.
 *
 * Derived from the window's container size rather than [android.content.res.Configuration] so
 * split-screen, freeform and desktop windows report their own aspect instead of the display's
 * orientation (the display orientation no longer describes the app window on Android 15+).
 */
@ReadOnlyComposable
@Composable
fun isWindowLandscape(): Boolean {
    val size = LocalWindowInfo.current.containerSize
    return size.width > size.height
}

@ReadOnlyComposable
@Composable
fun isWindowWidthCompact(): Boolean {
    val windowSize = LocalWindowAdaptiveInfo.current.windowSizeClass
    return !windowSize.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)
}

@ReadOnlyComposable
@Composable
fun isWindowHeightCompact(): Boolean {
    val windowSize = LocalWindowAdaptiveInfo.current.windowSizeClass
    return !windowSize.isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND)
}

@ReadOnlyComposable
@Composable
fun isLooseWindowWidth(): Boolean = LocalWindowAdaptiveInfo.current.windowSizeClass.isLooseWindowWidth()

fun WindowSizeClass.isLooseWindowWidth(): Boolean {
    return !isHeightAtLeastBreakpoint(HEIGHT_DP_MEDIUM_LOWER_BOUND) ||
            isWidthAtLeastBreakpoint(WIDTH_DP_EXPANDED_LOWER_BOUND)
}
