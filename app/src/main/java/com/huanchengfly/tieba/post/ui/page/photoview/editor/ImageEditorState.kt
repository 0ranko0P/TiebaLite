package com.huanchengfly.tieba.post.ui.page.photoview.editor

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class EditorTool { Crop, Adjust, Mask, Mark, Text }

/**
 * 裁剪框的固定比例：任意、原图比例，或者长边比短边的固定比例（可以竖着放）。
 * */
enum class CropRatio(val long: Int = 0, val short: Int = 0) {
    Free,
    Original,
    Square(1, 1),
    FourThree(4, 3),
    ThreeTwo(3, 2),
    SixteenNine(16, 9),
    FiveFour(5, 4),
    ;

    val oriented: Boolean get() = long > short
}

/** 标注与文字可选的颜色，最常用的在前。 */
val EditorColors = listOf(
    Color(0xFFFF4D4F),
    Color(0xFFFF8A3D),
    Color(0xFFFFC53D),
    Color(0xFF52C41A),
    Color(0xFF4096FF),
    Color(0xFF9B6BFF),
    Color.White,
    Color(0xFF1F1F1F),
    Color(0xFFFF7EB6),
    Color(0xFF19C6C6),
    Color(0xFF2B5BD7),
    Color(0xFF8C5A3C),
    Color(0xFF9AA0A9),
)

/** 三档笔宽/字号，单位 dp。 */
val MaskWidths = floatArrayOf(14f, 24f, 40f)
val MarkWidths = floatArrayOf(3f, 5f, 8f)
val CaptionSizes = floatArrayOf(22f, 32f, 46f)

/**
 * 图片编辑器的状态：图上已经做过的改动、手里拿着的工具与参数，以及屏幕正显示图的那一块。
 *
 * 渲染与步骤栈来自 Oolong（[EditRenderer]、[EditHistory]、[Adjustments]），这里只做三件事：
 * 把屏幕坐标换算成图像像素、把手指动作变成一条 [Edit]、以及在导出时按原始分辨率重画一遍。
 * */
@Stable
class ImageEditorState(
    val renderer: EditRenderer,
    private val scope: CoroutineScope,
) {

    val history = EditHistory(Framing.whole(renderer.size))

    val picture: Bitmap get() = renderer.picture

    /** 屏幕密度，由界面在组合里写进来：笔宽按 dp 给，换算成像素要用它。 */
    var density by mutableFloatStateOf(1f)

    /** 画布可用区域（像素），由界面在布局阶段写进来。 */
    var area by mutableStateOf(Size.Zero)

    /** 预览的放大倍数与平移，只在裁剪之外使用。 */
    var zoom by mutableFloatStateOf(1f)
    var pan by mutableStateOf(Offset.Zero)

    val framing: Framing get() {
        val base = history.framing
        val draft = angleDraft ?: return base
        val straightened = base.copy(angle = draft)
        return straightened.copy(rect = straightened.fitted(base.rect, renderer.size))
    }

    val edited: Boolean get() = history.position > 0

    var tool by mutableStateOf<EditorTool?>(null)
        private set

    fun select(next: EditorTool?) {
        if (tool == EditorTool.Crop && next != EditorTool.Crop) commitCrop()
        if (tool == EditorTool.Adjust && next != EditorTool.Adjust) commitAdjustments()
        if (next != EditorTool.Text) finishCaption()
        tool = next
        if (next != EditorTool.Crop) draftRect = null else draftRect = framing.rect
        if (next == null) {
            zoom = 1f
            pan = Offset.Zero
        }
    }

    // ---- 裁剪 ----

    var ratio by mutableStateOf(CropRatio.Free)

    /** 竖着的固定比例要不要横过来放。 */
    var portrait by mutableStateOf(false)
        private set

    fun turnRatio() {
        portrait = !portrait
        draftRect?.let { draftRect = fitRatio(it) }
    }

    /** 正在拖的裁剪框，坐标为「转正后」的像素；不是裁剪工具时为 null。 */
    var draftRect by mutableStateOf<Rect?>(null)

    fun pickRatio(next: CropRatio) {
        ratio = next
        draftRect?.let { draftRect = fitRatio(it) }
    }

    private fun fitRatio(rect: Rect): Rect {
        if (ratio == CropRatio.Free) return rect
        val turned = framing.turned(renderer.size)
        val wanted = when (ratio) {
            CropRatio.Original -> renderer.size.width / renderer.size.height
            else -> {
                val long = ratio.long.toFloat()
                val short = ratio.short.toFloat()
                if (portrait) short / long else long / short
            }
        }
        val center = rect.center
        var width = rect.width
        var height = width / wanted
        if (height > turned.height) {
            height = turned.height
            width = height * wanted
        }
        if (width > turned.width) {
            width = turned.width
            height = width / wanted
        }
        var left = center.x - width / 2
        var top = center.y - height / 2
        left = left.coerceIn(0f, (turned.width - width).coerceAtLeast(0f))
        top = top.coerceIn(0f, (turned.height - height).coerceAtLeast(0f))
        return Rect(left, top, left + width, top + height)
    }

    fun commitCrop() {
        val rect = draftRect ?: return
        draftRect = null
        val turned = framing.turned(renderer.size)
        val fitted = framing.fitted(rect, renderer.size)
        if (fitted.width < 8f || fitted.height < 8f) return
        if (same(fitted, framing.rect) || fitted.width > turned.width + 1f) return
        history.push(Edit.Frame(framing.copy(rect = fitted)))
    }

    fun rotate() {
        draftRect = null
        history.push(Edit.Frame(framing.rotated(renderer.size)))
        zoom = 1f
        pan = Offset.Zero
    }

    fun flip() {
        draftRect = null
        history.push(Edit.Frame(framing.mirrored(renderer.size)))
    }

    // ---- 水平（微调角度） ----

    /** 正在拖刻度尺时的角度，还没成为一步；null 表示没有在调。 */
    private var angleDraft by mutableStateOf<Float?>(null)

    /** 刻度尺上的当前角度，含未提交的那一下。 */
    val angle: Float get() = angleDraft ?: history.framing.angle

    fun setAngle(value: Float) {
        angleDraft = value.coerceIn(-15f, 15f)
    }

    fun commitAngle() {
        val draft = angleDraft ?: return
        angleDraft = null
        val base = history.framing
        if (kotlin.math.abs(draft - base.angle) < 0.05f) return
        val straightened = base.copy(angle = draft)
        history.push(Edit.Frame(straightened.copy(rect = straightened.fitted(base.rect, renderer.size))))
    }

    // ---- 调节 ----

    var adjusting by mutableStateOf(Adjustment.Exposure)
    var adjustments by mutableStateOf(NoAdjustments)
        private set

    /** 手指还按在滑杆上：这期间只做小图预览，松手再按屏幕尺寸重算一次。 */
    var adjustmentDragging by mutableStateOf(false)
        private set

    /**
     * 滑杆给的是 -100..100。引擎（[toneCurve] 等）也是按 -100..100 算的，
     * 早先这里直接存 -1..1，曲线除以 100 后只剩 1%，看上去就像没生效。
     * */
    fun setAdjustment(value: Float) {
        adjustmentDragging = true
        adjustments = adjustments + (adjusting to value.coerceIn(-100f, 100f))
    }

    fun commitAdjustments() {
        adjustmentDragging = false
        val values = adjustments.filterValues { it != 0f }
        if (values == history.adjustments.filterValues { it != 0f }) return
        history.push(Edit.Adjust(values))
    }

    fun resetAdjustments() {
        adjustmentDragging = false
        if (adjustments.isEmpty()) return
        adjustments = NoAdjustments
        history.push(Edit.Adjust(NoAdjustments))
    }

    fun syncAdjustmentsFromHistory() {
        adjustments = history.adjustments
    }

    /** 丢掉这次的全部改动，回到刚打开图时的样子。 */
    fun resetAll() {
        if (!edited) return
        angleDraft = null
        draftRect = null
        history.clear()
        adjustments = NoAdjustments
        scope.launch { refreshBase(dragging = false) }
    }

    /** 把调节结果做进预览用的底图：拖动时用小图，松手换成够屏幕用的尺寸。 */
    suspend fun refreshBase(dragging: Boolean) {
        val values = adjustments
        val source = picture
        val result = if (values.changesNothing()) {
            source
        } else withContext(Dispatchers.Default) {
            val side = if (dragging) 1280 else previewSide(source.width, source.height)
            adjust(fitted(source, side), values)
        }
        renderer.base = result
    }

    // ---- 马赛克 / 遮挡 ----

    var maskStyle by mutableStateOf(MaskStyle.Mosaic)
    /** null 表示当前是「擦除」。 */
    var maskShape by mutableStateOf<MaskShape?>(MaskShape.Brush)
    var maskSize by mutableIntStateOf(1)

    // ---- 标注 ----

    var markKind by mutableStateOf(MarkKind.Pen)
    var markColor by mutableStateOf(EditorColors.first())
    var markWidth by mutableIntStateOf(1)

    // ---- 文字 ----

    var captionColor by mutableStateOf(Color.White)
    var captionSize by mutableIntStateOf(1)
    var captionStyle by mutableStateOf(CaptionStyle.Outline)

    /** 正在输入的那条文字。 */
    var draft by mutableStateOf<Edit.Caption?>(null)
        private set

    var captionEditing by mutableStateOf(false)
        private set

    fun beginCaption(center: Offset) {
        draft = Edit.Caption(
            id = history.nextId,
            text = "",
            center = center,
            size = CaptionSizes[captionSize] * density / scale(),
            color = captionColor,
            style = captionStyle,
        )
        captionEditing = true
    }

    fun updateDraft(text: String) {
        draft = draft?.copy(text = text)
    }

    fun updateDraftLook(color: Color = draft?.color ?: captionColor, style: CaptionStyle = draft?.style ?: captionStyle) {
        draft = draft?.copy(color = color, style = style)
    }

    fun finishCaption() {
        val current = draft ?: return
        draft = null
        captionEditing = false
        if (current.text.isBlank()) return
        history.push(current)
    }

    fun cancelCaption() {
        draft = null
        captionEditing = false
    }

    // ---- 正在画的一笔 ----

    var live by mutableStateOf<Edit?>(null)
        private set

    private var strokeStart: Offset? = null

    fun beginStroke(at: Offset) {
        strokeStart = at
        live = when (tool) {
            EditorTool.Mask -> if (maskShape == null) {
                Edit.Erase(listOf(at), maskWidth(), Edit.Layer.Masks)
            } else {
                Edit.Mask(
                    id = history.nextId,
                    points = listOf(at),
                    width = maskWidth(),
                    style = maskStyle,
                    shape = maskShape ?: MaskShape.Brush,
                )
            }
            EditorTool.Mark -> if (markKind == MarkKind.Number) {
                null
            } else {
                Edit.Mark(history.nextId, markKind, listOf(at), markWidth(), markColor)
            }
            else -> null
        }
    }

    fun extendStroke(to: Offset) {
        val start = strokeStart ?: return
        val current = live ?: return
        live = when (current) {
            is Edit.Mask -> if (current.shape == MaskShape.Rect) {
                current.copy(points = listOf(start, to))
            } else {
                current.copy(points = current.points + to)
            }
            is Edit.Mark -> when (current.kind) {
                MarkKind.Pen, MarkKind.Highlighter -> current.copy(points = current.points + to)
                MarkKind.Number -> current
                else -> current.copy(points = listOf(start, to))
            }
            is Edit.Erase -> current.copy(points = current.points + to)
            else -> current
        }
    }

    fun endStroke() {
        val current = live
        live = null
        strokeStart = null
        if (current == null) return
        val points = when (current) {
            is Edit.Mask -> current.points
            is Edit.Mark -> current.points
            is Edit.Erase -> current.points
            else -> return
        }
        // 点一下不画线，除非是序号那样本来就只有一个点
        val meaningful = points.size > 1 || current is Edit.Mark && current.kind == MarkKind.Number
        if (!meaningful) return
        history.push(current)
    }

    /** 序号标记：落点即一个数字。 */
    fun addNumber(at: Offset) {
        history.push(Edit.Mark(history.nextId, MarkKind.Number, listOf(at), markWidth(), markColor))
    }

    fun undo() {
        history.undo()
        syncAdjustmentsFromHistory()
    }

    fun redo() {
        history.redo()
        syncAdjustmentsFromHistory()
    }

    private fun maskWidth(): Float = MaskWidths[maskSize.coerceIn(MaskWidths.indices)] * density / scale()

    private fun markWidth(): Float = MarkWidths[markWidth.coerceIn(MarkWidths.indices)] * density / scale()

    // ---- 坐标 ----

    /** 图像像素 → 屏幕。先按 framings 转正，再按裁剪框与缩放摆放。 */
    fun screenMatrix(): Matrix {
        val rect = framing.rect
        val k = scale()
        return Matrix().apply {
            postTranslate(-rect.left, -rect.top)
            postScale(k, k)
            postTranslate(
                (area.width - rect.width * k) / 2f + pan.x,
                (area.height - rect.height * k) / 2f + pan.y,
            )
        }
    }

    /** 转正后的像素 → 屏幕。 */
    fun turnedMatrix(): Matrix = screenMatrix()

    /** 图像像素 → 屏幕。 */
    fun pictureMatrix(): Matrix = Matrix().apply {
        set(screenMatrix())
        postConcat(renderer.orient(framing))
    }

    /** 屏幕上一个像素等于多少图像像素。 */
    fun scale(): Float {
        val rect = framing.rect
        if (area.width <= 0f || rect.width <= 0f) return 1f
        return min(area.width / rect.width, area.height / rect.height) * zoom
    }

    fun toPicture(screen: Offset): Offset = pictureMatrix().let { matrix ->
        val inverse = Matrix()
        matrix.invert(inverse)
        inverse.mapPoint(screen)
    }

    fun toTurned(screen: Offset): Offset {
        val inverse = Matrix()
        screenMatrix().invert(inverse)
        return inverse.mapPoint(screen)
    }

    fun toScreen(point: Offset): Offset = pictureMatrix().mapPoint(point)

    fun toScreenTurned(point: Offset): Offset = screenMatrix().mapPoint(point)

    // ---- 导出 ----

    suspend fun export(maxSide: Int = 4096): Bitmap = withContext(Dispatchers.Default) {
        val values = adjustments
        val base = if (values.changesNothing()) picture else adjust(picture, values)
        renderer.base = base
        val result = renderer.render(framing, history.strokes, history.captions, maxSide)
        renderer.base = picture
        result
    }

    fun exportAsync(maxSide: Int = 4096, onDone: (Bitmap) -> Unit) {
        scope.launch { onDone(export(maxSide)) }
    }

    private fun same(a: Rect, b: Rect) =
        a.left.roundToInt() == b.left.roundToInt() && a.top.roundToInt() == b.top.roundToInt() &&
            a.right.roundToInt() == b.right.roundToInt() && a.bottom.roundToInt() == b.bottom.roundToInt()
}

/** 屏幕坐标点经矩阵变换。 */
internal fun Matrix.mapPoint(point: Offset): Offset {
    val values = floatArrayOf(point.x, point.y)
    mapPoints(values)
    return Offset(values[0], values[1])
}

/** 裁剪框边上能拖的地方。 */
internal enum class CropHandle { None, Inside, Left, Top, Right, Bottom, TopLeft, TopRight, BottomLeft, BottomRight }

internal fun Rect.handleAt(point: Offset, reach: Float): CropHandle {
    val nearLeft = kotlin.math.abs(point.x - left) <= reach
    val nearRight = kotlin.math.abs(point.x - right) <= reach
    val nearTop = kotlin.math.abs(point.y - top) <= reach
    val nearBottom = kotlin.math.abs(point.y - bottom) <= reach
    val insideX = point.x in (left - reach)..(right + reach)
    val insideY = point.y in (top - reach)..(bottom + reach)
    return when {
        nearLeft && nearTop -> CropHandle.TopLeft
        nearRight && nearTop -> CropHandle.TopRight
        nearLeft && nearBottom -> CropHandle.BottomLeft
        nearRight && nearBottom -> CropHandle.BottomRight
        nearLeft && insideY -> CropHandle.Left
        nearRight && insideY -> CropHandle.Right
        nearTop && insideX -> CropHandle.Top
        nearBottom && insideX -> CropHandle.Bottom
        insideX && insideY -> CropHandle.Inside
        else -> CropHandle.None
    }
}

internal fun Rect.withHandle(handle: CropHandle, delta: Offset, bounds: Size, minSide: Float): Rect {
    var left = this.left
    var top = this.top
    var right = this.right
    var bottom = this.bottom
    when (handle) {
        CropHandle.Inside -> {
            val dx = delta.x.coerceIn(-left, bounds.width - right)
            val dy = delta.y.coerceIn(-top, bounds.height - bottom)
            return Rect(left + dx, top + dy, right + dx, bottom + dy)
        }
        CropHandle.Left, CropHandle.TopLeft, CropHandle.BottomLeft -> left = (left + delta.x).coerceIn(0f, right - minSide)
        CropHandle.Right, CropHandle.TopRight, CropHandle.BottomRight -> right = (right + delta.x).coerceIn(left + minSide, bounds.width)
        else -> Unit
    }
    when (handle) {
        CropHandle.Top, CropHandle.TopLeft, CropHandle.TopRight -> top = (top + delta.y).coerceIn(0f, bottom - minSide)
        CropHandle.Bottom, CropHandle.BottomLeft, CropHandle.BottomRight -> bottom = (bottom + delta.y).coerceIn(top + minSide, bounds.height)
        else -> Unit
    }
    return Rect(left, top, max(left + minSide, right), max(top + minSide, bottom))
}



