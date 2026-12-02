package com.huanchengfly.tieba.post.ui.page.photoview.editor.support

import androidx.compose.ui.graphics.Path

/**
 * 圆角的平滑程度：0 是标准圆角，越大越接近「方中带圆」的连续曲率（squircle）。
 *
 * Oolong 的设计系统里这是一套完整的 Shape，这里只保留渲染器实际用到的那一个入口。
 * */
object SmoothCornerShape {
    const val DefaultSmoothing = 0.6f
}

/**
 * 往路径里加一个宽 [width]、高 [height]、半径 [radius] 的平滑圆角矩形，左上角在原点。
 *
 * 用三次贝塞尔近似 iOS 那种连续曲率圆角：每条边先留出一段直边，余下的部分由两段曲线
 * 过渡过去，[smoothing] 控制曲线占的比例。
 * */
fun Path.addSmoothRect(
    width: Float,
    height: Float,
    radius: Float,
    smoothing: Float = SmoothCornerShape.DefaultSmoothing,
) {
    val r = radius.coerceAtMost(minOf(width, height) / 2f).coerceAtLeast(0f)
    if (r <= 0f) {
        moveTo(0f, 0f)
        lineTo(width, 0f)
        lineTo(width, height)
        lineTo(0f, height)
        close()
        return
    }
    val s = smoothing.coerceIn(0f, 1f)
    // 曲线段起点距离角点还有一段直边，smoothing 越大直边越短
    val straight = r * s * 0.45f
    val inner = r - straight
    // 控制点系数：标准圆角是 0.5523，连续曲率取略大一点
    val c = 0.5523f * inner

    moveTo(straight, 0f)
    lineTo(width - straight, 0f)
    cubicTo(width - straight + c, 0f, width, straight - c + straight - inner, width, straight)
    lineTo(width, height - straight)
    cubicTo(width, height - straight + c, width - straight + c, height, width - straight, height)
    lineTo(straight, height)
    cubicTo(straight - c, height, 0f, height - straight + c, 0f, height - straight)
    lineTo(0f, straight)
    cubicTo(0f, straight - c, straight - c, 0f, straight, 0f)
    close()
}
