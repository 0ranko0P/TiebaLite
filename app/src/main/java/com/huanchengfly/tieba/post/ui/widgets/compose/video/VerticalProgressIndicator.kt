package com.huanchengfly.tieba.post.ui.widgets.compose.video

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.theme.FloatProducer
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun VerticalProgressIndicator(
    value: FloatProducer,
    modifier: Modifier = Modifier,
    width: Dp = 48.dp,
    icon: Painter,
    activeColor: Color = MiuixTheme.colorScheme.primary,
    inactiveColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
    iconTint: Color = MiuixTheme.colorScheme.onPrimary,
) {
    Box(
        modifier = modifier
            .size(width = width, height = 250.dp)
            .squircleClip(SquircleCornerRadius.Large)
            .drawWithContent {
                with(drawContext.canvas.nativeCanvas) {
                    drawRect(activeColor)
                    val checkpoint = saveLayer(null, null)
                    drawContent()
                    drawRect(
                        color = inactiveColor,
                        size = Size(
                            width = size.width,
                            height = size.height - size.height * value().coerceIn(0f, 1f)
                        ),
                        blendMode = BlendMode.SrcOut
                    )
                    restoreToCount(checkpoint)
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.padding(8.dp),
            tint = iconTint
        )
    }
}

@Preview
@Composable
private fun VerticalProgressIndicatorPreview() {
    TiebaLiteTheme {
        VerticalProgressIndicator(
            value = { 0.1f },
            icon = rememberVectorPainter(AppIcons.DisplayBrightness)
        )
    }
}
