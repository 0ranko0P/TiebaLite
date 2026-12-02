package com.huanchengfly.tieba.post.ui.page.forum.rule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.CenterAlignedTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.SharedTransitionUserHeader
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.ui.common.AppNavigator

@Composable
fun ForumRuleDetailPage(
    navigator: AppNavigator,
    viewModel: ForumRuleDetailViewModel,
) {
    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = ForumRuleDetailUiState::isLoading,
        initial = true
    )
    val error by viewModel.uiState.collectPartialAsState(
        prop1 = ForumRuleDetailUiState::error,
        initial = null
    )
    // Pinned: the bar stays put and the list scrolls underneath, which is what feeds the blur.
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()

    ProvideNavigator(navigator = navigator) {
        // 与置顶帖一样，点击后页面立即参与导航转场；首屏刷新只更新内容区。
        // 不让整页 StateScreen 把顶栏和页面骨架推迟到数据返回之后。
        MyScaffold(
            topBar = {
                // TopAppBar 负责模糊：提供 backdrop 后栏自身透明，模糊带按真实栏高布局。
                // 手工绘制不透明顶栏会把模糊完全遮住。
                CenterAlignedTopAppBar(
                    titleRes = R.string.title_forum_rule,
                    navigationIcon = {
                        BackNavigationIcon(onBackPressed = navigator::navigateUp)
                    },
                    scrollBehavior = scrollBehavior,
                    backdrop = LocalLiquidGlassBackdrop.current,
                )
            }
        ) { contentPadding ->
            StateScreen(
                isLoading = isLoading,
                error = error,
                onReload = viewModel::reload,
                // 加载和错误态也位于已进入页面的内容区，并避开固定顶栏。
                screenPadding = contentPadding,
            ) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val forumRule = state.data ?: return@StateScreen

                val ruleTitleStyle = MaterialTheme.typography.titleMedium
                val ruleContentStyle = MaterialTheme.typography.bodyLarge

                LazyColumn(
                    modifier = Modifier
                        .overScrollVertical()
                        // MyScaffold 已用同一 backdrop 录制整页内容，不能在子节点重复录制，
                        // 否则 GraphicsLayer.record() 嵌套会导致 RenderNode 崩溃。
                        // fillMaxSize 让列表延伸到透明顶栏下；边距放入 contentPadding，
                        // 避免 padding 缩小视口后在栏后留下永久空白条。
                        .fillMaxSize()
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    contentPadding = contentPadding + PaddingValues(
                        start = 16.dp,
                        top = 12.dp,
                        end = 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(text = forumRule.headLine, style = MaterialTheme.typography.titleLarge)
                    }

                    forumRule.author?.let {
                        item(key = it.id) {
                            SharedTransitionUserHeader(
                                user = it,
                                desc = forumRule.publishTime,
                                onClick = { navigator.navigateDebounced(Destination.UserProfile(user = it)) },
                            )
                        }
                    }

                    item {
                        Text(text = forumRule.preface, style = ruleContentStyle)
                    }

                    items(
                        items = forumRule.data,
                        key = { it -> it.hashCode() },
                        contentType = { R.string.title_forum_rule }
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = it.title, style = ruleTitleStyle)

                            it.content?.let { content ->
                                Text(text = content, style = ruleContentStyle)
                            }
                        }
                    }
                }
            }
        }
    }
}