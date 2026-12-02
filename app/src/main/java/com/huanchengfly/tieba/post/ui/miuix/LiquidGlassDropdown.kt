package com.huanchengfly.tieba.post.ui.miuix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import kotlin.math.ln
import kotlin.math.sqrt
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.utils.MiuixPopupUtils.Companion.PopupLayout

/**
 * The page layer the official miuix-glass dropdowns ([GlassDropdownPreference], the
 * `GlassTransformPopup` menus behind `ClickMenu`/`LongClickMenu`) sample.
 *
 * Provided by `MyScaffold` as a composite of the content capture and the top-bar capture (the
 * panel drops from the toolbar, so the strip under the bar must show the bar's own pixels instead
 * of a transparent gap), and by the scaffolds that host a dropdown directly (`MiuixSettingsScaffold`,
 * the theme page) from the capture they already run for their top bar.
 *
 * **Placement rule — the capture must never contain the popup.** The popup renders in the
 * `Scaffold`'s *popup layer*, drawn outside `content`, so the capture sits inside `content`.
 * Wrapping the whole app instead (e.g. around the `NavHost`) would also record the open popup,
 * and the opaque panel would then blur *itself* — washed-out flat fill, no highlight.
 *
 * Null when the device cannot render shader-backed blur (RuntimeShader needs API 33); the glass
 * components then draw their opaque [GlassPopupVisuals.containerColor] fill and keep stroke and
 * shadow — that is their built-in fallback, no app-side flat variant is needed.
 */
val LocalLiquidGlassPopupBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * The miuix content capture (`[rememberMiuixBarBackdrop]`) a page's collapsing top bar samples.
 *
 * Provided by `MyScaffold` around the whole Scaffold — the popup layer is a sibling of the
 * content, so dropdowns composed in the topBar slot can read it too. Pure top-bar-blur concern;
 * the dropdowns sample [LocalLiquidGlassPopupBackdrop] instead.
 */
val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/**
 * How long a dismissed popup must stay composed so its official exit motion can finish.
 *
 * Derived from the slowest official popup exit spring ([GlassMotion.transformCenter] leaving,
 * response 0.4s) instead of a hand-picked number. `folmeSpring` derives stiffness as
 * `(2π / response)²`, so the envelope decays as `exp(-ζ·√stiffness·t)`; solving that for the
 * spec's own visible threshold gives the settle time. One extra frame covers the frame in which
 * the spring is observed to have settled.
 */
val GlassPopupExitKeepAliveMs: Long = run {
    val spec = GlassMotion.transformCenter(entering = false)
    val damping = spec.dampingRatio
    val omega = sqrt(spec.stiffness)
    // Falls back to the framework's default displacement threshold when the spec leaves it unset.
    val epsilon = spec.visibilityThreshold ?: 0.01f
    ((-ln(epsilon) / (damping * omega)) * 1000f).toLong() + 16L
}

/**
 * A dropdown preference row whose options open on the official miuix-glass panel
 * ([GlassDropdownPreference]) — HyperOS container-transform motion, glass material, haptics and
 * value anchoring are all the library's own.
 *
 * The [items] overload is a straight delegation; the [DropdownEntry] overloads below adapt the
 * project's richer item shape (selected flag + per-item callback + leading icon) onto the
 * library's index-based contract: the selected item maps to [GlassDropdownPreference.selectedIndex]
 * and each row routes its tap back to the original [top.yukonga.miuix.kmp.basic.DropdownItem.onClick].
 *
 * @param liquidGlassBackdrop the page layer the glass samples (a miuix [Backdrop]); defaults to
 *   [LocalLiquidGlassPopupBackdrop].
 */
@Composable
fun LiquidGlassDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    liquidGlassBackdrop: Backdrop? = LocalLiquidGlassPopupBackdrop.current,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    GlassDropdownPreference(
        onSelectedIndexChange = { index -> onSelectedIndexChange?.invoke(index) },
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = liquidGlassBackdrop,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        sizing = maxHeight?.let { GlassPopupSizing(maxHeight = it) } ?: GlassPopupSizing(),
        onExpandedChange = onExpandedChange,
    )
}

/**
 * Entry overload, mirroring the previous `OverlayDropdownPreference(entry = ...)` single-group
 * form — see [LiquidGlassDropdownPreference] (entries) for the adaptation notes.
 */
@Composable
fun LiquidGlassDropdownPreference(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    liquidGlassBackdrop: Backdrop? = LocalLiquidGlassPopupBackdrop.current,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    LiquidGlassDropdownPreference(
        entries = listOf(entry),
        title = title,
        modifier = modifier,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        maxHeight = maxHeight,
        enabled = enabled,
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        liquidGlassBackdrop = liquidGlassBackdrop,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
    )
}

/**
 * Entry-group overload. The groups are flattened onto the official index-based preference: the
 * selected item becomes [GlassDropdownPreference.selectedIndex], and row taps route back to the
 * matching [top.yukonga.miuix.kmp.basic.DropdownItem.onClick] (wrapped with
 * [collapseOnSelection], which previously was the panel's own dismissal rule).
 */
@Composable
fun LiquidGlassDropdownPreference(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    liquidGlassBackdrop: Backdrop? = LocalLiquidGlassPopupBackdrop.current,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val flatItems = remember(entries) { entries.flatMap { it.items } }
    val selectedIndex = remember(flatItems) {
        flatItems.indexOfFirst { it.selected }.takeIf { it >= 0 } ?: 0
    }
    GlassDropdownPreference(
        onSelectedIndexChange = { index ->
            // Official GlassDropdownPreference always dismisses the panel after a selection, so
            // collapseOnSelection no longer gates anything — the stored callback just runs.
            flatItems.getOrNull(index)?.onClick?.invoke()
        },
        items = flatItems.map { it.text },
        selectedIndex = selectedIndex,
        title = title,
        backdrop = liquidGlassBackdrop,
        modifier = modifier,
        enabled = enabled && entries.all { it.enabled },
        showValue = showValue,
        renderInRootScaffold = renderInRootScaffold,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        sizing = maxHeight?.let { GlassPopupSizing(maxHeight = it) } ?: GlassPopupSizing(),
        onExpandedChange = onExpandedChange,
    )
}

/**
 * 官方 root-Box 弹层宿主（example GlassPage 的构成）：玻璃弹层作为 Scaffold 的兄弟节点画在
 * 整页之上、捕获层之外，动画只有 glass 自己的 container-transform，没有 PopupEntry 的
 * 遮罩/进出场包装层（那层会和 glass 内部 transition 冲突）。
 */
@androidx.compose.runtime.Stable
class GlassPopupEntry {
    var content by mutableStateOf<@Composable () -> Unit>({})
}

@androidx.compose.runtime.Stable
class GlassPopupHostState {
    val entries = mutableStateListOf<GlassPopupEntry>()
}

val LocalGlassPopupHost = staticCompositionLocalOf<GlassPopupHostState?> { null }

@Composable
fun GlassPopupHostOverlay(state: GlassPopupHostState, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        for (entry in state.entries) {
            key(entry) { entry.content() }
        }
    }
}

/**
 * 把玻璃弹层挂到 [LocalGlassPopupHost]（MyScaffold 根部覆盖层）；没有宿主的页面退回
 * PopupLayout。
 *
 * 宿主路径下弹层**常驻挂载**（官方契约：keep composed through exit）：updateTransition
 * 初值等于首帧 targetState，若打开时才挂载（首帧 show=true）开场 transform 会被跳过。
 * 空闲时 glass 组件自己提前 return，宿主无遮罩，不吞触摸。
 */
@Composable
fun GlassPopupPortal(visible: androidx.compose.runtime.MutableState<Boolean>, content: @Composable () -> Unit) {
    val host = LocalGlassPopupHost.current
    if (host == null) {
        PopupLayout(
            visible = visible,
            enableWindowDim = false,
            enableBackHandler = false,
            enterTransition = EnterTransition.None,
            exitTransition = ExitTransition.None,
            content = content,
        )
        return
    }
    val entry = remember { GlassPopupEntry() }
    val latestContent by rememberUpdatedState(content)
    SideEffect { entry.content = { latestContent() } }
    // Mirror the fallback branch: only publish the entry while the caller reports it mounted.
    // The caller keeps `visible` true for [GlassPopupExitKeepAliveMs] after the popup closes, so
    // the official exit motion still runs; once it settles the entry is withdrawn and the popup
    // stops being composed instead of lingering for the lifetime of the page.
    val mounted = visible.value
    DisposableEffect(entry, mounted) {
        if (mounted) host.entries.add(entry)
        onDispose { host.entries.remove(entry) }
    }
}
