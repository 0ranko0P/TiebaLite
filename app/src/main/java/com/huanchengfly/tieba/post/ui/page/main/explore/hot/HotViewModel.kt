package com.huanchengfly.tieba.post.ui.page.main.explore.hot

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.arch.BaseStateViewModel
import com.huanchengfly.tieba.post.arch.TbLiteExceptionHandler
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.arch.emitGlobalEventSuspend
import com.huanchengfly.tieba.post.repository.ExploreRepository
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.explore.ForumMeasure
import com.huanchengfly.tieba.post.ui.models.explore.RankedForum
import com.huanchengfly.tieba.post.ui.models.explore.RankedThread
import com.huanchengfly.tieba.post.ui.models.explore.RecommendTopic
import com.huanchengfly.tieba.post.ui.models.explore.ThreadMeasure
import com.huanchengfly.tieba.post.ui.page.main.explore.ExplorePageItem
import com.huanchengfly.tieba.post.ui.page.main.explore.concern.ConcernViewModel.Companion.updateLikeStatusUiStateCommon
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private const val TAG = "HotViewModel"

private const val TopTopics = 5

@Immutable
data class HotUiState(
    val isRefreshing: Boolean = false,
    val topics: List<RecommendTopic> = emptyList(),
    val threadMeasure: ThreadMeasure = ThreadMeasure.MostRead,
    val threadRule: String = "",
    val threads: List<RankedThread>? = null, // Loading
    val switchingThreads: Boolean = false,
    val forumMeasure: ForumMeasure = ForumMeasure.MostFollowed,
    val forumRule: String = "",
    val forums: List<RankedForum>? = null, // Loading
    val switchingForums: Boolean = false,
    val error: Throwable? = null,
) : UiState

/**
 * 三段式热榜（Oolong 同款数据源）：话题榜 top5 + 帖子日榜（维度切换）+ 贴吧日榜（维度切换）。
 * 每个维度缓存一次，刷新全量重载。
 */
@Stable
@HiltViewModel
class HotViewModel @Inject constructor(
    private val exploreRepo: ExploreRepository
) : BaseStateViewModel<HotUiState>() {

    private val threadCache = mutableMapOf<ThreadMeasure, Pair<String, List<RankedThread>>>()
    private val forumCache = mutableMapOf<ForumMeasure, Pair<String, List<RankedForum>>>()

    override val errorHandler = TbLiteExceptionHandler(TAG) { _, e, _ ->
        _uiState.update { it.copy(isRefreshing = false, error = e) }
    }

    init {
        refresh()
    }

    override fun createInitialState(): HotUiState = HotUiState(isRefreshing = true)

    fun onRefresh() {
        if (!currentState.isRefreshing) refresh()
    }

    private fun refresh(): Unit = launchInVM {
        _uiState.update {
            it.copy(isRefreshing = true, error = null, threads = null, forums = null)
        }
        threadCache.clear()
        forumCache.clear()
        val current = currentState
        val topics = async { runCatching { exploreRepo.loadHotTopic(cached = false).topics } }
        val threads = async { runCatching { exploreRepo.loadThreadRanking(current.threadMeasure) } }
        val forums = async { runCatching { exploreRepo.loadForumRanking(current.forumMeasure) } }
        val results = listOf(topics.await(), threads.await(), forums.await())
        if (results.all { it.isFailure }) {
            _uiState.update {
                it.copy(isRefreshing = false, error = results.first().exceptionOrNull())
            }
            return@launchInVM
        }
        val threadData = threads.await().getOrNull()
        val forumData = forums.await().getOrNull()
        if (threadData != null) threadCache[current.threadMeasure] = threadData
        if (forumData != null) forumCache[current.forumMeasure] = forumData
        _uiState.update {
            it.copy(
                isRefreshing = false,
                topics = topics.await().getOrDefault(emptyList()).take(TopTopics),
                threadRule = threadData?.first ?: it.threadRule,
                threads = threadData?.second ?: emptyList(),
                forumRule = forumData?.first ?: it.forumRule,
                forums = forumData?.second ?: emptyList(),
            )
        }
    }

    fun onThreadMeasureSelected(measure: ThreadMeasure) {
        val previous = currentState.threadMeasure
        if (measure == previous || currentState.switchingThreads) return
        threadCache[measure]?.let { cached ->
            _uiState.update {
                it.copy(threadMeasure = measure, threadRule = cached.first, threads = cached.second)
            }
            return
        }
        _uiState.update { it.copy(threadMeasure = measure, switchingThreads = true, threads = null) }
        launchInVM {
            try {
                val data = exploreRepo.loadThreadRanking(measure)
                threadCache[measure] = data
                _uiState.update {
                    if (it.threadMeasure == measure) {
                        it.copy(threadRule = data.first, threads = data.second, switchingThreads = false)
                    } else {
                        it.copy(switchingThreads = false)
                    }
                }
            } catch (e: Throwable) {
                _uiState.update { it.copy(threadMeasure = previous, switchingThreads = false) }
            }
        }
    }

    fun onForumMeasureSelected(measure: ForumMeasure) {
        val previous = currentState.forumMeasure
        if (measure == previous || currentState.switchingForums) return
        forumCache[measure]?.let { cached ->
            _uiState.update {
                it.copy(forumMeasure = measure, forumRule = cached.first, forums = cached.second)
            }
            return
        }
        _uiState.update { it.copy(forumMeasure = measure, switchingForums = true, forums = null) }
        launchInVM {
            try {
                val data = exploreRepo.loadForumRanking(measure)
                forumCache[measure] = data
                _uiState.update {
                    if (it.forumMeasure == measure) {
                        it.copy(forumRule = data.first, forums = data.second, switchingForums = false)
                    } else {
                        it.copy(switchingForums = false)
                    }
                }
            } catch (e: Throwable) {
                _uiState.update { it.copy(forumMeasure = previous, switchingForums = false) }
            }
        }
    }

    /** 日榜里关注贴吧：先乐观更新，失败回滚。 */
    fun onFollowForum(forum: RankedForum) {
        if (forum.liked) return
        _uiState.update {
            it.copy(forums = it.forums?.map { f -> if (f.id == forum.id) f.copy(liked = true) else f })
        }
        launchInVM {
            try {
                exploreRepo.followForum(forum.id, forum.name)
            } catch (e: Throwable) {
                _uiState.update {
                    it.copy(forums = it.forums?.map { f -> if (f.id == forum.id) f.copy(liked = false) else f })
                }
            }
        }
    }

    fun onThreadLikeClicked(ranked: RankedThread) {
        val thread = ranked.thread
        launchInVM {
            val selectedMeasure = currentState.threadMeasure
            val success = updateLikeStatusUiStateCommon(
                thread = thread,
                onRequestLikeThread = { exploreRepo.onLikeThread(it, ExplorePageItem.Hot) },
                onEvent = ::emitGlobalEventSuspend
            ) { threadId, liked, loading ->
                _uiState.update { state ->
                    if (state.threadMeasure == selectedMeasure && state.threads != null) {
                        state.copy(
                            threads = state.threads.map { r ->
                                if (r.thread.id == threadId) {
                                    r.copy(
                                        thread = r.thread.copy(
                                            like = r.thread.like.updateLikeStatus(liked).setLoading(loading)
                                        )
                                    )
                                } else r
                            }
                        )
                    } else state
                }
            }
            if (success) {
                threadCache[selectedMeasure]?.let { (rule, list) ->
                    threadCache[selectedMeasure] = rule to list.map { r ->
                        if (r.thread.id == thread.id) {
                            r.copy(thread = r.thread.copy(like = r.thread.like.updateLikeStatus(!thread.liked)))
                        } else r
                    }
                }
            }
        }
    }

    /** 从帖子页返回时同步点赞状态。 */
    fun onThreadResult(threadId: Long, like: Like) {
        launchInVM {
            val measure = currentState.threadMeasure
            _uiState.update { state ->
                state.copy(
                    threads = state.threads?.map { r ->
                        if (r.thread.id == threadId) r.copy(thread = r.thread.copy(like = like)) else r
                    }
                )
            }
            threadCache[measure]?.let { (rule, list) ->
                threadCache[measure] = rule to list.map { r ->
                    if (r.thread.id == threadId) r.copy(thread = r.thread.copy(like = like)) else r
                }
            }
            // 日榜只存在内存缓存里，没有本地热帖缓存需要同步。
        }
    }
}
