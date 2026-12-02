package com.huanchengfly.tieba.post.ui.models.explore

import androidx.compose.runtime.Immutable
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.api.models.protos.Media
import com.huanchengfly.tieba.post.api.models.web.WebThread
import com.huanchengfly.tieba.post.ui.models.Author
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.SimpleForum
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.widgets.compose.buildThreadContent
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.StringUtil

/** 帖子日榜维度（Oolong ThreadMeasure 同款 tab_code）。 */
enum class ThreadMeasure(val code: String, val labelRes: Int) {
    MostRead("thread_uv_num", R.string.hot_measure_read),
    MostLiked("thread_agree_num", R.string.hot_measure_like),
}

/** 贴吧日榜维度（Oolong ForumMeasure 同款 tab_code）。 */
enum class ForumMeasure(val code: String, val labelRes: Int) {
    MostFollowed("forum_like_num", R.string.hot_measure_follow),
    MostPosted("forum_post_num", R.string.hot_measure_post),
    FastestAnswered("forum_thread_qa_avg_time", R.string.hot_measure_answer),
    MostRead("forum_thread_view", R.string.hot_measure_read),
}

@Immutable
data class RankedThread(val rank: Int, val thread: ThreadItem, val reason: String)

@Immutable
data class RankedForum(
    val rank: Int,
    val id: Long,
    val name: String,
    val avatar: String,
    val members: Long,
    val liked: Boolean,
    val reason: String,
)

/** web 榜单帖 → _feed 同构 ThreadItem，供 FeedCard 与一镜到底复用。 */
suspend fun WebThread.toRankedThreadItem(
    showBothName: Boolean,
    isBlocked: suspend (uid: Long, content: Array<String>) -> Boolean,
): ThreadItem {
    val author = author?.let {
        Author(
            id = it.id,
            name = StringUtil.getUserNameString(showBothName, it.name, it.nameShow),
            avatarUrl = StringUtil.getAvatarUrl(it.portrait),
        )
    } ?: Author(id = authorId, name = "", avatarUrl = "")
    val abstractText = richAbstract.filter { it.type == 0 }.joinToString("") { it.text }
    val title = title.takeIf { noTitle != 1 }.orEmpty()
    return ThreadItem(
        id = tid.takeIf { it != 0L } ?: id,
        firstPostId = firstPostId,
        author = author,
        blocked = isBlocked(author.id, arrayOf(title, abstractText)),
        content = buildThreadContent(title, abstractText, isGood = good == 1),
        title = title,
        lastTimeMill = DateTimeUtils.fixTimestamp(lastTime.takeIf { it != 0L } ?: createTime),
        like = Like(liked = agree?.agreed == 1, count = agreeCount),
        hotNum = agreeCount.toInt(),
        replyNum = replyCount,
        shareNum = shareCount,
        medias = media.map {
            Media(
                type = it.type,
                // getPicUrl 以 srcPic 为中图、bigPic 为缩略图；两者必须有值，
                // 否则 Media.isExpired 判定为过期图，卡片只显示「图片已过期/清理」。
                srcPic = it.srcPic.orEmpty().ifEmpty { it.bigPic.orEmpty() },
                bigPic = it.bigPic.orEmpty().ifEmpty { it.srcPic.orEmpty() },
                originPic = it.originPic.orEmpty(),
                originSize = it.originSize,
                postId = it.postId,
                dynamicPic = it.dynamicPic.orEmpty(),
                isLongPic = it.isLongPic,
                showOriginalBtn = it.showOriginalBtn,
                width = it.width,
                height = it.height,
            )
        },
        simpleForum = SimpleForum(
            forum?.id?.takeIf { it != 0L } ?: fid,
            fname.ifEmpty { forum?.name.orEmpty() },
            forum?.avatar,
        ),
    )
}