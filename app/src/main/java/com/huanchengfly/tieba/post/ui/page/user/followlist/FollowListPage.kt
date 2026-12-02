package com.huanchengfly.tieba.post.ui.page.user.followlist

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import androidx.compose.material3.FloatingToolbarDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.icons.PartnerHeart
import com.huanchengfly.tieba.post.ui.icons.PersonHeart
import com.huanchengfly.tieba.post.ui.models.user.ConcernType
import com.huanchengfly.tieba.post.ui.models.user.FollowUser
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.user.followlist.FollowListViewModel.Companion.FollowListFilter
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.FloatingTab
import com.huanchengfly.tieba.post.ui.widgets.compose.FloatingTabRow
import com.huanchengfly.tieba.post.ui.widgets.compose.MoreMenuItem
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeUpLazyLoadColumn
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.stickyHeaderBackground
import com.huanchengfly.tieba.post.utils.LocalAccount
import kotlin.random.Random
import androidx.compose.material3.TopAppBarDefaults
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBar

private val FollowListFilter.contentDescription: Int
    get() = when (this) {
        FollowListFilter.All -> R.string.title_concern
        FollowListFilter.Mutual -> R.string.filter_follow_mutual
    }

private const val TipsContentType = Int.MIN_VALUE
private const val HeaderContentType = ""
// FollowUserContentType is Null by default

@Composable
fun FollowListPage(
    uid: Long = 0,
    navigator: AppNavigator,
    viewModel: FollowListViewModel,
) {
    val showActions = (uid == 0L || uid == LocalAccount.current?.uid)
    val lazyListState = rememberLazyListState()
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()
    val snackbarHostState = rememberSnackbarHostState()

    viewModel.uiEvent.collectUiEventWithLifecycle {
        val uiMessage = when (it) {
            is FollowListUiEvent.FollowFailed -> getString(R.string.toast_like_failed, it.message)

            is FollowListUiEvent.UnfollowFailed -> getString(R.string.toast_unlike_failed, it.message)

            is CommonUiEvent.Toast -> it.message

            else -> Unit
        }
        if (uiMessage is String) {
            snackbarHostState.newestSnackbarData()?.dismiss()
            snackbarHostState.showSnackbar(uiMessage)
        }
    }

    var markedUnfollowUser: FollowUser? by remember { mutableStateOf(null) }
    ConfirmUnfollowDialog(
        user = markedUnfollowUser,
        onConfirm = viewModel::onUnfollowClicked,
        onDismiss = { markedUnfollowUser = null }
    )

    MyScaffold(
        topBar = {
            TopAppBar(
                title = {
                    MiuixText(text = stringResource(id = R.string.title_follow_list))
                },
                navigationIcon = { BackNavigationIcon(onBackPressed = navigator::navigateUp) },
                actions = {
                    ClickMenu(
                        menuContent = {
                            TextIconMenuItem(
                                text = stringResource(R.string.btn_refresh),
                                icon = AppIcons.Refresh
                            ) {
                                lazyListState.requestScrollToItem(0)
                                scrollBehavior.state.contentOffset = 0f
                                viewModel.onRefresh()
                            }

                            TextIconMenuItem(
                                text = stringResource(R.string.btn_back_to_top),
                                icon = AppIcons.PageUp,
                                onClick = {
                                    lazyListState.requestScrollToItem(0)
                                    scrollBehavior.state.contentOffset = 0f
                                }
                            )
                        },
                        content = MoreMenuItem,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHostState = snackbarHostState,
        backgroundColor = MaterialTheme.colorScheme.background,
    ) { contentPaddings ->
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val filter = uiState.filter
        val filteredUsers by viewModel.filteredUsers.collectAsStateWithLifecycle()

        StateScreen(
            isEmpty = uiState.users.isEmpty(),
            isLoading = uiState.isRefreshing,
            error = uiState.error,
            onReload = viewModel::onRefresh,
            screenPadding = contentPaddings,
        ) {
            FollowList(
                data = filteredUsers,
                tipsText = uiState.tipsText,
                countText = stringResource(id = R.string.text_follow_list_count, uiState.totalFollowNum),
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = if (showActions) {
                    contentPaddings + PaddingValues(bottom = 72.dp) // Bottom padding for FollowListFilter
                } else {
                    contentPaddings + PaddingValues(bottom = 16.dp)
                },
                state = lazyListState,
                scrollBehavior = scrollBehavior,
                isLoading = {
                    uiState.isLoadingMore
                },
                onLazyLoad = viewModel::onLoadMore.takeIf { uiState.hasMore },
                onClick = {
                    navigator.navigate(Destination.UserProfile(uid = it.uid))
                },
                onFollowActionClicked = { user: FollowUser ->
                    when (user.concernType) {
                        ConcernType.FOLLOWING,
                        ConcernType.MUTUAL -> markedUnfollowUser = user // Show confirm Dialog
                        ConcernType.NONE,
                        ConcernType.FANS -> viewModel.onFollowClicked(user)
                        else -> Unit
                    }
                }.takeIf { showActions }
            )

            if (showActions) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    FollowListFilter(
                        modifier = Modifier.padding(contentPaddings),
                        filter = filter,
                        onFilterChange = viewModel::onFilterChanged,
                    )
                }
            }
        }
    }
}

@Composable
private fun FollowListFilter(
    filter: FollowListFilter,
    onFilterChange: (FollowListFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = remember {
        listOf(
            FollowListFilter.All to Icons.Rounded.PersonHeart,
            FollowListFilter.Mutual to Icons.Rounded.PartnerHeart,
        )
    }
    FloatingTabRow(
        modifier = modifier.padding(bottom = FloatingToolbarDefaults.ScreenOffset / 2),
        color = MiuixTheme.colorScheme.surfaceContainerHigh,
    ) {
        filters.fastForEach { (it, icon) ->
            FloatingTab(
                selected = filter === it,
                onClick = {
                    if (filter != it) onFilterChange(it)
                },
                icon = {
                    AnimatedVisibility(visible = filter === it) {
                        Icon(imageVector = icon, contentDescription = null)
                    }
                },
                content = { MiuixText(text = stringResource(id = it.contentDescription)) }
            )
        }
    }
}

@Composable
internal fun FollowList(
    data: List<FollowUser>,
    tipsText: String?,
    countText: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues.Zero,
    state: LazyListState = rememberLazyListState(),
    scrollBehavior: ScrollBehavior? = null,
    isLoading: () -> Boolean = { false },
    onLazyLoad: (() -> Unit)? = null,
    onClick: (FollowUser) -> Unit = {},
    onFollowActionClicked: ((FollowUser) -> Unit)? = null,
) {
    val listItemContentPadding = PaddingValues(10.dp) // ListItem.InteractiveListStartPadding

    SwipeUpLazyLoadColumn(
        modifier = Modifier.fillMaxSize() then modifier,
        state = state,
        contentPadding = contentPadding,
        // Miuix cards are separate surfaces: 12.dp of air between them, instead of the 1.5.dp
        // hairline the Material segmented rows were packed with.
        verticalArrangement = Arrangement.spacedBy(12.dp),
        isLoading = isLoading(),
        onLazyLoad = onLazyLoad,
        bottomIndicator = {},
    ) {
        tipsText?.let {
            item(key = TipsContentType, contentType = TipsContentType) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.UsageHelp,
                        contentDescription = tipsText,
                        modifier = Modifier.size(22.dp),
                    )
                    MiuixText(
                        text = it,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        stickyHeader(key = HeaderContentType, contentType = HeaderContentType) {
            val colors = TopAppBarDefaults.topAppBarColors()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onNotNull(scrollBehavior?.state) { stickyHeaderBackground(it, colors, state) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                MiuixText(
                    text = countText,
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        itemsIndexed(items = data, key = { _, it -> it.uid }) { _, user ->
            // One Miuix card per user: `CardDefaults.CornerRadius` = 16.dp drawn with
            // squircleSurface's continuous curvature, replacing the ~4.dp Material list arc.
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                insideMargin = listItemContentPadding,
                colors = CardDefaults.defaultColors(),
                showIndication = true,
                onClick = { onClick(user) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(data = user.avatar, size = Sizes.Small)

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        MiuixText(
                            text = user.displayName,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                            style = MiuixTheme.textStyles.headline1,
                        )
                        user.intro?.let {
                            MiuixText(
                                text = it,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }

                    onFollowActionClicked?.let {
                        FollowListFollowButton(user, onClick = { onFollowActionClicked(user) })
                    }
                }
            }
        }
    }
}

@Composable
internal fun FollowListFollowButton(
    user: FollowUser,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = user.concernType != ConcernType.UPDATING,
        colors = if (user.concernType <= ConcernType.NONE) {
            ButtonDefaults.buttonColorsPrimary()
        } else {
            ButtonDefaults.buttonColors()
        },
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    ) {
        if (user.concernType != ConcernType.UPDATING) {
            MiuixText(
                text = when (user.concernType) {
                    ConcernType.FANS,
                    ConcernType.NONE -> stringResource(id = R.string.button_follow)
                    ConcernType.FOLLOWING -> stringResource(id = R.string.text_followed)
                    ConcernType.MUTUAL -> stringResource(id = R.string.filter_follow_mutual)
                    else -> throw IllegalStateException()
                },
                style = MaterialTheme.typography.labelMedium,
            )
        } else {
            CircularProgressIndicator(size = Sizes.Tiny)
        }
    }
}

@Composable
private fun ConfirmUnfollowDialog(
    dialogState: DialogState = rememberDialogState(),
    user: FollowUser?,
    onConfirm: (FollowUser) -> Unit,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(user) {
        dialogState.show = user != null
    }

    // 官方 GlassDialog 需要常驻组合才能播退出动画，不能用 user/show 提前 return。
    GlassDialog(
        show = dialogState.show && user != null,
        onDismissRequest = { dialogState.show = false },
        onDismissFinished = onDismiss,
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(R.string.button_unfollow),
        summary = user?.let { stringResource(R.string.title_dialog_unfollow_user, it.displayName) },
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
                    user?.let(onConfirm)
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

@Preview("FollowListPreview")
@Composable
private fun FollowListPreview() = TiebaLiteTheme {
    val users = LongRange(0, 20).map { i ->
        FollowUser(
            uid = i,
            avatar = "",
            displayName = "Test User · $i",
            portrait = "",
            intro = "This is a test user $i".takeIf { Random.nextBoolean() },
            concernType = Random.nextInt(0, 3),
        )
    }

    Surface {
        FollowList(
            data = users,
            tipsText = "仅展示登录的用户和正常账号",
            countText = "共关注${users.size}个吧友",
            onFollowActionClicked = {},
        )
    }
}