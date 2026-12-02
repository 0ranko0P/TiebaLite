package com.huanchengfly.tieba.post.ui.page.forum.searchpost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 吧内搜索覆盖层的历史数据源：与吧内搜索结果页共用 SearchRepository 的帖子历史。 */
@HiltViewModel
class ForumSearchHomeViewModel @Inject constructor(
    private val searchRepo: SearchRepository
) : ViewModel() {

    fun histories(forumId: Long): Flow<List<String>> = searchRepo.getPostHistoryFlow(forumId)

    fun deleteHistory(forumId: Long, history: String) {
        viewModelScope.launch { runCatching { searchRepo.deletePostHistory(forumId, history) } }
    }

    fun clearHistory(forumId: Long) {
        viewModelScope.launch { runCatching { searchRepo.clearPostHistory(forumId) } }
    }
}
