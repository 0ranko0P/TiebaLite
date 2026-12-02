package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.utils.DisplayUtil.GESTURE_3BUTTON
import com.huanchengfly.tieba.post.utils.DisplayUtil.GESTURE_DEFAULT
import com.huanchengfly.tieba.post.utils.DisplayUtil.gestureType
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.ui.widgets.compose.MiuixTopBarRowHeight
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState as rememberMiuixTopAppBarState
import top.yukonga.miuix.kmp.basic.TopAppBarState as MiuixTopAppBarState
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * HyperOS style progressive-blur top bar support.
 *
 * Returns a [LayerBackdrop] that captures the page content for the blur pass, or null when the
 * device cannot render shader-backed blur: RuntimeShader requires Android 13 / API 33, and even
 * on API 33+ some Adreno Vulkan drivers silently fail to compile the AGSL pipeline (the blur
 * draw is dropped mid-session — see [ShaderBlurProbe]). Callers must keep a readable opaque bar
 * when null is returned.
 */
@Composable
fun rememberMiuixBarBackdrop(): LayerBackdrop? {
    val context = LocalContext.current
    ShaderBlurProbe.warmUp(context.applicationContext)
    val supported = isRuntimeShaderSupported() && ShaderBlurProbe.renderable
    val surfaceColor = MiuixTheme.colorScheme.surface
    return if (supported) {
        rememberLayerBackdrop {
            // layerBackdrop only captures the wrapped node's own drawing; the opaque surface
            // base keeps the blur from sampling into transparent areas (guide: Background Color).
            drawRect(surfaceColor)
            drawContent()
        }
    } else {
        null
    }
}

/**
 * The Miuix scroll behavior the app's collapsing top bars are driven by.
 *
 * Exit-until-collapsed semantics: the bar scrolls away as the content moves up and comes back
 * once the content returns to its top.
 *
 * `initialHeightOffsetLimit = 0f` keeps [MiuixTopAppBarState.collapsedFraction] at 0 until the
 * bar has actually been measured and the limit set from its height.
 */
@Composable
fun rememberMiuixExitUntilCollapsedScrollBehavior(): ScrollBehavior =
    MiuixScrollBehavior(
        state = rememberMiuixTopAppBarState(initialHeightOffsetLimit = 0f),
    )

/**
 * The Miuix counterpart of `TopAppBarDefaults.pinnedScrollBehavior()`: the bar stays
 * where it is and the content scrolls underneath it.
 *
 * 钉住语义由 heightOffsetLimit 钉 0 实现（TopAppBar/TopAppBarPaged 的 SideEffect：栏高固定、
 * heightOffset 恒 0）——canScroll 保持默认 true，contentOffset 持续累积，渐进模糊带的
 * offset ramp 才有数据；用 canScroll=false 冻结 contentOffset 会让 band 永不点亮。
 */
@Composable
fun rememberMiuixPinnedScrollBehavior(): ScrollBehavior =
    MiuixScrollBehavior(
        state = rememberMiuixTopAppBarState(initialHeightOffsetLimit = 0f),
    )

/**
 * The Miuix counterpart of `TopAppBarDefaults.enterAlwaysScrollBehavior()`: the bar
 * scrolls away with the content and comes back as soon as the content moves the other way.
 *
 * Miuix's own behavior is exit-until-collapsed, so this reuses that animation pipeline with
 * `canScroll = { true }` — the closest native equivalent, and it keeps a single scroll
 * pipeline per page.
 */
@Composable
fun rememberMiuixEnterAlwaysScrollBehavior(): ScrollBehavior =
    MiuixScrollBehavior(
        state = rememberMiuixTopAppBarState(initialHeightOffsetLimit = 0f),
        canScroll = { true },
    )

/**
 * Captures this node's drawing into [backdrop] for the bar blur; no-op when backdrop is null.
 *
 * Also publishes [backdrop] as the active recording layer for the subtree that uses this modifier,
 * so a nested [miuixLayerBackdrop] with the *same* backdrop can detect the re-entrancy and skip
 * itself. `LayerBackdrop.graphicsLayer.record()` is not reentrant: nesting two recordings of one
 * layer throws `IllegalStateException: Recording currently in progress` from
 * `RenderNode.beginRecording`, which crashes the page on its first draw.
 */
@Composable
fun Modifier.miuixLayerBackdrop(backdrop: LayerBackdrop?): Modifier {
    if (backdrop == null) return this
    // A container above us (e.g. `MyScaffold`) may already be recording this exact backdrop;
    // capturing it again on a descendant nests two `record()` calls on one graphics layer.
    if (LocalRecordingBackdrop.current === backdrop) return this
    return this.layerBackdrop(backdrop)
}

/**
 * The [LayerBackdrop] a surrounding container is already recording, or null. See
 * [miuixLayerBackdrop] for why this must be tracked.
 */
private val LocalRecordingBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/**
 * Wraps [content] so that any [miuixLayerBackdrop] inside it sees [backdrop] as already recording.
 *
 * Use this around a container that records [backdrop] itself (like `MyScaffold`'s content box):
 * descendants that try to capture the same backdrop become no-ops instead of nesting two
 * `record()` calls on one graphics layer.
 */
@Composable
fun ProvideRecordingBackdrop(
    backdrop: LayerBackdrop?,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalRecordingBackdrop provides backdrop, content = content)
}

/**
 * How far the list has to scroll (in dp) before the blur reaches full strength when no explicit
 * [MiuixProgressiveBlurBar.blurProgress] is supplied.
 */
private val BlurFadeInDistance = 48.dp

// Custom collapsing bars mirror GlassTopAppBar's progressiveBackdrop and scroll context. Buttons
// sample the rendered blur band instead of the page's raw backdrop, exactly as the official bar does.
private val LocalMiuixProgressiveBarBackdrop = compositionLocalOf<Backdrop?> { null }
private val LocalMiuixProgressiveBarScrollBehavior = compositionLocalOf<ScrollBehavior?> { null }

/**
 * 单行顶栏（动态页同款）的渐进模糊条带高度：状态栏内缩 + [MiuixTopBarRowHeight]。
 *
 * 状态栏高度必须取 [android.view.View.getRootWindowInsets]（窗口级、不受 Compose insets
 * 消费链影响）：`WindowInsets.statusBars` 在 Scaffold 的 topBar 槽内读出来可能已被上游
 * 消费成 0，条带会矮一截。
 */
@Composable
fun MiuixTopBarBlurBandHeight(): Dp {
    val density = LocalDensity.current
    val statusBarTop = LocalView.current.rootWindowInsets?.let {
        @Suppress("DEPRECATION")
        it.systemWindowInsetTop
    } ?: 0
    return with(density) { statusBarTop.toDp() } + MiuixTopBarRowHeight
}

/**
 * Scaffold 全屏捕获的渐进模糊 backdrop：在 topBar 槽内读取 [LocalLiquidGlassBackdrop]，
 * 并按 AGSL 探针结论（[ShaderBlurProbe]）门控——不可渲染时返回 null，调用方走平面栏。
 *
 * MyScaffold 自己把内容录入该层（内容侧无需再加 [miuixLayerBackdrop]），所以页面被导航
 * 重建后捕获仍然有效——这是折叠顶栏页面（吧页、话题页）与动态页共用同一 miuix 渐进模糊
 * 实现的关键：页面自建的 [rememberMiuixBarBackdrop] 在页面重建后录制层失效。
 */
@Composable
fun rememberMiuixScaffoldBackdrop(): LayerBackdrop? {
    val context = LocalContext.current
    ShaderBlurProbe.warmUp(context.applicationContext)
    val supported = isRuntimeShaderSupported() && ShaderBlurProbe.renderable
    return if (supported) LocalLiquidGlassBackdrop.current else null
}

/**
 * 顶部渐进模糊条带，逐字对齐官方 GlassTopAppBar 渐进分支（GlassTopAppBar.kt）：band 高度
 * = (前景测量高 + 20dp) × 1.2、固定约束独立测量（不撑高宿主栏），梯度 ProgressiveBlur.Top
 * (curve=0.5) 铺满整条带，混色 surface 30%，band alpha = offset ramp(48dp) ?: mask ?: 1f。
 *
 * alpha 驱动前提：钉住栏的 contentOffset 必须活跃——钉住语义由 heightOffsetLimit 钉 0
 * （TopAppBar/TopAppBarPaged 的 SideEffect）实现，宿主栏自身固定但 offset 持续累积；
 * 绝不能用 canScroll=false 冻结 contentOffset，否则 band 永不点亮。
 *
 * backdrop 来源要求：会被导航重建的页面（吧页、话题页等）必须采样 Scaffold 的全屏捕获
 * （[rememberMiuixScaffoldBackdrop]），不能用页面自建的 [rememberMiuixBarBackdrop]——页面
 * 重建后自建捕获的录制层不再被录制，模糊会采样到透明凭空消失（HomePage/TopicDetailPage
 * 都踩过并记有注释）；常驻主页（动态页）不受影响。
 *
 * @param backdrop the captured page content, or null when the device cannot render the blur.
 * @param scrollBehavior Miuix scroll behavior; the blur fades in with the bar's scroll offset.
 * @param blurProgress explicit blur strength in `0f..1f`, taking precedence over [scrollBehavior].
 *   Use it for hosts whose fade curve differs from the `contentOffset` ramp (collapsing headers).
 * @param isContentScrolled 官方 mask 驱动的回退源（listState.canScrollBackward 一类的布尔
 *   信号）：页面没有可用的 scrollBehavior/contentOffset 时用它驱动 band 淡入；null（默认）
 *   ＝不启用。注意不要与活跃的 offset 源同时传（官方 offset 优先）。
 * @param blurBandHeight 可选的条带高度钳制（帖子页钉住条：吸顶 ThreadHeader 把栏撑高时，
 *   钳回单行高度与动态页等高）。
 * @param content the bar content, drawn on top of the blur layer.
 */
@Composable
fun MiuixProgressiveBlurBar(
    backdrop: LayerBackdrop?,
    scrollBehavior: ScrollBehavior? = null,
    blurProgress: (() -> Float)? = null,
    blurBandHeight: Dp? = null,
    isContentScrolled: (() -> Boolean)? = null,
    barSurface: Boolean = false,
    // 只用官方 bandBrush（表面色 smoothstep 渐变）铺带，不走 progressiveTextureBlur：
    // 部分设备/组合下 shader 带会采样到错位旧帧（重影），表面色屏障是官方在 blur 不可用时的
    // 同等退化形态，内容滚入栏下时逐渐被表面色吃掉，视觉上就是"渐进"效果。
    bandScrim: Boolean = false,
    content: @Composable () -> Unit,
) {
    // band alpha 驱动链逐字对齐官方 GlassTopAppBar 渐进分支：offset ramp（scrollBehavior 的
    // visualContentOffset，48dp 渐入）→ maskProgress（isContentScrolled 的 topBarMask 动画，
    // 无 offset 源的页面回退）→ 1f（两者皆无的 static 栏）。折叠头页面继续用显式
    // blurProgress（等价 offset ramp）。前提：钉住栏的 contentOffset 必须活跃——钉住语义
    // 由 heightOffsetLimit 钉 0 实现（TopAppBar/TopAppBarPaged 的 SideEffect），绝不能用
    // canScroll=false（那会把 contentOffset 冻结，band 永不点亮）。
    // band 高度 = (前景测量高 + 20dp) × 1.2（GlassTopAppBarLayout 公式），固定约束独立
    // 测量、不撑高宿主栏；梯度 = ProgressiveBlur.Top.copy(curve=0.5) 铺满整条带（官方
    // 渐进分支无 bandBrush、无额外表面矩形）。
    val surfaceColor = MiuixTheme.colorScheme.surface
    val density = LocalDensity.current
    val blurColors = BlurDefaults.blurColors(
        blendColors = listOf(BlendColorEntry(color = surfaceColor.copy(alpha = 0.3f))),
    )

    if (backdrop == null) {
        // AGSL 不可用：平面栏，模糊带整层退场，内容即测量。
        Box(modifier = Modifier) { content() }
        return
    }
    // GlassTopAppBar's progressive button backdrop: sample the raw page, then record the rendered
    // band. GlassIconButton consumes this secondary layer, not the page's unblurred backdrop.
    var backgroundCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val progressiveBackdrop = if (!bandScrim) {
        rememberLayerBackdrop {
            val coordinates = backgroundCoordinates ?: return@rememberLayerBackdrop
            with(backdrop) {
                drawBackdrop(this@rememberLayerBackdrop, coordinates)
            }
            drawContent()
        }
    } else {
        null
    }
    val fadeInDistance = with(LocalDensity.current) { GlassTopAppBarDefaults.ProgressiveBlurRampDistance.toPx() }
    val extraBandPx = with(density) { 20.dp.toPx() }
    val overriddenBandHeightPx = blurBandHeight?.let { with(density) { it.roundToPx() } }
    val maskProgress = if (isContentScrolled != null) {
        val transition = updateTransition(isContentScrolled.invoke(), label = "miuixBlurBarMask")
        transition.animateFloat(
            // Upstream (miuix@715ac29) inlined GlassMotion.topBarMask() as this tween in
            // GlassTopAppBar's mask animation; follow the same spec here.
            transitionSpec = { tween(durationMillis = 100, easing = LinearEasing) },
            label = "miuixBlurBarMaskProgress",
        ) { if (it) 1f else 0f }
    } else {
        null
    }
    // 官方 GlassTopAppBarLayout 同构的双子项 Layout：前景（栏内容）决定测量尺寸，模糊带按
    // 固定约束独立测量、只做视觉层。带作为包裹 Box 的实测子节点会把栏撑高 BandOverhang(48dp)，
    // Scaffold 的 contentPadding 随之虚增——动态页 TabRow 与首卡之间的大间隙就是它；
    // 而零尺寸摆放又会破坏 progressiveTextureBlur 的 backdrop 坐标采样（错位重影）。
    // 固定约束测量让带保持真实坐标与尺寸，Scaffold 只看到前景高度。
    // 官方 bandBrush 的 smoothstep 表面色段（1 → 0）；bandScrim 模式用它代替 shader 带。
    val scrimStops = remember(surfaceColor) {
        List(17) { i ->
            val t = i / 16f
            t to surfaceColor.copy(alpha = 1f - t * t * (3f - 2f * t))
        }.toTypedArray()
    }
    // 官方非渐进分支：fadeHeight = BandOverhang(48dp) + 12dp。
    val scrimFadePx = with(density) { (GlassTopAppBarDefaults.BandOverhang + 12.dp).toPx() }
    Layout(content = {
        // `graphicsLayer` sits OUTSIDE `progressiveTextureBlur`: updating alpha invalidates
        // only the compositing step while the shader output stays cached by the draw node.
        Box(
            modifier = Modifier
                .onGloballyPositioned { backgroundCoordinates = it }
                .then(
                    if (progressiveBackdrop != null) {
                        Modifier.layerBackdrop(progressiveBackdrop)
                    } else {
                        Modifier
                    }
                )
                .graphicsLayer {
                    // 官方 band alpha：offset ramp ?: maskProgress（GlassTopAppBar.kt 渐进分支）。
                    // 有 mask 源时取两者较大值：程序化跳转（点评论数直达回复、scrollToItem）
                    // 不经过 nested scroll，contentOffset 停在 0，只靠 offset 会让 band 消失。
                    val offset = scrollBehavior?.state?.visualContentOffset
                    val offsetProgress = offset?.let { (-it / fadeInDistance).coerceIn(0f, 1f) }
                    val maskV = maskProgress?.value?.coerceIn(0f, 1f)
                    val progress = blurProgress?.invoke()
                        ?: if (maskV != null) {
                            maxOf(offsetProgress ?: 0f, maskV)
                        } else {
                            offsetProgress ?: 1f
                        }
                    alpha = progress.coerceIn(0f, 1f)
                }
                .then(
                    if (bandScrim) {
                        // 表面色屏障：栏内实色、栏下 smoothstep 淡出（官方 bandBrush 形态）。
                        // 绘制阶段读取滚动信号，随滚动逐帧重绘。
                        Modifier.drawWithContent {
                            scrollBehavior?.state?.visualContentOffset
                            maskProgress?.value
                            blurProgress?.invoke()
                            drawContent()
                            val fadeStart = (size.height - scrimFadePx).coerceAtLeast(0f)
                            val fadeHeight = (size.height - fadeStart).coerceAtLeast(1f)
                            drawRect(color = surfaceColor, size = Size(size.width, fadeStart))
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colorStops = scrimStops,
                                    startY = fadeStart,
                                    endY = fadeStart + fadeHeight,
                                ),
                                topLeft = Offset(0f, fadeStart),
                                size = Size(size.width, fadeHeight),
                            )
                        }
                    } else {
                        Modifier
                            // 逐帧重绘：pinned 紧凑栏的栏高不变，alpha 在约 48dp 后恒为 1，
                            // 绘制会被 graphicsLayer 缓存；而 progressiveTextureBlur 的
                            // backdrop 是逐帧录制的 RenderNode——本节点不重绘就会一直采样开始
                            // 滚动那一刻的旧画面（冻结重影：旧行叠在新行上、模糊消失）。在绘制
                            // 阶段读取滚动信号，让本节点随滚动逐帧失效重绘，blur 每帧重新采样。
                            // 官方 GlassTopAppBar 靠栏高每帧变化掩盖了这个问题；固定高度的
                            // 紧凑栏必须显式订阅。
                            .drawWithContent {
                                scrollBehavior?.state?.visualContentOffset
                                maskProgress?.value
                                blurProgress?.invoke()
                                drawContent()
                            }
                            .progressiveTextureBlur(
                                backdrop = backdrop,
                                shape = RectangleShape,
                                gradient = ProgressiveBlur.Top.copy(curve = 0.5f),
                                blurRadius = GlassTopAppBarDefaults.ProgressiveBlurRadius.value,
                                colors = blurColors,
                            )
                            .then(
                                if (barSurface) {
                                    // 纯内容模糊在白底内容后视觉不可见（搜索行看起来"没被包住"）：
                                    // 叠一层从栏顶到栏下缘淡出的表面渐变，整条栏含搜索行都有可感知磨砂。
                                    Modifier.drawWithContent {
                                        drawContent()
                                        drawRect(
                                            brush = Brush.verticalGradient(
                                                0f to surfaceColor.copy(alpha = 0.3f),
                                                1f to surfaceColor.copy(alpha = 0f),
                                                startY = 0f,
                                                endY = size.height.coerceAtLeast(1f),
                                            )
                                        )
                                    }
                                } else {
                                    Modifier
                                }
                            )
                    }
                ),
        )
        CompositionLocalProvider(
            LocalMiuixProgressiveBarBackdrop provides (progressiveBackdrop ?: backdrop),
            LocalMiuixProgressiveBarScrollBehavior provides scrollBehavior,
        ) {
            Box(modifier = Modifier) { content() }
        }
    }) { measurables, constraints ->
        val foreground = measurables[1].measure(constraints.copy(minWidth = 0, minHeight = 0))
        val width = constraints.constrainWidth(foreground.width)
        val height = constraints.constrainHeight(foreground.height)
        val bandHeightPx = overriddenBandHeightPx
            ?: ((foreground.height + extraBandPx) * 1.2f).roundToInt()
        val band = measurables[0].measure(Constraints.fixed(width, bandHeightPx))
        layout(width, height) {
            band.placeRelative(0, 0)
            foreground.placeRelative(0, 0)
        }
    }
}

/**
 * Miuix's own non-shader fallback from `Glass.kt`: identical shape, source-density scaling,
 * radius, offset, colour and alpha. Use this instead of the AGSL path on Adreno drivers that render
 * `drawGlassShadow` as a black rectangle. Unlike an outer graphicsLayer, dropShadow is a draw
 * modifier and does not isolate the button's backdrop sampling.
 */
internal fun Modifier.miuixFallbackGlassShadow(
    size: Dp = GlassTopAppBarDefaults.ButtonSize,
    shadow: GlassShadow = GlassShadows.Regular,
    alpha: () -> Float = { 1f },
): Modifier = dropShadow(GlassShape(size / 2)) {
    val sourceScale = density / GlassDefaults.SourceDensity
    radius = (shadow.radius * sourceScale).coerceAtLeast(1f)
    offset = Offset(shadow.offsetX * sourceScale, shadow.offsetY * sourceScale)
    color = shadow.color
    this.alpha = alpha().coerceIn(0f, 1f)
}

/**
 * 顶栏玻璃图标按钮：静止时裸图标，内容滚入栏下后玻璃胶囊浮现——官方 `GlassTopAppBar` 内
 * `GlassIconButton` 的滚动浮现行为。
 *
 * 官方实现链路（GlassTopAppBar.kt）：`isContentScrolled = contentOffset < 0f` →
 * `transition.animateFloat(GlassMotion.topBarButtonFloat())` 得到 materialProgress → 经
 * internal 的 `LocalGlassTopAppBarContext` 传给胶囊层。自定义折叠栏无法访问该 internal
 * context，因此用公开 `surfaceAlpha` 驱动同一材质/高光透明度，并补齐官方
 * progressiveBackdrop、回弹进度与滚动 ramp。
 * 阴影交给官方 `GlassIconButton` 内部 `GlassButtonSurface` 的 `glassShadow` 绘制，与其他
 * GlassTopAppBar 顶栏按钮走完全相同的路径：静止时 surfaceAlpha=0 不画阴影，滚动后随材质
 * 一起浮现。之前在外部叠加自定义 `dropShadow`（且与内部阴影路径不同）会在部分 Adreno 上
 * 出现矩形黑块，现已移除，胶囊材质、高光描边和渐进采样仍走 Miuix 官方组件。
 *
 * @param isContentScrolled 内容是否已滚离静止位（官方同源：折叠栏用
 *   `scrollBehavior.state.contentOffset < 0f`，钉住栏用 `listState.canScrollBackward`）。
 * @param backdrop 页面捕获（miuix [Backdrop]）；渐进模糊栏内会自动改用渲染后的采样层。
 *   null 时胶囊退化为官方 `buttonFill()` 实心底。
 * @param scrollBehavior 可选滚动源；模糊栏内自动继承，用于官方阴影 ramp 与回弹材质进度。
 */
@Composable
fun GlassTopBarScrollIcon(
    onClick: () -> Unit,
    isContentScrolled: () -> Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    scrollBehavior: ScrollBehavior? = null,
    content: @Composable () -> Unit,
) {
    val effectiveBackdrop = LocalMiuixProgressiveBarBackdrop.current ?: backdrop
    // Official chain (GlassTopAppBar.kt): `isContentScrolled` → updateTransition → animateFloat
    // with `GlassMotion.topBarButtonFloat()` → materialProgress → the capsule's material. Custom
    // bars cannot read the internal `LocalGlassTopAppBarContext`, so the same animation drives the
    // public `surfaceAlpha` instead — identical duration/curve, same resting (invisible) state.
    val scrolled by remember { derivedStateOf { isContentScrolled() } }
    val transition = updateTransition(scrolled, label = "glassTopBarButtonFloat")
    val materialProgress by transition.animateFloat(
        transitionSpec = { GlassMotion.topBarButtonFloat() },
        label = "glassTopBarButtonMaterial",
    ) { if (it) 1f else 0f }
    GlassIconButton(
        onClick = onClick,
        modifier = modifier,
        backdrop = effectiveBackdrop,
        surfaceAlpha = materialProgress,
    ) {
        content()
    }
}

/**
 * Bottom navigation bar placeholder with the miuix-blur standard progressive blur — the
 * counterpart of [MiuixProgressiveBlurBar] for the bottom edge. The blur is strongest at the
 * system navigation-bar edge and fades upward over [backdrop].
 *
 * Gesture semantics carried over from the removed haze `BlurNavigationBarPlaceHolder`:
 *  - full-screen gesture navigation: a transparent spacer of the system-bar height (the content
 *    scrolls behind it and the blur lives in the floating bar above)
 *  - 3-button navigation: blurred + tinted backdrop for the button row
 *  - hardware keys: nothing to draw
 *
 * @param backdrop the captured page content, or null when the device cannot render shader-backed
 *   blur; then the tint renders alone, so the bar stays readable.
 */
@Composable
fun MiuixBlurNavigationBarPlaceHolder(
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
) {
    val navBarInsets = WindowInsets.navigationBars
    when (navBarInsets.gestureType(LocalDensity.current)) {
        GESTURE_DEFAULT ->
            Spacer(modifier = modifier.windowInsetsBottomHeight(navBarInsets))

        GESTURE_3BUTTON -> {
            val trackedColorScheme by ThemeUtil.colorState
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsBottomHeight(navBarInsets)
            ) {
                if (backdrop != null) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .progressiveTextureBlur(
                                backdrop = backdrop,
                                shape = RectangleShape,
                                blurRadius = 20f,
                                gradient = ProgressiveBlur.Bottom,
                            )
                    )
                }
                Spacer(
                    modifier = Modifier
                        .matchParentSize()
                        .background(color = trackedColorScheme.navigationContainer)
                )
            }
        }

        else -> Unit
    }
}
