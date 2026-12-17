package com.huanchengfly.tieba.post.repository

import androidx.compose.ui.util.fastMap
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.huanchengfly.tieba.post.core.common.ktx.unsafeLazy
import com.huanchengfly.tieba.post.core.data.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.core.database.dao.ForumHistoryDao
import com.huanchengfly.tieba.post.core.database.dao.ThreadFloorHistoryPojo
import com.huanchengfly.tieba.post.core.database.dao.ThreadHistoryDao
import com.huanchengfly.tieba.post.core.database.dao.TransactionRunner
import com.huanchengfly.tieba.post.core.database.dao.UserProfileDao
import com.huanchengfly.tieba.post.core.database.model.ForumHistory
import com.huanchengfly.tieba.post.core.database.model.History
import com.huanchengfly.tieba.post.core.database.model.ThreadHistory
import com.huanchengfly.tieba.post.core.database.model.UserProfile
import com.huanchengfly.tieba.post.utils.StringUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that manages history data.
 * */
@Singleton
class HistoryRepository @Inject constructor(
    private val threadHistoryDao: ThreadHistoryDao,
    private val forumHistoryDao: ForumHistoryDao,
    private val userProfileDao: UserProfileDao,
    private val transactionRunner: TransactionRunner,
    settingsRepository: SettingsRepository,
) {

    private val privacySettings = settingsRepository.privacySettings

    private val defaultConfig by unsafeLazy {
        PagingConfig(pageSize = 20, prefetchDistance = 4, maxSize = 80)
    }

    fun getForumHistoryTop10(): Flow<List<ForumHistory>> = forumHistoryDao.observeTop(limit = 10)

    fun getForumHistory(config: PagingConfig = defaultConfig): Flow<PagingData<ForumHistory>> {
        return Pager(
            config = config,
            pagingSourceFactory = { forumHistoryDao.pagingSource() }
        ).flow
    }

    fun getThreadHistory(config: PagingConfig = defaultConfig): Flow<PagingData<ThreadHistory>> {
        return Pager(
            config = config,
            pagingSourceFactory = { threadHistoryDao.pagingSourceSorted() }
        ).flow
    }

    fun getUserHistory(config: PagingConfig = defaultConfig): Flow<PagingData<UserHistory>> {
        return Pager(
            config = config,
            pagingSourceFactory = { userProfileDao.pagingSourceSorted() }
        )
        .flow
        .map { it.map(transform = ::mapUiModel) }
        .flowOn(Dispatchers.Default)
    }

    fun searchForum(query: String): Flow<PagingData<ForumHistory>> {
        return Pager(
            config = defaultConfig,
            pagingSourceFactory = { forumHistoryDao.pagingSourceSearch(query) }
        ).flow
    }

    fun searchThread(query: String): Flow<PagingData<ThreadHistory>> {
        return Pager(
            config = defaultConfig,
            pagingSourceFactory = { threadHistoryDao.pagingSourceSearch(query) }
        ).flow
    }

    fun searchUser(query: String): Flow<PagingData<UserHistory>> {
        return Pager(
            config = defaultConfig,
            pagingSourceFactory = { userProfileDao.pagingSourceSearch(query) }
        )
        .flow
        .map { it.map(transform = ::mapUiModel) }
        .flowOn(Dispatchers.Default)
    }

    suspend fun getThreadReadingHistory(threadId: Long): ThreadFloorHistoryPojo? {
        return threadHistoryDao.getFloorHistoryByThreadId(threadId)?.takeIf { it.floor > 0 }
    }

    suspend fun saveHistory(history: History) {
        if (!privacySettings.snapshot().keepHistory) return

        withContext(NonCancellable) {
            when (history) {
                is ThreadHistory -> threadHistoryDao.upsert(history)

                is ForumHistory -> forumHistoryDao.upsert(history)

                // is UserHistory

                else -> throw RuntimeException()
            }
        }
    }

    suspend fun deleteHistory(history: History) {
        withContext(NonCancellable) {
            when (history) {
                is ThreadHistory -> threadHistoryDao.deleteById(threadId = history.id)

                is ForumHistory -> forumHistoryDao.deleteById(forumId = history.id)

                is UserHistory -> userProfileDao.deleteById(uid = history.id)

                else -> throw RuntimeException()
            }
        }
    }

    suspend fun deleteHistory(historyList: List<History>) {
        val ids = historyList.fastMap { it.id }
        withContext(NonCancellable) {
            when (historyList.first()) {
                is ThreadHistory -> threadHistoryDao.deleteByIdList(ids)

                is ForumHistory -> forumHistoryDao.deleteByIdList(ids)

                is UserHistory -> userProfileDao.deleteByIdList(ids)

                else -> throw RuntimeException()
            }
        }
    }

    suspend fun deleteAll() = transactionRunner {
        threadHistoryDao.deleteAll()
        forumHistoryDao.deleteAll()
        userProfileDao.deleteAll()
    }
}

class UserHistory(
    override val id: Long,
    override val avatar: String,
    override val name: String,
    val username: String?,
    override val timestamp: Long
) : History()

private fun mapUiModel(profile: UserProfile): UserHistory = with(profile) {
    val displayName = nickname ?: name
    UserHistory(
        id = uid,
        avatar = StringUtil.getAvatarUrl(portrait),
        name = displayName,
        username = name.takeIf { it.isNotEmpty() && it != displayName },
        timestamp = lastVisit
    )
}
