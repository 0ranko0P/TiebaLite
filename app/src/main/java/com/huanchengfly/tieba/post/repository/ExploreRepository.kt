package com.huanchengfly.tieba.post.repository

import android.util.SparseArray
import androidx.collection.LruCache
import com.huanchengfly.tieba.post.api.HotRankingQuery
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.retrofit.RetrofitTiebaApi
import com.huanchengfly.tieba.post.api.models.protos.abstractText
import com.huanchengfly.tieba.post.api.models.protos.hotThreadList.HotThreadListResponseData
import com.huanchengfly.tieba.post.api.models.protos.personalized.DislikeReason
import com.huanchengfly.tieba.post.api.models.protos.personalized.PersonalizedResponseData
import com.huanchengfly.tieba.post.api.models.protos.userLike.ConcernData
import com.huanchengfly.tieba.post.api.models.protos.userLike.UserLikeResponseData
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.di.ApplicationScope
import com.huanchengfly.tieba.post.repository.source.local.ExploreLocalDataSource
import com.huanchengfly.tieba.post.repository.source.network.ExploreNetworkDataSource
import com.huanchengfly.tieba.post.repository.source.network.ForumNetworkDataSource
import com.huanchengfly.tieba.post.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.ui.models.Author
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.LikeZero
import com.huanchengfly.tieba.post.ui.models.SimpleForum
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.models.explore.Dislike
import com.huanchengfly.tieba.post.ui.models.explore.ForumMeasure
import com.huanchengfly.tieba.post.ui.models.explore.HotTab
import com.huanchengfly.tieba.post.ui.models.explore.HotTopicData
import com.huanchengfly.tieba.post.ui.models.explore.RankedForum
import com.huanchengfly.tieba.post.ui.models.explore.RankedThread
import com.huanchengfly.tieba.post.ui.models.explore.RecommendTopic
import com.huanchengfly.tieba.post.ui.models.explore.ThreadMeasure
import com.huanchengfly.tieba.post.ui.models.explore.toRankedThreadItem
import com.huanchengfly.tieba.post.ui.page.main.explore.ExplorePageItem
import com.huanchengfly.tieba.post.ui.widgets.compose.buildThreadContent
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.StringUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

class UserLikeThreads(
    val requestUnix: Long,
    val pageTag: String,
    val hasMore: Boolean,
    val threads: List<ThreadItem>
)

@Singleton
class ExploreRepository @Inject constructor(
    @ApplicationScope private val scope: CoroutineScope,
    private val localDataSource: ExploreLocalDataSource,
    private val blockRepo: BlockRepository,
    private val threadRepo: PbPageRepository,
    settingsRepository: SettingsRepository
) {

    private val networkDataSource = ExploreNetworkDataSource

    private val habitSettings = settingsRepository.habitSettings

    private val blockSettings = settingsRepository.blockSettings

    private suspend fun requireUid(): Long = AccountUtil.requireUid()

    /**
     * [Dislike] 缓存池
     *
     * @see getCachedDislike
     * */
    private val dislikePoll = SparseArray<Dislike>()

    suspend fun loadHotTopic(cached: Boolean = false) = loadHotThreads(HOT_THREAD_TAB_ALL, cached)

    /** 帖子日榜（Oolong threadbang 同款）：返回榜单规则文案 + 带名次/上榜理由的帖子。 */
    suspend fun loadThreadRanking(measure: ThreadMeasure): Pair<String, List<RankedThread>> =
        withContext(Dispatchers.Default) {
            val tab = RetrofitTiebaApi.HOT_RANKING_API.threadRanking(
                HotRankingQuery.signed(listOf("tab_code" to measure.code, "is_need_tab" to "0"))
            ).data?.tabs?.firstOrNull { it.threads.isNotEmpty() }
                ?: return@withContext "" to emptyList()
            val habit = habitSettings.snapshot()
            val threads = tab.threads.mapIndexed { index, web ->
                RankedThread(
                    rank = index + 1,
                    thread = web.toRankedThreadItem(habit.showBothName, blockRepo::isBlocked),
                    reason = tab.labels.getOrNull(index).orEmpty(),
                )
            }
            tab.rule.replace("24h内", "近一天") to threads
        }

    /** 贴吧日榜（Oolong forumbang 同款）。 */
    suspend fun loadForumRanking(measure: ForumMeasure): Pair<String, List<RankedForum>> =
        withContext(Dispatchers.Default) {
            val tab = RetrofitTiebaApi.HOT_RANKING_API.forumRanking(
                HotRankingQuery.signed(listOf("tab_code" to measure.code, "is_need_tab" to "0"))
            ).data?.tabs?.firstOrNull { it.forums.isNotEmpty() }
                ?: return@withContext "" to emptyList()
            val forums = tab.forums.mapIndexed { index, forum ->
                RankedForum(
                    rank = index + 1,
                    id = forum.id,
                    name = forum.name,
                    avatar = forum.avatar,
                    members = forum.members,
                    liked = forum.liked == 1,
                    reason = forum.score,
                )
            }
            tab.rule.replace("24h内", "近一天") to forums
        }

    /** 日榜里关注贴吧，失败抛异常由调用方回滚 UI。 */
    suspend fun followForum(forumId: Long, forumName: String) {
        val tbs = AccountUtil.requireAccount().tbs
        ForumNetworkDataSource.like(forumId, forumName, tbs)
    }

    suspend fun loadHotThreads(tabCode: String, cached: Boolean): HotTopicData {
        val habit = habitSettings.snapshot()
        var data: HotThreadListResponseData? = null
        if (cached) {
            data = localDataSource.loadHotThread(tabCode)
        } else if (tabCode == HOT_THREAD_TAB_ALL) {
            // on force-refresh all, purge hot thread caches
            localDataSource.purgeHotThread()
        }

        // no cache or expired, fetch from network
        if (data == null) {
            data = networkDataSource.loadHotThread(tabCode)
            localDataSource.saveHotThread(tabCode, data)
        }

        return data.mapUiModel(habit.showBothName, blockRepo::isBlocked)
    }

    suspend fun loadPersonalized(page: Int, cached: Boolean): List<ThreadItem> {
        var data: PersonalizedResponseData? = null
        if (cached) {
            data = localDataSource.loadPersonalized(page)
        }

        if (data == null) { // no cache, fetch from network
            data = if (page == 1) {
                // expired or force-refresh, purge all cached pages
                localDataSource.purgePersonalized()
                networkDataSource.refreshPersonalizedThread()
            } else {
                networkDataSource.loadMorePersonalizedThread(page)
            }
            localDataSource.savePersonalized(data, page)
        }

        return data.mapUiModel(
            showBothName = habitSettings.snapshot().showBothName,
            blockVideo = blockSettings.snapshot().blockVideo,
            isBlocked = blockRepo::isBlocked,
            dislikeProvider = this::getCachedDislike
        )
    }

    suspend fun refreshUserLike(lastRequestUnix: Long?, cached: Boolean): UserLikeThreads {
        val uid = requireUid()
        var data: UserLikeResponseData? = null
        var lastRequestTime = lastRequestUnix ?: 0

        // Obtain cached data when lastRequestUnix is null
        if (cached || lastRequestUnix == null) {
            val (cachedLastRequestTime, cachedData) = localDataSource.loadUserLikeDataFirstPage(uid)
            if (cached) data = cachedData
            if (cachedLastRequestTime > 0) lastRequestTime = cachedLastRequestTime
        }

        if (data == null) { // on cache miss, fetch from network
            data = networkDataSource.refreshUserLikeThread(lastRequestTime)
            localDataSource.saveUserLikeFirstPage(uid, data)
        }
        val showBothName = habitSettings.snapshot().showBothName
        val threads = data.threadInfo.mapUiModel(showBothName, blockRepo::isBlocked)
        return UserLikeThreads(data.requestUnix, data.pageTag, data.hasMore == 1, threads)
    }

    /**
     * Load user like threads from network
     *
     * @param pageTag tag of next page thread
     * @param lastRequestUnix last request unix time (10-digit Unix timestamp)
     * */
    suspend fun loadUserLike(pageTag: String, lastRequestUnix: Long): UserLikeThreads {
        val data = networkDataSource.loadMoreUserLikeThread(pageTag, lastRequestUnix)
        val showBothName = habitSettings.snapshot().showBothName
        val threads = data.threadInfo.mapUiModel(showBothName, isBlocked = blockRepo::isBlocked)
        return UserLikeThreads(data.requestUnix, data.pageTag, data.hasMore == 1, threads)
    }

    suspend fun onLikeThread(thread: ThreadItem, from: ExplorePageItem, hotTab: HotTab? = null) {
        threadRepo.requestLikeThread(thread)
        updateCachedThreadLike(threadId = thread.id, like = !thread.like, from, hotTab)
    }

    suspend fun updateCachedThreadLike(threadId: Long, like: Like, from: ExplorePageItem, hotTab: HotTab? = null) {
        scope.async {
            // Update local cache, this is non-cancellable
            when (from) {
                ExplorePageItem.Concern -> localDataSource.updateUserLike(uid = requireUid(), threadId, like)

                ExplorePageItem.Personalized -> localDataSource.updatePersonalizedLike(threadId, like)

                // 新版日榜走 web 榜单接口，不落本地热帖缓存，调用方也不传 hotTab。
                // 只有旧热榜流程带 tabCode 时才同步缓存，避免空指针把整页打成错误屏。
                ExplorePageItem.Hot -> hotTab?.let {
                    localDataSource.updateHotThreadLike(it.tabCode, threadId, like)
                }
            }
        }.await()
    }

    suspend fun onDislikeThread(thread: ThreadItem, reasons: List<Dislike>) {
        scope.launch {
            localDataSource.dislikePersonalized(threadId = thread.id)
        }

        val clickTimeMill = System.currentTimeMillis()
        val (forumId, _, _) = thread.simpleForum
        val dislikeIds = reasons.joinToString(",") { it.id.toString() }
        val extra = reasons.joinToString(",") { it.extra }
        networkDataSource.submitDislikePersonalizedThread(thread.id, forumId, clickTimeMill, dislikeIds, extra)
    }

    private fun getCachedDislike(dislikeReason: DislikeReason): Dislike {
        val id = dislikeReason.dislikeId
        val reason = dislikeReason.dislikeReason
        val schema = dislikeReason.schema.takeIf { it.isNotBlank() }
        // 16: 重复、旧闻, 17: 广告软文, 18: 色情低俗, 19: 低质水贴, 200: 恐怖恶心
        return if (id in 16..19 || id == 200) {
            synchronized(dislikePoll) {
                dislikePoll[id] ?: Dislike(id, reason, dislikeReason.extra, schema).also { dislikePoll[id] = it }
            }
        } else {
            Dislike(id, reason, dislikeReason.extra, schema)
        }
    }

    companion object {
        const val HOT_THREAD_TAB_ALL = "all"

        private val simpleForumCache: LruCache<Long, SimpleForum> = LruCache(maxSize = 6)

        suspend fun List<ThreadItem>.distinctById(): List<ThreadItem> {
            return withContext(Dispatchers.Default) { distinctBy { it.id } }
        }

        private fun ThreadInfo.getCachedSimpleForum(): SimpleForum {
            var rec = simpleForumCache[forumId]
            if (rec == null) {
                rec = SimpleForum(forumId, forumInfo?.name ?: forumName, forumInfo?.avatar)
                simpleForumCache.put(forumId, rec)
            }
            return rec
        }

        /**
         * Convert thread info to UI Model.
         *
         * @param showBothName show both username and nickname
         * @param isBlocked check thread author, title or content is blocked
         * @param threadDislikeMap associated dislike resource map, used in personalized page
         * */
        suspend fun ThreadInfo.mapUiModel(
            showBothName: Boolean,
            isBlocked: suspend (uid: Long, content: Array<String>) -> Boolean,
            threadDislikeMap: Map<Long, List<Dislike>>?
        ): ThreadItem {
            val author = with(this.author!!) {
                val nameShow = StringUtil.getUserNameString(showBothName, name, nameShow)
                Author(id = this.id, name = nameShow, avatarUrl = StringUtil.getAvatarUrl(portrait))
            }
            return if (this.isTop != 1) {
                val abstractText = this.abstractText
                ThreadItem(
                    id = this.id,
                    firstPostId = this.firstPostId,
                    author = author,
                    blocked = isBlocked(author.id, arrayOf(title, abstractText)),
                    content = buildThreadContent(title, abstractText, tabName, isGood = this.isGood == 1),
                    title = this.title,
                    lastTimeMill = DateTimeUtils.fixTimestamp(lastTimeInt.toLong()),
                    like = this.agree?.let { Like(it) } ?: LikeZero,
                    hotNum = this.hotNum,
                    replyNum = this.replyNum,
                    shareNum = this.shareNum,
                    medias = this.media,
                    video = this.videoInfo?.wrapImmutable(),
                    originThreadInfo = origin_thread_info?.takeIf { is_share_thread == 1 }?.wrapImmutable(),
                    simpleForum = getCachedSimpleForum(),
                    dislikeResource = threadDislikeMap?.get(this.id)
                )
            } else { // 置顶贴: 不可拉黑, 无内容, 无图
                ThreadItem(
                    id = this.id,
                    firstPostId = this.firstPostId,
                    author = author,
                    isTop = true,
                    title = this.title,
                    lastTimeMill = DateTimeUtils.fixTimestamp(lastTimeInt.toLong()),
                    simpleForum = getCachedSimpleForum()
                )
            }
        }

        private suspend fun HotThreadListResponseData.mapUiModel(
            showBothName: Boolean,
            isBlocked: suspend (uid: Long, content: Array<String>) -> Boolean,
        ): HotTopicData {
            return withContext(Dispatchers.Default) {
                HotTopicData(
                    topics = topicList.map { RecommendTopic(it.topicId, it.topicName, it.tag) },
                    tabs = hotThreadTabInfo.map { HotTab(name = it.tabName, tabCode = it.tabCode) },
                    threads = threadInfo.map {
                        it.mapUiModel(showBothName, isBlocked, threadDislikeMap = null)
                    }
                )
            }
        }

        private suspend fun PersonalizedResponseData.mapUiModel(
            showBothName: Boolean,
            blockVideo: Boolean,
            isBlocked: suspend (forumName: String, uid: Long, content: Array<String>) -> Boolean,
            dislikeProvider: (DislikeReason) -> Dislike
        ): List<ThreadItem> {
            // associate dislikeResource by thread id
            val threadDislikeMap: Map<Long, List<Dislike>> = thread_personalized.associateBy(
                keySelector = { it.tid },
                // Map dislikeResource to List<Dislike> with cached object pool
                valueTransform = { it.dislikeResource.map(dislikeProvider) }
            )
            return withContext(Dispatchers.Default) {
                thread_list
                    .filter { !blockVideo || it.videoInfo == null }
                    .map {
                        it.mapUiModel(
                            showBothName = showBothName,
                            isBlocked = { uid, content ->
                                // 4.0.0-beta.4.4: Add forum name filter
                                isBlocked(it.forumName, uid, content)
                            },
                            threadDislikeMap = threadDislikeMap
                        )
                    }
            }
        }

        private suspend fun List<ConcernData>.mapUiModel(
            showBothName: Boolean,
            isBlocked: suspend (uid: Long, content: Array<String>) -> Boolean,
        ): List<ThreadItem> {
            return withContext(Dispatchers.Default) {
                mapNotNull {
                    if (it.recommendType == 1 && it.threadList != null) {
                        it.threadList.mapUiModel(showBothName, isBlocked, threadDislikeMap = null)
                    } else {
                        null // recommend users
                    }
                }
            }
        }
    }
}