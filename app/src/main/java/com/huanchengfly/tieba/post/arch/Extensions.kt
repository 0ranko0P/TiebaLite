@file:Suppress("NOTHING_TO_INLINE", "ComposableNaming")

package com.huanchengfly.tieba.post.arch

import android.content.Context
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.App.Companion.AppBackgroundScope
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.reflect.KProperty1

fun <T> Flow<T>.collectIn(
    lifecycleOwner: LifecycleOwner,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    collector: FlowCollector<T>
): Job = lifecycleOwner.lifecycleScope.launch {
    flowWithLifecycle(lifecycleOwner.lifecycle, minActiveState).collect(collector)
}

@Composable
inline fun <reified T : UiState, A> Flow<T>.collectPartialAsState(
    prop1: KProperty1<T, A>,
    initial: A,
): State<A> {
    return produceState(
        initialValue = initial,
        key1 = this,
        key2 = prop1,
        key3 = initial
    ) {
        this@collectPartialAsState
            .map {
                prop1.get(it)
            }
            .distinctUntilChanged()
            .collect {
                value = it
            }
    }
}

fun <T> Flow<T>.shareInBackground(
    started: SharingStarted = SharingStarted.WhileSubscribed(5_000),
    replay: Int = 1
): SharedFlow<T> = shareIn(AppBackgroundScope, started, replay)

context(vm: ViewModel)
inline fun <T> Flow<T>.stateInViewModel(
    started: SharingStarted = SharingStarted.WhileSubscribed(5_000),
    initialValue: T
): StateFlow<T> =
    stateIn(scope = vm.viewModelScope, started, initialValue)

@Composable
inline fun <E: UiEvent> Flow<E>.collectUiEventWithLifecycle(
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    crossinline collector: suspend Context.(E) -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(this, lifecycleOwner.lifecycle) {
        flowWithLifecycle(lifecycleOwner.lifecycle, minActiveState).collect { event ->
            context.collector(event)
        }
    }
}

@Composable
fun <E: UiEvent> Flow<E>.collectCommonUiEventWithLifecycle(
    onToast: ((CharSequence) -> Unit)? = null,
    onNavigateUp: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    collectUiEventWithLifecycle {
        if (it !is CommonUiEvent) return@collectUiEventWithLifecycle
        val showToast = onToast ?: context::toastShort
        when (it) {
            is CommonUiEvent.FeatureUnavailable -> showToast(context.getString(R.string.toast_feature_unavailable))

            is CommonUiEvent.NavigateUp -> onNavigateUp?.invoke()

            is CommonUiEvent.ToastError -> showToast(getString(R.string.toast_exception, it.message))

            is CommonUiEvent.Toast -> showToast(it.message)
        }
    }
}

val TopAppBarScrollBehavior.isOverlapping: Boolean
    get() = state.overlappedFraction > 0.01f

val TopAppBarScrollBehavior.isFullyCollapsed: Boolean
    get() = state.collapsedFraction == 1.0f

inline fun List<TopAppBarScrollBehavior>.isOverlapping(pagerState: PagerState): Boolean {
    return this.getOrNull(pagerState.currentPage)?.isOverlapping ?: false
}

/**
 * Replacement of [PagerState.isScrollInProgress]
 * */
val PagerState.isScrolling: Boolean
    get() = currentPageOffsetFraction != 0f

val PagerState.isFirstPage
    get() = currentPage == 0

val PagerState.isLastPage
    get() = currentPage == pageCount - 1
