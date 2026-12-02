package com.huanchengfly.tieba.post.ui.page.forum.detail

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import com.huanchengfly.tieba.post.theme.ProvideMiuixTextStyle
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.BebasFamily
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixScaffoldBackdrop
import com.huanchengfly.tieba.post.ui.models.forum.ForumManager
import com.huanchengfly.tieba.post.ui.page.photoview.PhotoViewActivity
import top.yukonga.miuix.kmp.basic.SmallTitle
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun ForumDetailPage(
    viewModel: ForumDetailViewModel,
    onManagerClicked: (uid: Long) -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scrollBehavior = MiuixScrollBehavior()

    // 页面骨架立即参与导航转场，首屏网络状态只替换已打开页面的内容区。
    MyScaffold(
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.title_forum_info),
                largeTitle = stringResource(R.string.title_forum_info),
                progressiveBlur = true,
                backdrop = rememberMiuixScaffoldBackdrop(),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    GlassIconButton(onClick = onBack) {
                        Icon(
                            imageVector = AppIcons.ChevronBackward,
                            contentDescription = stringResource(R.string.button_back),
                            tint = MiuixTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        }
    ) { paddingValues ->
        StateScreen(
            error = uiState.error,
            isLoading = uiState.isLoading,
            onReload = viewModel::reload,
            screenPadding = paddingValues,
        ) {
            val forumDetail = uiState.detail ?: return@StateScreen
            val layoutDirection = LocalLayoutDirection.current
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = paddingValues.calculateStartPadding(layoutDirection),
                        end = paddingValues.calculateEndPadding(layoutDirection),
                    )
                    .padding(horizontal = 16.dp)
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "forum-summary") {
                    ForumDetailContent(
                        avatar = forumDetail.avatar,
                        name = forumDetail.name,
                        memberCount = forumDetail.memberCount,
                        threadCount = forumDetail.threadCount,
                        postCount = forumDetail.postCount,
                    )
                }
                item(key = "forum-intro") {
                    IntroItem(slogan = forumDetail.slogan, intro = forumDetail.intro)
                }
                if (forumDetail.managers != null) {
                    item(key = "forum-managers-title") {
                        SmallTitle(text = stringResource(id = R.string.title_forum_manager))
                    }
                    item(key = "forum-managers") {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            LazyRow {
                                items(forumDetail.managers, key = { it.id }) {
                                    ManagerItem(manager = it) {
                                        onManagerClicked(it.id)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item(key = "forum-managers-empty") {
                        SmallTitle(text = stringResource(id = R.string.title_forum_manager_none))
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumDetailContent(
    avatar: String,
    name: String,
    memberCount: Int,
    threadCount: Int,
    postCount: Int
) {
    val context = LocalContext.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(
            data = avatar,
            size = Sizes.Medium,
            modifier = Modifier.clickableNoIndication {
                PhotoViewActivity.launchSinglePhoto(context, url = avatar)
            },
        )
        Text(
            text = stringResource(id = R.string.title_forum, name),
            style = MaterialTheme.typography.titleLarge
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(modifier = Modifier.fillMaxWidth()) {
        ProvideMiuixTextStyle(
            value = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
            )
        ) {
            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .padding(top = 20.dp, bottom = 16.dp), // Visual aligned
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatCardItem(
                    statNum = memberCount,
                    statTitle = R.string.text_stat_follow
                )
                StatCardItem(
                    statNum = threadCount,
                    statTitle = R.string.text_stat_threads
                )
                StatCardItem(
                    statNum = postCount,
                    statTitle = R.string.title_stat_posts_num
                )
            }
        }
    }
}

@Composable
private fun IntroItem(modifier: Modifier = Modifier, slogan: String, intro: String?) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SmallTitle(text = stringResource(id = R.string.title_forum_intro))

        // Slogan + intro belong to one Miuix group card; they used to sit bare on the background.
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = slogan, style = MaterialTheme.typography.bodyLarge)

                if (intro != null) {
                    Text(text = intro, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun ManagerItem(
    modifier: Modifier = Modifier,
    manager: ForumManager,
    onClick: () -> Unit
) {
    // 横向排列：头像在左、名字在右，和「关于本吧」顶部的吧主信息保持同一阅读方向。
    Row(
        modifier = modifier
            .squircleClip(SquircleCornerRadius.Medium)
            .semantics {
                role = Role.Image
                isTraversalGroup = true
                contentDescription = manager.name
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Avatar(data = manager.avatarUrl, size = Sizes.Small)
        Text(text = manager.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
    }
}

@Composable
private fun RowScope.StatCardItem(statNum: Int, @StringRes statTitle: Int) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = statNum.getShortNumString(),
            fontFamily = BebasFamily,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = stringResource(statTitle), fontSize = 14.sp)
    }
}

@Preview("ForumDetailPage", backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
fun PreviewForumDetailPage() {
    TiebaLiteTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ForumDetailContent(
                avatar = "",
                name = "minecraft",
                memberCount = 2520287,
                threadCount = 31531580,
                postCount = 10297773,
            )
            IntroItem(
                slogan = "位于百度贴吧的像素点之家",
                intro = "minecraft……"
            )
        }
    }
}