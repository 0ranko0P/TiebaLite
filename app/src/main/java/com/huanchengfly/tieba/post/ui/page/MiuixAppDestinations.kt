package com.huanchengfly.tieba.post.ui.page

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.page.chat.ChatPage
import com.huanchengfly.tieba.post.ui.page.dialogs.CopyTextDialogPage
import com.huanchengfly.tieba.post.ui.page.forum.ForumPage
import com.huanchengfly.tieba.post.ui.page.forum.ForumViewModel
import com.huanchengfly.tieba.post.ui.page.forum.detail.ForumDetailPage
import com.huanchengfly.tieba.post.ui.page.forum.detail.ForumDetailViewModel
import com.huanchengfly.tieba.post.ui.page.forum.rule.ForumRuleDetailPage
import com.huanchengfly.tieba.post.ui.page.forum.rule.ForumRuleDetailViewModel
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.ForumSearchPostPage
import com.huanchengfly.tieba.post.ui.page.forum.searchpost.ForumSearchPostViewModel
import com.huanchengfly.tieba.post.ui.page.history.HistoryPage
import com.huanchengfly.tieba.post.ui.page.hottopic.detail.TopicDetailPage
import com.huanchengfly.tieba.post.ui.page.hottopic.detail.TopicDetailViewModel
import com.huanchengfly.tieba.post.ui.page.hottopic.list.HotTopicListPage
import com.huanchengfly.tieba.post.ui.page.main.notifications.NotificationsPage
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsType
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPageBottomSheet
import com.huanchengfly.tieba.post.ui.page.reply.ReplyViewModel
import com.huanchengfly.tieba.post.ui.page.search.SearchPage
import com.huanchengfly.tieba.post.ui.page.settings.theme.AppThemePage
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsPage
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsSheetPage
import com.huanchengfly.tieba.post.ui.page.subposts.SubPostsViewModel
import com.huanchengfly.tieba.post.ui.page.thread.ThreadPage
import com.huanchengfly.tieba.post.ui.page.thread.ThreadViewModel
import com.huanchengfly.tieba.post.ui.page.threadstore.ThreadStorePage
import com.huanchengfly.tieba.post.ui.page.user.UserProfilePage
import com.huanchengfly.tieba.post.ui.page.user.UserProfileViewModel
import com.huanchengfly.tieba.post.ui.page.user.followlist.FansListPage
import com.huanchengfly.tieba.post.ui.page.user.followlist.FansListViewModel
import com.huanchengfly.tieba.post.ui.page.user.followlist.FollowListPage
import com.huanchengfly.tieba.post.ui.page.user.followlist.FollowListViewModel
import com.huanchengfly.tieba.post.ui.page.webview.WebViewPage
import com.huanchengfly.tieba.post.ui.widgets.compose.video.LocalVideoPreviewState
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder
import top.yukonga.miuix.kmp.nav.transition.NavTransitions
import androidx.compose.runtime.remember
import com.huanchengfly.tieba.post.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.ui.page.main.MainPage
import com.huanchengfly.tieba.post.ui.page.login.LoginDialog
import com.huanchengfly.tieba.post.ui.page.settings.settingsDestinations
import com.huanchengfly.tieba.post.ui.page.welcome.WelcomeScreen
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import com.huanchengfly.tieba.post.ui.common.NavDisplayAppNavigator
import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.nav.core.LocalNavTransitionScope
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import com.huanchengfly.tieba.post.ui.page.Destination

/**
 * Route registrations for the miuix-nav root display.
 *
 * Covers every destination that only needs [AppNavigator]. The few that still depend on the
 * androidx host (`Main`'s nested tab host, the Settings sub-graph, the `Login` dialog and
 * `Welcome`'s popUpTo(graph)) are registered by whichever host still owns them.
 */
internal fun NavEntryBuilder.appDestinations(navigator: AppNavigator) {
    entry<Destination.DetailRoot> { }

    entry<Destination.AppTheme> {
        AppThemePage(navigator)
    }

    entry<Destination.History> {
        HistoryPage(navigator)
    }

    entry<Destination.Notification> { route ->
        NotificationsPage(
            initialPage = NotificationsType.entries[route.type],
            navigator = navigator,
        )
    }

    entry<Destination.Chat> { route ->
        ChatPage(
            peerUid = route.peerUid,
            peerName = route.peerName,
            peerPortrait = route.peerPortrait,
            navigator = navigator,
        )
    }

    entry<Destination.Forum>(
        transition = NavTransitions.expansion(),
    ) { route ->
        ForumPage(
            forumName = route.forumName,
            avatarUrl = route.avatar,
            transitionKey = route.transitionKey,
            navigator = navigator,
            viewModel = hiltViewModel<ForumViewModel, ForumViewModel.Factory> { it.create(route) },
        )
    }

    entry<Destination.ForumDetail> { route ->
        ForumDetailPage(
            viewModel = hiltViewModel<ForumDetailViewModel, ForumDetailViewModel.Factory> { it.create(route) },
            onBack = { navigator.navigateUp() },
            onManagerClicked = { navigator.navigate(Destination.UserProfile(uid = it)) },
        )
    }

    entry<Destination.ForumRuleDetail> { route ->
        ForumRuleDetailPage(
            navigator = navigator,
            viewModel = hiltViewModel<ForumRuleDetailViewModel, ForumRuleDetailViewModel.Factory> { it.create(route) },
        )
    }

    entry<Destination.ForumSearchPost> { route ->
        ForumSearchPostPage(
            route.forumName,
            navigator,
            viewModel = hiltViewModel<ForumSearchPostViewModel, ForumSearchPostViewModel.Factory> { it.create(route) },
        )
    }

    // Official Expansion: the runtime records the tapped card through navTransitionSource and grows
    // that rectangle into the page.
    // Container colour is left unspecified: the host supplies it through
    // NavDisplayEffects.backdropColor (a composable context), which Expansion resolves after the
    // route-level value.
    entry<Destination.Thread>(
        transition = NavTransitions.expansion(),
    ) { route ->
        val vm: ThreadViewModel = hiltViewModel<ThreadViewModel, ThreadViewModel.Factory> { it.create(route) }
        ThreadPage(route.threadId, route.postId, route.from, navigator, vm)
    }

    entry<Destination.ThreadStore> {
        ThreadStorePage(navigator)
    }

    entry<Destination.SubPosts>(
        transition = NavTransitions.expansion(),
    ) { route ->
        val vm: SubPostsViewModel =
            hiltViewModel<SubPostsViewModel, SubPostsViewModel.Factory> { it.create(route) }
        if (route.isSheet) {
            SubPostsSheetPage(route, navigator, vm)
        } else {
            SubPostsPage(route, navigator, vm)
        }
    }

    entry<Destination.HotTopicList> {
        HotTopicListPage(navigator = navigator)
    }

    entry<Destination.HotTopicDetail> { route ->
        TopicDetailPage(
            navigator = navigator,
            viewModel = hiltViewModel<TopicDetailViewModel, TopicDetailViewModel.Factory> { it.create(route) },
        )
    }

    entry<Destination.Search> { route ->
        SearchPage(navigator = navigator, initialKeyword = route.keyword)
    }

    entry<Destination.UserFollowList> { route ->
        FollowListPage(
            uid = route.uid,
            navigator = navigator,
            viewModel = hiltViewModel<FollowListViewModel, FollowListViewModel.Factory> { it.create(route) },
        )
    }

    entry<Destination.UserFansList> { route ->
        FansListPage(
            uid = route.uid,
            navigator = navigator,
            viewModel = hiltViewModel<FansListViewModel, FansListViewModel.Factory> { it.create(route) },
        )
    }

    entry<Destination.UserProfile>(
        transition = NavTransitions.expansion(),
    ) { route ->
        with(route) {
            CompositionLocalProvider(LocalVideoPreviewState provides null) {
                UserProfilePage(
                    uid = uid,
                    avatar = avatar,
                    nickname = nickname,
                    username = username,
                    transitionKey = transitionKey,
                    navigator = navigator,
                    viewModel = hiltViewModel<UserProfileViewModel, UserProfileViewModel.Factory> { it.create(route) },
                    showPostsTab = showPostsTab,
                )
            }
        }
    }

    entry<Destination.WebView> { route ->
        WebViewPage(route.initialUrl, route.customClient, navigator)
    }

    entry<Destination.CopyText> { route ->
        CopyTextDialogPage(text = route.text, onBack = { navigator.navigateUp() })
    }

    entry<Destination.Reply> { route ->
        // The reply editor owns its own Scaffold: it draws full-window and hosts in-page glass dialogs.
        MiuixScaffold(containerColor = Color.Transparent) {
            ReplyPageBottomSheet(
                params = route,
                onBack = { navigator.navigateUp() },
                viewModel = hiltViewModel<ReplyViewModel, ReplyViewModel.Factory> { it.create(route) },
            )
        }
    }
}

/**
 * Every destination the app can render, in one place.
 *
 * Each host (root, supporting pane, standalone thread window) must register the SAME set: a host
 * that only knew [appDestinations] crashed with "No entry registered" as soon as a page pushed
 * one of the few routes that lived in the root host only (Login / Settings / Main / Welcome).
 */
internal fun NavEntryBuilder.allDestinations(
    navigator: AppNavigator,
    settingsRepo: SettingsRepository,
    /** True while the main page is the top of ITS stack (read on recomposition, not once). */
    isMainOnTop: () -> Boolean = { true },
) {
    appDestinations(navigator)

    entry<Destination.Main> {
        // The bottom bar steps aside exactly like the old per-destination AnimatedContent contract:
        // it hides the moment another destination covers the main page, and only comes back once the
        // navigation motion itself has finished (`isRunning` stays true through gesture + settle).
        val navScope = LocalNavTransitionScope.current
        MainPage(
            navigator = navigator,
            transitionSettled = isMainOnTop() && !navScope.isRunning,
        )
    }

    entry<Destination.Welcome> { WelcomeScreen(navigator) }

    entry<Destination.SettingsPage.Settings> { SettingsHost(settingsRepo) }

    entry<Destination.Login> {
        LoginDialog(navigator) {
            if (!navigator.canGoBack) {
                navigator.popToRoot()
                navigator.navigate(Destination.Main)
            } else {
                navigator.navigateUp()
            }
        }
    }

    // Settings pages are also reachable directly (the profile tab pushes e.g. AccountManage, OKSign
    // and About without going through Destination.Settings), so every host must be able to render
    // them — not only the nested display behind Destination.Settings.
    settingsDestinations(navigator, settingsRepo)
}

@Composable
private fun SettingsHost(settingsRepo: SettingsRepository) {
    val settingsBackStack = rememberNavBackStack<Destination.SettingsPage>(com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.Settings)
    val settingsNavigator = remember(settingsBackStack) { NavDisplayAppNavigator(settingsBackStack) }
    // Use the platform's actual corner; an unknown radius must not become a fixed page inset.
    val navCornerClipRadius = rememberNavSystemCornerRadius()
    NavDisplay(
        backStack = settingsBackStack,
        onBack = { settingsNavigator.navigateUp() },
        effects = NavDisplayEffects(
            cornerClipRadius = navCornerClipRadius,
            cornerClipMode = NavCornerClipMode.All,
            backdropColor = MiuixTheme.colorScheme.surface,
        ),
    ) {
        settingsDestinations(settingsNavigator, settingsRepo)
    }
}
