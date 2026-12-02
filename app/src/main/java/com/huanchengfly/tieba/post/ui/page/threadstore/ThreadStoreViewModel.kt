package com.huanchengfly.tieba.post.ui.page.threadstore

import androidx.compose.runtime.Immutable
import androidx.compose.ui.util.fastFilter
import androidx.compose.ui.util.fastMap
import androidx.compose.ui.util.fastMapNotNull
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseStateViewModel
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.TbLiteExceptionHandler
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.repository.ThreadStoreRepository
import com.huanchengfly.tieba.post.ui.models.ThreadStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Immutable
data class ThreadStoreUiState(
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val currentPage: Int = 1,
    val data: List<ThreadStore> = emptyList(),
    val error: Throwable? = null
) : UiState {

    val isEmpty: Boolean
        get() = data.isEmpty()
}

@HiltViewModel
class ThreadStoreViewModel @Inject constructor(
    private val threadStoreRepo: ThreadStoreRepository
) : BaseStateViewModel<ThreadStoreUiState>() {

    override val errorHandler = TbLiteExceptionHandler(TAG) { context, e, suppressed ->
        if (suppressed && !currentState.isEmpty) {
            _uiState.update { it.copy(isRefreshing = false, isLoadingMore = false, error = null) }
            sendUiEvent(CommonUiEvent.ToastError(e))
        } else {
            _uiState.update { it.copy(isRefreshing = false, isLoadingMore = false, error = e) }
        }
    }

    private var loadMoreJob: Job? = null

    init {
        refreshInternal()
    }

    override fun createInitialState(): ThreadStoreUiState = ThreadStoreUiState()

    private fun refreshInternal(): Unit = launchInVM {
        loadMoreJob?.cancel()
        // Preserve the current page while refreshing so PullToRefresh can animate above it.
        _uiState.update { it.copy(isRefreshing = true, isLoadingMore = false, error = null) }
        val data = threadStoreRepo.load()
        _uiState.update { ThreadStoreUiState(data = data, hasMore = data.hasMore) }
        sendUiEvent(ThreadStoreUiEvent.RefreshSuccess)
    }

    fun onRefresh() {
        if (currentState.isRefreshing) return else refreshInternal()
    }

    fun onLoadMore() {
        val oldState = currentState
        if (oldState.isLoadingMore || oldState.isRefreshing || !oldState.hasMore) {
            return
        } else {
            _uiState.update { oldState.copy(isLoadingMore = true) }
        }
        loadMoreJob = launchJobInVM {
            val nextPage = oldState.currentPage + 1
            val data = threadStoreRepo.load(page = nextPage)
            ensureActive()
            if (data.isEmpty()) {
                _uiState.update { it.copy(isLoadingMore = false, hasMore = false) }
            } else {
                val newData = withContext(Dispatchers.Default) { oldState.data + data }
                _uiState.update {
                    ThreadStoreUiState(currentPage = nextPage, data = newData, hasMore = data.hasMore)
                }
            }
        }
    }

    fun onDelete(thread: ThreadStore) {
        viewModelScope.launch {
            val oldThreads = currentState.data
            val newThreads = withContext(Dispatchers.Default) {
                oldThreads.fastFilter { it.id != thread.id }
            }
            _uiState.update { it.copy(data = newThreads) }

            // 帖子已被删除：服务端取消收藏必然失败（帖子不存在），失败回滚会让这一条
            // 又冒回来，看起来就是"删不掉的收藏"。这类只做本地移除即可。
            if (thread.isDeleted) {
                emitUiEvent(ThreadStoreUiEvent.Delete.Success)
                return@launch
            }

            threadStoreRepo.remove(thread)
                .onFailure { e ->
                    emitUiEvent(ThreadStoreUiEvent.Delete.Failure(e.getErrorMessage()))
                    // Revert changes now
                    _uiState.update { it.copy(data = oldThreads) }
                }
                .onSuccess { emitUiEvent(ThreadStoreUiEvent.Delete.Success) }
        }
    }

    fun onThreadResult(threadId: Long, markedPostId: Long?) = launchInVM {
        val newData = withContext(Dispatchers.Default) {
            if (markedPostId != null) {
                // Update
                currentState.data.fastMap {
                    when {
                        // No changes, return null list
                        it.id == threadId && it.markPid == markedPostId -> return@withContext null
                        it.id == threadId -> it.copy(markPid = markedPostId)
                        else -> it
                    }
                }
            } else {
                // Filter out
                currentState.data.fastMapNotNull { if (it.id != threadId) it else null }
            }
        }
        if (newData != null) {
            _uiState.update { it.copy(data = newData) }
        }
    }

    companion object {

        private const val TAG = "ThreadStoreViewModel"

        private val List<ThreadStore>.hasMore: Boolean
            get() = this.size == ThreadStoreRepository.LOAD_LIMIT // Result reached limit
    }
}
