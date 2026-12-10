package com.huanchengfly.tieba.post.ui.page.user.edit

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.arch.BaseStateViewModel
import com.huanchengfly.tieba.post.arch.LoadStatus
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.components.SessionManager
import com.huanchengfly.tieba.post.core.network.exception.getErrorMessage
import com.huanchengfly.tieba.post.repository.UserProfileRepository
import com.huanchengfly.tieba.post.ui.models.user.EditProfile
import com.huanchengfly.tieba.post.utils.StringUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@Immutable
data class EditProfileState(
    val load: LoadStatus = LoadStatus.Idle,
    val avatarUrl: String? = null,
    val name: String = "",
    val tbAge: String = "0",
    val edit: EditProfile? = null,
    val isSubmitting: Boolean = false,
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val userProfileRepo: UserProfileRepository,
) : BaseStateViewModel<EditProfileState>() {

    init {
        refresh()
    }

    override fun createInitialState() = EditProfileState()

    fun refresh() = viewModelScope.launch {
        _uiState.update { it.copy(load = LoadStatus.Loading) }

        runCatching { sessionManager.refreshCurrent(force = true) }
            .onSuccess { account ->
                _uiState.update {
                    it.copy(
                        load = LoadStatus.Idle,
                        avatarUrl = StringUtil.getAvatarUrl(account.portrait),
                        name = account.name,
                        tbAge = account.tbAge.toString(),
                        edit = it.edit ?: EditProfile(
                            nickName = account.nickname ?: account.name,
                            sex = account.sex,
                            birthdayShowStatus = account.birthdayShow,
                            birthdayTime = account.birthdayTime * 1000L,
                            intro = account.intro,
                        ),
                    )
                }
            }
            .onFailure { e -> _uiState.update { it.copy(load = LoadStatus.Error(e)) } }
    }

    fun onSubmitProfile(newProfile: EditProfile) {
        val snapshot = currentState
        if (!snapshot.isSubmitting) _uiState.update { it.copy(isSubmitting = true) } else return

        launchInVM {
            runCatching { userProfileRepo.requestProfileUpdate(newProfile) }
                .onSuccess {
                    sendUiEvent(EditProfileEvent.SubmitSuccess)
                    _uiState.update { it.copy(edit = newProfile, isSubmitting = false) }
                }
                .onFailure { e ->
                    sendUiEvent(EditProfileEvent.SubmitFail(message = e.getErrorMessage()))
                    _uiState.update { it.copy(isSubmitting = false) }
                }
        }
    }

    fun onUploadPortrait(picture: File) {
        val snapshot = currentState
        if (!snapshot.isSubmitting) _uiState.update { it.copy(isSubmitting = true) } else return

        launchInVM {
            runCatching { userProfileRepo.uploadPortrait(picture) }
                .onSuccess { inReview ->
                    if (inReview.isNullOrEmpty()) {
                        refresh()
                    } else {
                        sendUiEvent(EditProfileEvent.UploadPortrait(inReview))
                    }
                }
                .onFailure { e ->
                    sendUiEvent(EditProfileEvent.UploadPortrait(e.getErrorMessage()))
                    _uiState.update { it.copy(isSubmitting = false) }
                }
            _uiState.update { it.copy(isSubmitting = false) }
        }
    }
}

sealed interface EditProfileEvent : UiEvent {

    data object SubmitSuccess : EditProfileEvent

    data class SubmitFail(val message: String) : EditProfileEvent

    data class UploadPortrait(val message: String) : EditProfileEvent
}
