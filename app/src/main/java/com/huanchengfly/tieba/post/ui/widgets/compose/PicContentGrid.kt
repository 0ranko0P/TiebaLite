package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import com.huanchengfly.tieba.post.models.PhotoViewData
import com.huanchengfly.tieba.post.models.PicItem
import com.huanchengfly.tieba.post.ui.common.PbContentRender
import com.huanchengfly.tieba.post.ui.common.PicContentRender
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import kotlinx.collections.immutable.toImmutableList
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlin.math.min

/*
 * 帖子正文的 render 列表。
 *
 * 单张图仍然各占一行；连续出现的多张图拼成微博那种宫格 [PicContentGrid]：
 * 每行最多三张、格子正方、四边留缝。之前是「卡牌堆」——一次只看得见一张，
 * 要左右滑才翻到下一张，多图帖看不出到底有几张。
 */
@Composable
fun PbContentRenderList(
    renders: List<PbContentRender>,
    modifier: Modifier = Modifier,
) {
    val groups = remember(renders) { groupRenders(renders) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        groups.fastForEach { group ->
            if (group.size > 1) {
                PicContentGrid(pics = group.map { it as PicContentRender })
            } else {
                group.fastForEach { it.Render() }
            }
        }
    }
}

/** 把 render 序列切成「一段连续图片」和「单个其它 render」，保持原有顺序。 */
private fun groupRenders(renders: List<PbContentRender>): List<List<PbContentRender>> {
    val groups = mutableListOf<List<PbContentRender>>()
    var currentPics: MutableList<PbContentRender>? = null
    renders.forEach { render ->
        if (render is PicContentRender) {
            val pics = currentPics ?: mutableListOf<PbContentRender>().also {
                currentPics = it
                groups += it
            }
            pics += render
        } else {
            currentPics = null
            groups += listOf(render)
        }
    }
    return groups
}

/** 一格放这么多张为止，多出来的收进最后一格的「+N」。 */
private const val MaxCells = 9

private val GridGap = 4.dp

/**
 * 多图宫格：每行最多三张，格子是正方形，整块占满正文宽度。
 *
 * 列数按张数定，跟微博一致：两张两列、四张 2×2，其余三列（一张本就走单图分支，不会到这里）。
 */
@Composable
private fun PicContentGrid(
    pics: List<PicContentRender>,
    modifier: Modifier = Modifier,
) {
    // 整块共用的图片清单：每格都带着「这一组的全部图」，被点的那格用 index 指明。
    // 否则每格的 photoViewData 里只有它自己，点第 2/3 张时画廊一开始只有 1 页，
    // 接口回来才换成 N 页，页码又停在新列表的第 0 张——也就是「打开照片闪一下别的图」。
    val photoViewData = remember(pics) {
        val items = pics.mapIndexed { i, pic ->
            PicItem(
                picId = pic.picId,
                picIndex = i + 1,
                originUrl = pic.originUrl,
                postId = pic.photoViewData?.data?.postId,
            )
        }.toImmutableList()
        pics.mapIndexed { i, pic -> pic.photoViewData?.copy(picItems = items, index = i) }
    }

    val shown = min(pics.size, MaxCells)

    MediaGrid(count = shown, modifier = modifier) { index ->
        GridCell(
            photoViewData = photoViewData[index],
            imageUrl = pics[index].picUrl,
            // 只有最后一格、且真的有放不下的，才压一层「+N」
            remaining = if (index == MaxCells - 1 && pics.size > MaxCells) {
                pics.size - MaxCells
            } else {
                0
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** 宫格的列数规则：两张、四张两列，其余三列。 */
fun mediaGridColumns(count: Int): Int = if (count == 2 || count == 4) 2 else 3

/**
 * 多图宫格的外壳：正方格子、4dp 缝、每行最多三张，末行不满时补空位保持左对齐。
 *
 * 帖子正文和首页卡片共用这一份版式，否则同一组图在列表和详情里格子比例、
 * 圆角落在哪几个角都不一样，点进去会像换了一张图。
 * */
@Composable
fun MediaGrid(
    count: Int,
    modifier: Modifier = Modifier,
    cell: @Composable (index: Int) -> Unit,
) {
    val shown = min(count, MaxCells)
    val columns = mediaGridColumns(count)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(GridGap),
    ) {
        var start = 0
        while (start < shown) {
            val rowCount = min(columns, shown - start)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(GridGap),
            ) {
                repeat(columns) { column ->
                    if (column < rowCount) {
                        val index = start + column
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                        ) {
                            cell(index)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            start += rowCount
        }
    }
}

@Composable
private fun GridCell(
    photoViewData: PhotoViewData?,
    imageUrl: String,
    remaining: Int,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.squircleClip(SquircleCornerRadius.Small)) {
        NetworkImage(
            modifier = Modifier.fillMaxSize(),
            imageUrl = imageUrl,
            photoViewDataProvider = { photoViewData },
        )
        if (remaining > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+$remaining",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
