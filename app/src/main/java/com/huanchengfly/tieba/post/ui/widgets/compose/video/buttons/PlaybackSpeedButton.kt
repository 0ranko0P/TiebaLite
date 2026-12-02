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

package com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.buttons.PlaybackSpeedControl
import androidx.media3.ui.compose.material3.R
import androidx.media3.ui.compose.state.PlaybackSpeedState
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.video.CONTROLS_VISIBILITY_TIMEOUT_MS
import com.huanchengfly.tieba.post.ui.widgets.compose.video.LocalPlayerGestureState
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.round

/**
 * A Miuix [Button] that, when clicked, displays a [GlassBottomSheet] for selecting the
 * playback speed.
 *
 * The button's text displays the current playback speed, formatted using the string resource
 * `R.string.playback_speed_format`. When the button is clicked, a bottom sheet is shown, providing
 * controls to adjust the playback speed. The content of the bottom sheet is customizable via the
 * [content] lambda.
 *
 * The button's state (e.g., whether it's enabled and the current playback speed) is managed by a
 * [PlaybackSpeedState] instance derived from the provided [player]. The button's text is formatted
 * using the string resource `R.string.playback_speed_format`.
 *
 * @param player The [Player] to control.
 * @param modifier The [Modifier] to be applied to the button.
 * @param colors Optional content color for the Miuix button. Disabled buttons use the same color
 *   at reduced opacity.
 * @param interactionSource The [MutableInteractionSource] for the button.
 * @param content The composable content to be displayed inside the [GlassBottomSheet]. The content
 *   receives a [PlaybackSpeedState] as a receiver and a lambda to dismiss the sheet. The default
 *   content is a [PlaybackSpeedBottomSheet].
 */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PlaybackSpeedBottomSheetButton(
  player: Player?,
  modifier: Modifier = Modifier,
  colors: Color? = null,
  interactionSource: MutableInteractionSource? = null,
  content: @Composable PlaybackSpeedState.(onDismissRequest: () -> Unit) -> Unit =
    defaultPlaybackSpeedBottomSheet,
) {
  val gestureState = LocalPlayerGestureState.current
  var showBottomSheet by remember { mutableStateOf(false) }
  PlaybackSpeedControl(player) {
    val enabled = isEnabled && (gestureState?.isEnabled ?: true)
    Button(
      onClick = {
        gestureState?.showControls(autoHide = false)
        showBottomSheet = true
      },
      enabled = enabled,
      modifier = modifier,
      colors = ButtonDefaults.buttonColors(
        color = Color.Transparent,
        disabledColor = Color.Transparent,
        contentColor = colors ?: MiuixTheme.colorScheme.onSecondaryVariant,
        disabledContentColor = colors?.let { it.copy(alpha = it.alpha * 0.38f) }
          ?: MiuixTheme.colorScheme.disabledOnSecondaryVariant,
      ),
      insideMargin = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
      interactionSource = interactionSource,
    ) {
      Text(
        text = stringResource(R.string.playback_speed_format, playbackSpeed),
        style = MiuixTheme.textStyles.button,
      )
    }

    if (showBottomSheet) {
      content {
        showBottomSheet = false
        gestureState?.autoHideControls(timeout = CONTROLS_VISIBILITY_TIMEOUT_MS / 2)
      }
    }
  }
}

/**
 * The content displayed inside a glass bottom sheet for playback speed selection.
 *
 * @param state The [PlaybackSpeedState] that holds the current playback speed.
 * @param onDismissRequest A lambda to be executed to dismiss the sheet.
 * @param modifier The [Modifier] to be applied to the sheet.
 * @param presetSpeeds A list of floating-point values for the preset speed buttons.
 * @param speedStep The increment/decrement value for the plus and minus buttons. This is also used
 *   to calculate the number of steps in the slider, by dividing the [speedRange] by this value.
 * @param speedRange The range of available speeds for the slider. The size of this range combined
 *   with [speedStep] determines the number of steps in the slider.
 * @param header A slot for the sheet header (default: current speed text).
 * @param controls A slot for the slider and adjusters (default: slider with +/- buttons).
 * @param presets A slot for preset buttons (default: row of preset speed buttons).
 */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PlaybackSpeedBottomSheet(
  state: PlaybackSpeedState,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  presetSpeeds: List<Float> = listOf(0.25f, 1.0f, 1.25f, 1.5f, 2.0f),
  speedStep: Float = 0.05f,
  speedRange: ClosedFloatingPointRange<Float> = 0.25f..2.0f,
  header: @Composable PlaybackSpeedState.() -> Unit = defaultPlaybackSpeedText,
  controls: @Composable PlaybackSpeedState.() -> Unit = {
    PlaybackSpeedSliderWithAdjusters(state = this, speedStep, speedRange)
  },
  presets: @Composable PlaybackSpeedState.() -> Unit = {
    PlaybackSpeedPresets(state = this, presetSpeeds, onDismissRequest)
  },
) {
  GlassBottomSheet(
    onDismissRequest = onDismissRequest,
    show = true,
    backdrop = LocalLiquidGlassPopupBackdrop.current,
    modifier = modifier,
    renderInRootScaffold = true,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      state.header()
      state.controls()
      state.presets()
    }
  }
}

private val defaultPlaybackSpeedBottomSheet: @Composable PlaybackSpeedState.(() -> Unit) -> Unit = { onDismiss ->
  PlaybackSpeedBottomSheet(
    state = this,
    onDismissRequest = onDismiss
  )
}

private val defaultPlaybackSpeedText: @Composable PlaybackSpeedState.() -> Unit =
  @Composable {
    Text(
      text = stringResource(R.string.playback_speed_format, playbackSpeed),
      style = MiuixTheme.textStyles.title3,
      fontWeight = FontWeight.Bold,
      color = MiuixTheme.colorScheme.primary,
    )
  }

@Composable
private fun PlaybackSpeedSliderWithAdjusters(
  state: PlaybackSpeedState,
  speedStep: Float,
  speedRange: ClosedFloatingPointRange<Float>,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    PlaybackSpeedAdjusterButton(
      state = state,
      painter = painterResource(R.drawable.media3_icon_minus),
      modifier = Modifier.size(Sizes.Tiny),
      stringResource(R.string.playback_speed_decrease, speedStep),
      -speedStep,
      speedRange,
      enabled = state.isEnabled && state.playbackSpeed > speedRange.start,
    )
    PlaybackSpeedSlider(state, speedRange, speedStep, Modifier.weight(1f))
    PlaybackSpeedAdjusterButton(
      state = state,
      painter = painterResource(R.drawable.media3_icon_plus),
      modifier = Modifier.size(Sizes.Tiny),
      stringResource(R.string.playback_speed_increase, speedStep),
      speedStep,
      speedRange,
      enabled = state.isEnabled && state.playbackSpeed < speedRange.endInclusive,
    )
  }
}

@Composable
private fun PlaybackSpeedAdjusterButton(
  state: PlaybackSpeedState,
  painter: Painter,
  modifier: Modifier = Modifier,
  contentDescription: String? = null,
  speedStep: Float,
  speedRange: ClosedFloatingPointRange<Float>,
  enabled: Boolean,
) {
  IconButton(
    onClick = {
      val newSpeed = (state.playbackSpeed + speedStep).coerceIn(speedRange)
      state.updatePlaybackSpeed((round(newSpeed * 100) / 100f))
    },
    modifier = modifier,
    enabled = enabled,
    backgroundColor = Color.Transparent,
  ) {
    Icon(painter = painter, contentDescription = contentDescription)
  }
}

@Composable
private fun PlaybackSpeedSlider(
  state: PlaybackSpeedState,
  speedRange: ClosedFloatingPointRange<Float>,
  speedStep: Float,
  modifier: Modifier = Modifier,
) {
  Slider(
    value = state.playbackSpeed,
    onValueChange = { newSpeed -> state.updatePlaybackSpeed(newSpeed) },
    valueRange = speedRange,
    steps = ((speedRange.endInclusive - speedRange.start) / speedStep).toInt() - 1,
    colors = SliderDefaults.sliderColors(),
    modifier = modifier,
  )
}

@Composable
private fun PlaybackSpeedPresets(
  state: PlaybackSpeedState,
  presetSpeeds: List<Float>,
  onPresetSelected: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    for (speed in presetSpeeds) {
      val selected = speed == state.playbackSpeed
      Button(
        modifier = Modifier.weight((1.0 / presetSpeeds.size).toFloat(), fill = false),
        onClick = {
          state.updatePlaybackSpeed(speed)
          onPresetSelected()
        },
        colors = ButtonDefaults.buttonColors(
          color = if (selected) {
            MiuixTheme.colorScheme.primary.copy(alpha = 0.12f)
          } else {
            MiuixTheme.colorScheme.secondaryVariant
          },
          contentColor = if (selected) {
            MiuixTheme.colorScheme.primary
          } else {
            MiuixTheme.colorScheme.onSecondaryVariant
          },
        ),
        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
      ) {
        Text(
          text = "%.2f".format(speed),
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
      }
    }
  }
}
