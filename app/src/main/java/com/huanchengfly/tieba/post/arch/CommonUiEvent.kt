package com.huanchengfly.tieba.post.arch

import com.huanchengfly.tieba.post.core.network.exception.getErrorCode
import com.huanchengfly.tieba.post.core.network.exception.getErrorMessage

sealed interface CommonUiEvent : UiEvent {

    data object FeatureUnavailable : CommonUiEvent

    data object NavigateUp : CommonUiEvent

    data class ToastError(override val message: CharSequence, val code: Int): Toast(message) {
        constructor(e: Throwable) : this(message = e.getErrorMessage(), code = e.getErrorCode())
    }

    open class Toast(
        open val message: CharSequence,
        val length: Int = android.widget.Toast.LENGTH_SHORT
    ) : CommonUiEvent
}
