package com.huanchengfly.tieba.post.ui.page.main.home

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.BaseStateViewModel
import com.huanchengfly.tieba.post.arch.TbLiteExceptionHandler
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.arch.stateInViewModel
import com.huanchengfly.tieba.post.components.SessionManager
import com.huanchengfly.tieba.post.core.data.model.settings.Settings
import com.huanchengfly.tieba.post.core.data.model.settings.UISettings
import com.huanchengfly.tieba.post.core.data.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.core.database.model.Account
import com.huanchengfly.tieba.post.core.database.model.ForumHistory
import com.huanchengfly.tieba.post.core.network.exception.LoginExpiredException
import com.huanchengfly.tieba.post.core.network.exception.TiebaNotLoggedInException
import com.huanchengfly.tieba.post.repository.HistoryRepository
import com.huanchengfly.tieba.post.repository.HomeRepository
import com.huanchengfly.tieba.post.repository.user.OKSignRepository
import com.huanchengfly.tieba.post.ui.models.LikedForum
import com.huanchengfly.tieba.post.utils.NotificationUtils
import com.huanchengfly.tieba.post.utils.StringUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private const val TAG = "HomeViewModel"

/**
 * Ui State for Home Page
 *
 * @param isLoading loading forum list
 * @param error throwable error
 * */
@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val error: Throwable? = null,
) : UiState

@HiltViewModel
@Stable
class HomeViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val homeRepo: HomeRepository,
    private val okSignRepo: OKSignRepository,
    historyRepo: HistoryRepository,
    settingsRepo: SettingsRepository,
    private val sessionManager: SessionManager,
) : BaseStateViewModel<HomeUiState>() {

    private val uiSettings: Settings<UISettings> = settingsRepo.uiSettings

    override val errorHandler = TbLiteExceptionHandler(TAG) { _, e, _ ->
        _uiState.update { it.copy(isLoading = false, error = e) }
    }

    /**
     * PagingData of user forums.
     * */
    val forums: Flow<PagingData<LikedForum>> = homeRepo.getLikedForums(pinned = false)
        .catch { e -> errorHandler.handleException(currentCoroutineContext(), e) }
        .cachedIn(viewModelScope)

    /**
     * PagingData of pinned top forums.
     *
     * @see onPinnedForumChanged
     * */
    val pinnedForums: Flow<PagingData<LikedForum>> = homeRepo.getLikedForums(pinned = true)
        .catch { e -> errorHandler.handleException(currentCoroutineContext(), e) }
        .cachedIn(viewModelScope)

    /**
     * Recent forum history.
     *
     * @see SettingsRepository.uiSettings
     * */
    @OptIn(ExperimentalCoroutinesApi::class)
    val historyFlow: StateFlow<List<ForumHistory>?> = settingsRepo.uiSettings
        .map { it.showHistoryInHome }
        .distinctUntilChanged()
        .flatMapLatest { showHistory ->
            if (showHistory) historyRepo.getForumHistoryTop10() else flowOf(emptyList())
        }
        .stateInViewModel(started = SharingStarted.Lazily, initialValue = null)

    val isOkSignWorkerRunning: SharedFlow<Boolean>
        get() = okSignRepo.isOKSignWorkerRunning

    init {
        refreshInternal(cached = true)
    }

    override fun createInitialState(): HomeUiState = HomeUiState(isLoading = true)

    private fun refreshInternal(cached: Boolean): Unit = launchInVM {
        _uiState.update { HomeUiState(isLoading = true) }
        try {
            homeRepo.refresh(cached)
        } catch (e: LoginExpiredException) {
            val account = sessionManager.currentAccount.firstOrNull()
            sessionManager.switchAccount(uid = -1)
            if (NotificationUtils.checkPermission((context))) {
                notifyLoginExpire(msg = e.message, account)
            } else {
                throw e
            }
        } catch (_: TiebaNotLoggedInException) {
            // Ignore
        }
        delay(200) // wait 200ms for data mapping in forumListsFlow
        _uiState.update { it.copy(isLoading = false, error = null) }
    }

    fun onRefresh() {
        if (!currentState.isLoading) refreshInternal(cached = false)
    }

    fun onDislikeForum(forum: LikedForum): Unit = launchInVM {
        homeRepo.requestDislikeForum(forum)
    }

    fun onPinnedForumChanged(forum: LikedForum, isTop: Boolean): Unit = launchInVM {
        if (isTop) {
            homeRepo.addTopForum(forum)
        } else {
            homeRepo.removeTopForum(forum)
        }
    }

    fun onListModeChanged() = uiSettings.save { it.copy(homeForumList = !it.homeForumList) }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun notifyLoginExpire(msg: String, account: Account?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationUtils.createChannel(
                channelId = NotificationUtils.CHANNEL_ID_ACCOUNT,
                name = context.getString(R.string.title_account_manage),
                importance = NotificationManagerCompat.IMPORTANCE_HIGH
            )
        }

        NotificationUtils.notificationManager.notify(
            NotificationUtils.ID_LOGIN_EXPIRE,
            NotificationCompat.Builder(context, NotificationUtils.CHANNEL_ID_ACCOUNT)
                .setContentTitle(msg)
                .setTicker(msg)
                .setContentText(StringUtil.getUserNameString(false, account?.name ?: "", account?.nickname))
                .setSmallIcon(R.drawable.ic_launcher_new_monochrome)
                .setOnlyAlertOnce(true)
                .build()
        )
    }
}
