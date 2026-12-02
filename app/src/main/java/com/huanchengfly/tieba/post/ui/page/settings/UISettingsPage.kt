package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.repository.user.Settings
import com.huanchengfly.tieba.post.ui.models.settings.DarkPreference
import com.huanchengfly.tieba.post.ui.models.settings.UISettings
import com.huanchengfly.tieba.post.ui.page.settings.theme.ThemeModePreview
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SettingsSegmentedPrefsScope
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.preference
import com.huanchengfly.tieba.post.utils.ThemeUtil
import kotlinx.collections.immutable.persistentMapOf
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch

@Composable
fun UISettingsPage(
    settings: Settings<UISettings>,
    navigator: AppNavigator,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页不再画自己的顶栏。 */
    paneMode: Boolean = false,
    /** 面板模式下由外层接管子页（平板两栏不跳转）；为 null 时保持原来的页面跳转。 */
    onOpenAppFont: (() -> Unit)? = null,
) {
    SettingsScaffold(
        titleRes = R.string.title_settings_custom,
        onBack = navigator::navigateUp,
        paneMode = paneMode,
        settings = settings,
        initialValue = UISettings(),
    ) {
        group(title = R.string.settings_group_theme) {
            darkThemeModePreference(settings)

            darkImagePreference()
        }

        group(title = R.string.settings_group_display) {
            preference(
                title = R.string.title_custom_font_size,
                trailingIcon = AppIcons.ChevronForward,
                onClick = onOpenAppFont ?: {
                    navigator.navigate(com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.AppFont)
                }
            )

        }

        group(title = R.string.settings_group_main_page) {
            listPref(
                property = UISettings::defaultStartPage,
                title = R.string.settings_default_start,
                options = persistentMapOf(
                    0 to R.string.title_main,
                    1 to R.string.title_explore,
                    2 to R.string.title_notifications,
                    3 to R.string.title_user,
                ),
            )

            toggleablePreference(
                property = UISettings::bottomNavFloating,
                title = R.string.settings_nav_floating,
            )

            toggleablePreference(
                property = UISettings::showHistoryInHome,
                title = R.string.settings_home_page_show_history_forum,
            )

            toggleablePreference(
                property = UISettings::hideExplore,
                title = R.string.title_hide_explore,
            )
        }
    }
}

fun SettingsSegmentedPrefsScope<UISettings>.darkImagePreference() {
    toggleablePreference(
        property = UISettings::darkenImage,
        title = R.string.settings_image_darken_when_night_mode,
        enabled = currentPreference.darkPreference != DarkPreference.DISABLED
    )
}

/**
 * Miuix 深浅色切换（仿 HyperOS / miuix 主题模式选择）：浅色 / 深色两张预览卡片 + 「跟随系统」开关行。
 * 预览卡片独立呈现于设置卡上方，开关行与随后的设置行（如「夜间模式压暗缩略图」）组成同一张卡。
 * 显式选择写入 [Settings.save] 并清除临时夜间覆盖（与原主题模式列表项行为一致）。
 */
fun SettingsSegmentedPrefsScope<UISettings>.darkThemeModePreference(settings: Settings<UISettings>) {
    fun pick(preference: DarkPreference) {
        ThemeUtil.overrideDarkMode(darkMode = null) // 清除用户临时夜间覆盖
        settings.save { it.copy(darkPreference = preference) }
    }

    // 预览卡片：套一层空分组（只产生组边界）隔开，避免卡片区域被算进相邻设置行的连续卡
    group {
        customPreference {
            val isDark = when (currentPreference.darkPreference) {
                DarkPreference.ALWAYS -> true
                DarkPreference.DISABLED -> false
                DarkPreference.FOLLOW_SYSTEM -> isSystemInDarkTheme()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemeModePreview(
                    title = stringResource(R.string.summary_theme_mode_light),
                    dark = false,
                    isSelected = !isDark,
                    onClick = { pick(DarkPreference.DISABLED) },
                    modifier = Modifier.weight(1f),
                )
                ThemeModePreview(
                    title = stringResource(R.string.summary_theme_mode_dark),
                    dark = true,
                    isSelected = isDark,
                    onClick = { pick(DarkPreference.ALWAYS) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    // 「跟随系统」开关行：整行可点（同 toggleablePreference）；关闭时按当前生效外观钉住浅 / 深色。
    // onClick 不是 @Composable，系统深色态在 trailingContent 合成时写入本地变量供其读取。
    var isSystemDark = false
    preference(
        onClick = {
            val followSystem = currentPreference.darkPreference == DarkPreference.FOLLOW_SYSTEM
            pick(
                when {
                    !followSystem -> DarkPreference.FOLLOW_SYSTEM
                    isSystemDark -> DarkPreference.ALWAYS
                    else -> DarkPreference.DISABLED
                }
            )
        },
        title = { Text(text = stringResource(R.string.summary_theme_mode_system)) },
        trailingContent = {
            isSystemDark = isSystemInDarkTheme()
            MiuixSwitch(
                checked = currentPreference.darkPreference == DarkPreference.FOLLOW_SYSTEM,
                onCheckedChange = null,
            )
        },
    )
}
