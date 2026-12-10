package com.huanchengfly.tieba.post.ui.page.main.notifications.list

import android.content.Context
import androidx.lifecycle.ViewModel
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.LoadStatus
import com.huanchengfly.tieba.post.arch.Page
import com.huanchengfly.tieba.post.arch.Pager
import com.huanchengfly.tieba.post.arch.PagerState
import com.huanchengfly.tieba.post.arch.pager
import com.huanchengfly.tieba.post.arch.stateInViewModel
import com.huanchengfly.tieba.post.core.common.Dispatcher
import com.huanchengfly.tieba.post.core.common.TbDispatchers.Default
import com.huanchengfly.tieba.post.core.data.model.NotificationsType
import com.huanchengfly.tieba.post.core.data.repository.user.NotificationRepository
import com.huanchengfly.tieba.post.core.data.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.core.network.model.MessageListBean.FeedItem
import com.huanchengfly.tieba.post.repository.BlockRepository
import com.huanchengfly.tieba.post.ui.models.message.MessageItemData
import com.huanchengfly.tieba.post.ui.models.message.ReplyUser
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsListViewModel.Companion.NotificationsListVmFactory
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.utils.StringUtil
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** The replies to the user and their mentions, each list loaded the first time it is shown. */
@HiltViewModel(assistedFactory = NotificationsListVmFactory::class)
class NotificationsListViewModel @AssistedInject constructor(
    @param:Assisted private val type: NotificationsType,
    @param:ApplicationContext private val context: Context,
    @param:Dispatcher(Default) private val dispatcher: CoroutineDispatcher,
    private val repo: NotificationRepository,
    private val blockRepo: BlockRepository,
    settingsRepo: SettingsRepository,
) : ViewModel() {

    private val pager: Pager<Int, MessageItemData> = pager(
        initialKey = 1,
        itemKey = { msg -> msg.lazyListItemKey },
        load = ::notificationsPaged
    )

    val state: StateFlow<PagerState<MessageItemData>> = pager.state.map { list ->
        PagerState(
            items = list.items,
            refresh = list.refresh,
            append = list.append,
            hasMore = list.hasMore,
        )
    }.stateInViewModel( SharingStarted.Eagerly, PagerState(refresh = LoadStatus.Loading))

    val hideBlocked: StateFlow<Boolean> = settingsRepo.blockSettings
        .map { it.hideBlocked }
        .stateInViewModel(initialValue = false)

    fun refresh() = pager.refresh()

    fun loadMore() = pager.loadMore()

    private suspend fun notificationsPaged(after: Int): Page<Int, MessageItemData> {
        val (hasMore, list) = repo.page(type, after)
        val data = withContext(dispatcher) {
            list.mapUiModel(context, type, blockRepo::isBlocked)
        }
        return Page(data, next = (after + 1).takeIf { hasMore} )
    }

    companion object {

        @AssistedFactory
        interface NotificationsListVmFactory {
            fun create(type: NotificationsType): NotificationsListViewModel
        }

        /**
         * Convert FeedItem bean to UI Model
         *
         * @param context application context
         * @param type notifications type
         * @param isBlocked check author, title or content is blocked
         * */
        private suspend fun List<FeedItem>.mapUiModel(
            context: Context,
            type: NotificationsType,
            isBlocked: suspend (uid: Long, content: String) -> Boolean,
        ): List<MessageItemData> {
            val isReply = type == NotificationsType.ReplyMe
            return mapNotNull {
                val isFloor = it.isFloor == "1"
                val replyUser = it.replyer!!.run {
                    ReplyUser(
                        id = id?.toLongOrNull() ?: return@mapNotNull null,
                        nameShow = nameShow ?: name ?: "",
                        avatarUrl = if (portrait.isNullOrEmpty()) null else StringUtil.getAvatarUrl(portrait),
                        isFans = isFans == "1"
                    )
                }

                // Note: conditions from NotificationsListPage, do not touch
                val title = when {
                    it.title.isNullOrEmpty() -> null

                    isReply && !isFloor -> {
                        context.getString(R.string.text_message_list_item_reply_my_thread, it.title)
                    }

                    !isReply -> it.title

                    else -> null
                }

                val quoteContent = if (!it.quoteContent.isNullOrEmpty() && isReply && isFloor) {
                    it.quoteContent!!.emoticonString
                } else {
                    null
                }

                MessageItemData(
                    replyUser = replyUser,
                    threadId = it.threadId?.toLongOrNull() ?: return@mapNotNull null,
                    postId = it.postId?.toLongOrNull() ?: return@mapNotNull null,
                    isBlocked = isBlocked(replyUser.id, it.content.orEmpty()),
                    isFloor = isFloor,
                    title = title?.emoticonString,
                    content = it.content?.emoticonString,
                    time = DateTimeUtils.fixTimestamp(it.time!!.toLong()),
                    quoteContent = quoteContent,
                    quotePid = it.quotePid?.toLongOrNull(),
                    forumName = it.forumName,
                    threadType = it.threadType,
                )
            }
        }
    }
}
