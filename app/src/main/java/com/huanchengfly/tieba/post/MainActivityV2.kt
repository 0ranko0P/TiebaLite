package com.huanchengfly.tieba.post

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.huanchengfly.tieba.post.MacrobenchmarkConstant.EXTRA_WELCOME_SETUP
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseComposeActivity
import com.huanchengfly.tieba.post.components.ClipBoardLinkDetector
import com.huanchengfly.tieba.post.components.ClipBoardLinkDetector.isHttp
import com.huanchengfly.tieba.post.components.ShortcutInitializer
import com.huanchengfly.tieba.post.components.ShortcutInitializer.Companion.TbShortcut
import com.huanchengfly.tieba.post.theme.ExtendedColorScheme
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.common.LocalPbInlineContentCache
import com.huanchengfly.tieba.post.ui.common.PbInlineContentCache.Companion.rememberPbInlineContentCache
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.models.settings.HabitSettings
import com.huanchengfly.tieba.post.ui.models.settings.UISettings
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.RootNavGraph
import com.huanchengfly.tieba.post.ui.page.TB_LITE_DOMAIN
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewerHost
import com.huanchengfly.tieba.post.ui.page.videoview.VideoViewerHost
import com.huanchengfly.tieba.post.ui.page.settings.theme.TranslucentThemeBackground
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.StrongBox
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.LocalMorphState
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.rememberMorphState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.video.LocalVideoPreviewState
import com.huanchengfly.tieba.post.ui.widgets.compose.video.rememberVideoPreviewState
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.ClientUtils
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.PermissionUtils.askPermission
import com.huanchengfly.tieba.post.utils.QuickPreviewUtil
import com.huanchengfly.tieba.post.utils.QuickPreviewUtil.PreviewInfo
import com.huanchengfly.tieba.post.utils.requestIgnoreBatteryOptimizations
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.remember
import com.huanchengfly.tieba.post.ui.common.NavDisplayAppNavigator
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.page.deepLinkDestination

val LocalWindowAdaptiveInfo = staticCompositionLocalOf<WindowAdaptiveInfo> { error("No WindowAdaptiveInfo provided!") }

val LocalHabitSettings = compositionLocalOf<HabitSettings> { error("No HabitSettings provided!") }

val LocalUISettings = compositionLocalOf { UISettings() }

@AndroidEntryPoint
class MainActivityV2 : BaseComposeActivity() {

    private var pendingAppLink by mutableStateOf<Destination?>(null)

    private var pendingDeepLink by mutableStateOf<android.net.Uri?>(null)

    private val viewModel: MainViewModel by viewModels()

    /** Used to control the initial welcome screen state in Macrobenchmark */
    private var welcomeScreen: Boolean? = null

    private suspend fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && AccountUtil.isLoggedIn()) {
            askPermission(R.string.desc_permission_post_notifications, Manifest.permission.POST_NOTIFICATIONS, noRationale = true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            ClientUtils.refreshActiveTimestamp()
            delay(2000L)
            runCatching {
                requestNotificationPermission()
            }
        }

        intent?.run {
            if (MacrobenchmarkConstant.TRACE_ENABLED) {
                welcomeScreen = extras?.getBoolean(EXTRA_WELCOME_SETUP, false)
            }
            ShortcutInitializer.getTbShortcut(this)?.also { onNewShortcut(it) }
            data?.normalizeScheme()?.let { pendingAppLink = appLinkToNavRoute(uri = it) }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        // Due to the privacy changes in Android 10, check Clipboard only when focused
        if (hasFocus) {
            viewModel.onCheckClipBoard()
        }
    }

    private fun onNewShortcut(shortcut: TbShortcut) {
        ShortcutManagerCompat.reportShortcutUsed(applicationContext, shortcut.id)
    }

    override fun onNewIntent(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW) {
            ShortcutInitializer.getTbShortcut(intent)?.also { onNewShortcut(it) }
            val uri = intent.data?.normalizeScheme() ?: return
            // Is TbLite DeepLink
            if (uri.scheme == TB_LITE_DOMAIN) {
                pendingDeepLink = uri
            } else {
                pendingAppLink = appLinkToNavRoute(uri)
            }
            if (pendingDeepLink == null && pendingAppLink == null && uri.isHttp()) {
                // TODO: Bug in Firefox custom Tab, so always open in our own WebView
                pendingAppLink = Destination.WebView(initialUrl = uri.toString(), customClient = false)
            }
        } else {
            super.onNewIntent(intent)
        }
    }

    @Composable
    override fun Content() {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        TiebaExtendedTheme(colorsExt = uiState.themeColor) {
            TiebaLiteLocalProvider(
                habit = uiState.habitSettings ?: return@TiebaExtendedTheme, // Initializing ...
                uiSettings = uiState.uiSettings ?: return@TiebaExtendedTheme,
            ) {
                // 根级 Scaffold：官方 GlassDialog/OverlayDialog 的 renderInRootScaffold 契约要求
                // 存在根 Scaffold 渲染弹窗通道——剪贴板识别/电池优化等根级弹窗在它之外会注册进
                // 无人渲染的孤儿列表（点了没反应）。透明底，不改变视觉。
                MiuixScaffold(containerColor = Color.Transparent) {
                val setupFinished = if (welcomeScreen == null) {
                    uiState.uiSettings!!.setupFinished
                } else {
                    welcomeScreen == false // Override by Macrobenchmark
                }
                // Seed the root stack from the setup state: the wizard is a destination now, not a
                // separate activity, so an unfinished setup starts there.
                val rootBackStack = rememberNavBackStack<Destination>(
                    if (setupFinished) Destination.Main else Destination.Welcome
                )
                val rootNavigator = remember(rootBackStack) { NavDisplayAppNavigator(rootBackStack) }

                if (setupFinished) {
                    LaunchedDeepLinkEffect(rootNavigator)

                    StrongBox {
                        val preview by viewModel.previewInfoFlow.collectAsStateWithLifecycle()
                        ClipBoardDetectDialog(preview, viewModel::onClipBoardDetectDialogDismiss) {
                            val route: Destination = it.clipBoardLink.toRoute(avatarUrl = it.icon?.url)
                            rootNavigator.navigate(route)
                        }

                        if (uiState.autoSignRestricted) {
                            BatteryOpDialog(onOpenSettings = ::requestIgnoreBatteryOptimizations)
                        }
                    }
                } else {
                    intent.data = null
                }

                // 全应用共享一份形变状态（Matter 的 ImageMorphState）：信息流卡片、卡牌堆与
                // 看图浮层读的是同一份进度，展开/收拢才能接得上。
                val morphState = rememberMorphState()
                CompositionLocalProvider(LocalMorphState provides morphState) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        RootNavGraph(
                            backStack = rootBackStack,
                            navigator = rootNavigator,
                            settingsRepo = viewModel.settingsRepository,
                        )
                        // 看图页是主窗口里的一层形变叠层，不是独立 Activity：这样返回手势走的是
                        // 本窗口的分发链，图片还在加载时也能正常退出。
                        PhotoViewerHost()
                        // 视频的容器形变：与看图页同层，缩略图 → 全屏播放。
                        VideoViewerHost()
                    }
                }
                }
            }
        }
    }

    @Composable
    private fun TiebaExtendedTheme(
        colorsExt: ExtendedColorScheme,
        content: @Composable () -> Unit
    ) {
        val backgroundImage by viewModel.translucentThemeBackground.collectAsStateWithLifecycle()
        // Reduced motion is the only style now that the toggle is gone.
        val motionScheme = MotionScheme.standard()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onCase(backgroundImage == null) { background(colorsExt.colorScheme.background) }
        ) {
            if (backgroundImage != null) {
                TranslucentThemeBackground(Modifier.matchParentSize(), file = backgroundImage)
            }
            TiebaLiteTheme(colorSchemeExt = colorsExt, motionScheme, content = content)
        }
    }

    @Composable
    private fun LaunchedDeepLinkEffect(navigator: AppNavigator) {
        LaunchedEffect(pendingDeepLink) {
            pendingDeepLink?.let { request ->
                runCatching { deepLinkDestination(request) }
                    .getOrNull()
                    ?.let(navigator::navigate)
                pendingDeepLink = null
            }
        }

        LaunchedEffect(pendingAppLink) {
            pendingAppLink?.let {
                navigator.navigate(it)
                pendingAppLink = null
            }
        }
    }

    @NonRestartableComposable
    @Composable
    private fun TiebaLiteLocalProvider(
        habit: HabitSettings,
        uiSettings: UISettings,
        content: @Composable () -> Unit
    ) {
        val currentAccount by viewModel.account.collectAsStateWithLifecycle(initialValue = null)
        val videoPreviewState = if (!habit.hideMedia && habit.videoAutoplay) {
            rememberVideoPreviewState(viewModel.playerPool)
        } else {
            null
        }

        CompositionLocalProvider(
            LocalAccount provides currentAccount,
            LocalPbInlineContentCache provides rememberPbInlineContentCache(),
            LocalHabitSettings provides habit,
            LocalUISettings provides uiSettings,
            LocalVideoPreviewState provides videoPreviewState,
            content = content
        )
    }

    companion object {

        private fun Context.appLinkToNavRoute(uri: Uri): Destination? {
            return ClipBoardLinkDetector.parseDeepLink(uri)
                .onFailure {
                    toastShort(it.getErrorMessage())
                }
                .getOrNull()
                ?.toRoute()
        }

        @Composable
        private fun ClipBoardDetectDialog(
            preview: PreviewInfo?,
            onDismiss: () -> Unit,
            onOpen: (PreviewInfo) -> Unit
        ) {
            val dialogState = rememberDialogState()

            if (preview == null) return
            LaunchedEffect(Unit) {
                if (!dialogState.show) dialogState.show()
            }

            GlassDialog(
                show = dialogState.show,
                onDismissRequest = { dialogState.show = false },
                onDismissFinished = onDismiss,
                backdrop = LocalLiquidGlassPopupBackdrop.current,
                title = stringResource(id = R.string.title_dialog_clip_board_tieba_url),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MiuixTheme.colorScheme.outline),
                    shape = SquircleShape(SquircleCornerRadius.Medium)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        preview.icon?.let { icon ->
                            val iconShape = SquircleShape(SquircleCornerRadius.ExtraSmall)
                            if (icon.type == QuickPreviewUtil.Icon.TYPE_DRAWABLE_RES) {
                                Avatar(data = icon.res, size = Sizes.Medium, shape = iconShape)
                            } else {
                                Avatar(data = icon.url, size = Sizes.Medium, shape = iconShape)
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            preview.title?.let { title ->
                                MiuixText(text = title, style = MaterialTheme.typography.titleMedium)
                            }
                            preview.subtitle?.let { subtitle ->
                                MiuixText(text = subtitle, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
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
                            text = stringResource(id = R.string.btn_close),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                    GlassDialogButton(
                        onClick = {
                            onOpen(preview)
                            dialogState.show = false
                        },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary,
                    ) {
                        MiuixText(
                            text = stringResource(id = R.string.button_open),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                }
            }
        }

        @Composable
        private fun BatteryOpDialog(
            dialogState: DialogState = rememberDialogState(),
            onOpenSettings: () -> Unit
        ) {
            // Show dialog only once
            var dismissed by rememberSaveable { mutableStateOf(false) }
            if (dismissed) return

            LaunchedEffect(Unit) {
                delay(2000L)
                dialogState.show()
            }

            GlassDialog(
                show = dialogState.show,
                onDismissRequest = { dialogState.show = false },
                onDismissFinished = { dismissed = true },
                backdrop = LocalLiquidGlassPopupBackdrop.current,
                title = stringResource(id = R.string.title_ignore_battery_optimization),
                summary = stringResource(id = R.string.tip_auto_sign),
            ) {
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
                            onOpenSettings()
                            dialogState.show = false
                        },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Primary,
                    ) {
                        MiuixText(
                            text = stringResource(id = R.string.btn_open_settings),
                            style = MiuixTheme.textStyles.button,
                        )
                    }
                }
            }
        }
    }
}
