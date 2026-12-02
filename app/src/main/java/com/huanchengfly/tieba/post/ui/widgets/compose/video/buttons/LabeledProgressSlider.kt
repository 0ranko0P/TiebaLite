/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:androidx.annotation.OptIn(UnstableApi::class)

package com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.ui.compose.indicators.ProgressIndicator
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import kotlinx.coroutines.CoroutineScope
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderColors
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

/**
 * A Miuix [Slider] that displays the current position of the player and a time bubble while the
 * user is dragging.
 *
 * @param player The [Player] to get the progress from.
 * @param modifier The [Modifier] to be applied to the slider.
 * @param onValueChange An optional callback that is invoked continuously as the user drags the
 *   slider thumb. The lambda receives a `Float` representing the new progress value (from 0.0 to
 *   1.0). This can be used to display a preview of the seek position. You should not use this
 *   callback to update the slider's value, as this is handled internally.
 * @param onValueChangeFinished An optional callback that is invoked when the user has finished
 *   their interaction (by lifting their finger or tapping). The underlying `Player.seekTo`
 *   operation is performed internally just before this callback is invoked.
 * @param scope The [CoroutineScope] to use for listening to player progress updates.
 * @param colors [SliderColors] that will be used to resolve the colors used for this slider in
 *   different states. See [SliderDefaults.sliderColors].
 * @param interactionSource Retained for source compatibility. Miuix Slider owns its interaction
 *   source, so this parameter is not forwarded.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun LabeledProgressSlider(
    player: Player?,
    modifier: Modifier = Modifier,
    onValueChange: ((Float) -> Unit)? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    scope: CoroutineScope = rememberCoroutineScope(),
    colors: SliderColors = SliderDefaults.sliderColors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var sliderWidthPx by remember { mutableIntStateOf(0) }
    var sliderHeightPx by remember { mutableIntStateOf(0) }
    val layoutDirection = LocalLayoutDirection.current

    ProgressIndicator(player, totalTickCount = sliderWidthPx, scope) {
        var isDragging by remember { mutableStateOf(false) }
        var seekPosition by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(SliderDefaults.MinHeight)
                .onSizeChanged {
                    sliderWidthPx = it.width
                    sliderHeightPx = it.height
                },
        ) {
            Slider(
                value = if (isDragging) seekPosition else currentPositionProgress,
                onValueChange = {
                    isDragging = true
                    seekPosition = it
                    onValueChange?.invoke(it)
                },
                onValueChangeFinished = {
                    updateCurrentPositionProgress(seekPosition)
                    isDragging = false
                    onValueChangeFinished?.invoke()
                },
                enabled = changingProgressEnabled,
                colors = colors,
                modifier = Modifier.fillMaxWidth(),
            )

            if (isDragging) {
                Text(
                    text = Util.getStringForTime(progressToPosition(seekPosition)),
                    modifier = Modifier
                        .squircleBackground(
                            MiuixTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                            cornerRadius = SquircleCornerRadius.Small,
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .layout { measurable, constraints ->
                            val labelPlaceable = measurable.measure(constraints)
                            // Keep the bubble out of the Slider's measurement so it cannot change
                            // the track width or the progress-to-position mapping.
                            layout(0, 0) {
                                val thumbRadius = sliderHeightPx / 2f
                                val trackWidth = (sliderWidthPx - 2f * thumbRadius).coerceAtLeast(0f)
                                val thumbCenter = thumbRadius + seekPosition.coerceIn(0f, 1f) * trackWidth
                                val visualCenter = if (layoutDirection == LayoutDirection.Rtl) {
                                    sliderWidthPx - thumbCenter
                                } else {
                                    thumbCenter
                                }
                                val x = (visualCenter - labelPlaceable.width / 2f).roundToInt()
                                    .coerceIn(0, (sliderWidthPx - labelPlaceable.width).coerceAtLeast(0))
                                labelPlaceable.place(x, -labelPlaceable.height - 6.dp.roundToPx())
                            }
                        },
                    color = MiuixTheme.colorScheme.onPrimaryContainer,
                    style = MiuixTheme.textStyles.footnote2,
                )
            }
        }
    }
}
