package com.huanchengfly.tieba.post.ui.widgets.compose.preference

import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.layout.size
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NumberPicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.repository.user.Settings
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.HmTime
import kotlinx.coroutines.Dispatchers
import kotlin.reflect.KFunction
import kotlin.reflect.KProperty1
import kotlin.reflect.full.instanceParameter
import kotlin.reflect.full.memberFunctions
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 宿主页面顶栏的滚动行为，由 [com.huanchengfly.tieba.post.ui.page.settings.SettingsScaffold]
 * 提供。列表用它回填 `overscrollOffset`——官方 `pageScrollModifiers` 同一接线：滑动超出边界时
 * 内容弹簧位移，顶栏玻璃随回弹浮现。没有宿主（欢迎页等）时为 null，列表仍保留回弹手感。
 */
val LocalPrefsScrollBehavior = staticCompositionLocalOf<ScrollBehavior?> { null }

interface SegmentedPrefsScope{

    /**
     * Adds a custom preference to the [SegmentedPrefsScreen].
     *
     * The [position] tells the row how to round its corners so that consecutive rows of one group
     * read as a single continuous card; pass it to [SegmentedPreference].
     */
    fun customPreference(
        key: Any? = null,
        content: @Composable LazyItemScope.(position: PreferenceGroupPosition) -> Unit
    )

    /**
     * Adds a clickable preference to the [SegmentedPrefsScreen].
     *
     * @param onClick The action to perform when this preference is clicked.
     * @param title text which describes this preference.
     * @param summary used to give some more information about what this preference is for.
     * @param icon optional composable representing the preference's icon.
     * @param trailingContent the trailing content of this list item, such as a checkbox, switch, or
     *   icon.
     * @param enabled whether this preference is enabled.
     */
    fun preference(
        onClick: () -> Unit = {},
        title: @Composable () -> Unit,
        summary: @Composable (() -> Unit)? = null,
        icon: @Composable (() -> Unit)? = null,
        trailingContent: @Composable (() -> Unit)? = null,
        enabled: Boolean = true,
    )

    fun preference(
        onClick: () -> Unit = {},
        title: String,
        summary: String? = null,
        icon: ImageVector? = null,
        trailingIcon: ImageVector? = null,
        enabled: Boolean = true,
    )

    /**
     * Adds a list preference to the [SegmentedPrefsScreen].
     *
     * This preference will show a list of entries in a DropDownMenu where a single entry can be
     * selected at one time.
     *
     * @param value current selected option of this preference.
     * @param onValueChange Callback to be invoked when user selected new option in [options]
     * @param options all available option with its string description.
     * @param title text which describes this preference.
     * @param summary used to give some more information about what this preference is for
     * @param useSelectedAsSummary set true to use the current selected option description as [summary]
     * @param optionsIconSupplier leading icon to be drawn at the beginning of option menu item.
     * @param leadingIcon leading icon to be drawn at the beginning of the preference,
     *   typically [Icon].
     */
    fun <T> listPref(
        value: T,
        onValueChange: (T) -> Unit,
        options: StringLabelOptions<T>,
        title: String,
        summary: String? = null,
        useSelectedAsSummary: Boolean = summary == null,
        optionsIconSupplier: (@Composable (T) -> Unit)? = null,
        leadingIcon: ImageVector? = null,
    )

    /**
     * Adds a time preference to the [SegmentedPrefsScreen].
     *
     * This preference will show a picker that allows the user to select time.
     *
     * @param time the initial time for the time picker
     * @param onTimeChange called when user picked new time.
     * @param title text which describes this preference.
     * @param summary Used to give some more information about what this preference is for
     * @param dialogTitle optional title of the time picker dialog.
     * @param enabled controls the enabled state of this pref. When `false`, this component will
     *   not respond to user input, and it will appear visually disabled.
     *
     * @see [top.yukonga.miuix.kmp.basic.NumberPicker]
     */
    fun timePreference(
        time: HmTime,
        onTimeChange: (HmTime) -> Unit,
        title: @Composable () -> Unit,
        summary: @Composable (() -> Unit)? = null,
        @StringRes dialogTitle: Int? = null,
        leadingIcon: ImageVector? = null,
        enabled: Boolean = true,
    )

    /**
     * Adds grouped preferences to the [SegmentedPrefsScreen].
     *
     * The group is rendered as a Miuix [SmallTitle] section label followed by the rows, which
     * together read as one continuous card.
     *
     * @param title group title.
     * @param titleVerticalPadding kept for call-site compatibility; the section label now uses the
     *   [SmallTitle] padding so it matches the rest of the HyperOS settings surface.
     * @param verticalPadding vertical padding to be applied on this group.
     * @param content a block which describes the child preferences.
     */
    fun group(
        @StringRes title: Int? = null,
        titleVerticalPadding: Dp = 16.dp,
        verticalPadding: Dp = Dp.Hairline,
        content: SegmentedPrefsScope.() -> Unit
    )
}

interface SettingsSegmentedPrefsScope<T>: SegmentedPrefsScope {

    val currentPreference: T

    /**
     * Adds a toggleable preference to the [SegmentedPrefsScreen].
     *
     * @param property class property of settings [T].
     * @param title preference title.
     * @param summary used to give some more information about what this preference is for
     * @param leadingIcon an optional composable representing the item's icon.
     * @param enabled controls the enabled state of this pref. When `false`, this component will
     *   not respond to user input, and it will appear visually disabled.
     */
    fun toggleablePreference(
        property: KProperty1<T, Boolean>,
        title: Int,
        summary: Int? = null,
        leadingIcon: ImageVector? = null,
        enabled: Boolean = true,
        onCheckedChange: ((Boolean) -> Unit)? = null,
    )

    /**
     * Adds a list preference to the [SegmentedPrefsScreen].
     *
     * This preference will show a list of entries in a Dialog where a single entry can be
     * selected at one time.
     *
     * @param property class property of settings [T].
     * @param title text which describes this preference.
     * @param options all available options of this preference with description.
     * @param optionsIconSupplier leading icon to be drawn at the beginning of option menu item.
     * @param summary used to give some more information about what this preference is for
     * @param useSelectedAsSummary set true to use the current selected option description as [summary]
     * @param leadingIcon optional leading icon to be drawn at the beginning of the preference.
     * @param enabled controls the enabled state of this list pref. When `false`, this component will
     *   not respond to user input, and it will appear visually disabled.
     * @param onValueChanged callback to be invoked when user selected new option in [options]
     */
    fun <K> listPref(
        property: KProperty1<T, K>,
        @StringRes title: Int,
        options: Options<K>,
        optionsIconSupplier: (@Composable (K) -> Unit)? = null,
        @StringRes summary: Int? = null,
        useSelectedAsSummary: Boolean = summary == null,
        leadingIcon: ImageVector? = null,
        enabled: Boolean = true,
        onValueChanged: ((K) -> Unit)? = null,
    )
}

private sealed interface ItemType {

    data object Custom: ItemType

    data object Clickable : ItemType

    data object Toggleable: ItemType

    data object GroupHeader: ItemType

    data object GroupEnd: ItemType
}

private open class SegmentedPrefsScopeImpl(
    lazyListScope: LazyListScope,
    /** Null keeps the standard opaque Miuix row color outside the welcome flow. */
    protected val rowContainerColor: Color? = null,
    protected val rowContainerBorderColor: Color? = null,
): SegmentedPrefsScope, LazyListScope by lazyListScope {

    /** For group position tracking, see [rowPosition] */
    protected val itemTypes: MutableList<ItemType> = mutableListOf()

    val itemsCount: Int
        get() = itemTypes.size

    protected inline fun prefsItem(
        key: Any? = null,
        contentType: ItemType,
        crossinline content: @Composable LazyItemScope.(position: PreferenceGroupPosition) -> Unit
    ) {
        val index = itemsCount
        item(key, contentType) {
            content(this@SegmentedPrefsScopeImpl.rowPosition(index))
        }
        itemTypes.add(contentType)
    }

    override fun customPreference(
        key: Any?,
        content: @Composable LazyItemScope.(position: PreferenceGroupPosition) -> Unit
    ) {
        prefsItem(key, contentType = ItemType.Custom, content)
    }

    override fun preference(
        onClick: () -> Unit,
        title: @Composable () -> Unit,
        summary: @Composable (() -> Unit)?,
        icon: @Composable (() -> Unit)?,
        trailingContent: @Composable (() -> Unit)?,
        enabled: Boolean
    ) {
        prefsItem(contentType = ItemType.Clickable) { position ->
            SegmentedPreference(
                title = title,
                position = position,
                leadingIcon = icon,
                trailingContent = trailingContent,
                summary = summary,
                enabled = enabled,
                containerColor = this@SegmentedPrefsScopeImpl.rowContainerColor
                    ?: MiuixTheme.colorScheme.surfaceContainer,
                containerBorderColor = this@SegmentedPrefsScopeImpl.rowContainerBorderColor,
                onClick = onClick,
            )
        }
    }

    override fun preference(
        onClick: () -> Unit,
        title: String,
        summary: String?,
        icon: ImageVector?,
        trailingIcon: ImageVector?,
        enabled: Boolean,
    ) {
        preference(
            onClick = onClick,
            title = { MiuixText(text = title) },
            summary = summary?.let { { MiuixText(text = it) } },
            icon = icon?.let { imageVector ->
                { Icon(imageVector, contentDescription = null) }
            },
            trailingContent = trailingIcon?.let { imageVector ->
                {
                    // HyperOS 行尾箭头约定（同上游 ArrowPreference）：小尺寸 + 灰色，
                    // 与下拉值文本同色，禁用行随行组件一起去饱和。
                    Icon(
                        imageVector = imageVector,
                        contentDescription = null,
                        tint = if (enabled) {
                            MiuixTheme.colorScheme.onSurfaceVariantActions
                        } else {
                            MiuixTheme.colorScheme.disabledOnSecondaryVariant
                        },
                        modifier = Modifier.size(16.dp),
                    )
                }
            },
            enabled = enabled,
        )
    }

    override fun <T> listPref(
        value: T,
        onValueChange: (T) -> Unit,
        options: StringLabelOptions<T>,
        title: String,
        summary: String?,
        useSelectedAsSummary: Boolean,
        optionsIconSupplier: (@Composable (T) -> Unit)?,
        leadingIcon: ImageVector?,
    ) {
        prefsItem(key = title, contentType = ItemType.Clickable) { position ->
            SegmentedListPreference(
                value = value,
                title = title,
                summary = summary,
                options = options,
                optionsIconSupplier = optionsIconSupplier,
                useSelectedAsSummary = useSelectedAsSummary,
                leadingIcon = leadingIcon,
                position = position,
                containerColor = this@SegmentedPrefsScopeImpl.rowContainerColor
                    ?: MiuixTheme.colorScheme.surfaceContainer,
                containerBorderColor = this@SegmentedPrefsScopeImpl.rowContainerBorderColor,
                onValueChange = onValueChange
            )
        }
    }

    override fun timePreference(
        time: HmTime,
        onTimeChange: (HmTime) -> Unit,
        title: @Composable (() -> Unit),
        summary: @Composable (() -> Unit)?,
        @StringRes dialogTitle: Int?,
        leadingIcon: ImageVector?,
        enabled: Boolean
    ) {
        prefsItem(contentType = ItemType.Clickable) { position ->
            val dialogState = rememberDialogState()

            SegmentedPreference(
                title = title,
                position = position,
                leadingIcon = leadingIcon?.let { { Icon(imageVector = it, contentDescription = null) } },
                summary = summary,
                enabled = enabled,
                containerColor = this@SegmentedPrefsScopeImpl.rowContainerColor
                    ?: MiuixTheme.colorScheme.surfaceContainer,
                containerBorderColor = this@SegmentedPrefsScopeImpl.rowContainerBorderColor,
                onClick = dialogState::show
            )

            GlassDialog(
                show = dialogState.show,
                onDismissRequest = { dialogState.show = false },
                backdrop = LocalLiquidGlassPopupBackdrop.current,
                title = dialogTitle?.let { stringResource(id = it) },
            ) {
                var selectedHour by remember(dialogState.show, time) {
                    mutableIntStateOf(time.hourOfDay)
                }
                var selectedMinute by remember(dialogState.show, time) {
                    mutableIntStateOf(time.minute)
                }
                val onConfirm = {
                    val newTime = HmTime(hourOfDay = selectedHour, minute = selectedMinute)
                    if (newTime != time) {
                        onTimeChange(newTime)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NumberPicker(
                        value = selectedHour,
                        onValueChange = { selectedHour = it },
                        range = 0..23,
                        label = { it.toString().padStart(2, '0') },
                        wrapAround = true,
                        modifier = Modifier.weight(1f),
                    )
                    MiuixText(
                        text = ":",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    NumberPicker(
                        value = selectedMinute,
                        onValueChange = { selectedMinute = it },
                        range = 0..59,
                        label = { it.toString().padStart(2, '0') },
                        wrapAround = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassDialogButton(
                        onClick = { dialogState.show = false },
                        modifier = Modifier.weight(1f),
                    ) {
                        MiuixText(
                            text = stringResource(id = R.string.button_cancel),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                    GlassDialogButton(
                        onClick = {
                            onConfirm()
                            dialogState.show = false
                        },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary,
                    ) {
                        MiuixText(
                            text = stringResource(id = R.string.button_sure),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                }
            }
        }
    }

    override fun group(
        @StringRes title: Int?,
        titleVerticalPadding: Dp,
        verticalPadding: Dp,
        content: SegmentedPrefsScope.() -> Unit
    ) {
        val sectionSpacing: Dp = if (verticalPadding > Dp.Hairline) verticalPadding else GroupSpacing
        itemTypes.add(ItemType.GroupHeader)
        if (title == null && verticalPadding > Dp.Hairline) {
            item(contentType = ItemType.GroupHeader) {
                Spacer(modifier = Modifier.height(verticalPadding))
            }
        }
        if (title != null) {
            item(key = title, contentType = ItemType.GroupHeader) {
                SmallTitle(
                    text = stringResource(title),
                    modifier = Modifier.onCase(verticalPadding > Dp.Hairline) {
                        padding(top = verticalPadding)
                    },
                )
            }
        }
        content()
        itemTypes.add(ItemType.GroupEnd)
        // Always separate groups so consecutive group cards do not butt together
        item(contentType = ItemType.GroupEnd) {
            Spacer(modifier = Modifier.height(sectionSpacing))
        }
    }

    @Stable
    @Composable
    protected fun rowPosition(index: Int): PreferenceGroupPosition {
        val count = itemTypes.size
        val isFirstItem = index == 0 ||
                itemTypes.getOrNull(index - 1)?.let { it is ItemType.GroupHeader || it is ItemType.GroupEnd } == true

        val isLastItem = index + 1 == count ||
                itemTypes.getOrNull(index + 1)?.let { it is ItemType.GroupHeader || it is ItemType.GroupEnd } == true

        return when {
            isFirstItem && isLastItem -> PreferenceGroupPosition.Single

            isFirstItem -> PreferenceGroupPosition.First

            isLastItem -> PreferenceGroupPosition.Last

            else -> PreferenceGroupPosition.Middle
        }
    }
}

/** Spacing inserted after every group so consecutive group cards stay visually separate. */
private val GroupSpacing = 12.dp

private class SettingsSegmentedPrefsScopeImpl<T>(
    lazyListScope: LazyListScope,
    private val state: State<T>,
    private val saver: SettingsSaver<T>,
    rowContainerColor: Color?,
    rowContainerBorderColor: Color?,
): SettingsSegmentedPrefsScope<T>, SegmentedPrefsScopeImpl(
    lazyListScope = lazyListScope,
    rowContainerColor = rowContainerColor,
    rowContainerBorderColor = rowContainerBorderColor,
) {

    override val currentPreference: T
        get() = state.value

    override fun toggleablePreference(
        property: KProperty1<T, Boolean>,
        title: Int,
        summary: Int?,
        leadingIcon: ImageVector?,
        enabled: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
    ) {
        prefsItem(key = title, contentType = ItemType.Toggleable) { position ->
            val checked = property.get(this@SettingsSegmentedPrefsScopeImpl.currentPreference)
            val interactionSource = remember { MutableInteractionSource() }
            SegmentedPreference(
                title = title,
                onClick = {
                    val newCheckedState = !checked
                    this@SettingsSegmentedPrefsScopeImpl.saver.update(property, newCheckedState)
                    onCheckedChange?.invoke(newCheckedState)
                },
                position = position,
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingContent = {
                    MiuixSwitch(
                        checked = checked,
                        enabled = enabled,
                        onCheckedChange = null,
                    )
                },
                summary = summary,
                containerColor = this@SettingsSegmentedPrefsScopeImpl.rowContainerColor
                    ?: MiuixTheme.colorScheme.surfaceContainer,
                containerBorderColor = this@SettingsSegmentedPrefsScopeImpl.rowContainerBorderColor,
                interactionSource = interactionSource,
            )
        }
    }

    override fun <K> listPref(
        property: KProperty1<T, K>,
        @StringRes title: Int,
        options: Options<K>,
        optionsIconSupplier: (@Composable (K) -> Unit)?,
        @StringRes summary: Int?,
        useSelectedAsSummary: Boolean,
        leadingIcon: ImageVector?,
        enabled: Boolean,
        onValueChanged: ((K) -> Unit)?,
    ) {
        prefsItem(key = title, contentType = ItemType.Clickable) { position ->
            val context = LocalContext.current
            val stringOptions: StringLabelOptions<K> = remember(options) {
                options.mapValues { (_, optionSummary: Int) -> context.getString(optionSummary) }
            }

            SegmentedListPreference(
                value = property.get(this@SettingsSegmentedPrefsScopeImpl.currentPreference),
                title = context.getString(title),
                summary = summary?.let { context.getString(it) },
                options = stringOptions,
                optionsIconSupplier = optionsIconSupplier,
                useSelectedAsSummary = useSelectedAsSummary,
                leadingIcon = leadingIcon,
                position = position,
                enabled = enabled,
                containerColor = this@SettingsSegmentedPrefsScopeImpl.rowContainerColor
                    ?: MiuixTheme.colorScheme.surfaceContainer,
                containerBorderColor = this@SettingsSegmentedPrefsScopeImpl.rowContainerBorderColor,
                onValueChange = { newOption ->
                    this@SettingsSegmentedPrefsScopeImpl.saver.update(property, newOption)
                    onValueChanged?.invoke(newOption)
                },
            )
        }
    }
}

fun SegmentedPrefsScope.preference(
    onClick: () -> Unit,
    @StringRes title: Int,
    @StringRes summary: Int? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
) =
    preference(
        onClick = onClick,
        title = { MiuixText(text = stringResource(id = title)) },
        summary = summary?.let {
            { MiuixText(text = stringResource(id = it)) }
        },
        icon = leadingIcon?.let { imageVector ->
            { Icon(imageVector, contentDescription = null) }
        },
        trailingContent = trailingIcon?.let { imageVector ->
            {
                // HyperOS 行尾箭头约定（同上游 ArrowPreference）：小尺寸 + 灰色。
                Icon(
                    imageVector = imageVector,
                    contentDescription = null,
                    tint = if (enabled) {
                        MiuixTheme.colorScheme.onSurfaceVariantActions
                    } else {
                        MiuixTheme.colorScheme.disabledOnSecondaryVariant
                    },
                    modifier = Modifier.size(16.dp),
                )
            }
        },
        enabled = enabled,
    )

fun <T> SettingsSegmentedPrefsScope<T>.toggleablePreference(
    property: KProperty1<T, Boolean>,
    title: Int,
    summaryOn: Int,
    summaryOff: Int,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
) =
    toggleablePreference(
        property = property,
        title = title,
        summary = if (property.get(currentPreference)) summaryOn else summaryOff,
        leadingIcon = leadingIcon,
        enabled = enabled,
    )

@Composable
fun <T> SegmentedPrefsScreen(
    modifier: Modifier = Modifier,
    settings: Settings<T>,
    initialValue: T,
    contentPadding: PaddingValues = PaddingValues.Zero,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(0.dp),
    /** Optional screen-local override; null preserves every existing caller's opaque cards. */
    containerColor: Color? = null,
    containerBorderColor: Color? = null,
    /** Welcome cards are fixed above the action bar and do not need drag scrolling. */
    scrollEnabled: Boolean = true,
    content: SettingsSegmentedPrefsScope<T>.() -> Unit
) {
    val latestContent by rememberUpdatedState(content)

    val settingsSaver = remember { SettingsSaver(initialValue, settings) }
    val settingsState = settings.collectAsStateWithLifecycle(
        initialValue = initialValue,
        minActiveState = Lifecycle.State.CREATED,
        context = Dispatchers.IO
    )
    val scrollBehavior = LocalPrefsScrollBehavior.current
    val onOffsetChanged: (Float) -> Unit = remember(scrollBehavior) {
        { offset -> scrollBehavior?.state?.overscrollOffset = offset }
    }

    Container {
        LazyColumn(
            modifier = modifier
                // 官方 pageScrollModifiers 顺序：overScroll 外、nestedScroll 内。
                // 行为挂在祖先容器上时，顶部下拉会先被回弹消费——顶栏收不回去、模糊闪没。
                .then(
                    if (scrollEnabled) {
                        Modifier.overScrollVertical(onOffsetChanged = onOffsetChanged)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (scrollEnabled && scrollBehavior != null) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    }
                ),
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            userScrollEnabled = scrollEnabled,
        ) {
            val scope = SettingsSegmentedPrefsScopeImpl(
                lazyListScope = this,
                state = settingsState,
                saver = settingsSaver,
                rowContainerColor = containerColor,
                rowContainerBorderColor = containerBorderColor,
            )
            scope.latestContent()
        }
    }
}

@Composable
fun SegmentedTextPrefsScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues.Zero,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(0.dp),
    content: SegmentedPrefsScope.() -> Unit
) {
    val latestContent by rememberUpdatedState(content)

    // 与 settings 变体同规范：列表超出边界时弹簧位移，并把位移回填给宿主顶栏。
    val scrollBehavior = LocalPrefsScrollBehavior.current
    val onOffsetChanged: (Float) -> Unit = remember(scrollBehavior) {
        { offset -> scrollBehavior?.state?.overscrollOffset = offset }
    }

    Container {
        LazyColumn(
            modifier = modifier
                // 官方 pageScrollModifiers 顺序：overScroll 外、nestedScroll 内。
                // 行为挂在祖先容器上时，顶部下拉会先被回弹消费——顶栏收不回去、模糊闪没。
                .overScrollVertical(onOffsetChanged = onOffsetChanged)
                .then(
                    if (scrollBehavior != null) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    }
                ),
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
        ) {
            SegmentedPrefsScopeImpl(lazyListScope = this).latestContent()
        }
    }
}

private class SettingsSaver<T>(
    initialValue: T,
    private val save: (transform: (old: T) -> T) -> Unit,
) {

    private val copyFunc: KFunction<T>

    constructor(initialValue: T, settings: Settings<T>): this(initialValue, settings::save)

    init {
        val kClass = initialValue!!::class
        val func = kClass.memberFunctions
            .firstOrNull { it.name == "copy" } ?: throw NullPointerException("copy() not found in $kClass")

        @Suppress("UNCHECKED_CAST")
        copyFunc = func as KFunction<T>
    }

    fun <V> update(property: KProperty1<T, V>, value: V) = save { old ->
        val parameter = copyFunc.parameters.firstOrNull { it.name ==  property.name }
        if (parameter == null) {
            throw IllegalArgumentException("$property not exists in: $copyFunc")
        }
        // Creates a copy of the instance with updated property
        // This is equal to old.copy(property = value)
        copyFunc.callBy(mapOf(
            copyFunc.instanceParameter!! to old,
            parameter to value
        ))
    }
}
