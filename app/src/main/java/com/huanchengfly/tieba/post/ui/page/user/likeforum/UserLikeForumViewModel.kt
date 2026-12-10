package com.huanchengfly.tieba.post.ui.page.user.likeforum

import androidx.lifecycle.ViewModel
import com.huanchengfly.tieba.post.arch.LoadStatus
import com.huanchengfly.tieba.post.arch.Page
import com.huanchengfly.tieba.post.arch.PagerState
import com.huanchengfly.tieba.post.arch.pager
import com.huanchengfly.tieba.post.arch.stateInViewModel
import com.huanchengfly.tieba.post.repository.UserProfileRepository
import com.huanchengfly.tieba.post.ui.models.user.UserLikeForum
import com.huanchengfly.tieba.post.ui.page.user.likeforum.UserLikeForumViewModel.Companion.UserLikeForumVmFactory
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

@HiltViewModel(assistedFactory = UserLikeForumVmFactory::class)
class UserLikeForumViewModel @AssistedInject constructor(
    @Assisted val uid: Long,
    private val userProfileRepo: UserProfileRepository,
) : ViewModel() {

    private val pager = pager(initialKey = 1, itemKey = { it.id }, load = ::forumPaged)

    val state: StateFlow<PagerState<UserLikeForum>> = pager.state.map { list ->
        PagerState(
            items = list.items,
            refresh = list.refresh,
            append = list.append,
            hasMore = list.hasMore,
            loaded = list.loaded,
        )
    }.stateInViewModel(SharingStarted.Eagerly, PagerState(refresh = LoadStatus.Loading))

    fun refresh() = pager.refresh()

    fun loadMore() = pager.loadMore()

    private suspend fun forumPaged(page: Int): Page<Int, UserLikeForum> {
        val (forums, hasMore) = userProfileRepo.loadUserLikeForum(uid, page)
        return Page(forums, next = (page + 1).takeIf { hasMore })
    }

    companion object {
        @AssistedFactory
        interface UserLikeForumVmFactory {
            fun create(uid: Long): UserLikeForumViewModel
        }
    }
}