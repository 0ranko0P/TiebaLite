package com.huanchengfly.tieba.post.ui.page.history

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.insertSeparators
import androidx.paging.map
import com.huanchengfly.tieba.post.core.common.Dispatcher
import com.huanchengfly.tieba.post.core.common.TbDispatchers.Default
import com.huanchengfly.tieba.post.core.database.model.History
import com.huanchengfly.tieba.post.repository.HistoryRepository
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class HistoryViewModel @Inject constructor(
    @param:ApplicationContext val context: Context,
    @param:Dispatcher(Default) val dispatcher: CoroutineDispatcher,
    private val historyRepo: HistoryRepository
) : ViewModel() {

    val forumHistory: Flow<PagingData<HistoryUiModel>> = historyRepo.getForumHistory()
        .mapUiModel()
        .flowOn(dispatcher)
        .cachedIn(viewModelScope)

    val threadHistory: Flow<PagingData<HistoryUiModel>> = historyRepo.getThreadHistory()
        .mapUiModel()
        .flowOn(dispatcher)
        .cachedIn(viewModelScope)

    val userHistory: Flow<PagingData<HistoryUiModel>> = historyRepo.getUserHistory()
        .mapUiModel()
        .flowOn(dispatcher)
        .cachedIn(viewModelScope)

    private val _queryString: MutableStateFlow<String> = MutableStateFlow("")
    val queryString: StateFlow<String> = _queryString.asStateFlow()

    private val queryFlow: Flow<String> = _queryString
        .debounce(300.milliseconds)
        .distinctUntilChanged()

    val queryForum: Flow<PagingData<HistoryUiModel>> = buildQueryFlow(historyRepo::searchForum)

    val queryThread: Flow<PagingData<HistoryUiModel>> = buildQueryFlow(historyRepo::searchThread)

    val queryUser: Flow<PagingData<HistoryUiModel>> = buildQueryFlow(historyRepo::searchUser)

    private val _updating: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val updating: StateFlow<Boolean> = _updating.asStateFlow()

    private inline fun update(crossinline block: suspend CoroutineScope.() -> Unit) {
        if (!_updating.value) {
            viewModelScope.launch(dispatcher) {
                _updating.update { true }
                block()
                _updating.update { false }
            }
        }
    }

    fun onDelete(historyList: List<History>) = update {
        if (historyList.size > 1) {
            historyRepo.deleteHistory(historyList)
        } else {
            historyRepo.deleteHistory(historyList.first())
        }
    }

    /**
     * Called when delete all button clicked
     * */
    fun onDeleteAll() = update {
        historyRepo.deleteAll()
    }

    fun onQueryChange(query: String) {
        _queryString.value = query
    }

    private fun <T: History> buildQueryFlow(
        transform: (value: String) -> Flow<PagingData<T>>
    ): Flow<PagingData<HistoryUiModel>> = queryFlow
        .flatMapLatest {
            if (it.isNotEmpty() && it.isNotBlank()) {
                transform(it)
            } else {
                flowOf(PagingData.empty())
            }
        }
        .mapUiModel()
        .flowOn(dispatcher)
        .cachedIn(viewModelScope)

    /**
     * Map history entity to UI Model with formatted time separators.
     * */
    private fun <T: History> Flow<PagingData<T>>.mapUiModel(): Flow<PagingData<HistoryUiModel>> = map { pagingData ->
        pagingData
            .map { HistoryUiModel.Item(history = it) }
            .insertSeparators { before, after ->
                val afterTime = after?.history?.timestamp
                val beforeTime = before?.history?.timestamp ?: 0
                if (afterTime != null && !DateTimeUtils.isSameDay(afterTime, beforeTime)) {
                    HistoryUiModel.DateHeader(
                        DateTimeUtils.getRelativeDayString(context, timestamp = afterTime)
                    )
                } else {
                    null
                }
            }
    }
}

sealed interface HistoryUiModel {

    data class Item(val history: History): HistoryUiModel

    data class DateHeader(val date: String): HistoryUiModel
}