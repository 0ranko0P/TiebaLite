package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.LocalUISettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.main.MainDestination
import com.huanchengfly.tieba.post.ui.page.settings.dislikedforums.DislikedForumsPage
import com.huanchengfly.tieba.post.ui.page.settings.blocklist.ForumBlockListPage
import com.huanchengfly.tieba.post.ui.page.settings.blocklist.KeywordBlockListPage
import com.huanchengfly.tieba.post.ui.page.settings.blocklist.UserBlockListPage
import com.huanchengfly.tieba.post.ui.page.settings.theme.AppFontPage
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGestureAwareInsets
import com.huanchengfly.tieba.post.utils.LocalAccount
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.SmallTitle

import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import com.huanchengfly.tieba.post.ui.common.AppNavigator

/**
 * 中间栏宽度占内容区宽度的比例。
 *
 * 与参考实现一致：左栏（这里是最左导航栏右侧的入口栏）宽度**固定**为内容区的 0.39，
 * 不随窗口变宽而分到更多空间，剩余宽度全部给右栏。
 * */
private const val TabletSettingsLeftWidthFraction = 0.39f

/** 入口栏里图标到文字的距离。 */
private val TabletSettingsIconEndPadding = 8.dp

/**
 * 左栏里应该高亮的入口。
 *
 * 二级页（屏蔽吧管理、字体大小、帖子功能栏、Worker Info）不在左栏列表里，但它们被父页打开时，
 * 高亮应该停在父入口上——否则下钻后左栏会一个都不亮。
 * */
private fun TabletSettingsDest.listHighlight(): TabletSettingsDest = when (this) {
    TabletSettingsDest.ForumBlockList,
    TabletSettingsDest.UserBlockList,
    TabletSettingsDest.KeywordBlockList,
    TabletSettingsDest.DislikedForums -> TabletSettingsDest.BlockSettings

    TabletSettingsDest.AppFont -> TabletSettingsDest.UI
    TabletSettingsDest.StickyHeader -> TabletSettingsDest.Habit
    TabletSettingsDest.WorkInfo -> TabletSettingsDest.More
    else -> this
}

/**
 * 平板设置页左侧导航栏待切换的主 tab。
 *
 * 镜像参考实现的 `TabletNavSideState.pendingMainTab`：点侧栏里的主 tab 时先记下目标下标，
 * 再退回主页外壳，由 `MainPage` 消费一次并切到该 tab。
 * */
object TabletSettingsNavState {
    var pendingMainTab by mutableStateOf(-1)
}

/**
 * 平板/横屏设置页的入口。
 *
 * 移植自 NexioSchedule 的 `TabletSettingsScreen`（仓库 `com_haooz_account/hyper_schedule`）：
 *
 *  - 最左侧是与参考实现平板外壳同样的**常驻主导航栏**（参考的 `TabletNavSideBar` 由它的外壳渲染，
 *    这里由本页渲染，效果一致：设置页里主导航栏不消失）；
 *  - 设置页的**全部入口（含二级）按分组平铺在中间栏**，分组标题用 `SmallTitle`、组内一张 `Card`
 *    装 `ArrowPreference`；
 *  - **右栏用 `when (selected)` 直接渲染选中项的内容**，选中项只改状态、不做页面跳转；页内的二级
 *    入口也由这里的回调接管（屏蔽设置→三个屏蔽列表、个性化→字体大小、使用习惯→帖子功能栏、
 *    更多→Worker Info），不再跳出两栏；
 *  - 中间栏宽度固定为内容区的 [TabletSettingsLeftWidthFraction]，右栏吃掉剩余宽度，中间一条 1.dp 分隔线；
 *  - 中间栏有自己的一栏标题；**右栏的标题由页面自身的顶栏提供**（页面按手机上原样渲染）——不用外面的
 *    标题栏是因为：页面的 Miuix Scaffold 同时是下拉菜单弹层的宿主（去掉它下拉点不开），而且页面自带
 *    顶栏才能让「关于」的流光背景一直铺到最顶部、并让列表滚动与手机完全一致。
 *
 * 选中态由 [ArrowPreference] 的 `holdDownState` 表达——这正是参考实现里"当前项高亮"的来源。
 * */
internal enum class TabletSettingsDest(
    @StringRes val groupRes: Int,
    @StringRes val titleRes: Int,
    val icon: ImageVector,
    /** 入口图标的彩色底片（与手机设置首页同一套配色）。 */
    val color: Color = SettingsIconColors.Blue,
    /**
     * 是否出现在中间栏的入口列表里。
     *
     * 二级入口（屏蔽吧管理/字体大小/帖子功能栏…）本身就在父页里，父页在面板模式下由回调切换右栏，
     * 所以**不在左栏重复列一遍**；它们仍然作为 [TabletSettingsDest] 存在，用于右栏标题与内容。
     * */
    val inList: Boolean = true,
) {
    AccountManage(R.string.settings_group_tablet_account, R.string.title_account_manage, AppIcons.Contacts, SettingsIconColors.Blue),
    OKSign(R.string.settings_group_tablet_account, R.string.title_oksign, AppIcons.Tasks, SettingsIconColors.Green),

    BlockSettings(R.string.settings_group_tablet_content, R.string.title_block_settings, AppIcons.Blocklist, SettingsIconColors.Red),

    UI(R.string.settings_group_tablet_appearance, R.string.title_settings_custom, AppIcons.Theme, SettingsIconColors.Purple),
    Habit(R.string.settings_group_tablet_appearance, R.string.title_settings_read_habit, AppIcons.Tune, SettingsIconColors.Yellow),

    Privacy(R.string.settings_group_tablet_other, R.string.title_settings_privacy, AppIcons.Privacy, SettingsIconColors.Blue),
    More(R.string.settings_group_tablet_other, R.string.title_settings_more, AppIcons.More, SettingsIconColors.Gray),
    About(R.string.settings_group_tablet_other, R.string.title_about, AppIcons.Info, SettingsIconColors.Blue),

    // ── 二级入口：只作右栏目标，不出现在左栏 ──────────────────────────────────────────
    WorkInfo(R.string.settings_group_tablet_account, R.string.title_settings_worker, AppIcons.Tasks, SettingsIconColors.Orange, inList = false),
    ForumBlockList(R.string.settings_group_tablet_content, R.string.settings_block_forum, AppIcons.Blocklist, SettingsIconColors.Red, inList = false),
    UserBlockList(R.string.settings_group_tablet_content, R.string.settings_block_user, AppIcons.Blocklist, SettingsIconColors.Red, inList = false),
    KeywordBlockList(R.string.settings_group_tablet_content, R.string.settings_block_keyword, AppIcons.Blocklist, SettingsIconColors.Red, inList = false),
    DislikedForums(R.string.settings_group_tablet_content, R.string.title_disliked_forums, AppIcons.Blocklist, SettingsIconColors.Red, inList = false),
    AppFont(R.string.settings_group_tablet_appearance, R.string.title_custom_font_size, AppIcons.Theme, SettingsIconColors.Purple, inList = false),
    StickyHeader(R.string.settings_group_tablet_appearance, R.string.title_settings_sticky_header, AppIcons.Tune, SettingsIconColors.Teal, inList = false),
}

@Composable
fun TabletSettingsScreen(
    navigator: AppNavigator,
    settingsRepo: SettingsRepository,
) {
    // 选中项只改状态，不导航；旋转/重建后保留选中项。
    var selected by rememberSaveable { mutableStateOf(TabletSettingsDest.AccountManage) }
    // 只列一级入口：二级入口在父页里（父页在面板模式下会把右栏切过去），不在左栏重复。
    val groups = remember { TabletSettingsDest.entries.filter { it.inList }.groupBy { it.groupRes } }
    val leftListState = rememberLazyListState()
    val colors = MiuixTheme.colorScheme
    val dividerColor =
        if (colors.surface.luminance() < 0.5f) Color.White.copy(alpha = 0.1f)
        else Color.Black.copy(alpha = 0.06f)

    // 平板/横屏设置页只有左右两栏：左侧设置入口 + 右侧详情面板。
    // 旧版跟随主页的 NavigationRail 已删除——主页的玻璃 Rail 只在主页外壳存在，
    // 设置页内的返回（顶栏返回 / 系统返回）承担回到主页的职责。

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val leftWidth = maxWidth * TabletSettingsLeftWidthFraction
            val rightWidth = maxWidth - leftWidth

            Row(modifier = Modifier.fillMaxSize()) {
                // ── 中间栏：设置入口（一级 + 二级平铺，按分组）──────────────────────────────
                // 中间栏的顶栏与手机上设置首页同一套：滚动内容从顶栏下穿过时做**顶部渐变模糊**。
                val paneScrollBehavior = MiuixScrollBehavior()
                val paneBackdrop = rememberMiuixBarBackdrop()

                MiuixScaffold(
                    modifier = Modifier.width(leftWidth).fillMaxHeight(),
                    contentWindowInsets = rememberGestureAwareInsets(),
                    topBar = {
                        // 标题栏只有标题：离开设置交给左侧导航栏或系统返回。
                        SettingsTopBar(
                            title = stringResource(R.string.title_settings),
                            backdrop = paneBackdrop,
                            scrollBehavior = paneScrollBehavior,
                        )
                    },
                ) { contentPadding ->
                    LazyColumn(
                        state = leftListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .overScrollVertical(onOffsetChanged = { paneScrollBehavior.state.overscrollOffset = it })
                            .nestedScroll(paneScrollBehavior.nestedScrollConnection)
                            .miuixLayerBackdrop(paneBackdrop),
                        contentPadding = contentPadding + PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        groups.forEach { (groupRes, dests) ->
                            item(key = "group_$groupRes") {
                                Column {
                                    SmallTitle(text = stringResource(groupRes))
                                    Card(insideMargin = PaddingValues(0.dp)) {
                                        dests.forEach { dest ->
                                            ArrowPreference(
                                                title = stringResource(dest.titleRes),
                                                startAction = {
                                                    SettingsIconTile(
                                                        icon = dest.icon,
                                                        color = dest.color,
                                                        modifier = Modifier.padding(end = TabletSettingsIconEndPadding),
                                                    )
                                                },
                                                holdDownState = dest === selected.listHighlight(),
                                                onClick = { selected = dest },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── 右栏：选中项内容 ────────────────────────────────────────────────────────
                // 页面按**手机上的原样**渲染。这一点不能改：页面的 Miuix Scaffold 是下拉菜单弹层的
                // 宿主（LiquidGlassDropdown 需要最近的 Scaffold），去掉它下拉就点不开；页面自带顶栏
                // 也才能让「关于」的流光背景一直铺到最顶部，并让列表滚动/窗口 inset 与手机一致。
                val onBack: () -> Unit = navigator::navigateUp
                Column(modifier = Modifier.width(rightWidth).fillMaxHeight().background(colors.surface)) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Rows and pane headers coexist in this layout, so a shared element would
                        // be ambiguous; cross-fading the pane keeps the switch continuous instead.
                        AnimatedContent(
                            targetState = selected,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tablet-settings-pane",
                        ) { pane ->
                        when (pane) {
                            TabletSettingsDest.AccountManage -> AccountManagePage(
                                myLittleTailSettings = settingsRepo.myLittleTail,
                                navigator,
                            )

                            TabletSettingsDest.OKSign -> OKSignSettingsPage(
                                settings = settingsRepo.signConfig,
                                onBack = onBack,
                            )

                            TabletSettingsDest.WorkInfo -> WorkInfoPage(
                                onBack = onBack,
                            )

                            TabletSettingsDest.BlockSettings -> BlockSettingsPage(
                                settings = settingsRepo.blockSettings,
                                navigator,
                                onOpenForumBlockList = { selected = TabletSettingsDest.ForumBlockList },
                                onOpenUserBlockList = { selected = TabletSettingsDest.UserBlockList },
                                onOpenKeywordBlockList = { selected = TabletSettingsDest.KeywordBlockList },
                                onOpenDislikedForums = { selected = TabletSettingsDest.DislikedForums },
                            )

                            TabletSettingsDest.DislikedForums -> DislikedForumsPage(
                                onBack = onBack,
                            )

                            TabletSettingsDest.ForumBlockList -> ForumBlockListPage(
                                onBack = onBack,
                            )

                            TabletSettingsDest.UserBlockList -> UserBlockListPage(
                                onBack = onBack,
                            )

                            TabletSettingsDest.KeywordBlockList -> KeywordBlockListPage(
                                onBack = onBack,
                            )

                            TabletSettingsDest.UI -> UISettingsPage(
                                settings = settingsRepo.uiSettings,
                                navigator,
                                onOpenAppFont = { selected = TabletSettingsDest.AppFont },
                            )

                            TabletSettingsDest.AppFont -> AppFontPage(
                                onBack = onBack,
                            )

                            TabletSettingsDest.Habit -> HabitSettingsPage(
                                habitSettings = settingsRepo.habitSettings,
                                onStickyHeaderClicked = { selected = TabletSettingsDest.StickyHeader },
                                onBack = onBack,
                            )

                            TabletSettingsDest.StickyHeader -> StickyHeaderSettingsPage(
                                settingsRepo.habitSettings,
                                onBack = onBack,
                            )

                            TabletSettingsDest.Privacy -> PrivacySettingsPage(
                                settingsRepo.privacySettings,
                                onBack = onBack,
                            )

                            TabletSettingsDest.More -> MoreSettingsPage(
                                navigator,
                                onOpenWorkInfo = { selected = TabletSettingsDest.WorkInfo },
                            )

                            TabletSettingsDest.About -> AboutPage(onBack = onBack, paneMode = true)
                        }
                        }
                    }
                }
            }

            // 左右栏分隔线：与参考实现同样的 1.dp 细线，深色白 10% / 浅色黑 6%。
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(with(density) { leftWidth.roundToPx() }, 0) }
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(dividerColor),
            )
    }
}
