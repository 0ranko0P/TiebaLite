package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.common.theme.compose.onSecondaryClick
import com.huanchengfly.tieba.post.ui.miuix.GlassPopupExitKeepAliveMs
import com.huanchengfly.tieba.post.ui.miuix.GlassPopupPortal
import com.huanchengfly.tieba.post.ui.miuix.GlassTopBarScrollIcon
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.Options
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterIsInstance
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassDropdownPopup
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * One row of a glass popup menu, collected from the [MenuScope] DSL.
 *
 * The official dropdown ([GlassDropdownPopup]) renders rows through
 * [GlassPopupItem], whose icon slot is an [ImageVector] — so the collector stores it directly
 * instead of miuix's composable-lambda icon slot.
 */
internal data class GlassMenuEntry(
    val text: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val selected: Boolean = false,
)

/**
 * Builder behind the historical Material-style menu DSL. [ClickMenu]/[LongClickMenu] call
 * [menuContent] once per composition to collect [GlassMenuEntry]s; nothing is rendered here.
 *
 * Because the collection runs in the trigger's own composition, page state read inside
 * [menuContent] (a `picked` value, a visibility condition) subscribes that composition — entries
 * rebuild whenever it changes, exactly like the old row-composing DSL did.
 */
class MenuScope internal constructor(
    private val entries: MutableList<GlassMenuEntry>,
    private val hapticFeedback: HapticFeedback,
    private val onDismiss: () -> Unit,
) {
    fun dismiss() {
        onDismiss()
    }

    private fun add(entry: GlassMenuEntry) {
        entries += entry.copy(onClick = {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
            entry.onClick()
        })
    }

    @Composable
    fun TextMenuItem(modifier: Modifier = Modifier, @StringRes text: Int, onClick: () -> Unit) =
        TextMenuItem(modifier, stringResource(id = text), onClick)

    /** Simple text menu item, auto closes the menu after the onClick event is triggered. */
    @Composable
    fun TextMenuItem(modifier: Modifier = Modifier, text: String, onClick: () -> Unit) {
        add(GlassMenuEntry(text = text, onClick = { onClick(); dismiss() }))
    }

    /** Text menu item with a leading icon, auto closes the menu after the onClick event. */
    @Composable
    fun TextIconMenuItem(
        modifier: Modifier = Modifier,
        text: String,
        icon: ImageVector,
        enabled: Boolean = true,
        onClick: () -> Unit
    ) {
        add(
            GlassMenuEntry(
                text = text,
                icon = icon,
                enabled = enabled,
                onClick = { onClick(); dismiss() },
            )
        )
    }

    @Composable
    fun ListPickerMenuItem(
        text: String,
        modifier: Modifier = Modifier,
        picked: Boolean,
        pickedIndicator: @Composable (() -> Unit)? = null,
        onClick: () -> Unit
    ) {
        add(
            GlassMenuEntry(
                text = text,
                selected = picked,
                // 官方 GlassPopupItem 的选中行自带勾选图标，pickedIndicator 不再需要。
                onClick = {
                    if (!picked) {
                        onClick()
                    }
                    dismiss()
                },
            )
        )
    }

    @Composable
    fun ListPickerMenuItem(
        @StringRes textRes: Int,
        modifier: Modifier = Modifier,
        picked: Boolean,
        pickedIndicator: @Composable (() -> Unit)? = null,
        onClick: () -> Unit
    ) = ListPickerMenuItem(
        text = stringResource(textRes),
        modifier = modifier,
        picked = picked,
        pickedIndicator = pickedIndicator,
        onClick = onClick,
    )

    @Composable
    fun <Option> ListPickerMenuItems(
        items: Options<Option>,
        picked: Option,
        onItemPicked: (item: Option) -> Unit,
        pickedIndicator: @Composable () -> Unit = {
            Icon(
                imageVector = AppIcons.Ok,
                contentDescription = stringResource(id = R.string.desc_checked),
            )
        }
    ) {
        items.forEach { (option, title) ->
            ListPickerMenuItem(
                textRes = title,
                picked = option == picked,
                onClick = {
                    onItemPicked(option)
                },
                pickedIndicator = pickedIndicator.takeIf { option == picked }
            )
        }
    }
}

/** Collects the DSL into entries; see [MenuScope]. Runs on every recomposition by design. */
@Composable
private fun rememberMenuEntries(
    menuContent: @Composable MenuScope.() -> Unit,
    hapticFeedback: androidx.compose.ui.hapticfeedback.HapticFeedback,
    onDismiss: () -> Unit,
): List<GlassMenuEntry> {
    val entries = mutableListOf<GlassMenuEntry>()
    MenuScope(entries, hapticFeedback, onDismiss).menuContent()
    return entries
}

/** Renders collected entries as official glass popup rows. */
@Composable
private fun GlassMenuEntries(entries: List<GlassMenuEntry>) {
    entries.forEach { entry ->
        GlassPopupItem(
            text = entry.text,
            icon = entry.icon,
            enabled = entry.enabled,
            selected = entry.selected,
            onClick = entry.onClick,
        )
    }
}

/**
 * HyperOS glass dropdown ([GlassDropdownPopup] panel with official [GlassPopupItem] rows,
 * hosted in the Scaffold popup layer).
 *
 * The Material-style public API ([MenuScope], [ClickMenu], [LongClickMenu]) is preserved so page
 * call sites stay unchanged. Per the official dropdown spec the whole panel — surface and rows —
 * is gated by GlassMotion.ARC_VISIBLE_FRACTION and appears together after ~30ms; the trigger is a
 * [glassPopupAnchor] anchor and is hidden while the panel is open.
 *
 * The panel samples [LocalLiquidGlassPopupBackdrop]; when the device cannot render shader-backed
 * blur the official surface falls back to its opaque fill while keeping stroke and shadow, so
 * there is no app-side flat variant any more.
 */
/**
 * App-owned FAB menu built on the official glass trigger and dropdown lifecycle.
 *
 * The popup stays composed while it closes so `GlassIconDropdownMenu` can finish its transform.
 * A single [DropdownEntry] keeps the flat action list free of group dividers. Item callbacks are
 * wrapped here to collapse first and run the action second.
 */
/** Vertical travel a floating action button moves through while hiding (and back on show). */
private val FloatingActionButtonHideTravel = 24.dp

@Composable
fun GlassFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<DropdownItem>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    contentDescription: String? = null,
    backdrop: Backdrop? = LocalLiquidGlassPopupBackdrop.current,
) {
    val anchor = rememberGlassPopupAnchor()
    val menuVisuals = GlassPopupDefaults.visuals()
    val show = expanded && visible
    // Official popup motion: this menu's trigger and its panel belong to the same open/close
    // gesture, so both run on GlassMotion.popupMorph() instead of bespoke springs.
    val visibility by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = GlassMotion.popupMorph(),
        label = "glassFabVisibility",
    )
    val checkedProgress by animateFloatAsState(
        targetValue = if (show) 1f else 0f,
        animationSpec = GlassMotion.popupMorph(),
        label = "glassFabToggleProgress",
    )
    val toggleIcon: @Composable () -> Unit = {
        Icon(
            imageVector = AppIcons.Add,
            contentDescription = contentDescription,
            // Official FAB content colour: the button surface is primary-tinted glass.
            tint = MiuixTheme.colorScheme.onPrimary,
            modifier = Modifier.graphicsLayer {
                rotationZ = checkedProgress * 45f
                scaleX = lerp(1f, 1.25f, checkedProgress)
                scaleY = scaleX
            },
        )
    }

    BackHandler(enabled = show) { onExpandedChange(false) }
    LaunchedEffect(visible) {
        if (!visible) onExpandedChange(false)
    }

    // Keep the host entry through the official exit transform; an always-mounted popup would
    // otherwise leave its full-screen touch surface behind after the first dismissal.
    val mounted = remember { mutableStateOf(false) }
    LaunchedEffect(show) {
        if (show) {
            mounted.value = true
        } else {
            delay(GlassPopupExitKeepAliveMs)
            mounted.value = false
        }
    }

    GlassFloatingActionButton(
        onClick = { if (visible) onExpandedChange(!expanded) },
        modifier = modifier
            // One hide/show effect for every floating action button in the app: fade out while
            // dropping slightly, then rise back. Never slides sideways out of the screen edge.
            .graphicsLayer {
                alpha = visibility
                translationY = (1f - visibility) * FloatingActionButtonHideTravel.toPx()
            }
            .glassPopupAnchor(
                anchor = anchor,
                cornerRadius = GlassFloatingActionButtonDefaults.Size / 2,
                floating = true,
            ),
        backdrop = backdrop,
        // Official GlassFloatingActionButton defaults: primary-tinted glass material
        // (`GlassFloatingActionButtonDefaults.material()/fill()/stroke()`). The popup's own
        // surface visuals stay on the panel only, so the button keeps the theme accent colour.
    ) {
        toggleIcon()
    }

    GlassPopupPortal(visible = mounted) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlassIconDropdownMenu(
                show = show,
                onDismissRequest = { onExpandedChange(false) },
                anchor = anchor,
                anchorContent = {
                    // Only GlassIconButton publishes `anchor.surface`; GlassFloatingActionButton does
                    // not. GlassTransformPopup therefore never draws the anchor material here
                    // (drawAnchorSurface == false) and hides the real button while the menu is
                    // open — so this endpoint copy must be the same button, official defaults and
                    // all, keeping the accent colour continuous through open and close.
                    GlassFloatingActionButton(
                        onClick = {},
                        backdrop = backdrop,
                    ) {
                        toggleIcon()
                    }
                },
                entries = listOf(
                    DropdownEntry(
                        items = items.map { item ->
                            item.copy(
                                onClick = {
                                    onExpandedChange(false)
                                    item.onClick?.invoke()
                                },
                            )
                        },
                    )
                ),
                backdrop = backdrop,
                visuals = menuVisuals,
                collapseOnSelection = false,
            )
        }
    }
}

/**
 * HyperOS style sort picker trigger: a glass icon button that opens the official
 * [GlassIconDropdownMenu] — the trigger's own glass surface morphs into the panel
 * ([GlassTransformPopup] collapsed endpoint), exactly like the miuix example's top-bar menus.
 *
 * Shared by the pages whose list can be sorted (forum thread list, search thread results).
 *
 * @param sortTypes available sort types with their label resources.
 * @param currentSortType the currently picked sort type.
 * @param onSortTypeChanged called with the newly picked sort type.
 * @param modifier the [Modifier] applied to the trigger icon.
 * @param enabled whether the trigger reacts to input; a disabled trigger is dimmed.
 */
@Composable
fun SortMenuButton(
    sortTypes: Options<Int>,
    currentSortType: () -> Int,
    onSortTypeChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glassBackdrop: Backdrop? = null,
    isContentScrolled: (() -> Boolean)? = null,
) {
    // 页面侧与菜单侧共用同一个 tint：菜单收起端点复制触发图标的那一帧没有明暗跳变。
    val tint = if (enabled) {
        MiuixTheme.colorScheme.onSurface
    } else {
        MiuixTheme.colorScheme.disabledOnSecondaryVariant
    }
    var show by rememberSaveable { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val popupBackdrop = LocalLiquidGlassPopupBackdrop.current
    val hapticFeedback = LocalHapticFeedback.current

    // 官方 GlassIconDropdownMenu 契约：选择由调用方持有（entry 更新会同步到已打开的面板）。
    // 一个 DropdownEntry = 一个视觉组，组间才插 divider——扁平菜单必须单条 entry 装
    // 全部 item；之前每项一条 entry，两项之间被撑出一条 divider 和 ~80dp 空隙。
    val entries = listOf(
        DropdownEntry(
            enabled = enabled,
            items = sortTypes.map { (option, title) ->
                DropdownItem(
                    text = stringResource(id = title),
                    selected = option == currentSortType(),
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                        if (option != currentSortType()) onSortTypeChanged(option)
                        show = false
                    },
                )
            },
        )
    )

    // 官方规范：顶栏胶囊滚动浮现（isContentScrolled 驱动 materialProgress），触发器保持
    // GlassTopBarScrollIcon。glassPopupAnchor 挂玻璃按钮本体（anchor.surface 发布端点材质），
    // 图标经 glassPopupAnchorContent 标记为过渡拷贝内容。
    GlassTopBarScrollIcon(
        onClick = { if (enabled) show = true },
        isContentScrolled = isContentScrolled ?: LocalTopBarScrolled.current,
        backdrop = glassBackdrop ?: LocalLiquidGlassBackdrop.current,
        modifier = modifier.glassPopupAnchor(
            anchor = anchor,
            cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
            floating = true,
        ),
    ) {
        Icon(
            imageVector = AppIcons.Sort,
            contentDescription = stringResource(id = R.string.title_sort_type),
            tint = tint,
            modifier = Modifier.glassPopupAnchorContent(anchor),
        )
    }

    // 宿主挂载播完 glass 收起动画后必须复位，否则弹层永久驻留吞掉页面触摸。
    val mounted = remember { mutableStateOf(false) }
    LaunchedEffect(show) {
        if (show) {
            mounted.value = true
        } else {
            delay(GlassPopupExitKeepAliveMs)
            mounted.value = false
        }
    }
    GlassPopupPortal(visible = mounted) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlassIconDropdownMenu(
                show = show,
                onDismissRequest = { show = false },
                anchor = anchor,
                anchorContent = {
                    Icon(
                        imageVector = AppIcons.Sort,
                        contentDescription = null,
                        tint = tint,
                    )
                },
                entries = entries,
                backdrop = popupBackdrop,
                // 浮层端点阴影不受顶栏胶囊 alpha 门控（面板层从 1 起步），默认 Regular 会在
                // 无胶囊时闪现一片胶囊状阴影；顶栏按钮自身的官方阴影不在这里重复绘制。
                visuals = GlassPopupDefaults.visuals(shadow = null),
            )
        }
    }
}

@Composable
fun ClickMenu(
    menuContent: @Composable MenuScope.() -> Unit,
    modifier: Modifier = Modifier,
    menuState: MenuState = rememberMenuState(),
    onDismiss: (() -> Unit)? = null,
    enabled: Boolean = true,
    glassBackdrop: Backdrop? = null,
    isContentScrolled: (() -> Boolean)? = null,
    content: @Composable () -> Unit,
) {
    val anchor = rememberGlassPopupAnchor()
    val hapticFeedback = LocalHapticFeedback.current
    val popupBackdrop = LocalLiquidGlassPopupBackdrop.current

    val currentOnDismiss by androidx.compose.runtime.rememberUpdatedState(onDismiss)
    val onDismissRequest: () -> Unit = {
        menuState.dismiss()
        currentOnDismiss?.invoke()
    }

    // 宿主挂载播完 glass 收起动画后必须复位，否则 PopupEntry 的全屏遮罩永久吞掉页面触摸。
    val mounted = remember { mutableStateOf(false) }
    LaunchedEffect(menuState.expanded) {
        if (menuState.expanded) {
            mounted.value = true
        } else {
            delay(GlassPopupExitKeepAliveMs)
            mounted.value = false
        }
    }

    // 官方演示 app 的顶栏菜单用的是 transform 开场：面板**就是**触发按钮长出来的
    // （GlassMotion.transformBounds / transformCenter），而不是在按钮旁边展开。
    // 这里改用 GlassIconDropdownMenu，把 anchor 挂到玻璃按钮本体上，让 anchor.surface
    // 发布端点材质；图标经 glassPopupAnchorContent 标记为过渡拷贝内容。
    val anchorModifier = modifier.glassPopupAnchor(
        anchor = anchor,
        cornerRadius = GlassTopAppBarDefaults.ButtonSize / 2,
        floating = true,
    )
    GlassTopBarScrollIcon(
        onClick = { if (enabled) menuState.show() },
        isContentScrolled = isContentScrolled ?: LocalTopBarScrolled.current,
        backdrop = glassBackdrop ?: LocalLiquidGlassBackdrop.current,
        modifier = anchorModifier,
    ) {
        Box(modifier = Modifier.glassPopupAnchorContent(anchor)) {
            content()
        }
    }

    // DSL 收集成官方 DropdownEntry：扁平菜单必须单条 entry 装全部 item，多组才会插分隔线。
    val menuEntries = rememberMenuEntries(menuContent, hapticFeedback, onDismissRequest)
    val officialEntries = listOf(
        DropdownEntry(
            items = menuEntries.map { entry ->
                DropdownItem(
                    text = entry.text,
                    enabled = entry.enabled,
                    selected = entry.selected,
                    onClick = entry.onClick,
                    icon = entry.icon?.let { vector ->
                        { _: Modifier ->
                            Icon(imageVector = vector, contentDescription = null)
                        }
                    },
                )
            },
        ),
    )

    GlassPopupPortal(visible = mounted) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlassIconDropdownMenu(
                show = menuState.expanded,
                onDismissRequest = onDismissRequest,
                anchor = anchor,
                anchorContent = content,
                entries = officialEntries,
                backdrop = popupBackdrop,
                // 浮层端点阴影不受顶栏胶囊 alpha 门控（面板层从 1 起步），默认 Regular 会在
                // 无胶囊时闪现一片胶囊状阴影；顶栏按钮自身的官方阴影不在这里重复绘制。
                visuals = GlassPopupDefaults.visuals(shadow = null),
            )
        }
    }
}

@Composable
fun LongClickMenu(
    menuContent: @Composable MenuScope.() -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    menuState: MenuState = rememberMenuState(),
    onClick: (() -> Unit)? = null,
    shape: Shape? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    indication: androidx.compose.foundation.Indication? = androidx.compose.foundation.LocalIndication.current,
    content: @Composable () -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val popupBackdrop = LocalLiquidGlassPopupBackdrop.current

    LaunchedEffect(interactionSource) {
        interactionSource.interactions
            .filterIsInstance<PressInteraction.Press>()
            .collect {
                menuState.offset = it.pressPosition
            }
    }

    val onDismissRequest = remember(menuState) {
        { menuState.dismiss() }
    }

    // 触发区在根坐标系里的矩形：长按菜单跟随手指落点，把「触发区的矩形」与「按下的局部坐标」
    // 合成一个点锚，面板从手指处按官方 placeGlassPopup 规则展开。
    var triggerBounds by remember { mutableStateOf(Rect.Zero) }
    val pressAnchor = remember(triggerBounds, menuState.offset) {
        val press = menuState.offset
        if (press == Offset.Zero) {
            triggerBounds
        } else {
            val x = triggerBounds.left + press.x
            val y = triggerBounds.top + press.y
            Rect(x, y, x, y)
        }
    }

    val mounted = remember { mutableStateOf(false) }
    LaunchedEffect(menuState.expanded) {
        if (menuState.expanded) {
            mounted.value = true
        } else {
            delay(GlassPopupExitKeepAliveMs)
            mounted.value = false
        }
    }

    Box(
        modifier = modifier
            .onNotNull(shape) { clip(shape = it) }
            .onGloballyPositioned { triggerBounds = it.boundsInWindow() }
            // Mouse users get the same context menu on right-click; the menu anchors to the
            // pointer, matching the long-press path.
            .onSecondaryClick(enabled = enabled) { position ->
                menuState.offset = position
                menuState.show()
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = indication,
                enabled = enabled,
                onLongClick = menuState::show,
                onClick = onClick ?: {}
            )
    ) {
        content()
    }

    GlassPopupPortal(visible = mounted) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlassDropdownPopup(
                show = menuState.expanded,
                onDismissRequest = onDismissRequest,
                anchorBounds = pressAnchor,
                backdrop = popupBackdrop,
                sizing = GlassPopupSizing(),
            ) {
                GlassMenuEntries(
                    rememberMenuEntries(menuContent, hapticFeedback, onDismissRequest)
                )
            }
        }
    }
}

@Composable
fun rememberMenuState(): MenuState {
    return rememberSaveable(
        saver = MenuState.Saver,
        init = { MenuState() }
    )
}

/** The State object of the popup menu */
@Stable
class MenuState internal constructor() {

    private var _expanded by mutableStateOf(false)
    /** Whether the menu is expanded */
    val expanded: Boolean
        get() = _expanded

    // 按下位置（触发器本地坐标）。LongClickMenu 用它把面板锚到手指落点；点击类菜单不用它
    //（官方 transform 以触发控件本身为收起端点）。
    private var _offset by mutableStateOf(Offset.Zero)
    var offset: Offset
        get() = _offset
        set(value) {
            if (value != _offset) {
                _offset = value
            }
        }

    fun toggle() {
        _expanded = !expanded
    }

    fun show() {
        _expanded = true
    }

    fun dismiss() {
        _expanded = false
    }

    companion object {
        val Saver: Saver<MenuState, *> = listSaver(
            save = {
                listOf<Any>(
                    it.expanded,
                    it.offset.packedValue
                )
            },
            restore = {
                MenuState().apply {
                    _expanded = it[0] as Boolean
                    offset = Offset(it[1] as Long)
                }
            }
        )
    }
}
