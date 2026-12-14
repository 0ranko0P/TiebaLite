package com.huanchengfly.tieba.post.ui.page.main.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.derivedMediaQuery
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.core.designsystem.theme.BebasFamily
import com.huanchengfly.tieba.post.core.designsystem.util.isDarkScheme
import com.huanchengfly.tieba.post.core.designsystem.util.isTranslucent
import com.huanchengfly.tieba.post.core.navigation.Navigator
import com.huanchengfly.tieba.post.core.ui.modifier.onCase
import com.huanchengfly.tieba.post.core.ui.modifier.onNotNull
import com.huanchengfly.tieba.post.core.ui.util.ThemeUtil
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.main.bottomNavigationPlaceholder
import com.huanchengfly.tieba.post.ui.page.settings.SettingsDestination
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.ListMenuItem
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalHazeState
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.PullToRefreshBox
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.containerWidthFraction
import com.huanchengfly.tieba.post.ui.widgets.compose.hazeSource
import com.huanchengfly.tieba.post.ui.widgets.compose.placeholder
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil
import kotlinx.coroutines.launch

@Composable
private fun StatCardPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(76.dp)
            .fillMaxWidth()
            .placeholder()
    )
}

/**
 * User status card
 * */
@Composable
fun StatCard(
    posts: String?,
    fans: String?,
    concerned: String?,
    modifier: Modifier = Modifier,
    onStatClicked: (Int) -> Unit = {}
) {
    Row(
        modifier = modifier
            .padding(vertical = 16.dp)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatCardItem(title = stringResource(R.string.text_stat_posts), stat = posts) {
            onStatClicked(R.string.text_stat_posts)
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outline)

        StatCardItem(title = stringResource(R.string.text_stat_fans), stat = fans) {
            onStatClicked(R.string.text_stat_fans)
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outline)

        StatCardItem(title = stringResource(R.string.text_stat_follow), stat = concerned) {
            onStatClicked(R.string.text_stat_follow)
        }
    }
}

@Composable
private fun InfoCardPlaceHolder(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "",
                fontSize = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .placeholder(),
            )
            Text(
                text = "",
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .placeholder(),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .size(Sizes.Large)
                .placeholder(shape = CircleShape),
        )
    }
}

@Composable
private fun InfoCard(
    modifier: Modifier = Modifier,
    userName: String = "",
    userIntro: String? = null,
    avatar: String? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = userName, style = MaterialTheme.typography.titleLarge)

            Text(
                text = userIntro ?: stringResource(id = R.string.tip_no_intro),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (avatar != null) {
            Spacer(modifier = Modifier.width(16.dp))
            Avatar(
                data = avatar,
                size = Sizes.Large,
                contentDescription = stringResource(id = R.string.desc_user_avatar),
            )
        }
    }
}

@Composable
private fun RowScope.StatCardItem(
    title: String,
    stat: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .weight(1f)
            .padding(horizontal = 2.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = stat ?: 0.toString(), fontSize = 20.sp, fontFamily = BebasFamily)

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = title,
            color = LocalContentColor.current.copy(0.84f),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun LoginTipCard(modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        Text(
            modifier = Modifier
                .weight(1f)
                .align(Alignment.Bottom),
            text = stringResource(id = R.string.tip_login),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.width(16.dp))
        Icon(
            imageVector = Icons.Rounded.AccountCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier
                .size(Sizes.Large)
                .background(color = MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                .padding(16.dp),
        )
    }
}

@Composable
fun UserPage(viewModel: UserViewModel = hiltViewModel(), navigator: Navigator) {
    val colorScheme = MaterialTheme.colorScheme
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val hazeState = LocalHazeState.current
    val isWindowHeightExpanded by derivedMediaQuery { windowWidth.value >= 800 }

    MyScaffold(
        modifier = Modifier
            .onNotNull(hazeState) { hazeSource(state = it.state) },
        useMD2Layout = true,
        bottomBar = bottomNavigationPlaceholder, // MainPage BottomNavBar placeholder
        bottomBarAtop = false,
    ) { contentPaddings ->
        val account = LocalAccount.current

        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = isLoading,
            onRefresh = viewModel::onRefresh,
            contentPadding = contentPaddings,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(containerWidthFraction().value)
                    .fillMaxHeight()
                    .onCase(!isWindowHeightExpanded) { verticalScroll(state = rememberScrollState()) }
                    .padding(contentPaddings)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                if (account != null) {
                    InfoCard(
                        modifier = Modifier
                            .clickable {
                                navigator.navigate(Destination.UserProfile(uid = account.uid))
                            }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        userName = account.nickname ?: account.name,
                        userIntro = account.intro?.takeUnless { it.isEmpty() },
                        avatar = remember { StringUtil.getAvatarUrl(account.portrait) },
                    )

                    Surface(
                        modifier = Modifier.padding(16.dp),
                        shape = MaterialTheme.shapes.small,
                        color = colorScheme.secondaryContainer,
                    ) {
                        account.run {
                            StatCard(posts, fans, concerned) { resId ->
                                val navKey = when (resId) {
                                    R.string.text_stat_follow -> Destination.UserFollowList(uid)
                                    R.string.text_stat_fans -> Destination.UserFans(uid)
                                    R.string.text_stat_posts -> Destination.UserPosts(uid)
                                    else -> return@StatCard
                                }
                                navigator.navigate(navKey)
                            }
                        }
                    }
                } else if (isLoading) {
                    InfoCardPlaceHolder(modifier = Modifier.padding(16.dp))
                    StatCardPlaceholder(modifier = Modifier.padding(16.dp))
                } else {
                    LoginTipCard(modifier = Modifier.padding(16.dp))
                }

                if (isWindowHeightExpanded) {
                    Spacer(modifier = Modifier.weight(0.7f))
                }
                UserMenu(
                    onThreadStoreClicked = { navigator.navigate(Destination.ThreadStore) }.takeIf { account != null },
                    onHistoryClicked = {
                        navigator.navigate(Destination.History)
                    },
                    onThemeClicked = { navigator.navigate(Destination.AppTheme) },
                    onServiceCenterClicked = {
                        navigator.navigate(Destination.WebView(viewModel.getUegServiceCenterUrl()))
                    }.takeIf { account != null },
                    onSettingsClicked = { navigator.navigate(SettingsDestination.Settings) },
                    onAboutClicked = { navigator.navigate(SettingsDestination.About) },
                    onNavigateUiSettings = {
                        navigator.navigate(SettingsDestination.UI)
                    }
                )
                if (isWindowHeightExpanded) {
                    Spacer(modifier = Modifier.weight(0.2f))
                }
            }
        }
    }
}

@Composable
private fun UserMenu(
    modifier: Modifier = Modifier,
    onThreadStoreClicked: (() -> Unit)? = null,
    onHistoryClicked: () -> Unit,
    onThemeClicked: () -> Unit,
    onServiceCenterClicked: (() -> Unit)? = null,
    onSettingsClicked: () -> Unit,
    onAboutClicked: () -> Unit,
    onNavigateUiSettings: () -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
    ) {
        if (onThreadStoreClicked != null) {
            ListMenuItem(
                icon = ImageVector.vectorResource(id = R.drawable.ic_favorite),
                text = stringResource(id = R.string.title_my_collect),
                onClick = onThreadStoreClicked
            )
        }

        ListMenuItem(
            icon = ImageVector.vectorResource(id = R.drawable.ic_outline_watch_later_24),
            text = stringResource(id = R.string.title_history),
            onClick = onHistoryClicked
        )

        ListMenuItem(
            icon = ImageVector.vectorResource(id = R.drawable.ic_brush_24),
            text = stringResource(id = R.string.title_theme),
            onClick = onThemeClicked
        ) {
            val snackbarHostState = LocalSnackbarHostState.current
            val colorScheme = MaterialTheme.colorScheme
            if (colorScheme.isTranslucent) return@ListMenuItem // Translucent theme has no dark/light mode
            val isDarkMode = colorScheme.isDarkScheme

            val switchEnabled by remember {
                computedStateOf { snackbarHostState.currentSnackbarData == null }
            }

            Text(text = stringResource(id = R.string.my_info_night), fontSize = 12.sp)

            Switch(
                checked = isDarkMode,
                onCheckedChange = { checked ->
                    // Override night mode temporary
                    ThemeUtil.overrideDarkMode(darkMode = checked)
                    // Show night mode settings tip
                    coroutineScope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = context.getString(R.string.message_find_tip),
                            actionLabel = context.getString(R.string.title_settings_night_mode),
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            onNavigateUiSettings()
                        }
                    }
                },
                thumbContent = {
                    if (isDarkMode) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null)
                    }
                },
                enabled = switchEnabled
            )
        }

        if (onServiceCenterClicked != null) {
            ListMenuItem(
                icon = ImageVector.vectorResource(id = R.drawable.ic_help_outline_black_24),
                text = stringResource(id = R.string.my_info_service_center),
                onClick = onServiceCenterClicked,
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))
        ListMenuItem(
            icon = ImageVector.vectorResource(id = R.drawable.ic_settings_24),
            text = stringResource(id = R.string.title_settings),
            onClick = onSettingsClicked,
        )
        ListMenuItem(
            icon = ImageVector.vectorResource(id = R.drawable.ic_info_black_24),
            text = stringResource(id = R.string.my_info_about),
            onClick = onAboutClicked,
        )
    }
}
