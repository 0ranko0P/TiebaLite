package com.huanchengfly.tieba.post.core.designsystem.shape

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.min

class SquircleShape(val strength: Float) : Shape {

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (size.isEmpty()) return Outline.Generic(Path())

        val s = strength.coerceIn(0f, 50f)
        val path = Path().apply {
            moveTo(50f, 0f)
            cubicTo(50f + s, 0f, 100f, 50f - s, 100f, 50f)
            cubicTo(100f, 50f + s, 50f + s, 100f, 50f, 100f)
            cubicTo(50f - s, 100f, 0f, 50f + s, 0f, 50f)
            cubicTo(0f, 50f - s, 50f - s, 0f, 50f, 0f)
            close()
            val matrix = Matrix().apply {
                val scale = min(size.width, size.height) / 100f
                translate(
                    x = (size.width  - 100f * scale) / 2f,
                    y = (size.height - 100f * scale) / 2f
                )
                scale(scale, scale)
            }
            transform(matrix)
        }
        return Outline.Generic(path)
    }

    companion object {
        val Medium = SquircleShape(42f)
        val Classic = SquircleShape(45f)
        // val Strong = SquircleShape(50f)
    }
}
