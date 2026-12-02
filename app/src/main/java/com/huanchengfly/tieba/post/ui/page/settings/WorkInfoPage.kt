package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop as kyantLayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop as kyantRememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import com.huanchengfly.tieba.post.ui.common.theme.compose.onNotNull
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.CenterAlignedTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.StrongBox
import com.huanchengfly.tieba.post.ui.miuix.AppSegmentedTabRow
import com.huanchengfly.tieba.post.workers.NewMessageWorker
import com.huanchengfly.tieba.post.workers.OKSignWorker
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior

@Composable
fun WorkInfoPage(
    viewModel: WorkInfoViewModel = hiltViewModel(),
    onBack: () -> Unit,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页不再画自己的顶栏。 */
    paneMode: Boolean = false,
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()

    val workers = remember {
        persistentListOf(OKSignWorker.TAG, NewMessageWorker.TAG)
    }
    val pagerState = rememberPagerState { workers.size }
    // Feeds the liquid glass fill of the tab row's pills
    val tabBackdrop = rememberMiuixBarBackdrop()
    // 底栏同款液态玻璃走 Kyant 捕获：只包内容区，顶栏在外面采样。
    val glassBackdrop = if (isRuntimeShaderSupported()) kyantRememberLayerBackdrop() else null

    MyScaffold(
        topBar = {
            if (paneMode) return@MyScaffold
            CenterAlignedTopAppBar(
                titleRes = R.string.title_settings_worker,
                navigationIcon = { BackNavigationIcon(onBackPressed = onBack) },
                scrollBehavior = scrollBehavior,
                backdrop = tabBackdrop
            ) {
                AppSegmentedTabRow(
                    tabs = workers,
                    selectedIndex = pagerState.currentPage,
                    onSelect = { index ->
                        coroutineScope.launch { pagerState.animateScrollToPage(index) }
                    },
                    backdrop = tabBackdrop,
                )
            }
        },
    ) { paddingValues ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .miuixLayerBackdrop(tabBackdrop)
                .then(
                    if (glassBackdrop != null) {
                        Modifier.kyantLayerBackdrop(glassBackdrop)
                    } else {
                        Modifier
                    }
                ),
            contentPadding = paddingValues,
            beyondViewportPageCount = 1,
            verticalAlignment = Alignment.Top,
            userScrollEnabled = false
        ) { i ->
            val contentModifier = Modifier
                .fillMaxSize()
                .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)

            when (workers[i]) {
                OKSignWorker.TAG -> OkSignWorkerContent(modifier = contentModifier, viewModel)

                NewMessageWorker.TAG -> NewMessageWorkerContent(modifier = contentModifier, viewModel)
            }
        }
    }
}

@Composable
private fun OkSignWorkerContent(modifier: Modifier = Modifier, vm: WorkInfoViewModel) {
    val periodic by vm.oKSignPeriodic.collectAsState()
    val expedited by vm.oKSignExpedited.collectAsState()

    Column(modifier = modifier) {
        WorkInfoItem(title = "Periodic", workInfoData = periodic)
        WorkInfoItem(title = "Expedited", workInfoData = expedited)
    }
}

@Composable
private fun NewMessageWorkerContent(modifier: Modifier = Modifier, vm: WorkInfoViewModel) {
    val periodic by vm.newMessagePeriodic.collectAsState()
    val oneShot by vm.newMessageOneShot.collectAsState()

    Column(modifier = modifier) {
        WorkInfoItem(title = "Periodic", workInfoData = periodic)
        WorkInfoItem(title = "OneShot", workInfoData = oneShot)
    }
}

@Composable
private fun WorkInfoItem(
    modifier: Modifier = Modifier,
    title: String,
    workInfoData: String
) {
    var collapse by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
    ) {
        StrongBox(
            modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
        ) {
            val rotate by animateFloatAsState(targetValue = if (collapse) 180f else 0f)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )

                if (workInfoData.length > 20) {
                    IconButton(onClick = { collapse = !collapse }) {
                        Icon(
                            imageVector = AppIcons.ExpandLess,
                            contentDescription = null,
                            modifier = Modifier.graphicsLayer { rotationZ = rotate }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = !collapse) {
            SelectionContainer {
                Text(
                    text = workInfoData,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onNotNull(workInfoData) { horizontalScroll(rememberScrollState()) },
                    softWrap = false,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}