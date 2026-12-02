package com.huanchengfly.tieba.post.ui.page.settings.theme

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.LocalContentColor
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.common.theme.compose.animateBackground
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarOnlyBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPopupBackdrop
import com.huanchengfly.tieba.post.ui.models.Like
import com.huanchengfly.tieba.post.ui.models.settings.DarkPreference
import com.huanchengfly.tieba.post.ui.page.settings.SettingsTopBar
import com.huanchengfly.tieba.post.ui.page.subposts.PostLikeButton
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeToDismissSnackbarHost
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGestureAwareInsets
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.ThemeUtil
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.common.currentAppNavigator

@Composable
fun AppThemePage(
    navigator: AppNavigator = currentAppNavigator,
    viewModel: AppThemeViewModel = hiltViewModel()
) {
    val darkPreference by viewModel.darkPreferenceFlow.collectAsStateWithLifecycle()
    val scrollBehavior = MiuixScrollBehavior()
    val snackbarHostState = rememberSnackbarHostState()
    val backdrop = rememberMiuixBarBackdrop()
    val barColor = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface
    // 顶栏的第二层捕获，理由同 MyScaffold：Scaffold 的 TopBar 与 content 是兄弟节点，只覆盖
    // content 的捕获在顶栏那一条上是透明的。官方合成模式把两层按消费者坐标对齐成一张底片。
    val barGlassBackdrop = if (backdrop != null) rememberMiuixBarOnlyBackdrop() else null
    val popupBackdrop = rememberMiuixPopupBackdrop(backdrop, barGlassBackdrop)

    // 深浅色预览卡片选中态：跟随系统时按当前实际生效的深浅色高亮（对齐 HyperOS 主题模式选择）
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (darkPreference) {
        DarkPreference.ALWAYS -> true
        DarkPreference.DISABLED -> false
        DarkPreference.FOLLOW_SYSTEM -> isSystemDark
    }
    // 显式选择清除临时夜间覆盖（与 UISettingsPage 列表项一致），让偏好即时生效
    val pickMode: (DarkPreference) -> Unit = { preference ->
        ThemeUtil.overrideDarkMode(darkMode = null)
        viewModel.onDarkPreferencePicked(preference)
    }

    MiuixScaffold(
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
                    title = stringResource(R.string.title_theme),
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    onBack = navigator::navigateUp,
                )
            }
        },
        snackbarHost = { SwipeToDismissSnackbarHost(snackbarHostState) },
        contentWindowInsets = rememberGestureAwareInsets(),
    ) { contentPadding ->
        CompositionLocalProvider(
            LocalSnackbarHostState provides snackbarHostState,
            // This page uses `MiuixScaffold` directly rather than `MyScaffold`, so it has to publish
            // its capture itself. The capture is the list below — i.e. page content, which the
            // Scaffold's popup layer sits outside of, so the glass samples the page and not its own
            // panel.
            LocalLiquidGlassBackdrop provides backdrop,
            LocalLiquidGlassPopupBackdrop provides popupBackdrop,
        ) {
            // 捕获层挂静态容器（与 MyScaffold 同构）：录制节点不能落在回弹位移节点内部，
            // 否则 backdrop 不含位移而 band 按当前坐标采样，出现错位重影。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .miuixLayerBackdrop(backdrop),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        // 官方顺序：overScroll 外、nestedScroll 内（反了会让回弹先吃掉顶部下拉）。
                        .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    contentPadding = contentPadding + PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    // Miuix 深浅色切换：预览卡片 + 跟随系统开关
                    item {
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
                                onClick = { pickMode(DarkPreference.DISABLED) },
                                modifier = Modifier.weight(1f),
                            )
                            ThemeModePreview(
                                title = stringResource(R.string.summary_theme_mode_dark),
                                dark = true,
                                isSelected = isDark,
                                onClick = { pickMode(DarkPreference.ALWAYS) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                        ) {
                            SwitchPreference(
                                title = stringResource(R.string.summary_theme_mode_system),
                                checked = darkPreference == DarkPreference.FOLLOW_SYSTEM,
                                onCheckedChange = { followSystem ->
                                    pickMode(
                                        if (followSystem) {
                                            DarkPreference.FOLLOW_SYSTEM
                                        } else if (isDark) {
                                            DarkPreference.ALWAYS
                                        } else {
                                            DarkPreference.DISABLED
                                        }
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TranslucentThemeBackground(modifier: Modifier = Modifier, file: java.io.File?) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(file)
            .diskCachePolicy(coil3.request.CachePolicy.DISABLED)
            .build(),
        contentDescription = null,
        modifier = modifier,
        error = androidx.compose.ui.res.painterResource(R.drawable.user_header),
        contentScale = ContentScale.Crop,
    )
}

// Used by StickyHeaderSettingsPage to preview the sticky header widget
@Composable
fun UserPostCardWidget(modifier: Modifier = Modifier, account: com.huanchengfly.tieba.post.models.database.Account?, postText: Int) {
    val colorScheme = androidx.compose.material3.MaterialTheme.colorScheme

    CompositionLocalProvider(LocalContentColor provides colorScheme.onSurface) {
        Column(
            modifier = modifier
                .animateBackground(color = colorScheme.surface, shape = SquircleShape(SquircleCornerRadius.Small))
                .padding(all = 12.dp)
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessLow))
        ) {
            UserHeader(
                avatar = {
                    if (account?.portrait.isNullOrEmpty()) {
                        Avatar(R.drawable.ic_launcher_new_round, size = com.huanchengfly.tieba.post.ui.widgets.compose.Sizes.Small)
                    } else {
                        Avatar(remember { StringUtil.getAvatarUrl(account.portrait) }, size = com.huanchengfly.tieba.post.ui.widgets.compose.Sizes.Small)
                    }
                },
                name = {
                    Text(text = account?.name ?: stringResource(R.string.app_name))
                },
                desc = {
                    Text(text = stringResource(R.string.relative_date_minute, 1), maxLines = 1)
                },
            ) {
                var like by remember { mutableStateOf(Like(true, 99999)) }
                PostLikeButton(like, onClick = { like = !like })
            }

            Text(
                text = stringResource(id = postText),
                modifier = Modifier.padding(start = 44.dp, top = 8.dp)
            )
        }
    }
}
