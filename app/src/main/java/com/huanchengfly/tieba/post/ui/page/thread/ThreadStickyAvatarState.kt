package com.huanchengfly.tieba.post.ui.page.thread

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.util.fastFirstOrNull

internal val LocalThreadStickyAvatarState = staticCompositionLocalOf<ThreadStickyAvatarState?> { null }

@Stable
internal class ThreadStickyAvatarState(
    val listState: LazyListState,
) {
    var stickyHeaderHeight by mutableIntStateOf(0)
        private set

    fun Modifier.measureStickyHeader(): Modifier = this.onSizeChanged {
        if (it.height > 0) {
            stickyHeaderHeight = it.height
        }
    }

    fun Modifier.offsetAvatar(
        key: Any,
        floorHeight: Int
    ): Modifier = this.graphicsLayer {
        if (floorHeight <= 0) return@graphicsLayer

        val info = listState.layoutInfo.visibleItemsInfo.fastFirstOrNull { it.key == key }
        if (info != null) {
            val room = floorHeight - size.height - FloorBadgePaddingTop.toPx().coerceAtLeast(0f)
            translationY = (stickyHeaderHeight - info.offset.toFloat()).coerceIn(0f, room)
        }
    }

    fun Modifier.offsetSubPostAvatar(
        key: Any,
        floorHeight: Int
    ): Modifier = this.graphicsLayer {
        if (floorHeight <= 0) return@graphicsLayer

        val info = listState.layoutInfo.visibleItemsInfo.fastFirstOrNull { it.key == key }
        if (info != null) {
            val room = floorHeight - size.height.coerceAtLeast(0f)
            translationY = (-info.offset).toFloat().coerceIn(0f, room)
        }
    }
}
