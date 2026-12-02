package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.exoplayer.ExoPlayer
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.activities.VideoViewActivity
import com.huanchengfly.tieba.post.api.models.protos.Media
import com.huanchengfly.tieba.post.api.models.protos.OriginThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.VideoInfo
import com.huanchengfly.tieba.post.api.models.protos.aspectRatio
import com.huanchengfly.tieba.post.api.models.protos.buildRenders
import com.huanchengfly.tieba.post.api.models.protos.getPicUrl
import com.huanchengfly.tieba.post.api.models.protos.isExpired
import com.huanchengfly.tieba.post.arch.ImmutableHolder
import com.huanchengfly.tieba.post.arch.unsafeLazy
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.theme.ProvideContentColorTextStyle
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.ForumAvatarSharedBoundsKey
import com.huanchengfly.tieba.post.ui.ForumTitleSharedBoundsKey
import com.huanchengfly.tieba.post.ui.common.localSharedBounds
import com.huanchengfly.tieba.post.ui.common.theme.compose.block
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.common.threadExpansionSource
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowWidthCompact
import com.huanchengfly.tieba.post.ui.models.Author
import com.huanchengfly.tieba.post.ui.models.SimpleForum
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewActivity
import com.huanchengfly.tieba.post.ui.page.videoview.VideoViewer
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.LocalMorphState
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.MorphAnchor
import com.huanchengfly.tieba.post.ui.utils.getPhotoViewData
import com.huanchengfly.tieba.post.ui.widgets.compose.video.LocalVideoPreviewState
import com.huanchengfly.tieba.post.ui.widgets.compose.video.PreviewVideoPlayer
import com.huanchengfly.tieba.post.ui.widgets.compose.video.VideoThumbnail
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import com.huanchengfly.tieba.post.utils.EmoticonUtil.emoticonString
import com.huanchengfly.tieba.post.utils.MediaUtil
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.utils.TiebaUtil
// Aliased: this file declares its own legacy `Card` (see below), which stays for the feed rows.
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlin.math.min

enum class FeedType {
    Top, PlainText, SingleMedia, MultiMedia, Video
}

val ThreadContentType: (index: Int, item: ThreadItem) -> FeedType by unsafeLazy {
    { _, item ->
        when {
            item.isTop -> FeedType.Top
            item.video != null -> FeedType.Video
            item.medias?.size == 1 -> FeedType.SingleMedia
            (item.medias?.size ?: 0) > 1 -> FeedType.MultiMedia
            else -> FeedType.PlainText
        }
    }
}

internal val CardHorizontalSpacing = 16.dp

internal val DefaultCardPaddings = PaddingValues(horizontal = CardHorizontalSpacing)

/** The default thickness of Feed Card divider. */
internal val CardDividerThickness = 2.dp

/** The default amount of time that [FeedVideoPreview] should be considered visible. */
private const val VIDEO_MIN_VISIBLE_DURATION_MS = 500L

fun Modifier.cardBottomDivider(
    color: Color,
    horizontalSpacing: Dp = CardHorizontalSpacing,
): Modifier = this.drawWithCache {
    onDrawBehind {
        drawLine(
            color = color,
            strokeWidth = CardDividerThickness.toPx(),
            start = Offset(horizontalSpacing.toPx(), size.height),
            end = Offset(size.width - horizontalSpacing.toPx(), size.height - CardDividerThickness.toPx() / 2),
        )
    }
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
    action: @Composable (ColumnScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = DefaultCardPaddings,
) {
    // Pointer feedback for mouse/trackpad and keyboard users: the card tints while hovered and
    // brightens a little more while focused, so large-screen input never feels dead.
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val highlightAlpha = when {
        focused -> 0.08f
        hovered -> 0.05f
        else -> 0f
    }
    Column(
        modifier = modifier
            .block {
                if (highlightAlpha > 0f) {
                    background(MaterialTheme.colorScheme.onSurface.copy(alpha = highlightAlpha))
                } else {
                    this
                }
            }
            .block {
                onClick?.let {
                    clickable(interactionSource = interactionSource, onClick = it)
                }
            }
            .block {
                if (action != null) padding(top = 16.dp) else padding(vertical = 16.dp)
            }
            .padding(contentPadding)
    ) {
        header()

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
            content = content
        )

        action?.invoke(this)
    }
}

@Composable
fun MediaSizeBadge(
    modifier: Modifier = Modifier,
    size: Int,
    backgroundColor: Color = Color.Black.copy(0.5f),
    contentColor: Color = Color.White,
) {
    Row(
        modifier = modifier
            .squircleBackground(backgroundColor, SquircleCornerRadius.ExtraSmall)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = AppIcons.ImageOutline,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(12.dp)
        )
        Text(text = size.toString(), fontSize = 12.sp, color = contentColor)
    }
}

fun buildThreadContent(
    title: String?,
    abstractText: String,
    tabName: String? = null,
    isGood: Boolean = false
): AnnotatedString = buildAnnotatedString {
    val colorScheme = ThemeUtil.currentColorScheme()
    val showTitle = !title.isNullOrBlank()
    val showAbstract = abstractText.isNotBlank()

    if (showTitle) {
        withStyle(
            style = SpanStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        ) {
            if (isGood) {
                withStyle(style = SpanStyle(color = colorScheme.tertiary)) {
                    append(App.INSTANCE.getString(R.string.tip_good))
                }
                append(" ")
            }

            if (!tabName.isNullOrBlank()) {
                append(tabName)
                append(" | ")
            }

            append(title)
        }
    }
    if (showTitle && showAbstract) {
        append('\n')
    }
    if (showAbstract) {
        append(abstractText.emoticonString)
    }
}

@Composable
fun FeedCardPlaceholder() {
    Card(
        header = { UserHeaderPlaceholder(avatarSize = Sizes.Small) },
        content = {
            Text(
                text = "TitlePlaceholder",
                style = MaterialTheme.typography.titleMedium,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.placeholder(highlight = PlaceholderHighlight.fade())
            )

            Text(
                text = "Text",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .placeholder(highlight = PlaceholderHighlight.fade())
            )
        },
        action = {
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(3) {
                    ActionBtnPlaceholder(
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    )
}

@Composable
fun ForumInfoChip(
    modifier: Modifier = Modifier,
    forumName: String,
    avatarUrl: String? = null,
    transitionKey: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(IntrinsicSize.Min)
            // Half the enclosing card's radius, so the chip's corners stay concentric with it.
            .squircleClip(Sizes.CornerRadius / 2)
            .background(color = MaterialTheme.colorScheme.secondaryContainer)
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ButtonDefaults.IconSpacing),
    ) {
        avatarUrl?.let {
            Avatar(
                data = avatarUrl,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .onNotNull(transitionKey) { key ->
                        localSharedBounds(ForumAvatarSharedBoundsKey(forumName, key))
                    },
                shape = SquircleShape(SquircleCornerRadius.ExtraSmall)
            )
        }
        Text(
            text = stringResource(id = R.string.title_forum_name, forumName),
            modifier = Modifier.onNotNull(transitionKey) { key ->
                localSharedBounds(ForumTitleSharedBoundsKey(forumName, key))
            },
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            maxLines = 1,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun MediaPlaceholder(
    icon: @Composable BoxScope.() -> Unit,
    text: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    ProvideContentColorTextStyle(
        contentColor = MaterialTheme.colorScheme.onSurface,
        textStyle = MaterialTheme.typography.labelMedium
    ) {
        Row(
            modifier = modifier
                .squircleClip(SquircleCornerRadius.Small)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .onNotNull(onClick) {
                    clickable(onClick = it)
                }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(16.dp), content = icon)
            text()
        }
    }
}

const val MAX_PHOTO_IN_ROW = 3

val singleMediaFraction: Float
    @Composable @ReadOnlyComposable get() = if (isWindowWidthCompact()) 1.0f else 0.5f

@Composable
fun ThreadMedia(
    modifier: Modifier = Modifier,
    forumId: Long,
    forumName: String,
    threadId: Long,
    medias: List<Media> = persistentListOf(),
    videoInfo: ImmutableHolder<VideoInfo>? = null,
) {
    if (medias.isEmpty() && videoInfo == null) return

    val context = LocalContext.current
    val habitSettings = LocalHabitSettings.current
    val mediaCount = medias.size
    val isSinglePhoto = mediaCount == 1
    val morphState = LocalMorphState.current
    val density = LocalDensity.current

    Box(modifier = modifier) {
        if (videoInfo != null) {
            if (habitSettings.hideMedia) {
                MediaPlaceholder(
                    icon = {
                        Icon(
                            imageVector = AppIcons.Video,
                            contentDescription = stringResource(id = R.string.desc_video)
                        )
                    },
                    text = {
                        Text(text = stringResource(id = R.string.desc_video))
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                FeedVideoPreview(
                    modifier = Modifier
                        .fillMaxWidth(singleMediaFraction)
                        // 与内嵌预览和全屏播放器共用真实比例，避免竖屏视频在打开/返回时跳成黑边适配。
                        .aspectRatio(
                            ratio = videoInfo.item.aspectRatio()
                                .takeIf { it.isFinite() && it > 0f } ?: 16f / 9f
                        )
                        .squircleClip(SquircleCornerRadius.Small),
                    url = videoInfo.item.videoUrl,
                    thumbnailUrl = videoInfo.item.thumbnailUrl,
                    mediaId = videoInfo.item.videoMD5,
                    onClick = { positionMs, bounds ->
                        // 先尝试主窗口内的容器形变（与 Matter 的视频共享元素同一套曲线），
                        // 没有宿主时退回独立 Activity。
                        val opened = VideoViewer.open(
                            context = context,
                            videoInfo = videoInfo.item,
                            positionMs = positionMs,
                            anchor = MorphAnchor(
                                url = videoInfo.item.videoUrl,
                                bounds = bounds,
                                cornerRadiusPx = with(density) { 8.dp.toPx() },
                                ratio = videoInfo.item.aspectRatio(),
                                thumbUrl = videoInfo.item.thumbnailUrl,
                            ),
                        )
                        if (!opened) VideoViewActivity.launch(context, videoInfo.item, positionMs)
                    }
                )
            }
        } else {
            if (habitSettings.hideMedia) {
                MediaPlaceholder(
                    icon = {
                        Icon(
                            imageVector = if (isSinglePhoto) AppIcons.ImageOutline else AppIcons.Album,
                            contentDescription = stringResource(id = R.string.desc_image)
                        )
                    },
                    text = {
                        Text(text = stringResource(id = R.string.btn_open_photos, mediaCount))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val data = getPhotoViewData(medias, forumId, forumName, threadId, index = 0)
                        PhotoViewActivity.launch(context, data, morphState = morphState)
                    }
                )
            } else if (medias.first().isExpired) {
                ErrorImage(tip = stringResource(R.string.desc_expired_image))
            } else {
                val mediaWidthFraction = if (isSinglePhoto) singleMediaFraction else 1f
                val cell: @Composable (Int) -> Unit = { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .squircleClip(SquircleCornerRadius.Small),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        NetworkImage(
                            modifier = Modifier.matchParentSize(),
                            imageUrl = medias[index].getPicUrl(habitSettings.imageLoadType),
                            dimensions = IntSize(width = medias[index].width, height = medias[index].height),
                            photoViewDataProvider = {
                                getPhotoViewData(
                                    medias = medias.toImmutableList(),
                                    forumId = forumId,
                                    forumName = forumName,
                                    threadId = threadId,
                                    index = index
                                )
                            },
                        )
                        if (medias[index].isLongPic == 1) {
                            LongPicChip(modifier = Modifier.padding(6.dp))
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth(mediaWidthFraction)) {
                    if (isSinglePhoto) {
                        // 单图保持原来的宽幅：整张图按 2:1 裁，圆角由格子自己裁
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f)
                        ) {
                            cell(0)
                        }
                    } else {
                        // 多图与帖子正文共用同一套宫格：正方格子、每格各自 8dp 圆角，
                        // 从列表点进详情时格子和圆角都不会变。
                        MediaGrid(count = medias.size) { index -> cell(index) }
                    }
                    if (medias.size > MAX_PHOTO_IN_ROW) {
                        MediaSizeBadge(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),
                            size = medias.size,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LongPicChip(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .squircleBackground(
                color = MaterialTheme.colorScheme.secondaryContainer,
                cornerRadius = SquircleCornerRadius.ExtraSmall
            )
            .padding(4.dp)
    ) {
        Text(
            text = stringResource(R.string.tip_long_pic),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun OriginThreadCard(
    originThreadInfo: ImmutableHolder<OriginThreadInfo>,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val imageLoadType = LocalHabitSettings.current.imageLoadType
    val contentRenders = remember(originThreadInfo.item.tid) {
        originThreadInfo.get { content.buildRenders(imageLoadType) }
    }

    // Miuix `Card`, same as every other card in the app: it owns the surface (surfaceContainer)
    // and the 16dp squircle clip, replacing the hand-rolled Material3
    // `clip + background + clickable` chain, whose `surfaceContainerHigh` / `shapes.small`
    // (8dp) did not match the surrounding Miuix cards.
    // `insideMargin` defaults to 0dp on Miuix's `Card`, so the previous 16dp content inset is
    // passed explicitly to keep the rendered layout identical.
    MiuixCard(
        modifier = modifier
            .fillMaxWidth()
            .threadExpansionSource(
                route = Destination.Thread(
                    threadId = originThreadInfo.item.tid.toLong(),
                    forumId = originThreadInfo.item.fid,
                ),
            ),
        cornerRadius = Sizes.CornerRadius,
        insideMargin = PaddingValues(16.dp),
        showIndication = onClick != null,
        onClick = onClick,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PbContentRenderList(contentRenders)
            ThreadMedia(
                forumId = originThreadInfo.get { fid },
                forumName = originThreadInfo.get { fname },
                threadId = originThreadInfo.get { tid.toLong() },
                medias = originThreadInfo.item.media,
                videoInfo = originThreadInfo.get { video_info }?.wrapImmutable()
            )
        }
    }
}

@Composable
fun FeedCard(
    thread: ThreadItem,
    onClick: (ThreadItem) -> Unit,
    onLike: (ThreadItem) -> Unit,
    modifier: Modifier = Modifier,
    onClickReply: (ThreadItem) -> Unit = onClick,
    onClickUser: (ThreadItem) -> Unit = {},
    onClickForum: ((ThreadItem) -> Unit)? = null, // Parse Null to Hide ForumInfo
    onClickOriginThread: (OriginThreadInfo) -> Unit = {},
    cardDivider: Boolean = false,
    dislikeAction: (@Composable RowScope.() -> Unit)? = null,
) {
    val context = LocalContext.current
    val (forumId, forumName, forumAvatar) = thread.simpleForum

    Card(
        header = {
            SharedTransitionUserHeader(
                user = thread.author,
                extraKey = thread.id.toString(),
                desc = remember(thread.lastTimeMill) {
                    // A non-positive timestamp means the source never provided a usable time
                    // (e.g. an unparsable collection date). Rendering it would yield 1970-01-01,
                    // so fall back to no description at all.
                    thread.lastTimeMill.takeIf { it > 0 }?.let {
                        DateTimeUtils.getRelativeTimeString(context, it)
                    }
                },
                onClick = { onClickUser(thread) },
                content = dislikeAction
            )
        },
        content = {
            if (!thread.content.isNullOrEmpty()) {
                PbContentText(
                    text = thread.content,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    lineSpacing = 0.8.sp,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 5,
                    style = MaterialTheme.typography.bodyLarge.let {
                        if (thread.isDeleted) {
                            it.copy(textDecoration = TextDecoration.LineThrough)
                        } else {
                            it
                        }
                    }
                )
            }

            if (thread.isDeleted) {
                Text(
                    text = stringResource(id = R.string.tip_thread_store_deleted),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }

            ThreadMedia(
                forumId = forumId,
                forumName = forumName,
                threadId = thread.id,
                medias = thread.medias ?: emptyList(),
                videoInfo = thread.video,
            )

            thread.originThreadInfo?.let {
                // The clip / background / clickable / padding chain used to live here; the card
                // now owns all four, so only the width and the click handler are left.
                OriginThreadCard(
                    originThreadInfo = it,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onClickOriginThread(it.item) },
                )
            }

            if (onClickForum != null) {
                ForumInfoChip(
                    forumName = forumName,
                    avatarUrl = forumAvatar,
                    transitionKey = thread.id.toString(),
                    onClick = { onClickForum(thread) }
                )
            }
        },
        action = {
            ThreadActionButtonRow(
                modifier = Modifier.fillMaxWidth(),
                shares = thread.shareNum,
                replies = thread.replyNum,
                likes = thread.like.count,
                liked = thread.like.liked,
                onShareClicked = {
                    TiebaUtil.shareThread(context, thread.title, thread.id)
                },
                onReplyClicked = { onClickReply(thread) },
                onAgreeClicked = { onLike(thread) }
            )
        },
        onClick = { onClick(thread) },
        modifier = modifier.onCase(cardDivider) { cardBottomDivider(DividerDefaults.color) },
    )
}

@Composable
@NonRestartableComposable
fun FeedVideoShutter(
    thumbnailUrl: String,
    modifier: Modifier = Modifier,
    isPipMode: Boolean = false,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (!isPipMode) {
        VideoThumbnail(modifier = modifier.fillMaxSize(), thumbnailUrl, contentScale)
    } else {
        Box(
            modifier = modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = AppIcons.SmallWindow,
                contentDescription = stringResource(R.string.btn_picture_in_picture),
                modifier = Modifier.size(Sizes.Large),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun FeedVideoPreview(
    url: String,
    thumbnailUrl: String,
    mediaId: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    onClick: (positionMs: Long, bounds: Rect) -> Unit = { _, _ -> },
) {
    val previewState = LocalVideoPreviewState.current
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    var isFullyVisible by remember { mutableStateOf(false) }
    // 容器形变的起点：这一格视频封面在窗口里的矩形，点击瞬间交给视频浮层。
    var bounds by remember { mutableStateOf(Rect.Zero) }

    val shutter = remember {
        movableContentOf<Boolean> { FeedVideoShutter(thumbnailUrl, isPipMode = it, contentScale = contentScale) }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { bounds = it.boundsInWindow() }
            .onNotNull(previewState) {
                onVisibilityChanged(
                    minDurationMs = VIDEO_MIN_VISIBLE_DURATION_MS,
                    minFractionVisible = 1f, // 100%
                    callback = { isFullyVisible = it }
                )
            }
            .clickableNoIndication {
                previewState?.onEnterVideoView(mediaId)
                onClick(MediaUtil.getCurrentPositionMs(player), bounds)
            },
    ) {
        if (previewState == null || previewState.isInVideoViewMode) {
            shutter(previewState?.videoViewMediaId == mediaId && previewState.isInPipMode)
            return@Box
        }

        if (player != null) {
            PreviewVideoPlayer(
                player = player,
                modifier = Modifier.matchParentSize(),
                contentScale = contentScale,
                shutter = { shutter(false) },
            )
        } else {
            shutter(false)
        }

        LaunchedEffect(isFullyVisible) {
            if (!isFullyVisible) return@LaunchedEffect
            player = player ?: previewState.preparePreview(url, mediaId)
            previewState.play(mediaId, player)
        }

        if (isFullyVisible && player != null) {
            DisposableEffect(player) {
                onDispose {
                    previewState.disposePreview(mediaId, player)
                    player = null
                }
            }
        }
    }
}

@Composable
private fun ActionBtnPlaceholder(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .padding(vertical = 16.dp)
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Button",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.placeholder(highlight = PlaceholderHighlight.fade())
        )
    }
}

@Preview("FeedCardPreview")
@Composable
private fun FeedCardPreview() = TiebaLiteTheme {
    Surface {
        FeedCard(
            thread = ThreadItem(
                author = Author(0, name = "FeedCardPreview", avatarUrl = ""),
                title = "预览",
                lastTimeMill = System.currentTimeMillis(),
                replyNum = 99999,
                shareNum = 20,
                simpleForum = SimpleForum(-1, "Test", "")
            ),
            onClick = {},
            onLike = {},
        )
    }
}
