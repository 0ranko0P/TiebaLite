package com.huanchengfly.tieba.post.ui.page.thread

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle



import com.huanchengfly.tieba.post.MainViewModel
import com.huanchengfly.tieba.post.arch.BaseComposeActivity
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.page.settings.theme.TranslucentThemeBackground
import com.huanchengfly.tieba.post.ui.common.LocalPbInlineContentCache
import com.huanchengfly.tieba.post.ui.common.LocalThreadKitWindow
import com.huanchengfly.tieba.post.ui.common.PbInlineContentCache.Companion.rememberPbInlineContentCache
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.LocalThreadOpener
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewerHost
import com.huanchengfly.tieba.post.ui.page.videoview.VideoViewerHost
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.LocalMorphState
import com.huanchengfly.tieba.post.ui.widgets.compose.morph.rememberMorphState
import com.huanchengfly.tieba.post.ui.widgets.compose.video.LocalVideoPreviewState
import com.huanchengfly.tieba.post.ui.widgets.compose.video.rememberVideoPreviewState
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.LocalUISettings
import com.huanchengfly.tieba.post.utils.LocalAccount
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.snapshotFlow
import com.huanchengfly.tieba.post.ui.common.NavDisplayAppNavigator
import com.huanchengfly.tieba.post.ui.page.allDestinations
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import androidx.compose.ui.unit.dp

/**
 * ITGSA 一镜到底的帖子承载窗口。
 *
 * Kit 的动画契约是跨 Activity 的 `ActivityOptions`，而主窗口是 singleTask 单 Activity
 * 架构——帖子页在这里以二级窗口形态出现，打开动画由 ROM 在两个窗口之间完成。
 *
 * 窗口内复用 [appDestinations] 建一个以 [Destination.DetailRoot]（空目的地）起图的
 * 导航宿主：进场即压入目标帖子；帖内二级跳转（楼层、吧页、用户页）在窗口内导航；
 * 返回到空根时 finish，由 Kit 播放返回一镜到底。
 */
@AndroidEntryPoint
class ThreadActivity : BaseComposeActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    private var openedByKit = false
    private var backOverrideApplied = false
    private lateinit var route: Destination.Thread

    override fun onCreate(savedInstanceState: Bundle?) {
        // 供组合读取的字段先就位，再进 super（Content() 在其中同步组合）。
        openedByKit = intent.getBooleanExtra(EXTRA_OPENED_BY_KIT, false)
        route = Json.decodeFromString(
            intent.getStringExtra(EXTRA_ROUTE) ?: error("ThreadActivity started without route"),
        )
        super.onCreate(savedInstanceState)
    }

    override fun finish() {
        if (openedByKit && !backOverrideApplied) {
            backOverrideApplied = true
            // 兜底 try-catch：override 侧异常不能阻断 super.finish()（否则页面卡死在详情页）。
            runCatching { SharedViewKitBridge.overrideBackTransition(this) }
        }
        super.finish()
    }

    @Composable
    override fun Content() {
        val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
        val habit = uiState.habitSettings ?: return
        val uiSettings = uiState.uiSettings ?: return
        val currentAccount by mainViewModel.account.collectAsStateWithLifecycle(initialValue = null)

        // 透明壁纸主题：与主窗口同构——先铺壁纸（或纯色底），再进主题。
        // 少了这层，Kit 窗口在透明主题下会直接透视到主窗口的列表。
        val backgroundImage by mainViewModel.translucentThemeBackground.collectAsStateWithLifecycle()
        val motionScheme = MotionScheme.standard()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onCase(backgroundImage == null) {
                    background(uiState.themeColor.colorScheme.background)
                }
        ) {
            if (backgroundImage != null) {
                TranslucentThemeBackground(Modifier.matchParentSize(), file = backgroundImage)
            }
            TiebaLiteTheme(colorSchemeExt = uiState.themeColor, motionScheme = motionScheme) {
            val videoPreviewState = if (!habit.hideMedia && habit.videoAutoplay) {
                rememberVideoPreviewState(mainViewModel.playerPool)
            } else {
                null
            }
            CompositionLocalProvider(
                LocalAccount provides currentAccount,
                LocalPbInlineContentCache provides rememberPbInlineContentCache(),
                LocalHabitSettings provides habit,
                LocalUISettings provides uiSettings,
                LocalVideoPreviewState provides videoPreviewState,
                LocalThreadKitWindow provides true,
            ) {
                val morphState = rememberMorphState()
                CompositionLocalProvider(LocalMorphState provides morphState) {
                    // miuix-nav host: the stack starts at the empty placeholder root and the
                    // requested thread is pushed on top, exactly like the previous graph.
                    val backStack = rememberNavBackStack<Destination>(Destination.DetailRoot)
                    val navigator = remember(backStack) {
                        NavDisplayAppNavigator(backStack) { this@ThreadActivity.finish() }
                    }

                    LaunchedEffect(backStack) {
                        backStack.add(route)
                        // Returning to the placeholder root means the thread was closed.
                        snapshotFlow { backStack.lastOrNull() }.collect { current ->
                            if (current is Destination.DetailRoot) this@ThreadActivity.finish()
                        }
                    }

                    // Follow actual window corners. Expansion owns its moving frame; it must
                    // finish flush with this window rather than inherit a guessed 32.dp radius.
                    val navCornerClipRadius = if (isInMultiWindowMode) 0.dp else rememberNavSystemCornerRadius()
                    val opener: (Destination.Thread) -> Unit = remember(navigator) {
                        { target -> navigator.navigate(target) }
                    }
                    CompositionLocalProvider(LocalThreadOpener provides opener) {
                        SharedTransitionLayout {
                            Box(modifier = Modifier.fillMaxSize()) {
                                NavDisplay(
                                    backStack = backStack,
                                    onBack = { navigator.navigateUp() },
                                    effects = NavDisplayEffects(
                                        cornerClipRadius = navCornerClipRadius,
                                        cornerClipMode = NavCornerClipMode.All,
                                        backdropColor = MaterialTheme.colorScheme.surface,
                                    ),
                                ) {
                                    allDestinations(
                                        navigator = navigator,
                                        settingsRepo = mainViewModel.settingsRepository,
                                    )
                                }
                                PhotoViewerHost()
                                VideoViewerHost()
                            }
                        }
                    }
                }
            }
        }
        }
    }

    companion object {
        const val EXTRA_ROUTE = "threadRoute"
        const val EXTRA_OPENED_BY_KIT = "openedByKit"
    }
}
