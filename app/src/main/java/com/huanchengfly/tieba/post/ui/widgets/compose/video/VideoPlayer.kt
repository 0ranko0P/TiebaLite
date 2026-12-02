@file:androidx.annotation.OptIn(UnstableApi::class)

package com.huanchengfly.tieba.post.ui.widgets.compose.video

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.RetainedEffect
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toAndroidRectF
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntSize
import androidx.core.graphics.toRect
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_SURFACE_VIEW
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.media3.ui.compose.SurfaceType
import androidx.media3.ui.compose.modifiers.resizeWithContentScale
import androidx.media3.ui.compose.state.observeState
import androidx.media3.ui.compose.state.rememberPresentationState
import androidx.media3.ui.compose.material3.R as Media3R
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_EXPANDED_LOWER_BOUND
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.request.error
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.components.media.MediaCache
import com.huanchengfly.tieba.post.findActivity
import com.huanchengfly.tieba.post.theme.Grey100
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.widgets.compose.DefaultErrorResource
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGestureAwareInsets
import com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons.ContentScaleButton
import com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons.LabeledProgressSlider
import com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons.MediaFormatsButton
import com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons.PlayPauseButton
import com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons.PlaybackSpeedBottomSheetButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.basic.TooltipBox
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlinx.coroutines.delay


internal val defaultControlButtonBackgroundColor: Color
    @Composable get() = MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f)

internal val defaultControlButtonContentColor: Color
    @Composable get() = MiuixTheme.colorScheme.primary

@Composable
fun retainVideoPlayer(
    initialMediaItem: MediaItem,
    playWhenReady: Boolean = true,
): ExoPlayer {
    val context = LocalContext.current
    val player = retain { ExoPlayer.Builder(context.applicationContext).build() }
    var wasPlaying by retain { mutableStateOf(playWhenReady) }

    LifecycleStartEffect(Unit) {
        if (wasPlaying && !player.isPlaying && player.isCommandAvailable(Player.COMMAND_PLAY_PAUSE)) {
            player.playWhenReady = true
        }

        onStopOrDispose {
            wasPlaying = player.isPlaying
            Util.handlePauseButtonAction(player)
        }
    }

    // Initialize each player only once after we retain it.
    // If the uri (and therefore the player) change, we need to dispose the old player
    // and initialize the new one. Likewise, the player needs to be disposed of when
    // it stops being retained.
    RetainedEffect(player) {
        player.initialize(context, initialMediaItem)

        onRetire {
            if (!player.isReleased) player.release()
        }
    }
    return player
}

/**
 * Video player component for displaying short video preview.
 *
 * @param player The [Player] instance to be controlled and whose content is displayed.
 * @param modifier The [Modifier] to be applied to the outer [Box].
 * @param contentScale The scaling mode to apply to the content within the [ContentFrame].
 * @param surfaceType The type of surface to use for video playback. Can be either
 *   [SURFACE_TYPE_SURFACE_VIEW] or [SURFACE_TYPE_TEXTURE_VIEW].
 * @param shutter A composable that is displayed when the video surface needs to be covered. By
 *   default, this is a black background.
 * @param bottomControls Optional composable aligned with [Alignment.BottomEnd].
 */
@Composable
internal fun PreviewVideoPlayer(
    player: Player?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    surfaceType: @SurfaceType Int = SURFACE_TYPE_TEXTURE_VIEW,
    shutter: @Composable () -> Unit = { Box(Modifier.fillMaxSize().background(Color.Black)) },
    bottomControls: (@Composable BoxScope.() -> Unit)? = null,
) {
    val backgroundColor = defaultControlButtonBackgroundColor
    Box(modifier = modifier) {
        ContentFrame(player, surfaceType = surfaceType, contentScale = contentScale, shutter = shutter)

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .squircleBackground(backgroundColor, SquircleCornerRadius.ExtraSmall)
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            PositionAndDurationText(player, color = defaultControlButtonContentColor)
        }

       if (bottomControls != null) {
           Box(modifier = Modifier.align(Alignment.BottomEnd), content = bottomControls)
       }
   }
}

/**
 * Video player component, combining a [ContentFrame] for displaying player content with
 * gesture-driven media controls and customizable top controls.
 *
 * @param player The [Player] instance to be controlled and whose content is displayed.
 * @param modifier The [Modifier] to be applied to the outer [Box].
 * @param contentScale The initial scaling mode to apply to the content within the [ContentFrame].
 * @param surfaceType The type of surface used for video playback. Use
 *   [SURFACE_TYPE_TEXTURE_VIEW] when the container is clipped to a rounded shape or animated,
 *   because a [android.view.SurfaceView] is composed outside of the Compose clip.
 * @param gestureState The [PlayerGestureState] that manages gesture interactions such as seek
 *   using dragging and tapping gestures.
 * @param pipState The [PictureInPictureState] for picture-in-picture mode button.
 * @param thumbnailUrl Optional URL to be displayed as a shutter over the content. If `null` or
 *   empty, a black [Box] is used.
 * @param topControls A composable aligned with [Alignment.TopCenter].
 */
@Composable
internal fun VideoPlayer(
    player: Player,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    surfaceType: @SurfaceType Int = SURFACE_TYPE_SURFACE_VIEW,
    gestureState: PlayerGestureState = rememberPlayerGestureState(player),
    pipState: PictureInPictureState = rememberPictureInPictureState(player),
    thumbnailUrl: String? = null,
    topControls: (@Composable (PictureInPictureState) -> Unit)? = {
        TopControls(
            player,
            Modifier.windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout)),
            pipState,
        )
    },
) {
    var currentContentScale by remember { mutableStateOf(contentScale) }

    Box(modifier = modifier) {
        VideoContent(
            player = player,
            modifier = Modifier.fillMaxSize(),
            contentScale = currentContentScale,
            surfaceType = surfaceType,
            thumbnailUrl = thumbnailUrl,
            gestureState = gestureState,
            pipState = pipState,
        )
        if (!pipState.isInPictureInPictureMode) {
            VideoControls(
                player = player,
                gestureState = gestureState,
                contentScale = currentContentScale,
                onContentScaleSelected = { currentContentScale = it },
                pipState = pipState,
                topControls = topControls,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * 视频画面本身：视频 Surface、首帧前的封面兜底与手势，不含任何控制条。
 *
 * 视频形变叠层 [com.huanchengfly.tieba.post.ui.page.videoview.VideoViewer] 需要让画面跟着容器
 * 矩形一起飞、控制条却留在整屏，所以把画面与控制条拆成两个可以各自摆放的组合项。对位 Matter
 * 的 `weiboVideoSharedBounds`：共享元素里只有播放器画面，控制条属于目标页面。
 */
@Composable
internal fun VideoContent(
    player: Player,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    surfaceType: @SurfaceType Int = SURFACE_TYPE_SURFACE_VIEW,
    thumbnailUrl: String? = null,
    gestureState: PlayerGestureState = rememberPlayerGestureState(player),
    pipState: PictureInPictureState? = null,
) {
    val presentationState = rememberPresentationState(player)

    Box(modifier = modifier) {
        PlayerSurface(
            player = player,
            surfaceType = surfaceType,
            modifier = Modifier
                .resizeWithContentScale(contentScale, presentationState.videoSizeDp)
                .onCase(pipState?.isPipSupported == true) {
                    onGloballyPositioned { layoutCoordinates ->
                        val videoSize = presentationState.videoSizeDp?.roundToIntSize() ?: return@onGloballyPositioned
                        val sourceRect = layoutCoordinates.boundsInWindow().toAndroidRectF().toRect()
                        pipState?.setVideoViewRect(sourceRect, videoSize)
                    }
                }
        )
        if (presentationState.coverSurface) {
            val shutterModifier = Modifier.fillMaxSize().background(Color.Black)
            if (!thumbnailUrl.isNullOrEmpty()) {
                VideoThumbnail(
                    modifier = shutterModifier,
                    thumbnailUrl = thumbnailUrl,
                    contentScale = contentScale,
                    onClick = { Util.handlePlayButtonAction(player) }
                )
            } else {
                Box(modifier = shutterModifier) // PlayerDefaults.Shutter()
            }
        }

        if (pipState?.isInPictureInPictureMode == true) return@Box // Disable all gestures in PIP mode

        MediaControlGestures(Modifier.matchParentSize(), gestureState)
    }
}

/**
 * 控制条（顶部按钮、中央播放控件、底部进度条），铺满它所在的容器。
 *
 * 与 [VideoContent] 分开摆放：视频形变叠层把这一层铺在整屏上，控制条就不会跟着容器矩形一起
 * 缩放到卡片大小。显隐沿用 [PlayerGestureState.controlsVisible]（点击显隐 + 自动隐藏）。
 */
@Composable
internal fun VideoControls(
    player: Player,
    gestureState: PlayerGestureState,
    contentScale: ContentScale,
    onContentScaleSelected: (ContentScale) -> Unit,
    modifier: Modifier = Modifier,
    pipState: PictureInPictureState,
    topControls: (@Composable (PictureInPictureState) -> Unit)? = null,
) {
    CompositionLocalProvider(LocalPlayerGestureState provides gestureState) {
        AnimatedVisibility(
            visible = gestureState.controlsVisible,
            modifier = modifier,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (topControls != null) {
                    Box(Modifier.align(Alignment.TopStart)) {
                        topControls(pipState)
                    }
                }

                CenterControls(player, modifier = Modifier.align(Alignment.Center))

                BottomControlsWithLabeledProgress(
                    player = player,
                    contentScale = contentScale,
                    onContentScaleSelected = onContentScaleSelected,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .windowInsetsPadding(
                            rememberGestureAwareInsets(WindowInsets.navigationBars.union(WindowInsets.displayCutout)),
                        ),
                )
            }
        }
    }
}

/**
 * Control component typically placed at the top of a video player.
 *
 * This small composable contains a horizontal row of Miuix [IconButton], providing back
 * navigation, download, mute toggle, and media info dialog button.
 *
 * @param player The [Player] to control.
 * @param modifier The [Modifier] to be applied to this top controls composable.
 * @param pipState The [PictureInPictureState] for picture-in-picture mode button.
 * @param onBack An optional callback invoked when the back button is clicked.
 * @param onDownload An optional callback invoked when the download button is clicked. If `null`,
 *   the download button is not shown.
 */
@Composable
fun TopControls(
    player: Player?,
    modifier: Modifier = Modifier,
    pipState: PictureInPictureState? = null,
    onBack: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null,
) {
    val topButtonBackgroundColor = MiuixTheme.colorScheme.secondaryContainer
    val topButtonContentColor = MiuixTheme.colorScheme.onSecondaryContainer

    CompositionLocalProvider(LocalContentColor provides topButtonContentColor) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawControlsScrim()
                .padding(16.dp)
                .then(modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (onBack != null) {
                VideoControlButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.btn_close),
                    backgroundColor = MiuixTheme.colorScheme.primary,
                    contentColor = MiuixTheme.colorScheme.onPrimary,
                    onClick = onBack,
                )
            }

            Spacer(modifier = Modifier.weight(1.0f))
            if (onDownload != null) {
                VideoControlButton(
                    onClick = onDownload,
                    icon = AppIcons.Download,
                    contentDescription = stringResource(R.string.btn_download),
                    backgroundColor = topButtonBackgroundColor,
                )
            }
            MuteButton(player, backgroundColor = topButtonBackgroundColor)
            if (pipState != null && pipState.isPipSupported) {
                PictureInPictureButton(
                    pipState,
                    backgroundColor = topButtonBackgroundColor,
                )
            }
            MediaFormatsButton(player, colors = topButtonBackgroundColor)
        }
    }
}

/**
 * Control component typically placed at the center of a video player.
 *
 * A row of Miuix center controls without previous and next buttons.
 *
 * @param player The [Player] to control.
 * @param modifier The [Modifier] to be applied to this composable.
 * @param buttonBackgroundColor The background color used for all center control buttons.
 */
@Composable
private fun CenterControls(
    player: Player?,
    modifier: Modifier = Modifier,
    buttonBackgroundColor: Color = defaultControlButtonBackgroundColor,
) {
    CompositionLocalProvider(LocalContentColor provides defaultControlButtonContentColor) {
        Row(
            modifier = modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SeekBackButton(player, Modifier.size(50.dp), backgroundColor = buttonBackgroundColor)
            PlayPauseButton(player, Modifier.size(64.dp), colors = buttonBackgroundColor)
            SeekForwardButton(player, Modifier.size(50.dp), backgroundColor = buttonBackgroundColor)
        }
    }
}

@Composable
private fun BottomControlsWithLabeledProgress(
    player: Player?,
    contentScale: ContentScale,
    onContentScaleSelected: (ContentScale) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gestureState = LocalPlayerGestureState.current
    val windowSize = LocalWindowAdaptiveInfo.current.windowSizeClass
    val contentColor = MiuixTheme.colorScheme.onSecondaryContainer
    val presetsContentScale = remember {
        listOf(ContentScale.Fit, ContentScale.Crop, ContentScale.FillHeight, ContentScale.FillWidth, ContentScale.FillBounds)
    }

    Column(
        modifier = Modifier
            .drawControlsScrim(reverse = true)
            .clickableNoIndication { /** Block Gestures */ }
            .then(modifier),
    ) {
        LabeledProgressSlider(
            player = player,
            modifier = Modifier
                .fillMaxWidth()
                .onNotNull(gestureState) {
                    reportPointerDown { isDown -> it.showControls(autoHide = !isDown) }
                }
                .padding(horizontal = 16.dp)
        )

        if (windowSize.isHeightAtLeastBreakpoint(HEIGHT_DP_EXPANDED_LOWER_BOUND)) {
            Spacer(modifier = Modifier.height(16.dp))
        }

        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 8.dp), // Make last button visually aligned
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PositionAndDurationText(player = player, color = contentColor)
                Spacer(Modifier.weight(1f))
                PlaybackSpeedBottomSheetButton(
                    player = player,
                    colors = contentColor,
                )
                ContentScaleButton(
                    contentScale = contentScale,
                    onContentScaleSelected = onContentScaleSelected,
                    presetsContentScale = presetsContentScale,
                    colors = Color.Transparent,
                )
                RepeatButton(
                    player = player,
                    toggleModeSequence = listOf(Player.REPEAT_MODE_OFF, Player.REPEAT_MODE_ONE),
                    backgroundColor = Color.Transparent,
                )
                FullScreenButton(backgroundColor = Color.Transparent)
            }
        }
    }
}

@Composable
private fun VideoControlButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = Color.Transparent,
    contentColor: Color = LocalContentColor.current,
) {
    CompositionLocalProvider(
        LocalContentColor provides if (enabled) contentColor else contentColor.copy(alpha = contentColor.alpha * 0.38f),
    ) {
        TooltipBox(
            text = contentDescription,
            positioning = TooltipAnchorPosition.Above,
            enabled = enabled,
        ) {
            IconButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                backgroundColor = backgroundColor.copy(
                    alpha = if (enabled) backgroundColor.alpha else backgroundColor.alpha * 0.38f,
                ),
                minWidth = 48.dp,
                minHeight = 48.dp,
            ) {
                Icon(imageVector = icon, contentDescription = contentDescription)
            }
        }
    }
}

@Composable
private fun FullScreenButton(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = Color.Transparent,
) {
    val context = LocalContext.current
    VideoControlButton(
        modifier = modifier,
        onClick = {
            with(context.findActivity()!!) {
                if (resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) {
                    this.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
                } else {
                    this.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        },
        icon = AppIcons.RotateLeft,
        contentDescription = stringResource(id = R.string.btn_full_screen),
        enabled = enabled,
        backgroundColor = backgroundColor,
    )
}

@Composable
private fun PictureInPictureButton(
    pipState: PictureInPictureState,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Transparent,
) {
    val context = LocalContext.current
    val gestureState = LocalPlayerGestureState.current
    VideoControlButton(
        modifier = modifier,
        onClick = {
            if (!pipState.hasPipPermission) {
                gestureState?.showControls(autoHide = false)
                context.toastShort(R.string.toast_enable_pip_from_settings)
                pipState.openPictureInPictureSettings()
            } else {
                gestureState?.hideControls()
                pipState.enterPictureInPictureMode()
            }
        },
        icon = AppIcons.SmallWindow,
        contentDescription = stringResource(R.string.btn_picture_in_picture),
        backgroundColor = backgroundColor,
    )
}

@Composable
private fun SeekBackButton(
    player: Player?,
    modifier: Modifier = Modifier,
    backgroundColor: Color = defaultControlButtonBackgroundColor,
) {
    var enabled by remember(player) { mutableStateOf(false) }
    var amountMs by remember(player) { mutableLongStateOf(0L) }
    val observer = remember(player) {
        player?.observeState(Player.EVENT_TIMELINE_CHANGED, Player.EVENT_POSITION_DISCONTINUITY) {
            enabled = it.isCommandAvailable(Player.COMMAND_SEEK_BACK)
            amountMs = it.seekBackIncrement
        }
    }
    LaunchedEffect(observer) { observer?.observe() }

    val contentDescription = if (amountMs > 0L) {
        pluralStringResource(Media3R.plurals.seek_back_by_amount_button, (amountMs / 1000L).toInt())
    } else {
        stringResource(Media3R.string.seek_back_button)
    }
    VideoControlButton(
        onClick = { if (player?.isCommandAvailable(Player.COMMAND_SEEK_BACK) == true) player.seekBack() },
        icon = AppIcons.ChevronBackward,
        contentDescription = contentDescription,
        modifier = modifier,
        enabled = enabled,
        backgroundColor = backgroundColor,
    )
}

@Composable
private fun SeekForwardButton(
    player: Player?,
    modifier: Modifier = Modifier,
    backgroundColor: Color = defaultControlButtonBackgroundColor,
) {
    var enabled by remember(player) { mutableStateOf(false) }
    var amountMs by remember(player) { mutableLongStateOf(0L) }
    val observer = remember(player) {
        player?.observeState(Player.EVENT_TIMELINE_CHANGED, Player.EVENT_POSITION_DISCONTINUITY) {
            enabled = it.isCommandAvailable(Player.COMMAND_SEEK_FORWARD)
            amountMs = it.seekForwardIncrement
        }
    }
    LaunchedEffect(observer) { observer?.observe() }

    val contentDescription = if (amountMs > 0L) {
        pluralStringResource(Media3R.plurals.seek_forward_by_amount_button, (amountMs / 1000L).toInt())
    } else {
        stringResource(Media3R.string.seek_forward_button)
    }
    VideoControlButton(
        onClick = { if (player?.isCommandAvailable(Player.COMMAND_SEEK_FORWARD) == true) player.seekForward() },
        icon = AppIcons.ChevronForward,
        contentDescription = contentDescription,
        modifier = modifier,
        enabled = enabled,
        backgroundColor = backgroundColor,
    )
}

@Composable
private fun MuteButton(
    player: Player?,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Transparent,
) {
    var enabled by remember(player) { mutableStateOf(false) }
    var muted by remember(player) { mutableStateOf(false) }
    val observer = remember(player) {
        player?.observeState(Player.EVENT_VOLUME_CHANGED, Player.EVENT_DEVICE_VOLUME_CHANGED) {
            enabled = it.isCommandAvailable(Player.COMMAND_SET_VOLUME)
            muted = it.volume == 0f
        }
    }
    LaunchedEffect(observer) { observer?.observe() }

    VideoControlButton(
        onClick = {
            if (player?.isCommandAvailable(Player.COMMAND_SET_VOLUME) == true) {
                if (player.volume == 0f) player.unmute() else player.mute()
            }
        },
        icon = if (muted) AppIcons.VolumeOff else AppIcons.VolumeUp,
        contentDescription = stringResource(
            if (muted) Media3R.string.mute_button_shown_muted else Media3R.string.mute_button_shown_unmuted,
        ),
        modifier = modifier,
        enabled = enabled,
        backgroundColor = backgroundColor,
    )
}

@Composable
private fun RepeatButton(
    player: Player?,
    modifier: Modifier = Modifier,
    toggleModeSequence: List<Int> = listOf(Player.REPEAT_MODE_OFF, Player.REPEAT_MODE_ONE, Player.REPEAT_MODE_ALL),
    backgroundColor: Color = Color.Transparent,
) {
    var enabled by remember(player) { mutableStateOf(false) }
    var repeatMode by remember(player) { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    val observer = remember(player) {
        player?.observeState(Player.EVENT_REPEAT_MODE_CHANGED, Player.EVENT_AVAILABLE_COMMANDS_CHANGED) {
            enabled = it.isCommandAvailable(Player.COMMAND_SET_REPEAT_MODE) && toggleModeSequence.isNotEmpty()
            repeatMode = it.repeatMode
        }
    }
    LaunchedEffect(observer) { observer?.observe() }

    val contentDescription = stringResource(
        when (repeatMode) {
            Player.REPEAT_MODE_ONE -> Media3R.string.repeat_button_repeat_one
            Player.REPEAT_MODE_ALL -> Media3R.string.repeat_button_repeat_all
            else -> Media3R.string.repeat_button_repeat_off
        },
    )
    VideoControlButton(
        onClick = {
            if (player?.isCommandAvailable(Player.COMMAND_SET_REPEAT_MODE) == true && toggleModeSequence.isNotEmpty()) {
                val nextIndex = (toggleModeSequence.indexOf(player.repeatMode) + 1) % toggleModeSequence.size
                player.repeatMode = toggleModeSequence[nextIndex]
            }
        },
        icon = AppIcons.Refresh,
        contentDescription = contentDescription,
        modifier = modifier,
        enabled = enabled,
        backgroundColor = backgroundColor,
        contentColor = if (repeatMode == Player.REPEAT_MODE_OFF) {
            LocalContentColor.current
        } else {
            MiuixTheme.colorScheme.primary
        },
    )
}

@Composable
private fun PositionAndDurationText(
    player: Player?,
    modifier: Modifier = Modifier,
    color: Color = LocalContentColor.current,
) {
    var positionMs by remember(player) { mutableLongStateOf(0L) }
    var durationMs by remember(player) { mutableLongStateOf(0L) }
    var isPlaying by remember(player) { mutableStateOf(false) }

    fun updateProgress() {
        val currentPlayer = player ?: return
        positionMs = currentPlayer.currentPosition.coerceAtLeast(0L)
        durationMs = currentPlayer.duration.let {
            if (it == C.TIME_UNSET) 0L else it.coerceAtLeast(0L)
        }
    }

    val observer = remember(player) {
        player?.observeState(
            Player.EVENT_TIMELINE_CHANGED,
            Player.EVENT_POSITION_DISCONTINUITY,
            Player.EVENT_PLAYBACK_STATE_CHANGED,
        ) {
            isPlaying = it.isPlaying
            updateProgress()
        }
    }
    LaunchedEffect(observer) { observer?.observe() }
    LaunchedEffect(player, isPlaying) {
        while (isPlaying) {
            updateProgress()
            delay(1000L)
        }
    }

    Text(
        text = "${Util.getStringForTime(positionMs)} / ${Util.getStringForTime(durationMs)}",
        modifier = modifier,
        color = color,
        style = MiuixTheme.textStyles.body2,
    )
}

@Composable
fun VideoThumbnail(
    modifier: Modifier = Modifier,
    thumbnailUrl: String?,
    contentScale: ContentScale = ContentScale.FillWidth,
    onClick: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier.onNotNull(onClick) { clickableNoIndication(onClick = it) },
        contentAlignment = Alignment.Center
    ) {
        if (thumbnailUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(thumbnailUrl)
                    .crossfade(false)
                    .error(DefaultErrorResource)
                    .build(),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = contentScale
            )
        }

        Icon(
            imageVector = AppIcons.Play,
            contentDescription = stringResource(id = R.string.btn_play),
            modifier = Modifier.size(48.dp),
            tint = Grey100
        )
    }
}

fun ExoPlayer.initialize(context: Context, mediaItem: MediaItem) {
    val factory = ProgressiveMediaSource.Factory(MediaCache.Factory(context))
    setMediaSource(factory.createMediaSource(mediaItem))
    prepare()
}

private fun Modifier.drawControlsScrim(scrim: Color = Color.Black, reverse: Boolean = false): Modifier {
    val scrimGradientColors = listOf(scrim.copy(alpha = 0.8f), scrim.copy(alpha = 0.3f), Color.Transparent)
    val backgroundBrush = Brush.verticalGradient(colors = scrimGradientColors)
    return this then Modifier.drawWithCache {
        onDrawBehind {
            if (reverse) {
                rotate(degrees = 180.0f) { drawRect(brush = backgroundBrush) }
            } else {
                drawRect(brush = backgroundBrush)
            }
        }
    }
}

private fun Modifier.reportPointerDown(onPointerDownChange: (Boolean) -> Unit): Modifier =
    this.pointerInput(onPointerDownChange) {
        awaitPointerEventScope {
            var isDown = false
            while (true) {
                val event = awaitPointerEvent()
                val currentlyPressed = event.changes.any { it.pressed }
                if (isDown != currentlyPressed) {
                    isDown = currentlyPressed
                    onPointerDownChange(isDown)
                }
            }
        }
    }