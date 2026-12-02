package com.huanchengfly.tieba.post.repository

import android.content.Context
import androidx.annotation.WorkerThread
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withAnnotation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.util.fastMapNotNull
import com.huanchengfly.tieba.post.core.network.model.SearchForumBean.ForumInfoBean
import com.huanchengfly.tieba.post.core.network.model.SearchThreadBean.MediaInfo.Companion.TYPE_PICTURE
import com.huanchengfly.tieba.post.core.network.model.SearchThreadBean.MediaInfo.Companion.TYPE_VIDEO
import com.huanchengfly.tieba.post.core.network.model.SearchThreadBean.ThreadInfoBean
import com.huanchengfly.tieba.post.core.network.model.SearchThreadBean.UserInfoBean
import com.huanchengfly.tieba.post.core.network.model.SearchUserBean.UserBean
import com.huanchengfly.tieba.post.core.network.source.SearchNetworkDataSource
import com.huanchengfly.tieba.post.core.database.model.SearchHistory
import com.huanchengfly.tieba.post.core.database.model.SearchPostHistory
import com.huanchengfly.tieba.post.core.database.dao.SearchDao
import com.huanchengfly.tieba.post.core.database.dao.SearchPostDao
import com.huanchengfly.tieba.post.core.data.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.core.ui.util.ThemeUtil
import com.huanchengfly.tieba.post.ui.common.PbContentRender.Companion.TAG_USER
import com.huanchengfly.tieba.post.ui.models.Author
import com.huanchengfly.tieba.post.ui.models.search.SearchForum
import com.huanchengfly.tieba.post.ui.models.search.SearchMedia
import com.huanchengfly.tieba.post.ui.models.search.SearchSuggestion
import com.huanchengfly.tieba.post.ui.models.search.SearchThreadInfo
import com.huanchengfly.tieba.post.ui.models.search.SearchUser
import com.huanchengfly.tieba.post.ui.widgets.compose.buildThreadContent
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.utils.StringUtil
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.regex.Matcher
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

// HasMore, Threads
typealias SearchThreadResult = Pair<Boolean, List<SearchThreadInfo>>

data class SearchResult<T>(
    val exactMatch: T?,
    val fuzzyMatch: List<T>
)

@Singleton
class SearchRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val networkDataSource: SearchNetworkDataSource,
    private val historyDao: SearchDao,
    private val postHistoryDao: SearchPostDao,
    private val settingsRepo: SettingsRepository,
) {

    suspend fun searchForum(keyword: String): SearchResult<SearchForum> {
        val data = networkDataSource.searchForum(keyword)
        return mapSearchResult(
            exactMatch = data.exactMatch,
            fuzzyMatch = data.fuzzyForums,
            mapUiModel = ::mapUiModel
        )
    }

    suspend fun searchSuggestions(keyword: String): SearchSuggestion {
        val data = networkDataSource.searchSuggestions(keyword, searchForum = false)
        currentCoroutineContext().ensureActive()
        val suggestForum = data.forum_card?.run {
            SearchForum(id = forum_id, forum_name, avatar, slogan = slogan)
        }
        return SearchSuggestion(suggestForum, data.list)
    }

    suspend fun searchPost(
        keyword: String,
        forumName: String,
        forumId: Long,
        sortType: Int,
        filterType: Int,
        page: Int
    ): SearchThreadResult {
        val data = networkDataSource.searchPost(keyword, forumName, forumId, sortType, filterType, page)
        val showBothName = settingsRepo.habitSettings.snapshot().showBothName
        val keywordPatterns = keyword.toKeywordPatterns()
        val posts = data.postList.mapUiModel(keywordPatterns, context, showBothName)
        return SearchThreadResult(data.hasMore == 1, posts)
    }

    suspend fun searchThread(keyword: String, page: Int, sortType: Int): SearchThreadResult {
        val data = networkDataSource.searchThread(keyword, page, sortType)
        val showBothName = settingsRepo.habitSettings.snapshot().showBothName
        val keywordPatterns = keyword.toKeywordPatterns()
        val threads = data.postList.mapUiModel(keywordPatterns, context, showBothName)
        return SearchThreadResult(data.hasMore == 1, threads)
    }

    suspend fun searchUser(keyword: String): SearchResult<SearchUser> {
        val data = networkDataSource.searchUser(keyword)
        // Map to UI Model
        return mapSearchResult(
            exactMatch = data.exactMatch,
            fuzzyMatch = data.fuzzyUsers,
            mapUiModel = ::mapUiModel
        )
    }

    suspend fun addHistory(keyword: String) {
        require(keyword.isNotBlank() && keyword.isNotEmpty()) { "Invalid search keyword" }
        historyDao.upsert(SearchHistory(keyword))
    }

    suspend fun clearHistory() = historyDao.deleteAll()

    suspend fun deleteHistory(history: String): Boolean {
        return historyDao.deleteById(history.hashCode()) == 1
    }

    fun getHistoryFlow(): Flow<List<String>> = historyDao.observeAllKeywords()

    suspend fun addPostHistory(forumId: Long, keyword: String) {
        require(keyword.isNotBlank() && keyword.isNotEmpty()) { "Invalid search keyword" }
        require(forumId > 0) { "Invalid forum ID $forumId" }
        postHistoryDao.upsert(SearchPostHistory(forumId, keyword))
    }

    suspend fun clearPostHistory(forumId: Long): Int {
        return postHistoryDao.deleteAll(forumId)
    }

    suspend fun deletePostHistory(forumId: Long, history: String): Boolean {
        return postHistoryDao.delete(forumId, history) == 1
    }

    fun getPostHistoryFlow(forumId: Long): Flow<List<String>> {
        return postHistoryDao.observeAllKeywords(forumId)
    }

    companion object {
        private val NullSearchUser = Author(-1, "用户已注销", "")

        private suspend inline fun <NetModel, UiModel> mapSearchResult(
            exactMatch: NetModel?,
            fuzzyMatch: List<NetModel>?,
            crossinline mapUiModel: (NetModel) -> UiModel?
        ): SearchResult<UiModel> {
            return withContext(Dispatchers.Default) {
                SearchResult(
                    exactMatch = exactMatch?.let { mapUiModel(it) },
                    fuzzyMatch = if (fuzzyMatch.isNullOrEmpty()) {
                        emptyList()
                    } else {
                        fuzzyMatch.fastMapNotNull(mapUiModel)
                    }
                )
            }
        }

        /**
         * Map ForumInfo to UI Model
         * */
        private fun mapUiModel(info: ForumInfoBean) = with(info) {
            SearchForum(
                id = info.forumId!!,
                name = forumName ?: forumNameShow.orEmpty(),
                avatar = avatar.orEmpty(),
                postNum = info.postNum.takeUnless { it == "0" },
                concernNum = info.concernNum.takeUnless { it == "0" },
                slogan = slogan?.takeUnless { it.isEmpty() || it.isBlank() }
            )
        }

        /**
         * Map UserBean to UI Model
         * */
        private fun mapUiModel(user: UserBean): SearchUser? = with(user) {
            val uid = id?.toLongOrNull() ?: return@with null // 用户已注销?
            val nickname = (showNickname ?: userNickname)!!
            return SearchUser(
                id = uid,
                avatar = StringUtil.getAvatarUrl(portrait!!),
                nickname = nickname,
                username = name?.takeUnless { it.isEmpty() || it == nickname },
                intro = intro
            )
        }

        @WorkerThread
        private fun buildHighlightContent(content: CharSequence, patterns: List<Pattern>): AnnotatedString {
            return buildAnnotatedString {
                val colorScheme = ThemeUtil.currentColorScheme()
                val highlightStyle = SpanStyle(colorScheme.primary, fontWeight = FontWeight.Bold)
                append(content)

                var matcher: Matcher
                patterns.forEach { regexPattern ->
                    matcher = regexPattern.matcher(content)
                    while (matcher.find()) {
                        val start = matcher.start()
                        val end = matcher.end()
                        addStyle(highlightStyle, start, end)
                    }
                }
            }
        }

        @WorkerThread
        private fun buildAnnotatedString(author: Author, content: String) = buildAnnotatedString {
            val colorScheme = ThemeUtil.currentColorScheme()
            if (author.id == -1L) { // 用户已注销
                withStyle(SpanStyle(colorScheme.primary, textDecoration = TextDecoration.LineThrough)) {
                    append(author.name)
                }
            } else {
                withAnnotation(tag = TAG_USER, annotation = author.id.toString()) {
                    withStyle(SpanStyle(color = colorScheme.primary)) {
                        append("@")
                        append(author.name)
                    }
                }
            }
            append(": ")
            append(content)
        }

        private fun String.toKeywordPatterns(): List<Pattern> {
            return if (isNotEmpty() && isNotBlank()) {
                split(" ").map {
                    Regex.escape(it).toPattern(Pattern.CASE_INSENSITIVE)
                }
            } else {
                emptyList()
            }
        }

        private fun UserInfoBean?.toAuthor(showBothName: Boolean): Author {
            return if (this?.userId != null && this.userId!! > 0) {
                Author(
                    id = this.userId!!,
                    name = StringUtil.getUserNameString(showBothName, userName.orEmpty(), showNickname),
                    avatarUrl = StringUtil.getAvatarUrl(portrait)
                )
            } else {
                NullSearchUser
            }
        }

        /**
         * Map thread info to UI Model.
         *
         * @param keywordPatterns regex pattern of search keywords
         * @param context application context
         * @param showBothName show both username and nickname
         * */
        private suspend fun List<ThreadInfoBean>.mapUiModel(
            keywordPatterns: List<Pattern>,
            context: Context,
            showBothName: Boolean
        ): List<SearchThreadInfo> = withContext(Dispatchers.Default) {
            map { info ->
                val author = info.user.toAuthor(showBothName)

                val postHighlightContent: AnnotatedString? = info.postInfo?.run {
                    buildHighlightContent(buildAnnotatedString(user.toAuthor(showBothName), content), keywordPatterns)
                }

                val mainPostTitleHighlight: AnnotatedString? = info.mainPost?.run {
                    buildHighlightContent(buildAnnotatedString(user.toAuthor(showBothName), title), keywordPatterns)
                }

                val mainPostHighlight: AnnotatedString? = info.mainPost?.run {
                    content.takeUnless { it.isEmpty() }?.emoticonString
                }

                val threadHighlightContent: AnnotatedString = buildHighlightContent(
                    content = buildThreadContent(
                        title = info.title.takeIf { info.mainPost == null },
                        abstractText = info.content.orEmpty()
                    ),
                    patterns = keywordPatterns
                )

                val video: SearchMedia.Video? = info.media?.getOrNull(0)?.let {
                    if (it.type == TYPE_VIDEO) SearchMedia.Video(it) else null
                }

                val pictures: List<SearchMedia.Picture>? = info.media?.mapNotNull {
                    if (it.type == TYPE_PICTURE) SearchMedia.Picture(it) else null
                }

                SearchThreadInfo(
                    tid = info.tid,
                    pid = info.pid,
                    cid = info.cid,
                    author = author,
                    content = threadHighlightContent,
                    pictures = pictures?.takeUnless { it.isEmpty() || video != null/* can't fit both */},
                    video = video,
                    forumInfo = info.forumInfo,
                    mainPostTitle = mainPostTitleHighlight,
                    mainPostContent = mainPostHighlight,
                    postInfoContent = postHighlightContent,
                    timeDesc = DateTimeUtils.getRelativeTimeString(context, timestamp = info.time)
                )
            }
        }
    }
}