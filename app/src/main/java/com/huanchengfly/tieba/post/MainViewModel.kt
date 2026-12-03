package com.huanchengfly.tieba.post

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.activities.TranslucentThemeViewModel.Companion.translucentBackground
import com.huanchengfly.tieba.post.arch.stateInViewModel
import com.huanchengfly.tieba.post.components.ClipBoardLinkDetector
import com.huanchengfly.tieba.post.components.SessionManager
import com.huanchengfly.tieba.post.core.common.Dispatcher
import com.huanchengfly.tieba.post.core.common.TbDispatchers.Default
import com.huanchengfly.tieba.post.core.data.model.settings.HabitSettings
import com.huanchengfly.tieba.post.core.data.model.settings.PrivacySettings
import com.huanchengfly.tieba.post.core.data.model.settings.Settings
import com.huanchengfly.tieba.post.core.data.model.settings.Theme
import com.huanchengfly.tieba.post.core.data.model.settings.UISettings
import com.huanchengfly.tieba.post.core.data.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.core.database.model.Account
import com.huanchengfly.tieba.post.core.designsystem.theme.ExtendedColorScheme
import com.huanchengfly.tieba.post.core.media.state.VoicePlaybackState
import com.huanchengfly.tieba.post.core.media.util.ExoPlayerPool
import com.huanchengfly.tieba.post.core.ui.util.ThemeUtil
import com.huanchengfly.tieba.post.repository.ForumRepository
import com.huanchengfly.tieba.post.repository.PbPageRepository
import com.huanchengfly.tieba.post.utils.isIgnoringBatteryOptimizations
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@Immutable
data class MainUiState(
    val habitSettings: HabitSettings? = null,
    val uiSettings: UISettings? = null,
    val autoSignRestricted: Boolean = false,
    val themeColor: ExtendedColorScheme = ThemeUtil.getRawTheme(),
)

@HiltViewModel
class MainViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:Dispatcher(Default) private val dispatcher: CoroutineDispatcher,
    val settingsRepository: SettingsRepository,
    sessionManager: SessionManager,
    private val forumRepoProvider: dagger.Lazy<ForumRepository>,
    private val threadRepoProvider: dagger.Lazy<PbPageRepository>,
) : ViewModel() {

    val account: SharedFlow<Account?> = sessionManager.currentAccount

    val previewInfoFlow = ClipBoardLinkDetector.previewInfoStateFlow

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.habitSettings,
        settingsRepository.uiSettings,
        settingsRepository.signConfig.map { it.autoSign },
        ThemeUtil.getExtendedColorFlow(
            themeSettings = settingsRepository.themeSettings,
            uiSettings = settingsRepository.uiSettings,
            context = context
        ),
    ) { habitSettings, uiSettings, autoSign, themeColor ->
        // Show warning dialog when background activity is restricted
        val autoSignRestricted = autoSign && !context.isIgnoringBatteryOptimizations()
        MainUiState(habitSettings, uiSettings, autoSignRestricted, themeColor)
    }
    .flowOn(Dispatchers.Default)
    .stateInViewModel(initialValue = MainUiState())

    /**
     * Cropped wallpaper file of [Theme.TRANSLUCENT], **null** when current theme is not translucent.
     * */
    val translucentThemeBackground: StateFlow<File?> = settingsRepository.themeSettings
        .map {
            if (it.theme == Theme.TRANSLUCENT && it.transBackground != null) {
                context.translucentBackground(it.transBackground!!)
            } else {
                null
            }
        }
        .stateInViewModel(initialValue = null)

    private val privacySettings: Settings<PrivacySettings> = settingsRepository.privacySettings

    private val _playerPool: Lazy<ExoPlayerPool> = lazy { ExoPlayerPool.defaultExoPlayerPool(context) }
    val playerPool: ExoPlayerPool by _playerPool

    val voicePlaybackState: VoicePlaybackState by lazy {
        VoicePlaybackState(context, viewModelScope)
    }

    fun onCheckClipBoard() {
        viewModelScope.launch(dispatcher) {
            val setupFinished = settingsRepository.uiSettings.snapshot().setupFinished
            if (setupFinished && privacySettings.snapshot().readClipBoardLink) {
                ClipBoardLinkDetector.checkClipBoard(context, forumRepoProvider.get(), threadRepoProvider.get())
            }
        }
    }

    fun onClipBoardDetectDialogDismiss() = ClipBoardLinkDetector.clear()

    override fun onCleared() {
        if (_playerPool.isInitialized()) {
            _playerPool.value.dispose()
        }
    }
}