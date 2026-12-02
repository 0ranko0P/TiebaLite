package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Blacklist
import top.yukonga.miuix.kmp.icon.symbol.ContactsCircle
import top.yukonga.miuix.kmp.icon.symbol.ControlCenter
import top.yukonga.miuix.kmp.icon.symbol.FavoritesFill
import top.yukonga.miuix.kmp.icon.symbol.MoreCircle
import top.yukonga.miuix.kmp.icon.symbol.NotesFill
import top.yukonga.miuix.kmp.icon.symbol.Privacy
import top.yukonga.miuix.kmp.icon.symbol.Recent
import top.yukonga.miuix.kmp.icon.symbol.SystemPersonalization
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.icon.symbol.UsageHelp
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.toImageVector
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.models.database.Account
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.repository.user.Settings
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.ProvideRecordingBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarOnlyBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPopupBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import com.huanchengfly.tieba.post.ui.page.Destination.Login
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeToDismissSnackbarHost
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.LocalPrefsScrollBehavior
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPrefsScope
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPrefsScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedTextPrefsScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SettingsSegmentedPrefsScope
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGestureAwareInsets
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGestureHandleBottomClearance
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.utils.LocalAccount
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchBar
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.utils.overScrollVertical
import com.huanchengfly.tieba.post.plus
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.huanchengfly.tieba.post.ui.common.AppNavigator

private val SettingsContentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

private val SettingsGroupSpacing = 12.dp

private val SettingsIconEndPadding = 8.dp

// 设置入口图标：HyperOS 设置页同款彩色底片——30dp 圆角方块 + 白色字形。
private val SettingsIconTileSize = 28.dp
private val SettingsIconTileRadius = 9.dp
private val SettingsIconGlyphSize = 20.dp

/** 设置入口图标的配色（深浅色主题共用，保证在白/黑卡片上都有足够饱和度）。 */
internal object SettingsIconColors {
    // HyperOS 4 系统设置截图实测主色：图标底不做额外压暗，白色实心 glyph（Symbol 700 字重）直接置于其上。
    val Blue = Color(0xFF4980F7)
    val Green = Color(0xFF61CB51)
    val Red = Color(0xFFE74B3C)
    val Purple = Color(0xFF7468F0)
    val Yellow = Color(0xFFF5BF45)
    val Gray = Color(0xFF8F9CAD)
    val Orange = Color(0xFFF7A94A)
    val Teal = Color(0xFF4BC4C8)
}

/**
 * 彩色底片专用图标（设置页与我的页共用）：miuix Symbol 族里**实心主线**的符号（实心剪影 + 镂空细节），
 * 字重取 [SymbolWeights.Max]。线宽主线的符号（Info/Theme/Lock 等）拉满字重也只是加粗、
 * 不会变实心，故不选；选型经本地解码轮廓渲染逐一核对。
 * 其余页面仍用 AppIcons 的 Regular 线宽，不受影响。
 */
internal object SettingsTileIcons {
    val Account: ImageVector by lazy { MiuixIcons.Symbol.ContactsCircle.toImageVector(weight = SymbolWeights.Max) }
    val OkSign: ImageVector by lazy { MiuixIcons.Symbol.Tasks.toImageVector(weight = SymbolWeights.Max) }
    val Block: ImageVector by lazy { MiuixIcons.Symbol.Blacklist.toImageVector(weight = SymbolWeights.Max) }
    val Ui: ImageVector by lazy { MiuixIcons.Symbol.SystemPersonalization.toImageVector(weight = SymbolWeights.Max) }
    val Habit: ImageVector by lazy { MiuixIcons.Symbol.ControlCenter.toImageVector(weight = SymbolWeights.Max) }
    val Privacy: ImageVector by lazy { MiuixIcons.Symbol.Privacy.toImageVector(weight = SymbolWeights.Max) }
    val More: ImageVector by lazy { MiuixIcons.Symbol.MoreCircle.toImageVector(weight = SymbolWeights.Max) }
    val About: ImageVector by lazy { MiuixIcons.Symbol.NotesFill.toImageVector(weight = SymbolWeights.Max) }
    val Favorite: ImageVector by lazy { MiuixIcons.Symbol.FavoritesFill.toImageVector(weight = SymbolWeights.Max) }
    val History: ImageVector by lazy { MiuixIcons.Symbol.Recent.toImageVector(weight = SymbolWeights.Max) }
    val Service: ImageVector by lazy { MiuixIcons.Symbol.UsageHelp.toImageVector(weight = SymbolWeights.Max) }
}

@Composable
internal fun SettingsIconTile(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.38f }
            .size(SettingsIconTileSize)
            .squircleBackground(color = color, cornerRadius = SettingsIconTileRadius),
        contentAlignment = Alignment.Center,
    ) {
        key(icon) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(SettingsIconGlyphSize),
            )
        }
    }
}

private data class SettingsEntry(
    @StringRes val titleRes: Int,
    val icon: ImageVector,
    val iconColor: Color,
    val route: Any,
    val enabled: Boolean = true,
)

@Composable
fun SettingsPage(navigator: AppNavigator) {
    val account = LocalAccount.current
    val scrollBehavior = MiuixScrollBehavior()
    val snackbarHostState = rememberSnackbarHostState()
    val backdrop = rememberMiuixBarBackdrop()
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val settingsGroups = remember(account != null) {
        listOf(
            listOf(
                SettingsEntry(
                    titleRes = R.string.title_account_manage,
                    icon = SettingsTileIcons.Account,
                    iconColor = SettingsIconColors.Blue,
                    route = if (account != null) {
                        com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.AccountManage
                    } else {
                        Login
                    },
                ),
                SettingsEntry(
                    titleRes = R.string.title_oksign,
                    icon = SettingsTileIcons.OkSign,
                    iconColor = SettingsIconColors.Green,
                    route = com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.OKSign,
                    enabled = account != null,
                ),
            ),
            listOf(
                SettingsEntry(
                    titleRes = R.string.title_block_settings,
                    icon = SettingsTileIcons.Block,
                    iconColor = SettingsIconColors.Red,
                    route = com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.BlockSettings,
                ),
            ),
            listOf(
                SettingsEntry(
                    titleRes = R.string.title_settings_custom,
                    icon = SettingsTileIcons.Ui,
                    iconColor = SettingsIconColors.Purple,
                    route = com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.UI,
                ),
                SettingsEntry(
                    titleRes = R.string.title_settings_read_habit,
                    icon = SettingsTileIcons.Habit,
                    iconColor = SettingsIconColors.Yellow,
                    route = com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.Habit,
                ),
            ),
            listOf(
                SettingsEntry(
                    titleRes = R.string.title_settings_privacy,
                    icon = SettingsTileIcons.Privacy,
                    iconColor = SettingsIconColors.Blue,
                    route = com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.Privacy,
                ),
            ),
            listOf(
                SettingsEntry(
                    titleRes = R.string.title_settings_more,
                    icon = SettingsTileIcons.More,
                    iconColor = SettingsIconColors.Gray,
                    route = com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.More,
                ),
                SettingsEntry(
                    titleRes = R.string.title_about,
                    icon = SettingsTileIcons.About,
                    iconColor = SettingsIconColors.Blue,
                    route = com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.About,
                ),
            ),
        )
    }
    val normalizedQuery = searchQuery.trim().lowercase().filterNot { it.isWhitespace() }
    val visibleGroups = mutableListOf<List<SettingsEntry>>()
    for (group in settingsGroups) {
        val matchingEntries = mutableListOf<SettingsEntry>()
        for (entry in group) {
            val title = stringResource(entry.titleRes)
            if (normalizedQuery.isEmpty() || title.contains(normalizedQuery, ignoreCase = true)) {
                matchingEntries += entry
            }
        }
        if (matchingEntries.isNotEmpty()) visibleGroups += matchingEntries
    }
    // 真实搜索：全量索引（含子页设置项）+ 模糊匹配（子串 / 别名 / 跳字子序列），按命中强度排序。
    val searchResults: List<SettingsSearchItem> = if (normalizedQuery.isEmpty()) {
        emptyList()
    } else {
        settingsSearchIndex
            .mapNotNull { item ->
                val rank = settingsSearchRank(normalizedQuery, stringResource(item.titleRes), item.keywords)
                if (rank == Int.MAX_VALUE) null else item to rank
            }
            .sortedBy { it.second }
            .map { it.first }
    }

    MiuixScaffold(
        topBar = {
            SettingsTopBar(
                title = stringResource(R.string.title_settings),
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                onBack = navigator::navigateUp,
                bottomContent = {
                    // Pinned inside the official top bar: it stays visible while the large title
                    // collapses and shares the same progressive-blur band as the rest of the bar.
                    SearchBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        insideMargin = DpSize(16.dp, 0.dp),
                        expanded = searchExpanded,
                        onExpandedChange = { searchExpanded = it },
                        inputField = {
                            // 官方搜索胶囊材质（GlassSearchOverlay 同款）：glass 采样页面
                            // backdrop（与顶栏模糊带同源），描边/阴影取搜索胶囊 Defaults；
                            // 输入框底色透明，让玻璃模糊透出来。不支持 shader 时回退实底。
                            val pillShape = remember { GlassShape(SearchBarDefaults.InputFieldMinHeight / 2) }
                            InputField(
                                modifier = if (backdrop != null) {
                                    Modifier
                                        .glassShadow(pillShape, GlassSearchOverlayDefaults.shadow(), 1f)
                                        .glass(
                                            backdrop = backdrop,
                                            shape = pillShape,
                                            material = GlassSearchOverlayDefaults.material(),
                                            stroke = GlassSearchOverlayDefaults.stroke(),
                                            shading = false,
                                        )
                                } else {
                                    Modifier
                                },
                                color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surfaceContainerHigh,
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                onSearch = { focusManager.clearFocus() },
                                expanded = searchExpanded,
                                onExpandedChange = { searchExpanded = it },
                                label = stringResource(R.string.hint_search_settings),
                            )
                        },
                    ) {
                        // Results replace the settings list below instead of expanding the bar.
                    }
                },
            )
        },
        snackbarHost = { SwipeToDismissSnackbarHost(snackbarHostState) },
        contentWindowInsets = rememberGestureAwareInsets(),
    ) { contentPadding ->
        CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
            // 捕获层必须挂在**静态**容器上（与 MyScaffold 同构）：录制节点若落在滚动/回弹
            // 位移节点内部，backdrop 里的内容是不含位移的那一帧，而顶栏 band 按当前坐标采样，
            // 就会出现"旧行叠在新行上"的错位重影。Box 只负责捕获，列表自己带滚动/回弹。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .miuixLayerBackdrop(backdrop),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        // 官方 pageScrollModifiers 顺序：overScroll 在外、nestedScroll 在内。
                        // 顺序反了（行为挂在祖先 Box 上）时，顶部下拉会先被回弹节点消费，
                        // 顶栏收不回去、band 的 visualContentOffset 还会骤降导致模糊闪没。
                        .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    contentPadding = contentPadding + SettingsContentPadding,
                ) {
                    if (normalizedQuery.isEmpty()) {
                        visibleGroups.forEach { group ->
                            item(key = group.joinToString(separator = ",") { it.titleRes.toString() }) {
                                Card(modifier = Modifier.padding(bottom = SettingsGroupSpacing)) {
                                    group.forEach { entry ->
                                        SettingsPreferenceRow(
                                            titleRes = entry.titleRes,
                                            icon = entry.icon,
                                            iconColor = entry.iconColor,
                                            enabled = entry.enabled,
                                            onClick = { navigator.navigateDebounced(entry.route) },
                                        )
                                    }
                                }
                            }
                        }
                    } else if (searchResults.isNotEmpty()) {
                        item(key = "settings_search_results") {
                            Card(modifier = Modifier.padding(bottom = SettingsGroupSpacing)) {
                                searchResults.forEach { item ->
                                    SettingsPreferenceRow(
                                        titleRes = item.titleRes,
                                        icon = item.icon,
                                        iconColor = item.iconColor,
                                        subtitle = stringResource(item.parentTitleRes),
                                        onClick = { navigator.navigateDebounced(item.route) },
                                    )
                                }
                            }
                        }
                    }

                    if (normalizedQuery.isNotEmpty() && searchResults.isEmpty()) {
                        item(key = "settings_search_no_results") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 64.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_search_no_results),
                                    style = MiuixTheme.textStyles.body1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountPreferenceRow(account: Account, onClick: () -> Unit) {
    ArrowPreference(
        title = stringResource(R.string.title_account_manage),
        startAction = {
            SettingsIconTile(
                icon = SettingsTileIcons.Account,
                color = SettingsIconColors.Blue,
                modifier = Modifier.padding(end = SettingsIconEndPadding),
            )
        },
        onClick = onClick,
    )
}

@Composable
private fun SettingsPreferenceRow(
    @StringRes titleRes: Int,
    icon: ImageVector,
    iconColor: Color,
    enabled: Boolean = true,
    /** 搜索结果行副标题：该项所属的设置页名。 */
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    ArrowPreference(
        title = stringResource(titleRes),
        summary = subtitle,
        startAction = {
            SettingsIconTile(
                icon = icon,
                color = iconColor,
                modifier = Modifier.padding(end = SettingsIconEndPadding),
                enabled = enabled,
            )
        },
        onClick = onClick,
        enabled = enabled,
    )
}

/**
 * 设置系页面统一的顶栏：官方 `GlassTopAppBar` 形态。
 *
 * 标题与大标题的过渡是官方动效：静止时显示左侧大标题，内容上滚后大标题 out-of-focus
 * （alpha + blur 渐隐），同时收起为栏内居中的紧凑标题；滚动行为必须是
 * `MiuixScrollBehavior()`（可收起），钉住语义会让 `heightOffset` 恒 0、过渡永远不触发。
 *
 * - 渐进模糊带、玻璃返回钮都由 `GlassTopAppBar` 内部完成（progressiveBlur = true +
 *   页面静态捕获的 backdrop）。
 * - `scrollBehavior = null`（不可滚动的页面，如字号页/吸顶标题预览）时只显示大标题。
 * - 没有 `scrollBehavior` 时 `GlassTopAppBar` 会把内容当成「已滚动」，返回钮的玻璃胶囊因此常显。
 *   内容本来就不滚动的页面，传 `scrolled = false` 让静止态保持透明。
 */
@Composable
internal fun SettingsTopBar(
    title: String,
    backdrop: LayerBackdrop?,
    scrollBehavior: ScrollBehavior? = null,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    /** 显式指定「内容是否已滚动」；null 时沿用 GlassTopAppBar 依据 scrollBehavior 的推断。 */
    scrolled: Boolean? = null,
    /** 固定在标题下方的官方顶栏内容，例如设置搜索框。 */
    bottomContent: @Composable () -> Unit = {},
) {
    if (scrolled != null) {
        GlassTopAppBar(
            title = title,
            isContentScrolled = scrolled,
            modifier = modifier,
            progressiveBlur = true,
            backdrop = backdrop,
            scrollBehavior = scrollBehavior,
            navigationIcon = { BackIconButton(onBack = onBack) },
            bottomContent = bottomContent,
        )
        return
    }
    GlassTopAppBar(
        title = title,
        modifier = modifier,
        progressiveBlur = true,
        backdrop = backdrop,
        scrollBehavior = scrollBehavior,
        navigationIcon = { BackIconButton(onBack = onBack) },
        bottomContent = bottomContent,
    )
}

/** 顶栏返回钮：在 `GlassTopAppBar` 内部按官方方式使用玻璃按钮。 */
@Composable
private fun BackIconButton(onBack: (() -> Unit)?) {
    if (onBack != null) {
        // Inside GlassTopAppBar, use the button exactly as Miuix intends: inherit its
        // shared material progress, progressive backdrop, stroke and regular shadow.
        GlassIconButton(onClick = onBack) {
            MiuixIcon(
                imageVector = AppIcons.ChevronBackward,
                contentDescription = stringResource(id = R.string.button_back),
                tint = MiuixTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun <T> SettingsScaffold(
    modifier: Modifier = Modifier,
    @StringRes titleRes: Int,
    // Kept for call-site compatibility; the Miuix top app bar always aligns the title to the start
    titleHorizontalAlignment: Alignment.Horizontal = Alignment.Start,
    onBack: () -> Unit,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页的顶栏（含返回键）不再渲染。 */
    paneMode: Boolean = false,
    settings: Settings<T>,
    initialValue: T,
    snackbarHostState: SnackbarHostState = rememberSnackbarHostState(),
    snackbarHost: @Composable () -> Unit = { SwipeToDismissSnackbarHost(snackbarHostState) },
    content: SettingsSegmentedPrefsScope<T>.() -> Unit
) {
    MiuixSettingsScaffold(
        modifier = modifier,
        titleRes = titleRes,
        onBack = onBack,
        paneMode = paneMode,
        snackbarHostState = snackbarHostState,
        snackbarHost = snackbarHost,
    ) { contentPadding ->
        SegmentedPrefsScreen(
            modifier = Modifier.fillMaxHeight(),
            settings = settings,
            initialValue = initialValue,
            contentPadding = contentPadding + SettingsContentPadding,
            content = content
        )
    }
}

@Composable
fun SettingsScaffold(
    modifier: Modifier = Modifier,
    @StringRes titleRes: Int,
    // Kept for call-site compatibility; the Miuix top app bar always aligns the title to the start
    titleHorizontalAlignment: Alignment.Horizontal = Alignment.Start,
    onBack: () -> Unit,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页的顶栏（含返回键）不再渲染。 */
    paneMode: Boolean = false,
    // Painted inside the scaffold's content box, *behind* the preference list and above the
    // scaffold's own surface. Empty by default, so every page that does not pass one keeps the
    // plain surface background it has today. The `BoxScope` receiver is what lets a layer use
    // `matchParentSize()` and follow the content box without affecting the list's layout.
    background: @Composable BoxScope.() -> Unit = {},
    snackbarHostState: SnackbarHostState = rememberSnackbarHostState(),
    snackbarHost: @Composable () -> Unit = { SwipeToDismissSnackbarHost(snackbarHostState) },
    content: SegmentedPrefsScope.() -> Unit
) {
    MiuixSettingsScaffold(
        modifier = modifier,
        titleRes = titleRes,
        onBack = onBack,
        paneMode = paneMode,
        snackbarHostState = snackbarHostState,
        snackbarHost = snackbarHost,
        background = background,
    ) { contentPadding ->
            SegmentedTextPrefsScreen(
                modifier = Modifier.fillMaxHeight(),
                contentPadding = contentPadding + SettingsContentPadding,
                content = content
            )
        }
}

@Composable
private fun MiuixSettingsScaffold(
    modifier: Modifier = Modifier,
    @StringRes titleRes: Int,
    onBack: () -> Unit,
    /** 面板模式：不画 Scaffold 顶栏（标题与返回由外层面板负责），只保留内容与玻璃捕获。 */
    paneMode: Boolean = false,
    snackbarHostState: SnackbarHostState,
    snackbarHost: @Composable () -> Unit,
    background: @Composable BoxScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberMiuixBarBackdrop()
    // 顶栏的第二层捕获：Scaffold 把 TopBar 与 content 当兄弟节点排布，只覆盖 content 的捕获
    // 在顶栏那一条上是透明的 —— 从顶栏落下的下拉只剩一层染色，顶栏原样透出来。
    val barGlassBackdrop = if (backdrop != null) rememberMiuixBarOnlyBackdrop() else null
    // 官方合成模式：page + bar 两层按消费者坐标对齐后合成一张底片，交给官方玻璃弹窗。
    val popupBackdrop = rememberMiuixPopupBackdrop(backdrop, barGlassBackdrop)

    // 面板模式下没有 Scaffold 提供的窗口 inset，内容自己吃系统栏。
    val contentBlock: @Composable (PaddingValues) -> Unit = { contentPadding ->
        androidx.compose.foundation.layout.Box(
            // 只做捕获。滚动行为/回弹由内层列表自己接（顺序：overScroll 外、nestedScroll 内），
            // 挂在祖先上会让回弹先消费顶部下拉，顶栏收不回去。
            modifier = Modifier
                .miuixLayerBackdrop(backdrop),
        ) {
            // `backdrop` is recorded by the Box above; publish it so a descendant that tries to
            // capture the same layer is skipped rather than nesting `record()` (which crashes).
            ProvideRecordingBackdrop(backdrop) {
                // Behind the list, above the scaffold surface — see `SettingsScaffold.background`.
                background()
                content(contentPadding)
            }
        }
    }

    // Published around the whole Scaffold — not only around its content — so the dropdown sheet
    // rendered in the popup layer, which is a sibling of the content, sees the captured page.
    CompositionLocalProvider(
        LocalSnackbarHostState provides snackbarHostState,
        LocalLiquidGlassBackdrop provides backdrop,
        LocalLiquidGlassPopupBackdrop provides popupBackdrop,
        // 内层列表（SegmentedPrefsScreen / SegmentedTextPrefsScreen）读它回填 overscrollOffset，
        // 让顶栏玻璃随回弹浮现——官方 pageScrollModifiers 同一接线。
        LocalPrefsScrollBehavior provides scrollBehavior,
    ) {
        if (paneMode) {
            androidx.compose.foundation.layout.Box(
                modifier = modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
            ) {
                // 面板模式没有 Scaffold 提供窗口 inset，列表自己让出悬浮小白条的高度。
                contentBlock(PaddingValues(bottom = rememberGestureHandleBottomClearance()))
            }
        } else {
            MiuixScaffold(
                modifier = modifier,
                topBar = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (barGlassBackdrop != null) {
                                    Modifier.layerBackdrop(barGlassBackdrop)
                                } else {
                                    Modifier
                                }
                            ),
                    ) {
                        SettingsTopBar(
                            title = stringResource(titleRes),
                            backdrop = backdrop,
                            scrollBehavior = scrollBehavior,
                            onBack = onBack,
                        )
                    }
                },
                snackbarHost = snackbarHost,
                contentWindowInsets = rememberGestureAwareInsets(),
                content = contentBlock,
            )
        }
    }
}
