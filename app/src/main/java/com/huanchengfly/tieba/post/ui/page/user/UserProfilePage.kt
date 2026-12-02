package com.huanchengfly.tieba.post.ui.page.user

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import com.huanchengfly.tieba.post.ui.miuix.AppSegmentedTabRow
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.theme.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import com.huanchengfly.tieba.post.theme.ProvideMiuixTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.LaunchedEffect
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.goToActivity
import com.huanchengfly.tieba.post.models.database.UserProfile
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.miuix.MiuixProgressiveBlurBar
import com.huanchengfly.tieba.post.ui.miuix.ProvideRecordingBackdrop
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixScaffoldBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import com.huanchengfly.tieba.post.ui.common.LocalAnimatedVisibilityScope
import com.huanchengfly.tieba.post.ui.common.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.ui.common.animateEnterExit
import com.huanchengfly.tieba.post.ui.common.theme.compose.block
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.common.theme.compose.onCase
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isLooseWindowWidth
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowHeightCompact
import com.huanchengfly.tieba.post.ui.models.user.PermissionList
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewActivity
import com.huanchengfly.tieba.post.ui.page.user.edit.EditProfileActivity
import com.huanchengfly.tieba.post.ui.page.user.likeforum.UserLikeForumPage
import com.huanchengfly.tieba.post.ui.page.user.post.UserPostPage
import com.huanchengfly.tieba.post.ui.page.user.thread.UserThreadPage
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.miuix.GlassTopBarScrollIcon
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Chip
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.staticTopBarHeight
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.MoreMenuItem
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.TipScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.placeholder
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPreference
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerListStates
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerStaggeredGridStates
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.DefaultLoadingScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreenScope
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import com.huanchengfly.tieba.post.utils.TiebaUtil
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class Tab(val titleRes: Int) {
    THREADS(R.string.title_profile_threads),

    POSTS(R.string.title_profile_posts),

    FORUMS(R.string.title_profile_forums);

    fun formatTitle(number: Int, context: Context): String {
        return context.getString(titleRes, if (number > 0) number.getShortNumString() else " ")
    }
}

private typealias TabWithTitle = Pair<Tab, String>

/** The default size of an avatar in [UserProfileDetail] */
private val AvatarLandscapeSize: Dp
    @Composable @ReadOnlyComposable get() = if (isWindowHeightCompact()) 96.dp else 144.dp

/** The avatar size in the [ProfileHeaderBlock] */
private val UserAvatarSize = 88.dp

/** Whether to use landscape layout or not */
private val ContentLandscapeLayout: Boolean
    @Composable @ReadOnlyComposable get() = isLooseWindowWidth()

@Composable
fun UserProfilePage(
    uid: Long,
    avatar: String?,
    nickname: String?,
    username: String?,
    transitionKey: String?,
    navigator: AppNavigator,
    showPostsTab: Boolean = false,
    viewModel: UserProfileViewModel,
) {
    val context = LocalContext.current
    val onBack: () -> Unit = navigator::navigateUp
    val snackbarHostState = rememberSnackbarHostState()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    viewModel.uiEvent.collectUiEventWithLifecycle {
        val uiMessage = when (it) {
            is UserProfileUiEvent.FollowSuccess -> it.message

            is UserProfileUiEvent.FollowFailed -> getString(R.string.toast_like_failed, it.message)

            is UserProfileUiEvent.UnfollowFailed -> getString(R.string.toast_unlike_failed, it.message)

            is UserProfileUiEvent.PermissionListException -> getString(R.string.toast_ban_interact_failed, it.message)

            is CommonUiEvent.Toast -> it.message.toString()

            else -> Unit
        }
        if (uiMessage is String) {
            snackbarHostState.newestSnackbarData()?.dismiss()
            snackbarHostState.showSnackbar(uiMessage)
        }
    }

    StateScreen(
        isLoading = uiState.isRefreshing || uiState.userProfile == null,
        error = uiState.error,
        onReload = viewModel::onRefresh,
        // The loading page already draws an edge-to-edge background and its TopAppBar applies the
        // status-bar inset. StateScreen's default systemBars padding would inset the entire page a
        // second time, exposing the previous page above and below it during navigation.
        screenPadding = PaddingValues.Zero,
        loadingScreen = {
            LoadingScreen(
                modifier = Modifier,
                onBack = onBack,
            )
        }
    ) {
        val userProfile = uiState.userProfile ?: return@StateScreen
        val account = LocalAccount.current
        val isSelf = account?.uid == uid
        val blockState by viewModel.blockState.collectAsStateWithLifecycle()
        val onAppealClicked: (() -> Unit)? = {
            navigator.navigate(Destination.WebView("https://c.tieba.baidu.com/mo/q/userappeal"))
        }.takeIf { isSelf }
        val onNavigateFollowList: () -> Unit = {
            navigator.navigate(Destination.UserFollowList(uid))
        }
        val onNavigateFansList: () -> Unit = {
            navigator.navigate(Destination.UserFansList(uid))
        }

        val permList = uiState.permList
        val permissionDialogState = rememberDialogState()
        if (permissionDialogState.show && permList != null) {
            PermissionSettingDialog(
                dialogState = permissionDialogState,
                initialPermissionList = permList,
                isLoading = uiState.isLoadingPermList,
                onConfirm = { updatedBean ->
                    viewModel.setUserBlack(updatedBean)
                        .invokeOnCompletion { permissionDialogState.show = false }
                }
            )
        }

        val tabs: List<TabWithTitle> = remember {
            Tab.entries.mapNotNull {
                when(it) {
                    Tab.THREADS -> it to it.formatTitle(userProfile.thread, context)

                    Tab.POSTS -> (it to it.formatTitle(userProfile.post, context)).takeIf { isSelf }

                    Tab.FORUMS -> it to it.formatTitle(userProfile.forum, context)
                }
            }
        }

        // Land on the 回贴 tab when requested; falls back to the first tab for other users
        // where the posts tab is not part of [tabs]
        val initialPage = if (showPostsTab) {
            tabs.indexOfFirst { it.first == Tab.POSTS }.coerceAtLeast(0)
        } else {
            0
        }
        val pagerState = rememberPagerState(initialPage = initialPage) { tabs.size }
        val lazyListStates = rememberPagerListStates(tabs.size)
        // 帖子/回贴 are thread feeds and run on staggered grids; 关注吧 stays a plain list.
        val lazyGridStates = rememberPagerStaggeredGridStates(tabs.size)

        // 竖屏：表头（资料卡 + 标签行）作为每页列表的首个 item 随列表滚动——经典个人页
        // 形态，位置与列表天然同步。旧的"悬浮表头 + dispatchRawDelta/onPostScroll 双路
        // 手工同步"在换页与惯性时会与各页列表位置脱钩，出现两份内容的重影。
        // 标签行玻璃采一层纯页面底色（列表项内不能采含自己的整层录制层 → 自引用崩溃）。
        // 资料卡（身份/统计/简介）是每页列表的首个 item：滚动时滑进玻璃顶栏下，
        // 被顶栏的渐进模糊吃掉（官方 Glass 页形态）。标签行钉在顶栏里（见 profileTopBar）。
        val profileHeader: @Composable () -> Unit = {
            // 不再额外加 horizontal padding：各页列表的 contentPadding 已有 16dp 内缩，
            // 双层叠加会让资料卡比列表项窄一圈（与下方吧卡片不同宽）。
            ProfileHeaderBlock(
                profile = userProfile,
                block = blockState,
                transitionKey = transitionKey,
                onNavigateFollowList = onNavigateFollowList,
                onNavigateFansList = onNavigateFansList,
                onAppealClicked = onAppealClicked,
            )
        }
        val pagerContents: List<@Composable (Boolean, PaddingValues) -> Unit> = tabs.mapIndexed { i, (tab, _) ->
            { fluid: Boolean, contentPadding: PaddingValues ->
                val lazyListState = lazyListStates[i]
                val lazyGridState = lazyGridStates[i]
                when (tab) {
                    Tab.THREADS -> UserThreadPage(uid, fluid, lazyGridState, contentPadding, header = profileHeader)

                    Tab.POSTS -> UserPostPage(uid, fluid, lazyGridState, contentPadding, header = profileHeader)

                    Tab.FORUMS -> when {
                        !isSelf && userProfile.privateForum -> UserPageHide(hiddenTab = tab)

                        userProfile.forum == 0 -> UserPageEmpty()

                        else -> UserLikeForumPage(uid, fluid, lazyListState, contentPadding, header = profileHeader)
                    }
                }
            }
        }

        // Captured pager content feeds the top bar's progressive blur and the tab pills' glass fill
        val barBackdrop = rememberMiuixBarBackdrop()
        val movablePager = movableContentOf<Modifier, Boolean, PaddingValues> { modifier, fluid, contentPadding ->
            HorizontalPager(
                pagerState,
                (Modifier.fillMaxSize() then modifier)
                    .miuixLayerBackdrop(barBackdrop),
                key = { it },
            ) {
                ProvideNavigator(navigator) {
                    pagerContents[it](fluid, contentPadding)
                }
            }
        }

        val contentLandscapeLayout = ContentLandscapeLayout
        // Exit-until-collapsed behavior: the header cards slide away as the pager lists scroll
        // down, and expand back when the list reaches its top
        val scrollBehavior = MiuixScrollBehavior(
            state = rememberTopAppBarState(initialHeightOffsetLimit = 0f),
        )

        // —— 竖屏：官方 Glass 顶栏形态 ——
        // GlassTopAppBar：大标题昵称随滚动收进紧凑标题（官方 largeTitle 收起 + 模糊），
        // 玻璃标签行钉在 bottomContent（单份、官方动效）；资料卡进各页列表，滑到栏下
        // 被渐进模糊吃掉。无任何手写滚动同步。

        val onActionClicked = {
            when {
                isSelf -> context.goToActivity<EditProfileActivity>()

                userProfile.following -> viewModel.onUnFollowClicked()

                else -> viewModel.onFollowClicked()
            }
        }.takeUnless { uiState.isRefreshing || account == null }

        // 顶栏只保留标题行。竖屏下它不再占据 Scaffold 的 topBar 槽，而是叠在内容层之上：
        // 资料卡因此可以滑进栏下面，由渐进模糊吃掉。放进槽里时资料卡属于栏自己的子树，
        // 模糊层采不到自己的兄弟内容，只能被硬边裁掉——这正是"滑到底才有模糊"的成因。
        // 顶栏采样 Scaffold 的全屏捕获（栏本身在录制层之外，不会自引用）。
        // 页面自建的 rememberMiuixBarBackdrop 在这里只用于列表层，供标签行玻璃采样。
        val profileTopBar: @Composable () -> Unit = {
            val barBlurBackdrop = rememberMiuixScaffoldBackdrop()
            val barScope = rememberCoroutineScope()
            GlassTopAppBar(
                title = userProfile.nickname ?: userProfile.name,
                largeTitle = userProfile.nickname ?: userProfile.name,
                progressiveBlur = true,
                backdrop = barBlurBackdrop,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    AnimatedBackButton(
                        onBackPressed = onBack,
                        isContentScrolled = { scrollBehavior.state.contentOffset < 0f },
                        backdrop = barBlurBackdrop,
                    )
                },
                actions = {
                    if (uiState.isRequestingFollow) {
                        CircularProgressIndicator(
                            modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else if (onActionClicked != null && !isSelf) {
                        // 自己主页的「编辑资料」挪进 ⋮ 菜单；关注/取消关注仍是顶栏动作
                        TextButton(
                            text = if (userProfile.following) {
                                stringResource(id = R.string.button_unfollow)
                            } else {
                                stringResource(id = R.string.button_follow)
                            },
                            onClick = onActionClicked
                        )
                    }

                    ClickMenu(
                        menuContent = {
                            TextMenuItem(
                                text = R.string.btn_refresh,
                                onClick = viewModel::onRefresh
                            )
                            if (isSelf && onActionClicked != null) {
                                TextMenuItem(
                                    text = R.string.menu_edit_info,
                                    onClick = onActionClicked
                                )
                            }
                            if (!isSelf) {
                                if (account != null) {
                                    TextMenuItem(
                                        text = R.string.chat_send_message,
                                        onClick = {
                                            navigator.navigate(
                                                Destination.Chat(
                                                    peerUid = uid,
                                                    peerName = userProfile.nickname ?: userProfile.name,
                                                    peerPortrait = userProfile.portrait,
                                                )
                                            )
                                        }
                                    )
                                }
                                val isInBlackList = blockState == UserBlockState.Blacklisted
                                val isInWhiteList = blockState == UserBlockState.Whitelisted
                                TextMenuItem (
                                    text = if (isInBlackList) R.string.title_remove_black else R.string.title_add_black,
                                    onClick = viewModel::onUserBlacklisted
                                )
                                TextMenuItem(
                                    text = if (isInWhiteList) R.string.title_remove_white else R.string.title_add_white,
                                    onClick = viewModel::onUserWhitelisted
                                )
                                if (permList != null) {
                                    TextMenuItem(text = R.string.menu_ban_user, onClick = permissionDialogState::show)
                                }
                            }
                        },
                        glassBackdrop = barBlurBackdrop,
                        isContentScrolled = { scrollBehavior.state.contentOffset < 0f },
                        content = MoreMenuItem,
                    )
                },
                bottomContent = {
                    // 官方玻璃标签行：钉在顶栏 bottomContent，玻璃采样走 GlassTopAppBar
                    // 自己的 context（栏内自带 backdrop 与模糊，无需页面层传参）。
                    // AGSL 不可用的设备回退官方 miuix-ui TabRow 平面态。
                    val profileTabLabels = tabs.map { it.second }
                    if (barBlurBackdrop != null) {
                        GlassSegmentedTabRow(
                            tabs = profileTabLabels,
                            selectedIndex = pagerState.currentPage,
                            onSelect = { i ->
                                barScope.launch { pagerState.animateScrollToPage(i) }
                            },
                            backdrop = barBlurBackdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 8.dp),
                        )
                    } else {
                        TabRow(
                            tabs = profileTabLabels,
                            selectedTabIndex = pagerState.currentPage,
                            onTabSelected = { i ->
                                barScope.launch { pagerState.animateScrollToPage(i) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                                .padding(bottom = 8.dp),
                        )
                    }
                },
            )
        }

        MyScaffold(
            topBar = { profileTopBar() },
            snackbarHostState = snackbarHostState,
        ) { paddingValues ->
            if (contentLandscapeLayout) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        // Reserve the bar's height here: unlike portrait, the landscape header lives
                        // in this column instead of inside the top bar, so without the top inset the
                        // cards and the tab row get drawn underneath the bar. The bottom inset is
                        // handled per pane so both scroll behind the floating gesture handle.
                        .padding(top = paddingValues.calculateTopPadding())
                ) {
                    Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.5f)
                                .overScrollVertical()
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    start = 16.dp,
                                    top = 16.dp,
                                    end = 16.dp,
                                    bottom = 16.dp + paddingValues.calculateBottomPadding(),
                                )
                        ) {
                            // Reuse the portrait header so both orientations share one look:
                            // identity card, stat card, intro card.
                            ProfileHeaderBlock(
                                profile = userProfile,
                                block = blockState,
                                transitionKey = transitionKey,
                                onNavigateFollowList = onNavigateFollowList,
                                onNavigateFansList = onNavigateFansList,
                                onAppealClicked = onAppealClicked,
                            )
                        }

                        // Feed pane: the pager runs full-height behind the tab row so list
                        // content scrolls under the pills, where the progressive blur band
                        // softens it. The pager's own top content padding keeps the first
                        // item below the pills at rest.
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            movablePager(
                                Modifier.fillMaxSize(),
                                true,
                                PaddingValues(
                                    top = 40.dp, // GlassSegmentedTabRow 默认高度
                                    bottom = paddingValues.calculateBottomPadding(),
                                ),
                            )

                            MiuixProgressiveBlurBar(
                                backdrop = barBackdrop,
                                blurProgress = { 1f },
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    UserProfileTabRow(
                                        tabs = tabs,
                                        pagerState = pagerState,
                                        modifier = Modifier.align(Alignment.Center),
                                        backdrop = barBackdrop,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // 竖屏：资料卡在每页列表首 item，滚动时滑进玻璃顶栏下被渐进模糊吃掉；
                // pager 挂 scrollBehavior 链，列表滚动驱动大标题收起。
                movablePager(
                    Modifier
                        .fillMaxSize()
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    false,
                    PaddingValues(
                        top = paddingValues.calculateTopPadding(),
                        bottom = paddingValues.calculateBottomPadding(),
                    ),
                )
            }
        }
    }
}

/**
 * Static profile header, matching the "我的" page structure. The information is split across
 * separate Miuix group cards to keep the layout airy: stats and intro details. The identity card
 * (avatar + nickname) is intentionally gone — the Glass top bar's large title already shows the
 * nickname right above the tab row, and keeping the card duplicated it directly below.
 */
@Composable
private fun ProfileHeaderBlock(
    modifier: Modifier = Modifier,
    profile: UserProfile,
    block: UserBlockState,
    transitionKey: String?,
    onNavigateFollowList: () -> Unit,
    onNavigateFansList: () -> Unit,
    onAppealClicked: (() -> Unit)?,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProfileStatCard(
            profile = profile,
            onNavigateFollowList = onNavigateFollowList,
            onNavigateFansList = onNavigateFansList,
        )

        // Intro card: signature, verifications, gender / ID / IP chips
        Card(modifier = Modifier.fillMaxWidth()) {
            UserIntro(
                modifier = Modifier.padding(16.dp),
                profile = profile,
                landscape = false,
                onAppealClicked = onAppealClicked,
            )
        }
    }
}

private data class ProfileStatEntry(val label: String, val value: String, val onClick: (() -> Unit)?)

/**
 * Grouped Miuix stat card: 关注 / 粉丝 / 获赞 / 吧龄 in four columns, mirroring the "我的" page
 * stat card. 关注 and 粉丝 navigate to their list pages.
 */
@Composable
private fun ProfileStatCard(
    profile: UserProfile,
    onNavigateFollowList: () -> Unit,
    onNavigateFansList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val stats = remember(profile.follow, profile.fans, profile.agree, profile.tbAge) {
        listOf(
            ProfileStatEntry(
                label = context.getString(R.string.text_stat_follow),
                value = profile.follow.getShortNumString(),
                onClick = onNavigateFollowList,
            ),
            ProfileStatEntry(
                label = context.getString(R.string.text_stat_fans),
                value = profile.fans.getShortNumString(),
                onClick = onNavigateFansList,
            ),
            ProfileStatEntry(
                label = context.getString(R.string.text_stat_agrees),
                value = profile.agree.getShortNumString(),
                onClick = null,
            ),
            ProfileStatEntry(
                label = context.getString(R.string.text_stat_tbage),
                value = context.getString(R.string.text_profile_tb_age, profile.tbAge),
                onClick = null,
            ),
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            stats.forEach { (label, value, onClick) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .onNotNull(onClick) { clickable(onClick = it) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MiuixText(
                        text = value,
                        style = MiuixTheme.textStyles.title3,
                        maxLines = 1,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    MiuixText(
                        text = label,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
            }
        }
    }
}

@Composable
private fun UserProfileTabRow(
    tabs: List<TabWithTitle>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
) {
    val coroutineScope = rememberCoroutineScope()

    val profileTabs = tabs.map { it.second }
    // 官方 miuix-glass GlassSegmentedTabRow（miuix 默认高度，与动态页同款）；AGSL 不可用时
    // 回退官方 miuix-ui TabRow 平面态
    AppSegmentedTabRow(
        tabs = profileTabs,
        selectedIndex = pagerState.currentPage,
        onSelect = { i ->
            coroutineScope.launch {
                if (abs(pagerState.currentPage - i) > 1) {
                    pagerState.scrollToPage(i)
                } else {
                    pagerState.animateScrollToPage(i)
                }
            }
        },
        backdrop = backdrop,
        modifier = modifier.padding(horizontal = 16.dp),
    )
}

@Composable
private fun UserAvatar(modifier: Modifier = Modifier, avatar: String?, uid: Long, transitionKey: String?) {
    if (avatar.isNullOrEmpty()) {
        Box(modifier = modifier.placeholder(shape = CircleShape))
    } else {
        val context = LocalContext.current
        Avatar(
            modifier = modifier
                .clickableNoIndication {
                    PhotoViewActivity.launchSinglePhoto(context, url = avatar)
                }
                .onNotNull(avatar) { sharedUserAvatar(uid = uid, extraKey = transitionKey) },
            data = avatar
        )
    }
}

@Composable
private fun AnimatedBackButton(
    modifier: Modifier = Modifier,
    onBackPressed: () -> Unit,
    isContentScrolled: () -> Boolean,
    backdrop: Backdrop? = null,
) {
    GlassTopBarScrollIcon(
        modifier = modifier.animateEnterExit(
            zIndexInOverlay = 0f,
            animatedVisibilityScope = LocalAnimatedVisibilityScope.current,
            sharedTransitionScope = LocalSharedTransitionScope.current,
            enter = fadeIn(),
            exit = fadeOut(
                animationSpec = tween(durationMillis = 150)
            ) + slideOutHorizontally { -it }
        ),
        onClick = onBackPressed,
        isContentScrolled = isContentScrolled,
        backdrop = backdrop,
    ) {
        Icon(
            imageVector = AppIcons.ChevronBackward,
            contentDescription = stringResource(id = com.huanchengfly.tieba.post.R.string.button_back),
            tint = MiuixTheme.colorScheme.onSurface,
        )
    }
}

@NonRestartableComposable
@Composable
private fun NameText(
    modifier: Modifier = Modifier,
    name: String,
    block: UserBlockState = UserBlockState.None,
    style: TextStyle = LocalTextStyle.current
) {
    MiuixText(
        text = name,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurface,
        autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = style.fontSize),
        maxLines = 1,
        overflow = TextOverflow.MiddleEllipsis,
        textDecoration = TextDecoration.LineThrough.takeIf { block == UserBlockState.Blacklisted },
        style = style
    )
}

@Composable
private fun Nickname(
    modifier: Modifier = Modifier,
    nickname: String?,
    transitionKey: String? = null,
    block: UserBlockState = UserBlockState.None
) {
    NameText(
        modifier = modifier.block {
            if (nickname.isNullOrEmpty()) {
                placeholder()
            } else {
                sharedUserNickname(nickname = nickname, extraKey = transitionKey)
            }
        },
        name = nickname ?: stringResource(R.string.app_name),
        block = block,
    )
}

@Composable
private fun Username(
    modifier: Modifier = Modifier,
    username: String,
    transitionKey: String? = null,
    block: UserBlockState = UserBlockState.None,
) {
    NameText(
        modifier = modifier.sharedUsername(username, extraKey = transitionKey),
        name = remember { "(${username})" },
        block = block,
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun StatText(modifier: Modifier = Modifier, title: String, num: String) {
    Column (
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MiuixText(text = title, color = MaterialTheme.colorScheme.onSurfaceVariant)

        MiuixText(text = num, color = LocalContentColor.current, fontWeight = FontWeight.Bold)
    }
}

/**
 * 显示吧主认证, 大神认证
 * */
@Composable
private fun VerifiedText(modifier: Modifier = Modifier, verify: String) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        val tintColor = MaterialTheme.colorScheme.primary
        Icon(
            imageVector = AppIcons.SecurityStatus,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = tintColor,
        )
        MiuixText(
            text = verify,
            style = MaterialTheme.typography.bodyMedium,
            color = tintColor
        )
    }
}

@Composable
private fun UserProfileDetail(
    modifier: Modifier = Modifier,
    profile: UserProfile,
    block: UserBlockState = UserBlockState.None,
    transitionKey: String? = null,
    landscape: Boolean,
    onNavigateFollowList: () -> Unit = {},
) {
    val isWindowHeightCompact = isWindowHeightCompact()
    val context = LocalContext.current

    val userStats = remember {
        listOf(
            R.string.text_stat_follow to profile.follow.getShortNumString(), // 关注
            R.string.text_stat_fans to profile.fans.getShortNumString(),     // 粉丝
            R.string.text_stat_agrees to profile.agree.getShortNumString(),  // 赞
            R.string.text_stat_tbage to context.getString(R.string.text_profile_tb_age, profile.tbAge), // 吧龄
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            space = 8.dp,
            alignment = if (isWindowHeightCompact) Alignment.Top else Alignment.CenterVertically
        ),
    ) {
        if (landscape) {
            UserAvatar(
                modifier = Modifier
                    .size(AvatarLandscapeSize)
                    .align(Alignment.CenterHorizontally),
                avatar = remember { StringUtil.getBigAvatarUrl(profile.portrait) },
                uid = profile.uid,
                transitionKey = transitionKey,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = if (landscape) Alignment.CenterHorizontally else Alignment.Start
        ) {
            if (landscape) {
                val nickname = profile.nickname ?: profile.name
                Nickname(nickname = nickname, transitionKey = transitionKey, block = block)
            }

            if (profile.nickname != null && profile.name.isNotEmpty()) {
                Username(username = profile.name, transitionKey = transitionKey, block = block)
            }

            ProvideMiuixTextStyle(MaterialTheme.typography.bodyMedium) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        space = 8.dp,
                        alignment = if (landscape) Alignment.CenterHorizontally else Alignment.Start
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clipToBounds()
                        .horizontalScroll(rememberScrollState())
                ) {
                    userStats.fastForEachIndexed { i, (titleRes, number) ->
                        StatText(
                            modifier = Modifier.onCase(titleRes == R.string.text_stat_follow) {
                                clickable(onClick = onNavigateFollowList)
                            },
                            title = stringResource(id = titleRes),
                            num = number,
                        )
                        if (i != userStats.lastIndex) {
                            VerticalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserAccountBlockedTip(
    modifier: Modifier = Modifier,
    days: Int,
    onAppealClicked: (() -> Unit)? = null
) {
    ProvideMiuixTextStyle(MaterialTheme.typography.bodyMedium) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = AppIcons.Error,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color.Red,
            )
            MiuixText(
                text = if (days < 36500) {
                    stringResource(R.string.profile_account_blocked, days)
                } else {
                    stringResource(R.string.profile_account_blocked_forever)
                },
                modifier = Modifier.padding(horizontal = 8.dp),
                maxLines = 1,
                color = MaterialTheme.colorScheme.error,
            )
            if (onAppealClicked != null) {
                MiuixText(
                    text = "申诉",
                    modifier = Modifier.clickableNoIndication(onClick = onAppealClicked),
                    textDecoration = TextDecoration.Underline,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun UserIntro(
    modifier: Modifier = Modifier,
    profile: UserProfile,
    landscape: Boolean,
    onAppealClicked: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val flowArrangement = Arrangement.spacedBy(6.dp)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (profile.blockDays > 0) {
            UserAccountBlockedTip(days = profile.blockDays, onAppealClicked = onAppealClicked)
        }

        MiuixText(
            text = profile.intro ?: stringResource(id = R.string.tip_no_intro),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (landscape) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis
        )

        FlowRow (
            horizontalArrangement = flowArrangement,
            verticalArrangement = flowArrangement
        ) {
            profile.bazuDesc?.let {
                VerifiedText(verify = it)
            }

            profile.newGod?.let {
                VerifiedText(verify = stringResource(id = R.string.text_god_verify, it))
            }

            if (profile.isOfficial) {
                VerifiedText(verify = stringResource(id = R.string.text_official_account))
            }
        }

        FlowRow(
            horizontalArrangement = flowArrangement,
            verticalArrangement = flowArrangement
        ) {
            Chip(text = profile.sex, invertColor = true)
            Chip(
                text = stringResource(id = R.string.text_profile_user_id, profile.tiebaUid),
                appendIcon = {
                    Icon(
                        imageVector = AppIcons.Copy,
                        contentDescription = stringResource(R.string.menu_copy)
                    )
                },
                onClick = { TiebaUtil.copyText(context, profile.tiebaUid) }
            )
            profile.address?.let {
                Chip(text = stringResource(id = R.string.text_profile_ip_location, it))
            }
        }
    }
}

@Composable
private fun StateScreenScope.LoadingScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        GlassTopAppBar(
            title = "",
            expandable = false,
            navigationIcon = { BackNavigationIcon(onBackPressed = onBack) },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            DefaultLoadingScreen()
        }
    }
}

@Composable
private fun UserPageHide(hiddenTab: Tab) {
    val context = LocalContext.current
    TipScreen(
        title = {
            val hiddenText = remember {
                context.getString(R.string.profile_title_hidden, hiddenTab.formatTitle(0, context))
            }
            MiuixText(text = hiddenText)
        },
        modifier = Modifier.fillMaxSize(),
        image = {
            // MIUI-style outline glyph, matching `DefaultEmptyScreen`. The Lottie illustration was
            // not a Miuix asset, so it read as a foreign graphic in the middle of a Miuix page.
            Icon(
                imageVector = AppIcons.Hide,
                contentDescription = null, // Decorative: the title below already says it
                modifier = Modifier.size(48.dp),
                tint = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        },
    )
}

@Composable
private fun UserPageEmpty() {
    TipScreen(
        title = { MiuixText(text = stringResource(id = R.string.title_empty)) },
        modifier = Modifier.fillMaxSize(),
        image = {
            // Same treatment as `UserPageHide` / `DefaultEmptyScreen`: a Miuix outline glyph
            // instead of the Lottie box illustration, which is not a Miuix asset.
            Icon(
                imageVector = AppIcons.ListView,
                contentDescription = null, // Decorative: the title below already says it
                modifier = Modifier.size(48.dp),
                tint = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        },
    )
}

@Composable
fun SwitchPreference(
    modifier: Modifier = Modifier,
    checked: Boolean,
    @StringRes title: Int,
    @StringRes summary: Int? = null,
    leadingIcon: ImageVector? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    SegmentedPreference(
        modifier = modifier,
        title = title,
        onClick = {
            onCheckedChange(!checked)
        },
        leadingIcon = leadingIcon,
        trailingContent = {
            MiuixSwitch(
                checked = checked,
                enabled = checked,
                onCheckedChange = null,
            )
        },
        containerColor = Color.Transparent,
        summary = summary,
        interactionSource = interactionSource,
    )
}

@Composable
private fun PermissionSettingDialog(
    modifier: Modifier = Modifier,
    dialogState: DialogState,
    initialPermissionList: PermissionList,
    isLoading: Boolean,
    onConfirm: (PermissionList) -> Unit
) {
    // 维护对话框内部的临时状态
    var current by remember { mutableStateOf(initialPermissionList.copy()) }

    GlassDialog(
        show = dialogState.show,
        onDismissRequest = {
            // 强控用户直到请求完成
            if (!isLoading) dialogState.show = false
        },
        modifier = modifier,
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(if (isLoading) R.string.dialog_ban_requesting else R.string.dialog_ban),
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            MiuixText(stringResource(id = R.string.dialog_content_wait))
        }

        AnimatedVisibility(
            visible = !isLoading,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column {
                // 1. 禁止关注
                SwitchPreference(
                    checked = current.follow,
                    title = R.string.ban_follow,
                    leadingIcon = AppIcons.Prohibit,
                    onCheckedChange = { current = current.copy(follow = it) }
                )
                // 2. 禁止互动
                SwitchPreference(
                    checked = current.interact,
                    title = R.string.ban_interact,
                    summary = R.string.ban_interact_summary,
                    leadingIcon = AppIcons.Prohibit,
                    onCheckedChange = { current = current.copy(interact = it) }
                )
                // 3. 禁止私信
                SwitchPreference(
                    checked = current.chat,
                    title = R.string.ban_chat,
                    leadingIcon = AppIcons.Prohibit,
                    onCheckedChange = { current = current.copy(chat = it) }
                )
            }
        }

        if (!isLoading) {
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
                        text = stringResource(R.string.button_cancel),
                        style = MiuixTheme.textStyles.button,
                    )
                }
                GlassDialogButton(
                    onClick = {
                        onConfirm(current)
                        dialogState.show = false
                    },
                    modifier = Modifier.weight(1f),
                    role = GlassDialogButtonRole.Primary,
                    enabled = current != initialPermissionList,
                ) {
                    MiuixText(
                        text = stringResource(R.string.button_sure),
                        style = MiuixTheme.textStyles.button,
                    )
                }
            }
        }
    }
}


@Preview("UserProfileDetail", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun UserProfileDetailPreview() = TiebaLiteTheme {
    UserProfileDetail(
        modifier = Modifier.padding(16.dp),
        profile = UserProfile(
            uid = -1,
            name = "我是0812",
            nickname = "我是谁",
            tbAge = "12.4",
            address = "第二经济开发区",
            bazuDesc = "吃瓜吧吧主",
            newGod = "吃瓜"
        ),
        landscape = false
    )
}

@Preview("LoadingScreen")
@Composable
private fun LoadingScreenPreview() = TiebaLiteTheme {
    Surface {
        with(StateScreenScope()) {
            LoadingScreen()
        }
    }
}

@Preview("LoadingScreenLandscape", device = Devices.PIXEL_TABLET)
@Composable
private fun LoadingScreenLandscapePreview() = TiebaLiteTheme {
    Surface {
        with(StateScreenScope()) {
            LoadingScreen()
        }
    }
}
