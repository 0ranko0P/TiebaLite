package com.huanchengfly.tieba.post.ui.page.chat

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.im.ImManager
import com.huanchengfly.tieba.post.im.ImStore
import com.huanchengfly.tieba.post.models.database.ImSession
import com.huanchengfly.tieba.post.utils.AccountUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

sealed interface ChatListUiIntent : UiIntent {
    data object Refresh : ChatListUiIntent
}

sealed interface ChatListPartialChange : PartialChange<ChatListUiState> {
    data class Success(val sessions: List<ImSession>) : ChatListPartialChange {
        override fun reduce(oldState: ChatListUiState): ChatListUiState =
            oldState.copy(sessions = sessions.toImmutableList(), refreshing = false)
    }
}

@Immutable
data class ChatListUiState(
    val sessions: ImmutableList<ImSession> = persistentListOf(),
    val refreshing: Boolean = false,
) : UiState

@Stable
@HiltViewModel
class ChatListViewModel @Inject constructor() :
    BaseViewModel<ChatListUiIntent, ChatListPartialChange, ChatListUiState, Nothing>() {
    override fun createInitialState(): ChatListUiState = ChatListUiState()
    override fun createPartialChangeProducer(): PartialChangeProducer<ChatListUiIntent, ChatListPartialChange, ChatListUiState> =
        ChatListPartialChangeProducer
}

/** 进入页时尝试同步一次，随后持续订阅 Room；新消息落库会立即刷新列表。 */
@OptIn(ExperimentalCoroutinesApi::class)
private object ChatListPartialChangeProducer :
    PartialChangeProducer<ChatListUiIntent, ChatListPartialChange, ChatListUiState> {
    override fun toPartialChangeFlow(intentFlow: Flow<ChatListUiIntent>): Flow<ChatListPartialChange> =
        intentFlow.flatMapLatest {
            when (it) {
                ChatListUiIntent.Refresh -> flow {
                    runCatching { ImManager.pullMessages() }
                    val uid = AccountUtil.getLoginInfo()?.uid?.toString().orEmpty()
                    ImStore.getSessionFlow(uid).collect { sessions ->
                        emit(ChatListPartialChange.Success(sessions))
                    }
                }
            }
        }
}
