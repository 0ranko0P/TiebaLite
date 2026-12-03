@file:androidx.annotation.OptIn(UnstableApi::class)

package com.huanchengfly.tieba.post.core.media

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.sharp.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.core.net.toUri
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.SimpleColorFilter
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.huanchengfly.tieba.post.core.media.buttons.PlayPauseButtonState
import com.huanchengfly.tieba.post.core.media.buttons.rememberPlayPauseButtonState
import com.huanchengfly.tieba.post.core.media.state.LocalVoicePlaybackStateState
import com.huanchengfly.tieba.post.core.media.util.DownloadUtil
import com.huanchengfly.tieba.post.core.media.util.DownloadUtil.FILE_TYPE_AUDIO
import com.huanchengfly.tieba.post.core.network.exception.getErrorMessage
import com.huanchengfly.tieba.post.core.ui.FloatProducer
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import kotlinx.coroutines.launch
import java.util.Formatter
import java.util.Locale
import androidx.media3.ui.compose.material3.R as media3UiR

@Composable
fun VoicePlayer(
    url: String,
    duration: Long,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val containerColor = VoiceContainerColor

    val playBackState = LocalVoicePlaybackStateState.current
    val playButtonState = rememberPlayPauseButtonState(playBackState.player)
    val playing = playBackState.url == url
    val length = if (playing) duration.takeIf { it > 0 } ?: playBackState.durationMs else duration
    // Where a drag along the capsule has moved the position to, as a fraction, while dragging
    var dragged by remember { mutableFloatStateOf(0.0f) }

    var menuExpanded by remember { mutableStateOf(false) }
    var menuPressOffsetX by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier.pointerInput(url) {
            detectTapGestures(
                onTap = { playBackState.toggle(url) },
                onLongPress = {
                    menuPressOffsetX = it.x.fastRoundToInt()
                    menuExpanded = true
                }
            )
        },
    ) {
        val containerWidth by animateDpAsState(widthOf(if (playing) length else 0))
        Row(
            modifier = Modifier
                .width(containerWidth)
                .height(40.dp)
                .drawBehind {
                    val outline = CircleShape.createOutline(size, layoutDirection, this)
                    drawOutline(outline, containerColor)
                    if (dragged > 0) {
                        clipRect(right = size.width * dragged) {
                            drawOutline(outline, colors.primaryContainer)
                        }
                    }
                }
                .pointerInput(url, length) {
                    if (length <= 0) return@pointerInput
                    // By how far the finger moves, not where it lands: a drag that starts on the
                    // play button does not jump to the start
                    detectHorizontalDragGestures(
                        onDragStart = { dragged = (it.x / size.width).fastCoerceIn(0f, 1f) },
                        onDragEnd = {
                            playBackState.seek(url, position = (dragged * length).toLong())
                            dragged = 0.0f
                        },
                        onDragCancel = { dragged = 0.0f },
                    ) { change, amount ->
                        change.consume()
                        dragged = (dragged + amount / size.width).fastCoerceIn(0f, 1f)
                    }
                }
                .padding(start = 6.dp, end = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VoicePlayPauseIndicator(
                state = playButtonState,
                isPlaying = playing,
            )

            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_audio_wave))
            val colorFilter = remember(colors.primary) {
                SimpleColorFilter(colors.primary.toArgb())
            }
            val playLottieAnimation = playing && !playButtonState.showPlay
            LottieAnimation(
                composition = composition,
                isPlaying = playLottieAnimation,
                iterations = if (playLottieAnimation) LottieConstants.IterateForever else 1,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { alpha = if (playLottieAnimation) 1.0f else 0.0f },
                dynamicProperties = rememberLottieDynamicProperties(
                    rememberLottieDynamicProperty(LottieProperty.COLOR_FILTER, colorFilter, "**")
                )
            )

            TimeText(
                isPlaying = playing,
                durationMs = length,
                currentPositionMs = { playBackState.positionMs },
                draggingProgress = { dragged },
            )
        }

        Box(
            modifier = Modifier.offset { IntOffset(x = menuPressOffsetX, y = 0) },
        ) {
            DropdownMenuPopup(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                offset = DpOffset.Zero,
            ) {
                DropdownMenuGroup(shapes = MenuDefaults.groupShapes()) {
                    DropdownMenuItem(
                        onClick = {
                            menuExpanded = false
                            coroutineScope.launch {
                                saveVoice(context, url)
                            }
                        },
                        text = {
                            Text(text = stringResource(R.string.title_save_audio))
                        },
                        shape = MenuDefaults.shape,
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Download, contentDescription = null)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VoicePlayPauseIndicator(
    state: PlayPauseButtonState,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val playPauseIcon = remember {
        movableContentOf<Boolean> { showPlay ->
            Icon(
                imageVector = if (showPlay) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                contentDescription = stringResource(
                    id = if (showPlay) media3UiR.drawable.media3_icon_pause else media3UiR.string.playpause_button_pause
                ),
                modifier = Modifier.size(PlayPauseIconSize),
                tint = VoiceContentColor
            )
        }
    }

    Box(
        modifier = modifier.size(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        with(state) {
            when {
                !isPlaying -> playPauseIcon(true)

                !isEnabled || playbackState == Player.STATE_BUFFERING -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(IconButtonDefaults.smallIconSize),
                        color = VoiceContentColor,
                    )
                }

                playbackState == Player.STATE_ENDED -> Icon(
                    imageVector = Icons.Sharp.Replay,
                    contentDescription = stringResource(R.string.btn_replay),
                    modifier = Modifier.size(PlayPauseIconSize),
                    tint = VoiceContentColor,
                )

                else -> playPauseIcon(showPlay)
            }
        }
    }
}

@Composable
private fun TimeText(
    isPlaying: Boolean,
    durationMs: Long,
    currentPositionMs: () -> Long,
    draggingProgress: FloatProducer,
    modifier: Modifier = Modifier,
) {
    val (builder, formatter) = remember {
        StringBuilder().let { it to Formatter(it, Locale.getDefault()) }
    }
    val formatTime: (millis: Long) -> String = {
        builder.setLength(0)
        Util.getStringForTime(builder, formatter, it).apply { builder.setLength(0) }
    }
    val durationText = formatTime(durationMs)

    Text(
        text = when {
            draggingProgress() > 0 -> {
                "${formatTime((draggingProgress() * durationMs).toLong())} / $durationText"
            }

            isPlaying && durationMs > 0 -> "${formatTime(currentPositionMs())} / $durationText"

            else -> durationText
        },
        modifier = modifier,
        color = VoiceContentColor,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        softWrap = false,
        style = TextStyle(fontFeatureSettings = "tnum"),
    )
}

/** Longer for longer voices, between a short and a long capsule; a minute or more is the longest. */
private fun widthOf(length: Long) = (MinWidth.value + (MaxWidth.value - MinWidth.value) * (length / 60_000f).coerceIn(0f, 1f)).dp

private val MinWidth = 180.dp
private val MaxWidth = 260.dp

private val PlayPauseIconSize = 18.dp

private val VoiceContainerColor: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondaryContainer

private val VoiceContentColor: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSecondaryContainer

private suspend fun saveVoice(context: Context, url: String) {
    val md5 = url.toUri().getQueryParameter("voice_md5") ?: System.currentTimeMillis().toString()
    try {
        DownloadUtil.downloadBySystem(context, FILE_TYPE_AUDIO, url, "${md5}.mp3", MimeTypes.AUDIO_MPEG)
    } catch (e: Throwable) {
        e.printStackTrace()
        context.toastShort(e.getErrorMessage())
    }
}
