package com.huanchengfly.tieba.post.ui.common.theme.compose

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Secondary (right) mouse-button press, consumed on the Initial pass so Compose's clickable
 * handlers never see it: a right-click opens a context menu instead of also running the click.
 */
fun Modifier.onSecondaryClick(
    enabled: Boolean = true,
    onClick: (Offset) -> Unit,
): Modifier = if (!enabled) {
    this
} else {
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                    val change = event.changes.firstOrNull()
                    if (change != null) {
                        onClick(change.position)
                        change.consume()
                    }
                }
            }
        }
    }
}
