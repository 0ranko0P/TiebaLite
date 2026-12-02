package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowWidthCompact

// Dialog 视觉一律用官方 miuix-glass 组件，本文件只保留状态与尺寸常量：
// 弹窗本体 = `top.yukonga.miuix.kmp.glass.GlassDialog`，动作按钮 = `GlassDialogButton`。
// 旧的 AnyPopDialog / BaseDialog / Dialog / ConfirmDialog / PromptDialog 家族已删除，
// 调用点直接组合官方组件（动画、材质、大小屏呈现、返回手势全是库内置契约）。

// Miuix DialogDefaults.insideMargin（24.dp）
val DefaultDialogContentPadding: Dp = 24.dp

// Miuix DialogDefaults.outsideMargin（12.dp）
val DefaultDialogMargin: Dp = 12.dp

val dialogAdaptiveFraction: Float
    @ReadOnlyComposable @Composable get() = if (isWindowWidthCompact()) 0.95f else 0.6f

@Composable
fun rememberDialogState(): DialogState {
    return rememberSaveable(saver = DialogState.Saver) {
        DialogState()
    }
}

@Stable
class DialogState private constructor(
    show: Boolean
) {
    constructor() : this(show = false)

    var show by mutableStateOf(show)

    fun show() {
        show = true
    }

    companion object {
        val Saver: Saver<DialogState, *> = listSaver(
            save = {
                listOf<Any>(
                    it.show,
                )
            },
            restore = {
                DialogState(
                    show = it[0] as Boolean
                )
            }
        )
    }
}
