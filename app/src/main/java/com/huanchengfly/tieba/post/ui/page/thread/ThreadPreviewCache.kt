package com.huanchengfly.tieba.post.ui.page.thread

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.IntSize
import com.huanchengfly.tieba.post.api.models.protos.getPicUrl
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.common.PureTextContentRender
import com.huanchengfly.tieba.post.ui.common.TextContentRender
import com.huanchengfly.tieba.post.ui.common.VideoContentRender
import com.huanchengfly.tieba.post.ui.models.PostData
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.models.UserData
import com.huanchengfly.tieba.post.utils.ImageUtil

/**
 * One-slot bridge between a feed click and the thread page.
 *
 * The clicked [ThreadItem] is rendered as the first post immediately, so the shared card
 * transition has a target while the network request is still in flight (cold start included).
 * The slot is consumed once by [ThreadPage]; stale entries are ignored by id.
 */
object ThreadPreviewCache {
    private var item: ThreadItem? = null

    fun put(thread: ThreadItem) {
        item = thread
    }

    fun take(threadId: Long): ThreadItem? {
        val current = item
        return if (current?.id == threadId) {
            item = null
            current
        } else {
            null
        }
    }
}

/**
 * 去掉 feed 内容里的排版样式：标题那一段是 18sp 粗体（buildThreadContent 的装饰），
 * 而真实首楼正文是普通字重、较小字号。只保留表情的 inline annotation，
 * 否则打开前后首楼的字号和字重会跳一次，换行位置也跟着变。
 */
private fun AnnotatedString.withoutFeedStyles(): AnnotatedString {
    val annotations = getStringAnnotations(0, length)
    return buildAnnotatedString {
        append(text)
        annotations.forEach { addStringAnnotation(it.tag, it.item, it.start, it.end) }
    }
}

/**
 * Builds the same PostCard layout the detail page will show, from the feed item: the demo's
 * "detail is rendered from the passed data" approach, minus the fields only the page API returns
 * (level badge, IP location). Swapping to the real post therefore changes text, not the layout.
 */
fun ThreadItem.toPreviewPostData(imageLoadType: Int): PostData {
    // 真首楼把标题单独渲染成一块（PostData.title → 18sp 粗体 titleMedium），正文另起一块；
    // feed 的 content 却是「标题 + 换行 + 摘要」拼在一起的。这里拆回同样的结构，
    // 否则加载期间标题会重复、正文的字重和上下间距也对不上。
    val titleText = title.takeIf { it.isNotBlank() }
    val body = content?.let { content ->
        if (titleText == null) return@let content
        val start = content.text.indexOf(titleText)
        if (start < 0) return@let content
        val end = start + titleText.length
        val bodyStart = if (content.text.getOrNull(end) == '\n') end + 1 else end
        content.subSequence(bodyStart, content.length)
    }
    // 纯文字首楼在详情页走 PureTextContentRender（普通 Text，没有额外行距），
    // 带图/视频的走 TextContentRender，预览要跟同一条渲染路径对上。
    val bodyIsPlainText = medias.isNullOrEmpty() && video == null

    val renders = buildList {
        body?.takeIf { it.isNotEmpty() }?.let {
            add(
                if (bodyIsPlainText) {
                    PureTextContentRender(it.text)
                } else {
                    TextContentRender(it.withoutFeedStyles())
                }
            )
        }

        video?.let { info ->
            add(
                VideoContentRender(
                    videoUrl = info.item.videoUrl,
                    picUrl = info.item.thumbnailUrl,
                    webUrl = "",
                    dimensions = IntSize(info.item.videoWidth, info.item.videoHeight),
                )
            )
        }

        medias?.forEach { media ->
            val url = media.getPicUrl(imageLoadType)
            if (url.isNotEmpty()) {
                add(
                    PicContentRender(
                        picUrl = url,
                        originUrl = media.originPic.ifEmpty { media.srcPic },
                        originSize = media.originSize,
                        dimensions = IntSize(media.width, media.height),
                        picId = ImageUtil.getPicId(url),
                        photoViewData = null,
                    )
                )
            }
        }
    }

    return PostData(
        id = firstPostId.takeIf { it > 0 } ?: id,
        author = UserData(
            id = author.id,
            name = author.name,
            nameShow = author.name,
            showBothName = false,
            avatarUrl = author.avatarUrl,
            portrait = "",
            ip = "",
            levelId = 0,
            bawuType = null,
            isLz = true,
        ),
        floor = 1,
        title = titleText,
        time = lastTimeMill,
        like = like,
        blocked = false,
        plainText = content?.text.orEmpty(),
        contentRenders = renders,
        subPosts = null,
        subPostNumber = 0,
    )
}
