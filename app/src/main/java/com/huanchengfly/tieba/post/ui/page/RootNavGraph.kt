package com.huanchengfly.tieba.post.ui.page

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut







import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo
import com.huanchengfly.tieba.post.findActivity
import com.huanchengfly.tieba.post.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.ui.common.LocalAnimatedVisibilityScope
import com.huanchengfly.tieba.post.ui.common.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.ui.common.LocalSharedElementsEnabled
import com.huanchengfly.tieba.post.ui.common.NavTransitions
import com.huanchengfly.tieba.post.ui.common.tryLaunchWithKit
import com.huanchengfly.tieba.post.ui.common.canLaunchWithKit
import kotlinx.coroutines.launch
import com.huanchengfly.tieba.post.ui.page.dialogs.CopyTextDialogPage
import com.huanchengfly.tieba.post.ui.page.forum.ForumPage
import com.huanchengfly.tieba.post.ui.page.forum.detail.ForumDetailPage
import com.huanchengfly.tieba.post.ui.page.forum.rule.ForumRuleDetailPage
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.ForumSearchPostPage
import com.huanchengfly.tieba.post.ui.page.history.HistoryPage
import com.huanchengfly.tieba.post.ui.page.hottopic.detail.TopicDetailPage
import com.huanchengfly.tieba.post.ui.page.hottopic.list.HotTopicListPage
import com.huanchengfly.tieba.post.ui.page.login.LoginDialog
import com.huanchengfly.tieba.post.ui.page.main.MainPage
import com.huanchengfly.tieba.post.ui.page.main.notifications.NotificationsPage
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsType
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPageBottomSheet
import com.huanchengfly.tieba.post.ui.page.search.SearchPage
import com.huanchengfly.tieba.post.ui.page.settings.theme.AppThemePage
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsPage
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsSheetPage
import com.huanchengfly.tieba.post.ui.page.thread.ThreadFrom
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPage
import com.huanchengfly.tieba.post.ui.page.thread.ThreadViewModel
import com.huanchengfly.tieba.post.ui.page.threadstore.ThreadStorePage
import com.huanchengfly.tieba.post.ui.page.user.UserProfilePage
import com.huanchengfly.tieba.post.ui.page.user.followlist.FollowListPage
import com.huanchengfly.tieba.post.ui.page.user.followlist.FansListPage
import com.huanchengfly.tieba.post.ui.page.webview.WebViewPage
import com.huanchengfly.tieba.post.ui.page.welcome.WelcomeScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.video.LocalVideoPreviewState
import kotlin.reflect.KClass
import kotlin.reflect.KType
import com.huanchengfly.tieba.post.ui.page.forum.ForumViewModel
import com.huanchengfly.tieba.post.ui.page.forum.detail.ForumDetailViewModel
import com.huanchengfly.tieba.post.ui.page.forum.rule.ForumRuleDetailViewModel
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.ForumSearchPostViewModel
import com.huanchengfly.tieba.post.ui.page.hottopic.detail.TopicDetailViewModel
import com.huanchengfly.tieba.post.ui.page.reply.ReplyViewModel
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsViewModel
import com.huanchengfly.tieba.post.ui.page.user.UserProfileViewModel
import com.huanchengfly.tieba.post.ui.page.user.followlist.FansListViewModel
import com.huanchengfly.tieba.post.ui.page.user.followlist.FollowListViewModel
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.common.NavDisplayAppNavigator
import top.yukonga.miuix.kmp.nav.core.NavBackStack
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import com.huanchengfly.tieba.post.ui.page.settings.settingsDestinations
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius

const val TB_LITE_DOMAIN = "tblite"

/** 分栏阈值与帖子页内部双栏一致；再窄两栏都放不下。 */
private const val SUPPORTING_PANE_MIN_WIDTH_DP = WIDTH_DP_EXPANDED_LOWER_BOUND

/** 右栏占窗口的比例，和参考稿一致：列表略窄一点。 */
private const val SUPPORTING_PANE_FRACTION = 0.48f

@Composable
fun RootNavGraph(
    backStack: NavBackStack,
    navigator: AppNavigator,
    settingsRepo: SettingsRepository,
) {
    val supportsSupportingPane = LocalWindowAdaptiveInfo.current.windowSizeClass
        .isWidthAtLeastBreakpoint(SUPPORTING_PANE_MIN_WIDTH_DP)
    // 右栏是独立的 NavDisplay：两条栈互不干扰，结果通过 AppResultBus 共享。
    val paneBackStack = rememberNavBackStack<Destination>(Destination.DetailRoot)
    val paneNavigator = remember(paneBackStack) { NavDisplayAppNavigator(paneBackStack) }
    val paneOpen = supportsSupportingPane && paneBackStack.size > 1
    val paneAlpha by animateFloatAsState(
        targetValue = if (paneOpen) 1f else 0f,
        animationSpec = tween(180),
        label = "supporting-pane-alpha",
    )
    var lastThread by remember { mutableStateOf<Destination.Thread?>(null) }
    // staticCompositionLocalOf 不会因值变化刷新读取方，所以走稳定 lambda + 最新值。
    val supportsPane by rememberUpdatedState(supportsSupportingPane)
    val context = LocalContext.current
    val kitScope = rememberCoroutineScope()
    val openThread: (Destination.Thread) -> Unit = remember(navigator, paneBackStack, context, kitScope) {
        { route ->
            val kitActivity = if (!supportsPane && canLaunchWithKit(route.threadId)) context.findActivity() else null
            if (kitActivity != null) {
                kitScope.launch {
                    if (!tryLaunchWithKit(kitActivity, route)) navigator.navigate(route)
                }
            } else if (supportsPane) {
                lastThread = route
                // miuix-nav 要求栈内 key 唯一：切换帖子先回到空根，再压入新值。
                while (paneBackStack.size > 1) paneBackStack.removeAt(paneBackStack.lastIndex)
                paneBackStack.add(route)
            } else {
                navigator.navigate(route)
            }
        }
    }

    // 右栏收起：帖子页写入 AppResultBus 的结果与左侧共享，这里只需通知列表重新消费。
    LaunchedEffect(paneOpen) {
        if (supportsSupportingPane && !paneOpen) ThreadResultSignal.notifyChanged()
    }

    // 转到窄屏（旋转/分屏）：把右栏帖子交回根栈，别让它凭空消失。
    LaunchedEffect(supportsSupportingPane) {
        if (!supportsSupportingPane) {
            if (paneOpen) {
                lastThread?.let { navigator.navigate(it) }
                while (paneBackStack.size > 1) paneBackStack.removeAt(paneBackStack.lastIndex)
            }
            lastThread = null
        }
    }

    // Follow the platform's actual screen corners. An unknown radius is not evidence of a
    // rounded display: keeping 0.dp lets Expansion finish flush with a rectangular window.
    val navCornerClipRadius = if (context.findActivity()?.isInMultiWindowMode == true) {
        0.dp
    } else {
        rememberNavSystemCornerRadius()
    }
    SharedTransitionLayout {
        CompositionLocalProvider(LocalThreadOpener provides openThread) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(if (paneOpen) 1f - SUPPORTING_PANE_FRACTION else 1f)
                        .fillMaxHeight()
                ) {
                    NavDisplay(
                        backStack = backStack,
                        onBack = { navigator.navigateUp() },
                        effects = NavDisplayEffects(
                            // Expansion uses this only while moving; settled pages are unclipped.
                            cornerClipRadius = navCornerClipRadius,
                            cornerClipMode = NavCornerClipMode.All,
                            backdropColor = MiuixTheme.colorScheme.surface,
                        ),
                    ) {
                        allDestinations(
                            navigator = navigator,
                            settingsRepo = settingsRepo,
                            isMainOnTop = { backStack.lastOrNull() is Destination.Main },
                        )
                    }
                }

                if (supportsSupportingPane) {
                    if (paneOpen) {
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 1.dp,
                            color = MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.6f),
                        )
                    }
                    // 右栏一直参与组合：宿主先挂上，点击时才能直接压栈；关闭时权重近似 0。
                    Box(
                        modifier = Modifier
                            .weight(if (paneOpen) SUPPORTING_PANE_FRACTION else 0.0001f)
                            .fillMaxHeight()
                            .graphicsLayer { alpha = paneAlpha }
                    ) {
                        CompositionLocalProvider(LocalSharedElementsEnabled provides false) {
                            BoxWithConstraints {
                                val paneSizeClass = remember(maxWidth, maxHeight) {
                                    WindowSizeClass.compute(
                                        maxWidth.value.coerceAtLeast(1f),
                                        maxHeight.value.coerceAtLeast(1f),
                                    )
                                }
                                CompositionLocalProvider(LocalPaneWindowSizeClass provides paneSizeClass) {
                                    NavDisplay(
                                        backStack = paneBackStack,
                                        onBack = { paneNavigator.navigateUp() },
                                        effects = NavDisplayEffects(
                                            // The pane is an interior surface, not the full screen, so the
                                            // official rule keeps its moving frame square: screen-corner
                                            // clipping is reserved for full-window hosts.
                                            cornerClipMode = NavCornerClipMode.All,
                                            backdropColor = MiuixTheme.colorScheme.surface,
                                        ),
                                    ) {
                                        allDestinations(paneNavigator, settingsRepo)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
