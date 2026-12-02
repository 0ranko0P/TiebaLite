package com.huanchengfly.tieba.post.ui.page.photoview.editor

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import com.huanchengfly.tieba.post.ui.page.photoview.window.FullColorWindow
import com.huanchengfly.tieba.post.ui.page.photoview.window.showsHdr
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog
import kotlin.math.roundToInt

/** 相册编辑器使用固定的暖黄色强调色；背景与文字仍跟随 Miuix 深浅色主题。 */
private data class EditorChrome(
    val background: Color,
    /** 顶部按钮底色。 */
    val button: Color,
    /** 工具托盘与普通参数卡片。 */
    val chrome: Color,
    /** 弹层与对话框。 */
    val raised: Color,
    /** 选中的参数卡片。 */
    val selected: Color,
    /** 中性滑杆轨道。 */
    val track: Color,
    val outline: Color,
    val onChrome: Color,
    val secondary: Color,
    val accent: Color,
)

@Composable
private fun rememberChrome(): EditorChrome {
    val scheme = MiuixTheme.colorScheme
    val light = scheme.surface.luminance() > 0.5f
    return remember(scheme, light) {
        EditorChrome(
            background = if (light) Color(0xFFF6F6F7) else Color.Black,
            button = if (light) Color.White else Color(0xFF1B1B1B),
            chrome = if (light) Color(0xFFE9E9EB) else Color(0xFF282828),
            raised = if (light) Color.White else Color(0xFF242424),
            selected = if (light) Color.White else Color(0xFF222222),
            track = if (light) Color(0xFFE1E1E3) else Color(0xFF393939),
            outline = if (light) Color(0x14000000) else Color(0xFF3B3B3B),
            onChrome = scheme.onSurface,
            secondary = scheme.onSurfaceVariantSummary,
            accent = Color(0xFFF6C84B),
        )
    }
}

/**
 * 图片编辑器（HyperOS 版式）。
 *
 * 渲染、遮挡、标注、调色、文字仍由 Oolong 的引擎完成（[EditRenderer] / [EditHistory]），
 * 这一层只负责版式：顶部圆形按钮 + 保存胶囊、图片、
 * 参数区（滑杆 + 影调/颜色/细节 + 图标卡片）与底部页签。
 * */
@Composable
fun ImageEditorOverlay(
    bitmap: Bitmap,
    onCancel: () -> Unit,
    onSaved: (Uri) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val chrome = rememberChrome()
    val state = remember(bitmap) { ImageEditorState(EditRenderer(bitmap), scope) }
    state.density = density.density

    var saving by remember { mutableStateOf(false) }
    var askingDiscard by remember { mutableStateOf(false) }
    var captionText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var moreOpen by remember { mutableStateOf(false) }
    var comparing by remember { mutableStateOf(false) }

    LaunchedEffect(state.tool) { comparing = false }

    FullColorWindow(hdr = bitmap.showsHdr())

    // 调节的预览：按着滑杆时用小图跟手，松手后换成够屏幕用的尺寸
    LaunchedEffect(state) {
        snapshotFlow { state.adjustments to state.adjustmentDragging }
            .conflate()
            .collect { (_, dragging) -> state.refreshBase(dragging = dragging) }
    }

    BackHandler {
        when {
            state.draft != null -> state.finishCaption()
            moreOpen -> moreOpen = false
            state.tool != null -> state.select(null)
            state.edited -> askingDiscard = true
            else -> onCancel()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(chrome.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            EditorTopBar(
                chrome = chrome,
                canUndo = state.history.canUndo && !saving,
                canRedo = state.history.canRedo && !saving,
                hasEdits = state.edited,
                onCancel = { if (state.edited) askingDiscard = true else onCancel() },
                onUndo = state::undo,
                onRedo = state::redo,
                onMore = { moreOpen = !moreOpen },
                onDone = {
                    if (saving) return@EditorTopBar
                    state.select(null)
                    saving = true
                    scope.launch {
                        val result = runCatching { state.export() }
                        val saved = result.mapCatching { output -> saveEditedBitmap(context, output).getOrThrow() }
                        saving = false
                        saved.onSuccess(onSaved).onFailure { error = it.message ?: "保存失败" }
                    }
                },
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    // 原生 Canvas 可以画出自身范围；必须裁住，否则裁剪/缩放后的图会盖住底部工具栏。
                    .clipToBounds()
                    .onSizeChanged { state.area = Size(it.width.toFloat(), it.height.toFloat()) },
            ) {
                EditorCanvas(
                    state = state,
                    comparing = comparing,
                    onPickCaption = { center ->
                        state.beginCaption(center)
                        captionText = ""
                    },
                )
            }

            EditorBottom(
                chrome = chrome,
                state = state,
                comparing = comparing,
                onCompareChange = { comparing = it },
                onRequestCaption = {
                    state.beginCaption(Offset(state.picture.width / 2f, state.picture.height / 2f))
                    captionText = ""
                },
            )
        }

        if (moreOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { moreOpen = false },
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 62.dp, end = 12.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(chrome.raised)
                        .padding(vertical = 6.dp),
                ) {
                    MenuRow(chrome, "撤销全部") {
                        moreOpen = false
                        state.resetAll()
                    }
                    MenuRow(chrome, "放弃这次编辑") {
                        moreOpen = false
                        askingDiscard = true
                    }
                }
            }
        }

        if (saving) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(chrome.raised)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(text = "正在保存…", color = chrome.onChrome, fontSize = 15.sp)
                }
            }
        }
    }

    EditorDialog(
        show = state.captionEditing,
        title = "添加文字",
        onDismiss = {
            state.cancelCaption()
            captionText = ""
        },
    ) {
        TextField(
            value = captionText,
            onValueChange = {
                captionText = it
                state.updateDraft(it)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            label = "输入要写在图上的字",
            useLabelAsPlaceholder = true,
            maxLines = 3,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DialogAction(text = "取消", modifier = Modifier.weight(1f)) {
                state.cancelCaption()
                captionText = ""
            }
            Spacer(modifier = Modifier.width(20.dp))
            DialogAction(text = "确定", modifier = Modifier.weight(1f), highlighted = true) {
                state.updateDraft(captionText)
                state.finishCaption()
                captionText = ""
            }
        }
    }

    EditorDialog(
        show = askingDiscard,
        title = "放弃这些修改？",
        summary = "退出后这次编辑的内容不会保留。",
        onDismiss = { askingDiscard = false },
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DialogAction(text = "继续编辑", modifier = Modifier.weight(1f)) {
                askingDiscard = false
            }
            Spacer(modifier = Modifier.width(20.dp))
            DialogAction(text = "放弃", modifier = Modifier.weight(1f), highlighted = true) {
                askingDiscard = false
                onCancel()
            }
        }
    }

    EditorDialog(
        show = error != null,
        title = "保存失败",
        summary = error.orEmpty(),
        onDismiss = { error = null },
    ) {
        DialogAction(
            text = "知道了",
            modifier = Modifier.fillMaxWidth(),
            highlighted = true,
        ) {
            error = null
        }
    }
}

/** 顶部：40dp 细描边圆钮，右侧是小号保存胶囊与竖向更多。 */
@Composable
private fun EditorTopBar(
    chrome: EditorChrome,
    canUndo: Boolean,
    canRedo: Boolean,
    hasEdits: Boolean,
    onCancel: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onMore: () -> Unit,
    onDone: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CircleAction(chrome, AppIcons.Close, "关闭", enabled = true, onClick = onCancel)
        CircleAction(chrome, AppIcons.Undo, "撤销", enabled = canUndo, onClick = onUndo)
        CircleAction(chrome, AppIcons.Redo, "重做", enabled = canRedo, onClick = onRedo)
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .height(40.dp)
                .clip(CircleShape)
                .background(chrome.button)
                .border(1.dp, chrome.outline, CircleShape)
                .clickable(onClick = onDone)
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "保存",
                color = if (hasEdits) chrome.onChrome else chrome.secondary.copy(alpha = 0.65f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        CircleAction(chrome, AppIcons.More, "更多", enabled = true, onClick = onMore)
    }
}

@Composable
private fun CircleAction(
    chrome: EditorChrome,
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(chrome.button)
            .border(1.dp, chrome.outline, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (enabled) chrome.onChrome else chrome.secondary.copy(alpha = 0.38f),
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun MenuRow(chrome: EditorChrome, text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(text = text, color = chrome.onChrome, fontSize = 15.sp)
    }
}

/** 画布：图像 + 已做的改动 + 正在画的一笔 + 裁剪框，以及把手指动作翻成编辑步骤。 */
@Composable
private fun EditorCanvas(
    state: ImageEditorState,
    comparing: Boolean,
    onPickCaption: (Offset) -> Unit,
) {
    val density = LocalDensity.current
    val reach = with(density) { 24.dp.toPx() }
    var cropDragging by remember(state) { mutableStateOf(false) }
    LaunchedEffect(state.tool) { cropDragging = false }

    // 在组合期读一次底图：调色是异步换图的，读一下才能保证换完这一帧一定重画
    @Suppress("UNUSED_VARIABLE")
    val base = state.renderer.base

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInputWhenIdle(state)
            .pointerInputEditing(state, reach, onPickCaption) { cropDragging = it },
    ) {
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            val save = native.save()
            if (comparing) {
                // 按住对比时直接画原图，不修改历史，也不触发重新导出。
                native.concat(state.pictureMatrix())
                native.drawBitmap(state.picture, 0f, 0f, null)
            } else {
                native.concat(state.screenMatrix())
                if (state.tool != EditorTool.Crop) {
                    // screenMatrix 只负责定位和缩放，并不会去掉原图在裁剪框外的像素。
                    // 与导出位图的边界一致；裁剪操作中仍保留完整原图和框外压暗预览。
                    val rect = state.framing.rect
                    native.clipRect(rect.left, rect.top, rect.right, rect.bottom)
                }
                state.renderer.draw(
                    native,
                    state.framing,
                    state.history.strokes,
                    state.history.captions,
                    state.live,
                    state.draft?.id,
                )
            }
            native.restoreToCount(save)
        }

        if (state.tool == EditorTool.Crop && !comparing) {
            drawCropFrame(state, density.density, cropDragging)
        }
    }
}

/** 没有工具在手时：拖动平移、双指缩放，放大后可以挪着看细节。 */
private fun Modifier.pointerInputWhenIdle(state: ImageEditorState): Modifier = this.then(
    Modifier.pointerInput(state.tool) {
        if (state.tool != null) return@pointerInput
        detectTransformGestures { _, pan, zoom, _ ->
            state.zoom = (state.zoom * zoom).coerceIn(1f, 6f)
            state.pan = if (state.zoom <= 1.001f) Offset.Zero else state.pan + pan
        }
    },
)

/** 工具在手时：裁剪拖框、遮挡与标注画一笔、文字点一下落点。 */
private fun Modifier.pointerInputEditing(
    state: ImageEditorState,
    reach: Float,
    onPickCaption: (Offset) -> Unit,
    onCropDragging: (Boolean) -> Unit,
): Modifier = this.then(
    Modifier.pointerInput(state.tool, state.maskShape, state.maskStyle, state.markKind, state.ratio) {
        val tool = state.tool ?: return@pointerInput
        if (tool == EditorTool.Adjust) return@pointerInput

        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            when (tool) {
                EditorTool.Crop -> {
                    var rect = state.draftRect ?: return@awaitEachGesture
                    val touch = state.toTurned(down.position)
                    val handle = rect.handleAt(touch, reach / state.scale().coerceAtLeast(0.01f))
                    if (handle == CropHandle.None) return@awaitEachGesture
                    var last = down.position
                    onCropDragging(true)
                    try {
                        drag(down.id) { change ->
                            val delta = (change.position - last) / state.scale().coerceAtLeast(0.01f)
                            last = change.position
                            rect = rect.withHandle(
                                handle,
                                delta,
                                state.framing.turned(state.renderer.size),
                                64f / state.scale().coerceAtLeast(0.01f),
                            )
                            state.draftRect = rect
                        }
                    } finally {
                        onCropDragging(false)
                    }
                }

                EditorTool.Mask, EditorTool.Mark -> {
                    val start = state.toPicture(down.position)
                    if (tool == EditorTool.Mark && state.markKind == MarkKind.Number) {
                        state.addNumber(start)
                        return@awaitEachGesture
                    }
                    state.beginStroke(start)
                    var last = down.position
                    drag(down.id) { change ->
                        state.extendStroke(state.toPicture(change.position))
                        last = change.position
                    }
                    state.endStroke()
                }

                EditorTool.Text -> {
                    var moved = false
                    var last = down.position
                    drag(down.id) { change ->
                        if ((change.position - last).getDistance() > 8f) moved = true
                        last = change.position
                    }
                    if (!moved) onPickCaption(state.toPicture(down.position))
                }

                else -> Unit
            }
        }
    },
)

/** 裁剪框：框外压暗，四角画把手，拖动时显示三分线。 */
private fun DrawScope.drawCropFrame(state: ImageEditorState, density: Float, dragging: Boolean) {
    val rect = state.draftRect ?: return
    val frame = Rect(state.toScreenTurned(rect.topLeft), state.toScreenTurned(rect.bottomRight))
    val size = state.renderer.size
    val picture = listOf(Offset.Zero, Offset(size.width, 0f), Offset(size.width, size.height), Offset(0f, size.height))
        .map { state.toScreen(it) }
    val outside = Path().apply {
        fillType = PathFillType.EvenOdd
        moveTo(picture[0].x, picture[0].y)
        picture.drop(1).forEach { lineTo(it.x, it.y) }
        close()
        addRect(frame)
    }
    drawPath(outside, Color.Black.copy(alpha = 0.45f))
    drawRect(Color.White, frame.topLeft, frame.size, style = Stroke(0.6f * density))

    if (dragging) {
        val line = Color.White.copy(alpha = 0.48f)
        for (i in 1..2) {
            val x = frame.left + frame.width * i / 3
            val y = frame.top + frame.height * i / 3
            drawLine(line, Offset(x, frame.top), Offset(x, frame.bottom), 0.6f * density)
            drawLine(line, Offset(frame.left, y), Offset(frame.right, y), 0.6f * density)
        }
    }

    val arm = 20f * density
    val width = 3.5f * density
    val corners = Path()
    for ((corner, sx, sy) in listOf(
        Triple(frame.topLeft, 1f, 1f),
        Triple(frame.topRight, -1f, 1f),
        Triple(frame.bottomLeft, 1f, -1f),
        Triple(frame.bottomRight, -1f, -1f),
    )) {
        val c = corner + Offset(-sx * width / 2, -sy * width / 2)
        corners.moveTo(c.x + sx * arm, c.y)
        corners.lineTo(c.x, c.y)
        corners.lineTo(c.x, c.y + sy * arm)
    }
    drawPath(corners, Color.White, style = Stroke(width, join = StrokeJoin.Round))
}

/** 底部：当前工具的参数区 + 整枚选中的工具页签。 */
@Composable
private fun EditorBottom(
    chrome: EditorChrome,
    state: ImageEditorState,
    comparing: Boolean,
    onCompareChange: (Boolean) -> Unit,
    onRequestCaption: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        when (state.tool) {
            EditorTool.Crop -> CropPanel(chrome, state)
            EditorTool.Adjust -> AdjustPanel(chrome, state, comparing, onCompareChange)
            EditorTool.Mask -> MaskPanel(chrome, state)
            EditorTool.Mark -> MarkPanel(chrome, state)
            EditorTool.Text -> TextPanel(chrome, state, onRequestCaption)
            null -> Unit
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ToolTab(chrome, "裁剪", Icons.Outlined.Crop, state.tool == EditorTool.Crop) {
                state.select(if (state.tool == EditorTool.Crop) null else EditorTool.Crop)
            }
            ToolTab(chrome, "调节", AppIcons.Tune, state.tool == EditorTool.Adjust) {
                state.select(if (state.tool == EditorTool.Adjust) null else EditorTool.Adjust)
            }
            ToolTab(chrome, "遮挡", Icons.Outlined.BlurOn, state.tool == EditorTool.Mask) {
                state.select(if (state.tool == EditorTool.Mask) null else EditorTool.Mask)
            }
            ToolTab(chrome, "标注", AppIcons.DoodlePen, state.tool == EditorTool.Mark) {
                state.select(if (state.tool == EditorTool.Mark) null else EditorTool.Mark)
            }
            ToolTab(chrome, "文字", Icons.Outlined.TextFields, state.tool == EditorTool.Text) {
                state.select(if (state.tool == EditorTool.Text) null else EditorTool.Text)
            }
        }
    }
}

@Composable
private fun ToolTab(
    chrome: EditorChrome,
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 64.dp, height = 54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) chrome.chrome else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) chrome.onChrome else chrome.secondary,
                modifier = Modifier.size(21.dp),
            )
            Text(
                text = label,
                color = if (selected) chrome.onChrome else chrome.secondary,
                fontSize = 11.sp,
            )
        }
    }
}

/** 参数区只保留很窄的页边距；各控件自己决定宽度和间距。 */
@Composable
private fun PanelWrap(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

@Composable
private fun CardRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        content()
    }
}

/** 76×64dp 内卡 + 5dp 间隔 + 黄色外描边，避免选中后改变卡片尺寸。 */
@Composable
private fun OptionCard(
    chrome: EditorChrome,
    label: String,
    selected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val outerHeight = if (icon == null) 62.dp else 76.dp
    val innerHeight = if (icon == null) 52.dp else 64.dp
    Box(
        modifier = Modifier
            .size(width = 86.dp, height = outerHeight)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) chrome.accent else Color.Transparent,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .size(width = 76.dp, height = innerHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) chrome.selected else chrome.chrome),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = chrome.onChrome.copy(alpha = if (selected) 1f else 0.82f),
                    modifier = Modifier.size(23.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = label,
                color = chrome.onChrome.copy(alpha = if (selected) 1f else 0.82f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/** 居中的紧凑文字组，不再把三个标签均分到整屏。 */
@Composable
private fun GroupTabs(
    chrome: EditorChrome,
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            Box(
                modifier = Modifier
                    .width(58.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (index == selected) chrome.onChrome else chrome.secondary,
                    fontSize = 15.sp,
                    fontWeight = if (index == selected) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }
}

/** 调节：窄滑杆 + 右侧按住对比 + 居中分组 + 单排扁平参数卡片。 */
@Composable
private fun AdjustPanel(
    chrome: EditorChrome,
    state: ImageEditorState,
    comparing: Boolean,
    onCompareChange: (Boolean) -> Unit,
) {
    val groups = remember {
        listOf(
            "影调" to listOf(
                Adjustment.Exposure to ("曝光" to Icons.Outlined.Exposure),
                Adjustment.Brightness to ("亮度" to Icons.Outlined.Brightness6),
                Adjustment.Highlights to ("高光" to Icons.Outlined.WbSunny),
                Adjustment.Shadows to ("阴影" to Icons.Outlined.NightsStay),
            ),
            "颜色" to listOf(
                Adjustment.Saturation to ("饱和度" to Icons.Outlined.Palette),
                Adjustment.Warmth to ("色温" to Icons.Outlined.Thermostat),
            ),
            "细节" to listOf(
                Adjustment.Contrast to ("对比度" to Icons.Outlined.Contrast),
            ),
        )
    }
    var group by remember { mutableIntStateOf(0) }

    PanelWrap {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(start = 54.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AdjustSlider(
                chrome = chrome,
                value = state.adjustments[state.adjusting] ?: 0f,
                onValueChange = state::setAdjustment,
                onValueChangeFinished = state::commitAdjustments,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(15.dp))
            CompareAction(chrome, comparing, onCompareChange)
        }
        GroupTabs(chrome, groups.map { it.first }, group) { index ->
            group = index
            groups[index].second.firstOrNull()?.let { state.adjusting = it.first }
        }
        CardRow {
            groups[group.coerceIn(groups.indices)].second.forEach { (adjustment, labelAndIcon) ->
                OptionCard(
                    chrome = chrome,
                    label = labelAndIcon.first,
                    icon = labelAndIcon.second,
                    selected = state.adjusting == adjustment,
                    onClick = { state.adjusting = adjustment },
                )
            }
            OptionCard(chrome, "重置", selected = false, icon = AppIcons.Reset) {
                state.resetAdjustments()
            }
        }
    }
}

/** 保留 Miuix Slider 的手势、语义、磁吸和触感，只把视觉覆盖成相册的中性轨道与黄环。 */
@Composable
private fun AdjustSlider(
    chrome: EditorChrome,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.height(32.dp), contentAlignment = Alignment.Center) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = -100f..100f,
            onValueChangeFinished = onValueChangeFinished,
            showKeyPoints = false,
            keyPoints = listOf(0f),
            hapticEffect = SliderDefaults.SliderHapticEffect.Step,
            height = 28.dp,
            colors = SliderDefaults.sliderColors(
                foregroundColor = chrome.track,
                backgroundColor = chrome.track,
                thumbColor = Color.Transparent,
                keyPointColor = chrome.track,
                keyPointForegroundColor = chrome.track,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fraction = ((value + 100f) / 200f).coerceIn(0f, 1f)
            val thumbRadius = 28.dp.toPx() / 2f
            val centerX = thumbRadius + fraction * (size.width - thumbRadius * 2f).coerceAtLeast(0f)
            val center = Offset(centerX, size.height / 2f)
            drawCircle(chrome.accent, 13.dp.toPx(), center)
            drawCircle(Color.White, 9.5.dp.toPx(), center)
        }
    }
}

@Composable
private fun CompareAction(
    chrome: EditorChrome,
    comparing: Boolean,
    onCompareChange: (Boolean) -> Unit,
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onCompareChange(true)
                        try {
                            tryAwaitRelease()
                        } finally {
                            onCompareChange(false)
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Compare,
            contentDescription = "按住对比原图",
            tint = if (comparing) chrome.accent else chrome.onChrome,
            modifier = Modifier.size(25.dp),
        )
    }
}

@Composable
private fun CropPanel(chrome: EditorChrome, state: ImageEditorState) {
    var choice by remember { mutableStateOf("旋转") }
    PanelWrap {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuietIconAction(chrome, Icons.Outlined.Flip, "镜像") {
                choice = "镜像"
                state.flip()
            }
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(CircleShape)
                    .border(1.dp, chrome.outline, CircleShape)
                    .clickable {
                        choice = "回正"
                        state.setAngle(0f)
                        state.commitAngle()
                    }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CropFree,
                        contentDescription = null,
                        tint = chrome.onChrome,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "回正", color = chrome.onChrome, fontSize = 14.sp)
                }
            }
            QuietIconAction(chrome, Icons.Outlined.RotateRight, "旋转") {
                choice = "旋转"
                state.rotate()
            }
        }

        AngleRuler(chrome = chrome, angle = state.angle, onChange = state::setAngle, onChangeFinished = state::commitAngle)

        CardRow {
            OptionCard(chrome, "画幅", choice == "画幅", Icons.Outlined.Crop) {
                choice = "画幅"
                state.pickRatio(CropRatio.Original)
            }
            OptionCard(chrome, "旋转", choice == "旋转", Icons.Outlined.RotateRight) {
                choice = "旋转"
                state.rotate()
            }
            OptionCard(chrome, "镜像", choice == "镜像", Icons.Outlined.Flip) {
                choice = "镜像"
                state.flip()
            }
            OptionCard(chrome, if (state.portrait) "竖版" else "横版", choice == "方向", Icons.Outlined.CropPortrait) {
                choice = "方向"
                state.turnRatio()
            }
            CropRatio.entries.filter { it != CropRatio.Original }.forEach { ratio ->
                val label = when (ratio) {
                    CropRatio.Free -> "自由"
                    CropRatio.Square -> "1:1"
                    CropRatio.FourThree -> "4:3"
                    CropRatio.ThreeTwo -> "3:2"
                    CropRatio.SixteenNine -> "16:9"
                    CropRatio.FiveFour -> "5:4"
                    CropRatio.Original -> "原图"
                }
                val icon = when (ratio) {
                    CropRatio.Free -> Icons.Outlined.CropFree
                    CropRatio.Square -> Icons.Outlined.CropSquare
                    CropRatio.FourThree, CropRatio.ThreeTwo, CropRatio.SixteenNine -> Icons.Outlined.CropLandscape
                    CropRatio.FiveFour -> Icons.Outlined.CropPortrait
                    CropRatio.Original -> Icons.Outlined.Crop
                }
                OptionCard(chrome, label, choice == label && state.ratio == ratio, icon) {
                    choice = label
                    state.pickRatio(ratio)
                }
            }
        }
    }
}

@Composable
private fun QuietIconAction(
    chrome: EditorChrome,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = chrome.onChrome,
            modifier = Modifier.size(25.dp),
        )
    }
}

/** 刻度尺：不常驻角度文字，细刻度与中央黄色指针按 HyperOS 的比例绘制。 */
@Composable
private fun AngleRuler(
    chrome: EditorChrome,
    angle: Float,
    onChange: (Float) -> Unit,
    onChangeFinished: () -> Unit,
) {
    val density = LocalDensity.current
    var width by remember { mutableStateOf(0f) }
    val maxAngle = 15f
    val currentAngle by rememberUpdatedState(angle)
    val onChangeLatest by rememberUpdatedState(onChange)
    val onFinishedLatest by rememberUpdatedState(onChangeFinished)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .onSizeChanged { width = it.width.toFloat() }
            .pointerInput(maxAngle) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startAngle = currentAngle
                    val startX = down.position.x
                    drag(down.id) { change ->
                        val span = (width / 2f).coerceAtLeast(1f)
                        val delta = (change.position.x - startX) / span * maxAngle
                        onChangeLatest((startAngle + delta).coerceIn(-maxAngle, maxAngle))
                    }
                    onFinishedLatest()
                }
            },
    ) {
        val centerX = size.width / 2f
        val offset = (angle / maxAngle) * centerX
        val tickColor = chrome.secondary.copy(alpha = 0.52f)
        val step = 9.dp.toPx()
        val phase = ((offset % step) + step) % step
        var x = centerX - phase
        while (x >= 0f) x -= step
        x += step
        while (x <= size.width) {
            val index = ((x - centerX + offset) / step).roundToInt()
            val tall = index % 5 == 0
            val tickHeight = if (tall) 12.dp.toPx() else 7.dp.toPx()
            drawLine(
                color = tickColor,
                start = Offset(x, size.height / 2 - tickHeight / 2),
                end = Offset(x, size.height / 2 + tickHeight / 2),
                strokeWidth = 1.1f * density.density,
            )
            x += step
        }
        drawLine(
            color = chrome.accent,
            start = Offset(centerX, 4.dp.toPx()),
            end = Offset(centerX, size.height - 4.dp.toPx()),
            strokeWidth = 1.8f * density.density,
        )
    }
}

@Composable
private fun MaskPanel(chrome: EditorChrome, state: ImageEditorState) {
    var configuring by remember { mutableStateOf(false) }
    PanelWrap {
        if (configuring && state.maskShape != null) {
            ToolSettingsCard(chrome) {
                Slider(
                    value = state.maskSize.toFloat(),
                    onValueChange = { state.maskSize = it.roundToInt().coerceIn(0, 2) },
                    valueRange = 0f..2f,
                    steps = 1,
                    height = 28.dp,
                    hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                    colors = SliderDefaults.sliderColors(
                        foregroundColor = chrome.accent,
                        backgroundColor = chrome.track,
                        thumbColor = Color.White,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        ToolTray(chrome) {
            TrayAction(
                chrome = chrome,
                icon = Icons.Outlined.BlurOn,
                description = "马赛克",
                selected = state.maskShape == MaskShape.Brush && state.maskStyle == MaskStyle.Mosaic,
            ) {
                state.maskShape = MaskShape.Brush
                state.maskStyle = MaskStyle.Mosaic
                configuring = true
            }
            TrayAction(
                chrome = chrome,
                icon = Icons.Outlined.WaterDrop,
                description = "模糊",
                selected = state.maskShape == MaskShape.Brush && state.maskStyle == MaskStyle.Blur,
            ) {
                state.maskShape = MaskShape.Brush
                state.maskStyle = MaskStyle.Blur
                configuring = true
            }
            TrayAction(
                chrome = chrome,
                icon = Icons.Outlined.CheckBoxOutlineBlank,
                description = "色块",
                selected = state.maskShape == MaskShape.Rect && state.maskStyle == MaskStyle.Block,
            ) {
                state.maskShape = MaskShape.Rect
                state.maskStyle = MaskStyle.Block
                configuring = true
            }
            TrayAction(
                chrome = chrome,
                icon = Icons.Outlined.Clear,
                description = "橡皮擦",
                selected = state.maskShape == null,
            ) {
                state.maskShape = null
                configuring = false
            }
        }
    }
}

@Composable
private fun MarkPanel(chrome: EditorChrome, state: ImageEditorState) {
    var configuring by remember { mutableStateOf(false) }
    val tools = remember {
        listOf(
            Triple(MarkKind.Pen, "画笔", AppIcons.DoodlePen),
            Triple(MarkKind.Highlighter, "荧光笔", AppIcons.HighlighterPen),
            Triple(MarkKind.Line, "直线", Icons.Outlined.Remove),
            Triple(MarkKind.Arrow, "箭头", Icons.Outlined.ArrowForward),
            Triple(MarkKind.Box, "方框", Icons.Outlined.CheckBoxOutlineBlank),
            Triple(MarkKind.Ellipse, "椭圆", Icons.Outlined.RadioButtonUnchecked),
            Triple(MarkKind.Number, "序号", Icons.Outlined.LooksOne),
        )
    }
    PanelWrap {
        if (configuring) {
            ToolSettingsCard(chrome) {
                Slider(
                    value = state.markWidth.toFloat(),
                    onValueChange = { state.markWidth = it.roundToInt().coerceIn(0, 2) },
                    valueRange = 0f..2f,
                    steps = 1,
                    height = 28.dp,
                    hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                    colors = SliderDefaults.sliderColors(
                        foregroundColor = chrome.accent,
                        backgroundColor = chrome.track,
                        thumbColor = Color.White,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                ColorRow(chrome, selected = state.markColor, onSelect = { state.markColor = it })
            }
        }
        ToolTray(chrome) {
            tools.forEach { (kind, label, icon) ->
                TrayAction(chrome, icon, label, state.markKind == kind) {
                    configuring = if (state.markKind == kind) !configuring else true
                    state.markKind = kind
                }
            }
        }
    }
}

@Composable
private fun TextPanel(
    chrome: EditorChrome,
    state: ImageEditorState,
    onRequestCaption: () -> Unit,
) {
    PanelWrap {
        ToolSettingsCard(chrome) {
            ColorRow(chrome, selected = state.captionColor, onSelect = { state.captionColor = it })
        }
        ToolTray(chrome) {
            listOf("小", "中", "大").forEachIndexed { index, label ->
                TrayAction(
                    chrome = chrome,
                    icon = Icons.Outlined.TextFields,
                    description = "${label}字号",
                    selected = state.captionSize == index,
                    iconSize = (18 + index * 3).dp,
                ) {
                    state.captionSize = index
                }
            }
            TrayAction(chrome, Icons.Outlined.FormatColorText, "描边", state.captionStyle == CaptionStyle.Outline) {
                state.captionStyle = CaptionStyle.Outline
            }
            TrayAction(chrome, Icons.Outlined.FormatPaint, "底色", state.captionStyle == CaptionStyle.Filled) {
                state.captionStyle = CaptionStyle.Filled
            }
            TrayAction(chrome, Icons.Outlined.Title, "纯文字", state.captionStyle == CaptionStyle.Plain) {
                state.captionStyle = CaptionStyle.Plain
            }
            TrayAction(chrome, Icons.Outlined.Add, "添加文字", false) { onRequestCaption() }
        }
    }
}

@Composable
private fun ToolTray(
    chrome: EditorChrome,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(chrome.chrome)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
private fun TrayAction(
    chrome: EditorChrome,
    icon: ImageVector,
    description: String,
    selected: Boolean,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 42.dp, height = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) chrome.selected else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (selected) chrome.onChrome else chrome.secondary,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun ToolSettingsCard(
    chrome: EditorChrome,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(start = 8.dp)
            .fillMaxWidth(0.82f)
            .clip(RoundedCornerShape(26.dp))
            .background(chrome.chrome)
            .padding(horizontal = 24.dp, vertical = 30.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        content()
    }
}

@Composable
private fun ColorRow(
    chrome: EditorChrome,
    selected: Color,
    onSelect: (Color) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EditorColors.forEach { color ->
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (selected == color) 2.dp else 0.dp,
                        color = if (selected == color) chrome.accent else Color.Transparent,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(color) }
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.dp, chrome.secondary.copy(alpha = 0.18f), CircleShape),
                )
            }
        }
    }
}

/** 窗口级 Miuix 标准弹窗：背景、遮罩、字号、圆角、动效和返回关闭全部由组件 Defaults 负责。 */
@Composable
private fun EditorDialog(
    show: Boolean,
    title: String,
    summary: String? = null,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    WindowDialog(
        show = show,
        title = title,
        summary = summary,
        onDismissRequest = onDismiss,
        content = content,
    )
}

/** 与 Miuix 官方 DialogSection 一致的双按钮样式。 */
@Composable
private fun DialogAction(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        colors = if (highlighted) {
            ButtonDefaults.textButtonColorsPrimary()
        } else {
            ButtonDefaults.textButtonColors()
        },
    )
}
