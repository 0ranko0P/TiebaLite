@file:Suppress("NOTHING_TO_INLINE")

package com.huanchengfly.tieba.post.ui.page

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.common.LocalAppNavigator

/**
 * 分栏关闭时，帖子页的结果是写在右侧宿主的返回栈上的；转交给左侧页面后用它通知
 * 列表重新消费一次（列表在分栏期间一直组合着，不会自己重新进入组合）。
 */
object ThreadResultSignal {
    var version by mutableIntStateOf(0)
        private set

    fun notifyChanged() {
        version++
    }
}

/** Provides [navigator] to this subtree; pages resolve it via `currentAppNavigator`. */
@NonSkippableComposable
@Composable
fun ProvideNavigator(
    navigator: AppNavigator,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalAppNavigator provides navigator, content = content)
}
