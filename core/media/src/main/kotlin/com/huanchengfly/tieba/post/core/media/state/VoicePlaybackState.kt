package com.huanchengfly.tieba.post.core.media.state

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.util.fastCoerceIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.amr.AmrExtractor
import androidx.media3.extractor.mp3.Mp3Extractor
import androidx.media3.ui.compose.state.observeState
import com.huanchengfly.tieba.post.core.media.util.MediaUtil
import com.huanchengfly.tieba.post.core.media.util.MediaUtil.tryRelease
import com.huanchengfly.tieba.post.core.media.VoicePlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

val LocalVoicePlaybackStateState = staticCompositionLocalOf<VoicePlaybackState> {
    error("No VoicePlaybackState provided!")
}

/**
 * State that holds a ExoPlayer and voice playback information (url, position, duration) that is
 * required for the [VoicePlayer] UI component.
 *
 * @param context Application context.
 * @param scope ViewModelScope.
 * @property[url] The URL of current content.
 * @property[positionMs] The playback position in the current content, in milliseconds,
 *   matches [Player.getCurrentPosition].
 * @property[durationMs] The duration of the current content in milliseconds, matches
 *   [Player.getDuration].
 * @property[progress] The progress of the current content of the Player as
 *   represented by [Player.getCurrentPosition]. The values range from 0.0 (represents no progress)
 *   and 1.0 (represents full progress and reaching [Player.getDuration]).
 * */
@Stable
@androidx.annotation.OptIn(UnstableApi::class)
class VoicePlaybackState(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    var url by mutableStateOf<String?>(null)
        private set

    private var updateJob: Job? = null

    var positionMs by mutableLongStateOf(C.TIME_UNSET)
        private set

    var durationMs by mutableLongStateOf(C.TIME_UNSET)
        private set

    val progress: Float
        get() = if (positionMs > 0 && durationMs > 0) {
            Util.percentInt(positionMs, durationMs).fastCoerceIn(0, 100) / 100.0f
        } else {
            0.0f
        }

    private val _player: Lazy<ExoPlayer> = lazy {
        val player = buildAudioPlayer(context)
        scope.launch {
            try {
                observeState(player)
            } finally {
                destroy(player)
            }
        }
        player
    }
    internal val player: ExoPlayer by _player

    private suspend fun observeState(player: ExoPlayer) {
        val playerStateObserver = player.observeState(
            Player.EVENT_IS_PLAYING_CHANGED,
            Player.EVENT_POSITION_DISCONTINUITY,
            Player.EVENT_TIMELINE_CHANGED,
            Player.EVENT_PLAYBACK_PARAMETERS_CHANGED,
            Player.EVENT_AVAILABLE_COMMANDS_CHANGED,
        ) {
            cancelPendingUpdatesAndMaybeRelaunch(player)
        }
        positionMs = MediaUtil.getCurrentPositionMs(player)
        durationMs = MediaUtil.getDurationMs(player)
        playerStateObserver.observe()
    }

    /**
     * Manually restarts the continuous progress update, for example if scheduling parameters changed.
     */
    private fun cancelPendingUpdatesAndMaybeRelaunch(player: Player) {
        updateJob?.cancel()
        if (player.isCommandAvailable(Player.COMMAND_GET_CURRENT_MEDIA_ITEM)) {
            updateJob = scope.launch {
                while (isActive) {
                    positionMs = MediaUtil.getCurrentPositionMs(player)
                    durationMs = MediaUtil.getDurationMs(player)
                    if (player.isPlaying) {
                        delay(TICK_INTERVAL_MS)
                    } else {
                        delay(1500L)
                    }
                }
            }
        }
    }

    fun isPlaying(): Boolean {
        return if (_player.isInitialized()) {
            !Util.shouldShowPlayButton(_player.value)
        } else {
            false
        }
    }

    fun toggle(url: String) {
        if (this.url == url) {
            Util.handlePlayPauseButtonAction(player)
        } else {
            player.setMediaItem(MediaItem.Builder().setUri(url).build())
            player.prepare()
            player.playWhenReady = true
            this.url = url
        }
    }

    fun seek(url: String, position: Long) {
        if (this.url != url) toggle(url)
        MediaUtil.handleSeekToAction(player, position)
        if (!player.isPlaying) {
            Util.handlePlayButtonAction(player)
        }
    }

    fun stop() {
        if (_player.isInitialized()) {
            Util.handlePauseButtonAction(_player.value)
        }
    }

    private fun destroy(player: ExoPlayer) {
        Util.handlePauseButtonAction(player)
        player.tryRelease()
        updateJob?.cancel()
    }

    /**
     * Speech that takes the audio focus and pauses when the headphones are pulled out, decoded
     * with an extension such as FFmpeg where there is one, for formats the system cannot play.
     * Voices are short, so seeking reads the file up to the position instead of estimating where
     * it lies, and works in files without a seek table.
     */
    private fun buildAudioPlayer(context: Context): ExoPlayer {
        val app = context.applicationContext
        val trackSelector = DefaultTrackSelector(context).apply {
            setParameters(
                buildUponParameters().setRendererDisabled(C.TRACK_TYPE_VIDEO, true)
            )
        }
        return ExoPlayer.Builder(app)
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setTrackSelector(trackSelector)
            .setRenderersFactory(
                DefaultRenderersFactory(app).setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
            )
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(
                    app,
                    DefaultExtractorsFactory()
                        .setAmrExtractorFlags(AmrExtractor.FLAG_ENABLE_INDEX_SEEKING or AmrExtractor.FLAG_ENABLE_CONSTANT_BITRATE_SEEKING)
                        .setMp3ExtractorFlags(Mp3Extractor.FLAG_ENABLE_INDEX_SEEKING or Mp3Extractor.FLAG_ENABLE_CONSTANT_BITRATE_SEEKING)
                )
            )
            .build()
    }
}

private const val TICK_INTERVAL_MS = 300L
