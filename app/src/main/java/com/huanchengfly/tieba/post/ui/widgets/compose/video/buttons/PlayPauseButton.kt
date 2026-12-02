package com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util.handlePlayPauseButtonAction
import androidx.media3.common.util.Util.shouldEnablePlayPauseButton
import androidx.media3.common.util.Util.shouldShowPlayButton
import androidx.media3.ui.compose.material3.R
import androidx.media3.ui.compose.state.PlayerStateObserver
import androidx.media3.ui.compose.state.observeState
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A Miuix [IconButton] that plays or pauses the current media item.
 *
 * When clicked, it will pause the [player] if it's currently playing, or play it otherwise. The
 * button's state (e.g., whether it's enabled and the current play/pause icon) is managed by a
 * [PlayPauseButtonState] instance derived from the provided [player].
 *
 * @param player The [Player] to control.
 * @param modifier The [Modifier] to be applied to the button.
 * @param colors Optional background color for the Miuix button. Disabled buttons use the same
 *   color at reduced opacity.
 * @param onClick The optional action to be performed when the button is clicked.
 */
@UnstableApi
@Composable
fun PlayPauseButton(
    player: Player?,
    modifier: Modifier = Modifier,
    colors: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    val state = rememberPlayPauseButtonState(player)
    val contentColor = if (state.isEnabled) {
        LocalContentColor.current
    } else {
        MiuixTheme.colorScheme.disabledOnSurface
    }
    val backgroundColor = colors?.let { color ->
        color.copy(alpha = if (state.isEnabled) color.alpha else color.alpha * 0.38f)
    } ?: Color.Unspecified

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        IconButton(
            onClick = {
                state.onClick()
                onClick?.invoke()
            },
            modifier = modifier,
            enabled = state.isEnabled,
            backgroundColor = backgroundColor,
        ) {
            val iconModifier = Modifier.size(Sizes.Small)
            with(state) {
                when {
                    !isEnabled || playbackState == Player.STATE_BUFFERING -> CircularProgressIndicator(
                        modifier = iconModifier,
                        colors = ProgressIndicatorDefaults.progressIndicatorColors(
                            foregroundColor = contentColor,
                            backgroundColor = Color.Transparent,
                        ),
                    )

                    playbackState == Player.STATE_ENDED -> Icon(
                        imageVector = AppIcons.Refresh,
                        contentDescription = stringResource(com.huanchengfly.tieba.post.R.string.button_replay),
                        modifier = iconModifier,
                    )

                    else -> Icon(
                        imageVector = if (showPlay) AppIcons.Play else AppIcons.Pause,
                        contentDescription = stringResource(
                            if (showPlay) com.huanchengfly.tieba.post.R.string.btn_play else R.string.playpause_button_pause
                        ),
                        modifier = iconModifier,
                    )
                }
            }
        }
    }
}

/**
 * Remembers the value of [PlayPauseButtonState] created based on the passed [Player] and launch a
 * coroutine to listen to [Player's][Player] changes. If the [Player] instance changes between
 * compositions, produce and remember a new value.
 */
@UnstableApi
@Composable
private fun rememberPlayPauseButtonState(player: Player?): PlayPauseButtonState {
    val playPauseButtonState = remember(player) { PlayPauseButtonState(player) }
    LaunchedEffect(player) { playPauseButtonState.observe() }
    return playPauseButtonState
}

/**
 * State that converts the necessary information from the [Player] to correctly deal with a UI
 * component representing a PlayPause button.
 *
 * @property[isEnabled] true if [player] is not `null`, [Player.COMMAND_PLAY_PAUSE] is available and
 *   we have something in [Timeline][androidx.media3.common.Timeline] to play. See
 *   [shouldEnablePlayPauseButton] for more details.
 * @property[playbackState] the current playback [State][Player.State] of the player.
 */
@UnstableApi
private class PlayPauseButtonState(private val player: Player?) {
    var isEnabled by mutableStateOf(false)
        private set

    var playbackState by mutableIntStateOf(Player.STATE_IDLE)
        private set

    var showPlay by mutableStateOf(true)
        private set

    private val playerStateObserver: PlayerStateObserver? =
        player?.observeState(
            Player.EVENT_PLAYBACK_STATE_CHANGED,
            Player.EVENT_PLAY_WHEN_READY_CHANGED,
            Player.EVENT_AVAILABLE_COMMANDS_CHANGED,
        ) {
            isEnabled = shouldEnablePlayPauseButton(player)
            playbackState = player.playbackState
            showPlay = shouldShowPlayButton(player)
        }

    /**
     * Handles the interaction with the PlayPause button according to the current state of the
     * [Player].
     *
     * The [Player] update that follows can take a form of [Player.play], [Player.pause],
     * [Player.prepare] or [Player.seekToDefaultPosition].
     *
     * It will have no effect if no suitable player method is available to handle the play request.
     *
     * @see [androidx.media3.common.util.Util.handlePlayButtonAction]
     * @see [androidx.media3.common.util.Util.handlePauseButtonAction]
     * @see [androidx.media3.common.util.Util.shouldShowPlayButton]
     * @see [androidx.media3.common.Player.COMMAND_PLAY_PAUSE]
     * @see [androidx.media3.common.Player.COMMAND_GET_CURRENT_MEDIA_ITEM]
     */
    fun onClick() {
        handlePlayPauseButtonAction(player)
    }

    /**
     * Subscribes to updates from [Player.Events] and listens to
     * * [Player.EVENT_PLAYBACK_STATE_CHANGED] and [Player.EVENT_PLAY_WHEN_READY_CHANGED] in order to
     *   determine if the play or pause button should be presented in the UI element for playback
     *   control.
     * * [Player.EVENT_AVAILABLE_COMMANDS_CHANGED] in order to determine if the button should be
     *   enabled, i.e. respond to user input.
     */
    suspend fun observe() {
        playerStateObserver?.observe()
    }
}
