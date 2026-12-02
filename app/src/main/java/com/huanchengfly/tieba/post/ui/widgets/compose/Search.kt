package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import androidx.compose.ui.graphics.luminance
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.activities.VideoViewActivity
import com.huanchengfly.tieba.post.api.models.SearchThreadBean
import com.huanchengfly.tieba.post.ui.models.search.SearchMedia
import com.huanchengfly.tieba.post.ui.models.search.SearchThreadInfo
import com.huanchengfly.tieba.post.ui.page.videoview.VideoViewer
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.MorphAnchor
import com.huanchengfly.tieba.post.ui.widgets.compose.video.VideoThumbnail
import kotlin.math.min

@Composable
fun QuotePostCard(
    quoteContent: AnnotatedString,
    mainPostTitle: AnnotatedString,
    mainPostContent: AnnotatedString?,
    onMainPostClick: () -> Unit,
    modifier: Modifier = Modifier,
    mainPostModifier: Modifier = Modifier,
    medias: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PbContentText(
            text = quoteContent,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        MainPostCard(
            mainPostTitle = mainPostTitle,
            mainPostContent = mainPostContent,
            modifier = mainPostModifier
                .fillMaxWidth()
                .squircleClip(SquircleCornerRadius.Small)
                .background(MiuixTheme.colorScheme.surfaceContainer)
                .clickable(onClick = onMainPostClick),
            medias = medias,
        )
    }
}

@Composable
fun MainPostCard(
    modifier: Modifier = Modifier,
    mainPostTitle: AnnotatedString,
    mainPostContent: AnnotatedString?,
    medias: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PbContentText(
            text = mainPostTitle,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        if (!mainPostContent.isNullOrBlank()) {
            PbContentText(
                text = mainPostContent,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        medias()
    }
}

@Composable
fun SearchThreadItem(
    item: SearchThreadInfo,
    onClick: (SearchThreadInfo) -> Unit,
    onValidUserClick: () -> Unit,
    onForumClick: ((SearchThreadBean.ForumInfo, transitionKey: String) -> Unit)?, // Null to hide Forum
    modifier: Modifier = Modifier,
    onQuotePostClick: () -> Unit = {},
    onMainPostClick: () -> Unit = {},
    quotePostModifier: Modifier = Modifier,
    mainPostModifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        header = {
            SharedTransitionUserHeader(
                user = item.author,
                extraKey = item.lazyListKey,
                desc = item.timeDesc,
                onClick = onValidUserClick.takeUnless { item.author.id == -1L }
            )
        },
        content = {
            PbContentText(
                text = item.content,
                modifier = Modifier.fillMaxWidth(),
                lineSpacing = 0.5.sp,
                overflow = TextOverflow.Ellipsis,
                maxLines = 3,
                style = MaterialTheme.typography.bodyMedium,
            )

            val medias: @Composable () -> Unit = {
                if (!LocalHabitSettings.current.hideMedia) {
                    if (item.pictures != null) {
                        SearchPhoto(pics = item.pictures)
                    } else if (item.video != null) {
                        SearchVideo(video = item.video)
                    }
                }
            }

            if (item.mainPostTitle != null) {
                val cardModifier = Modifier
                    .fillMaxWidth()
                    .squircleClip(SquircleCornerRadius.Small)
                    .background(MiuixTheme.colorScheme.surfaceContainer)

                if (item.postInfoContent != null) {
                    QuotePostCard(
                        quoteContent = item.postInfoContent,
                        mainPostTitle = item.mainPostTitle,
                        mainPostContent = item.mainPostContent,
                        onMainPostClick = onMainPostClick,
                        modifier = quotePostModifier.then(cardModifier).clickable(onClick = onQuotePostClick),
                        mainPostModifier = mainPostModifier,
                        medias = medias,
                    )
                } else {
                    MainPostCard(
                        mainPostTitle = item.mainPostTitle,
                        mainPostContent = item.mainPostContent,
                        modifier = mainPostModifier.then(cardModifier).clickable(onClick = onMainPostClick),
                        medias = medias,
                    )
                }
            } else {
                medias()
            }
            if (onForumClick != null && item.forumInfo.forumName.isNotEmpty()) {
                ForumInfoChip(
                    forumName = item.forumInfo.forumName,
                    avatarUrl = item.forumInfo.avatar,
                ) {
                    onForumClick(item.forumInfo, item.pid.toString())
                }
            }
        },
        onClick = { onClick(item) },
    )
}

@Composable
private fun SearchVideo(modifier: Modifier = Modifier, video: SearchMedia.Video) {
    val context = LocalContext.current
    val density = LocalDensity.current
    // 容器形变的起点：这一格视频封面在窗口里的矩形。
    var bounds by remember { mutableStateOf(Rect.Zero) }
    VideoThumbnail(
        modifier = modifier
            .fillMaxWidth(singleMediaFraction)
            .aspectRatio(ratio = 2.0f)
            .onGloballyPositioned { bounds = it.boundsInWindow() }
            .squircleClip(SquircleCornerRadius.Small),
        thumbnailUrl = video.thumbnail,
        onClick = {
            val opened = VideoViewer.open(
                context = context,
                videoUrl = video.url,
                thumbnailUrl = video.thumbnail,
                aspectRatio = 2.0f,
                anchor = MorphAnchor(
                    url = video.url,
                    bounds = bounds,
                    cornerRadiusPx = with(density) { 8.dp.toPx() },
                    ratio = 2.0f,
                    thumbUrl = video.thumbnail,
                ),
            )
            if (!opened) VideoViewActivity.launch(context, videoUrl = video.url, thumbnailUrl = video.thumbnail)
        }
    )
}

@Composable
private fun SearchPhoto(modifier: Modifier = Modifier, pics: List<SearchMedia.Picture>) {
    if (pics.isEmpty()) {
        return
    }

    val picCount = pics.size
    val isSinglePhoto = picCount == 1
    val mediaWidthFraction = if (isSinglePhoto) singleMediaFraction else 1f
    val hasMoreMedia = picCount > MAX_PHOTO_IN_ROW

    Box(modifier = modifier.fillMaxWidth(mediaWidthFraction)) {
        if (isSinglePhoto) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f)
            ) {
                NetworkImage(
                    modifier = Modifier
                        .fillMaxSize()
                        .squircleClip(SquircleCornerRadius.Small),
                    imageUrl = pics[0].url,
                )
            }
        } else {
            // 与帖子正文、首页卡片同一套宫格，格子和圆角在各处一致
            MediaGrid(count = picCount) { index ->
                NetworkImage(
                    modifier = Modifier
                        .fillMaxSize()
                        .squircleClip(SquircleCornerRadius.Small),
                    imageUrl = pics[index].url,
                )
            }
        }

        if (hasMoreMedia) {
            MediaSizeBadge(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                size = picCount,
            )
        }
    }
}

/**
 * The app's unified search field: a flat `surfaceContainerHigh` capsule drawn exactly like the
 * glass search overlay's field (GlassSearchOverlay) — 44dp pill, 16dp inner margin, 28dp leading
 * icon, body1 text. The two search fields must stay pixel-identical, so this is a hand-drawn
 * BasicTextField rather than Miuix [top.yukonga.miuix.kmp.basic.SearchBar], whose own metrics
 * diverge from the overlay's.
 *
 * `onBack` takes the leading slot (instead of the default magnifier), matching every other page's
 * toolbar layout; the clear button mirrors the overlay field's.
 */
@Composable
fun MiuixSearchTopBar(
    keyword: String,
    onKeywordChange: (String) -> Unit,
    onKeywordSubmit: (String) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    label: String = stringResource(id = R.string.hint_search),
    /** 胶囊背后的页面采样；提供时胶囊改用 miuix 玻璃材质，透出并模糊背后的内容。 */
    backdrop: Backdrop? = null,
) {
    val colors = MiuixTheme.colorScheme
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    BasicTextField(
        value = keyword,
        onValueChange = onKeywordChange,
        singleLine = true,
        textStyle = MiuixTheme.textStyles.body1.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {
            keyboard?.hide()
            onKeywordSubmit(keyword)
        }),
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .focusRequester(focusRequester),
        decorationBox = { field ->
            val glassBackdrop: Backdrop? = backdrop?.takeIf { isRuntimeShaderSupported() }
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    // 有采样源时用 miuix 玻璃：胶囊透出背后的内容并被模糊，同时保留主题色层。
                    // 没有采样源（历史/联想态，或设备不支持 RuntimeShader）时退回原来的不透明胶囊，
                    // 否则 glass 材质整层不绘制，胶囊会变成完全透明、文字飘在列表上。
                    .then(
                        if (glassBackdrop != null) {
                            Modifier.glass(
                                backdrop = glassBackdrop,
                                shape = GlassShape(22.dp),
                                style = GlassDefaults.Style,
                                material = GlassMaterials.puredThinGlass(
                                    isDark = colors.background.luminance() < 0.5f,
                                ),
                                stroke = GlassEdgeStrokes.forTheme(
                                    isDark = colors.background.luminance() < 0.5f,
                                ),
                                shading = false,
                            )
                        } else {
                            Modifier.background(colors.surfaceContainerHigh, CircleShape)
                        }
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiuixIcon(
                    imageVector = AppIcons.ChevronBackward,
                    contentDescription = stringResource(id = R.string.button_back),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    tint = colors.disabledOnSurface,
                )
                Box(Modifier.weight(1f)) {
                    if (keyword.isEmpty()) {
                        MiuixText(
                            text = label,
                            color = colors.disabledOnSurface,
                            style = MiuixTheme.textStyles.body1,
                        )
                    }
                    field()
                }
                if (keyword.isNotEmpty()) {
                    MiuixIconButton(
                        onClick = {
                            onKeywordChange("")
                            focusRequester.requestFocus()
                        },
                        modifier = Modifier.size(24.dp),
                    ) {
                        MiuixIcon(
                            imageVector = AppIcons.Close,
                            contentDescription = "Clear",
                            modifier = Modifier.size(16.dp * (7f / 6f)),
                            tint = colors.disabledOnSurface,
                        )
                    }
                }
            }
        },
    )
}
