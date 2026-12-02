package com.huanchengfly.tieba.post.ui.page.settings.dislikedforums

import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.repository.DislikedForum
import com.huanchengfly.tieba.post.repository.DislikedForumRepository
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.CenterAlignedTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.states.MiuixLoadingIndicator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import javax.inject.Inject

/**
 * 服务端记录的「推荐中屏蔽的吧」（移植自 Oolong 的 DislikedForumsPage）。
 * 它与本地屏蔽规则互不隶属：这里列的是账号在推荐流里点「屏蔽：XX吧」被服务端记下的吧，
 * 取消后这些吧会重新进入推荐。
 */
data class DislikedForumsUiState(
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val forums: List<DislikedForum> = emptyList(),
    val hasMore: Boolean = false,
    val error: Throwable? = null,
)

@HiltViewModel
class DislikedForumsViewModel @Inject constructor(
    private val repository: DislikedForumRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DislikedForumsUiState())
    val uiState: StateFlow<DislikedForumsUiState> = _uiState.asStateFlow()

    private var page = 1
    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        page = 1
        _uiState.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            runCatching { repository.forums(page) }
                .onSuccess { (forums, hasMore) ->
                    _uiState.update {
                        it.copy(isLoading = false, forums = forums, hasMore = hasMore, error = null)
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e) }
                }
        }
    }

    fun loadMore() {
        val current = _uiState.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore) return
        _uiState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            val next = page + 1
            runCatching { repository.forums(next) }
                .onSuccess { (forums, hasMore) ->
                    page = next
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            forums = it.forums + forums,
                            hasMore = hasMore,
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingMore = false, error = e) }
                }
        }
    }

    /** 取消屏蔽后直接把该项从列表移除，不必重新拉整页。 */
    fun cancel(forum: DislikedForum) {
        viewModelScope.launch {
            runCatching { repository.cancel(forum.id) }
                .onSuccess {
                    _uiState.update { it.copy(forums = it.forums.filterNot { f -> f.id == forum.id }) }
                }
                .onFailure { e -> _uiState.update { it.copy(error = e) } }
        }
    }
}

@Composable
fun DislikedForumsPage(
    onBack: () -> Unit,
    /** 平板两栏时右栏自己画标题栏，本页不再重复渲染顶栏。 */
    paneMode: Boolean = false,
    viewModel: DislikedForumsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // 与其余设置二级页同一接线：列表回弹位移回填顶栏，模糊带随 contentOffset 渐入。
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()

    MyScaffold(
        topBar = {
            if (!paneMode) {
                CenterAlignedTopAppBar(
                    titleRes = R.string.title_disliked_forums,
                    navigationIcon = { BackNavigationIcon(onBackPressed = onBack) },
                    scrollBehavior = scrollBehavior,
                )
            }
        }
    ) { padding ->
        when {
            state.isLoading && state.forums.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    MiuixLoadingIndicator()
                }
            }

            state.forums.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = state.error?.message
                                ?: androidx.compose.ui.res.stringResource(R.string.disliked_forums_empty)
                        )
                        Button(onClick = viewModel::refresh) {
                            Text(text = androidx.compose.ui.res.stringResource(R.string.btn_reload))
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                        .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    contentPadding = padding,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.forums, key = { it.id }) { forum ->
                        DislikedForumRow(forum = forum, onCancel = { viewModel.cancel(forum) })
                    }
                    if (state.hasMore) {
                        item(key = "load_more") {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (state.isLoadingMore) {
                                    MiuixLoadingIndicator()
                                } else {
                                    Button(onClick = viewModel::loadMore) {
                                        Text(
                                            text = androidx.compose.ui.res.stringResource(R.string.btn_load_more)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DislikedForumRow(
    forum: DislikedForum,
    onCancel: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Avatar(data = forum.avatar, size = Sizes.Small)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = forum.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (forum.slogan.isNotBlank()) {
                    Text(
                        text = forum.slogan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Button(onClick = onCancel) {
                Text(text = androidx.compose.ui.res.stringResource(R.string.btn_cancel_dislike))
            }
        }
    }
}
