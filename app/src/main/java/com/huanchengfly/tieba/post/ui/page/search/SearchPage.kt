package com.huanchengfly.tieba.post.ui.page.search

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.PaddingNone
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.SearchToolbarSharedBoundsKey
import com.huanchengfly.tieba.post.ui.common.localSharedBounds
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import com.huanchengfly.tieba.post.ui.miuix.MiuixProgressiveBlurBar
import com.huanchengfly.tieba.post.ui.miuix.MiuixTopBarBlurBandHeight
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import com.huanchengfly.tieba.post.ui.models.search.SearchForum
import com.huanchengfly.tieba.post.ui.models.search.SearchSuggestion
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.main.rememberTopAppBarScrollBehaviors
import com.huanchengfly.tieba.post.ui.page.search.forum.SearchForumItem
import com.huanchengfly.tieba.post.ui.page.search.forum.SearchForumPage
import com.huanchengfly.tieba.post.ui.page.search.thread.SearchThreadPage
import com.huanchengfly.tieba.post.ui.page.search.thread.SearchThreadSortType
import com.huanchengfly.tieba.post.ui.page.search.user.SearchUserPage
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.miuix.AppSegmentedTabRow
import top.yukonga.miuix.kmp.blur.Backdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.MiuixSearchTopBar
import com.huanchengfly.tieba.post.ui.widgets.compose.SortMenuButton
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.Options
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowWidthCompact
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerListStates
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerStaggeredGridStates
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import kotlin.math.abs
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme


private enum class SearchPages(val titleRes: Int) {
    Forum(titleRes = R.string.title_search_forum),
    Thread(titleRes = R.string.title_search_thread),
    User(titleRes = R.string.title_search_user)
}

@Composable
fun SearchPage(
    navigator: AppNavigator,
    initialKeyword: String = "",
    hideTopBar: Boolean = false,
    controlledKeyword: String? = null,
    submitSignal: Int = 0,
    onOpenResults: ((String) -> Unit)? = null,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = rememberSnackbarHostState()
    // ITGSA 3.1.5: on medium/expanded windows the search session reads as a shallow window below
    // the capsule instead of stretching every suggestion across the full width.
    val isWideWindow = !isWindowWidthCompact()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    viewModel.uiEvent.collectUiEventWithLifecycle {
        val message = when (it) {
            is SearchUiEvent -> it.toMessage(context)
            is CommonUiEvent.Toast -> it.message.toString()
            else -> it.toString()
        }
        snackbarHostState.newestSnackbarData()?.dismiss()
        snackbarHostState.showSnackbar(message)
    }

    val sortTypes = remember {
        persistentMapOf(
            SearchThreadSortType.NEWEST to R.string.title_search_order_new,
            SearchThreadSortType.OLDEST to R.string.title_search_order_old,
            SearchThreadSortType.RELATIVE to R.string.title_search_order_relevant
        )
    }

    val pages: List<SearchPages> = SearchPages.entries
    val pagerState = rememberPagerState(0) { pages.size }
    val listStates = rememberPagerListStates(pages.size)
    // Only the 搜贴 tab is a thread feed; 搜吧 / 搜用户 stay plain lists.
    val gridStates = rememberPagerStaggeredGridStates(pages.size)
    // Pin the bar from the start (heightOffsetLimit = 0)：嵌入 glass 覆盖层时 (hideTopBar)
    // 本页不组合 TopAppBar，没人跑 SideEffect 去钉 limit；若保留 -Float.MAX_VALUE 初始值，
    // 这条 connection 会在 pre-scroll 阶段吃掉上滑增量，导致结果列表完全无法滑动。
    val scrollBehaviors = rememberTopAppBarScrollBehaviors(pages.size, initialHeightOffsetLimit = 0f) { state ->
        MiuixScrollBehavior(state = state)
    }

    fun resetCurrentListState() {
        coroutineScope.launch {
            if (pages[pagerState.currentPage] == SearchPages.Thread) {
                gridStates[pagerState.currentPage].scrollToItem(0)
            } else {
                listStates[pagerState.currentPage].scrollToItem(0)
            }
            scrollBehaviors.fastForEach { b -> b.state.contentOffset = 0f } // reset all scroll behavior
        }
    }

    val movablePageContents = remember {
        pages.map { page ->
            movableContentOf<PaddingValues, String, Int> { contentPadding, keyword, threadSortType ->
                // attach ScrollBehavior connection
                val modifier = Modifier.nestedScroll(scrollBehaviors[page.ordinal].nestedScrollConnection)
                val listState = listStates[page.ordinal]
                val gridState = gridStates[page.ordinal]
                when(page) {
                    SearchPages.Forum -> SearchForumPage(modifier, keyword, contentPadding, listState)

                    SearchPages.Thread -> {
                        SearchThreadPage(modifier, keyword, threadSortType, contentPadding, gridState)
                    }

                    SearchPages.User -> SearchUserPage(modifier, keyword, contentPadding, listState)
                }
            }
        }
    }

    var inputKeyword by rememberSaveable { mutableStateOf("") }
    // 搜索词与结果模式需要一起跨帖子导航恢复。ViewModel 存活时恢复提交会直接返回；
    // ViewModel 重建时则由它重新建立 submittedKeyword，避免只恢复输入框而落在联想态。
    var lastSubmittedKeyword by rememberSaveable { mutableStateOf<String?>(null) }

    // Callback for HistoryList, SearchBox and SuggestionList
    val onKeywordSubmit: (String) -> Unit = {
        keyboardController?.hide()
        val newKeyword = it.trim()
        if (newKeyword.isNotBlank() && onOpenResults != null) {
            // 输入覆盖层只负责历史与联想；结果页必须进入导航栈，帖子返回才有真正的上一页。
            focusManager.clearFocus(force = true)
            onOpenResults(newKeyword)
        } else {
            lastSubmittedKeyword = newKeyword
            viewModel.onSubmitKeyword(newKeyword)
            if (inputKeyword != newKeyword) inputKeyword = newKeyword
            focusManager.clearFocus(force = true)
            resetCurrentListState()
        }
    }

    // 从帖子返回时恢复结果模式，不调用 onKeywordSubmit，因而不会清空焦点或重置列表位置。
    LaunchedEffect(Unit) {
        lastSubmittedKeyword
            ?.takeIf { it.isNotBlank() }
            ?.let(viewModel::onSubmitKeyword)
    }

    // glass 搜索覆盖层带入的关键词：进场即提交（历史 + 结果），搜索框同步预填
    LaunchedEffect(initialKeyword) {
        // 首次进入结果路由时提交；从帖子返回已由 rememberSaveable 恢复，不再重置列表。
        if (initialKeyword.isNotBlank() && lastSubmittedKeyword == null) {
            onKeywordSubmit(initialKeyword.trim())
        }
    }

    // 嵌入 glass 搜索覆盖层时：外部输入框（覆盖层字段）是唯一输入源，
    // inputKeyword 跟随外部词（历史/联想/结果三态全部由它驱动）；submitSignal
    // 自增即提交当前词（覆盖层键盘 Done 触发）。
    LaunchedEffect(controlledKeyword) {
        if (controlledKeyword != null && controlledKeyword != inputKeyword) {
            inputKeyword = controlledKeyword
            viewModel.onKeywordInputChanged(keyword = controlledKeyword.trim())
        }
    }
    LaunchedEffect(submitSignal) {
        if (submitSignal > 0) {
            controlledKeyword?.trim()?.takeIf { it.isNotBlank() }?.let { onKeywordSubmit(it) }
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Submitted search keyword
    val isKeywordNotEmpty = uiState.isKeywordNotEmpty
    // Input search keyword
    val isInputKeywordNotEmpty by remember {
        derivedStateOf { inputKeyword.isNotEmpty() && inputKeyword.isNotBlank() }
    }

    val showSuggestion by remember {
        derivedStateOf { isInputKeywordNotEmpty && inputKeyword != uiState.submittedKeyword }
    }

    BackHandler(enabled = isKeywordNotEmpty && isInputKeywordNotEmpty) {
        onKeywordSubmit("")
    }
    // Feeds the liquid glass fill of the tab row's pills. This page's own capture is only recorded
    // by the result pager below, so it is empty until a search has been submitted.
    val tabBackdrop = rememberMiuixBarBackdrop()

    MyScaffold(
        topBar = {
            // 嵌入 glass 搜索覆盖层时隐藏自带搜索框（覆盖层的字段是唯一输入源），
            // 但结果态的 TabRow 仍要显示——否则结果 pager 没有标签行，只能盲滑切换。
            if (hideTopBar) {
                AnimatedVisibility(
                    visible = isInputKeywordNotEmpty && isKeywordNotEmpty && !showSuggestion,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    // 覆盖层的页面现在全屏铺满（GlassSearchOverlay 不再用 Column 下压页面），顶栏从
                    // 屏幕顶起排：先为浮层搜索框让出「状态栏 + 搜索框行」——覆盖层字段行
                    // （44dp + 4+4dp）与 MiuixTopBarRowHeight(52dp) 同值，故 MiuixTopBarBlurBandHeight()
                    // 正好给出该偏移（且读 rootWindowInsets，不受 insets 消费链影响）；tab 行
                    // 落在它下方；band 高度覆盖整个顶部区（状态栏 + 浮层 + tab 区 8+40+8 +
                    // 余量 48dp），列表滚入搜索框背后时被渐进模糊吃掉——与吧内搜索结果页同一形态。
                    // 驱动接官方 offset ramp（当前页 pinned behavior，contentOffset 活跃）。
                    val embeddedFieldOffset = MiuixTopBarBlurBandHeight()
                    MiuixProgressiveBlurBar(
                        backdrop = tabBackdrop,
                        scrollBehavior = scrollBehaviors[pagerState.currentPage],
                        blurBandHeight = embeddedFieldOffset +
                                GlassSegmentedTabRowDefaults.Height + 16.dp +
                                GlassTopAppBarDefaults.BandOverhang,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = embeddedFieldOffset)
                                .padding(top = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            SearchTabRow(
                                pagerState = pagerState,
                                pages = pages,
                                sortTypes = sortTypes,
                                selectedSortType = uiState.sortType,
                                onSelectSortType = viewModel::onSortTypeChanged,
                                backdrop = tabBackdrop,
                            )
                        }
                    }
                }
                return@MyScaffold
            }
            // 双行栏（搜索行+tab 行）默认 band 公式 (前景+20dp)×1.2 过hang 太大，
            // 渐变零点落到栏下缘外、糊到行间隙与首卡顶：钳回前景实测高，淡出恰在栏下缘收干净。
            val barDensity = LocalDensity.current
            var barForegroundHeight by remember { mutableStateOf(0.dp) }
            TopAppBar(
                modifier = Modifier.onSizeChanged {
                    barForegroundHeight = with(barDensity) { it.height.toDp() }
                },
                blurBandHeight = barForegroundHeight.takeIf { it > 0.dp },
                barSurface = true,
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                    MiuixSearchTopBar(
                        modifier = Modifier
                            .then(
                                if (isWideWindow) {
                                    Modifier.fillMaxWidth(0.7f).widthIn(max = 720.dp)
                                } else {
                                    Modifier
                                }
                            )
                            .padding(start = Dp.Hairline, top = 4.dp, bottom = 4.dp)
                            .localSharedBounds(key = SearchToolbarSharedBoundsKey, zIndexInOverlay = 2.0f),
                        keyword = inputKeyword,
                        // 结果态该 backdrop 由下方结果 pager 录制，搜索框胶囊据此透出并模糊背后内容。
                        backdrop = tabBackdrop,
                        onKeywordChange = {
                            inputKeyword = it
                            viewModel.onKeywordInputChanged(keyword = it.trim())
                        },
                        onKeywordSubmit = onKeywordSubmit,
                        onBack = {
                            coroutineScope.launch { // Clear search field for transition animation
                                keyboardController?.hide()
                                if (isKeywordNotEmpty && isInputKeywordNotEmpty) {
                                    onKeywordSubmit("")
                                    delay(150) // Wait keyboard animation
                                }
                                navigator.navigateUp()
                            }
                        },
                    )
                    }
                },
                scrollBehavior = scrollBehaviors[pagerState.currentPage],
                backdrop = tabBackdrop,
            ) {
                AnimatedVisibility(
                    visible = isInputKeywordNotEmpty && isKeywordNotEmpty && !showSuggestion,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Box(
                        modifier = Modifier.then(
                            if (isWideWindow) {
                                Modifier.fillMaxWidth(0.7f).widthIn(max = 720.dp)
                            } else {
                                Modifier.fillMaxWidth()
                            }
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        SearchTabRow(
                            pagerState = pagerState,
                            pages = pages,
                            sortTypes = sortTypes,
                            selectedSortType = uiState.sortType,
                            onSelectSortType = viewModel::onSortTypeChanged,
                            backdrop = tabBackdrop,
                        )
                    }
                }
            }
        },
        snackbarHostState = snackbarHostState
    ) { contentPadding ->
        var isSearchHistoryExpanded by rememberSaveable { mutableStateOf(false) }

        // 嵌入覆盖层时页面全屏、搜索框是浮层：历史/联想态的 topBar 为空，Scaffold 的
        // contentPadding.top 掉到 0，内容会顶到状态栏与浮层下面（历史标题飞出屏幕的根因）。
        // 统一把顶部内缩钳到浮层下缘（状态栏 + 52dp 搜索框行）；结果态 topBar 已含该偏移，
        // maxOf 不会重复计算。
        val adjustedPadding: PaddingValues = if (hideTopBar) {
            PaddingValues(
                top = maxOf(contentPadding.calculateTopPadding(), MiuixTopBarBlurBandHeight()),
                bottom = contentPadding.calculateBottomPadding(),
            )
        } else {
            contentPadding
        }

        val historyContent: @Composable () -> Unit = {
            val history by viewModel.searchHistories.collectAsStateWithLifecycle()
            SearchHistoryList(
                history = history,
                onHistoryClick = onKeywordSubmit,
                expanded = { isSearchHistoryExpanded },
                onToggleExpand = { isSearchHistoryExpanded = !isSearchHistoryExpanded },
                onDelete = viewModel::onDeleteHistory,
                onClear = viewModel::onClearHistory,
                windowed = isWideWindow,
            )
            LaunchedEffect(Unit) {
                resetCurrentListState()
            }
        }

        if (!isInputKeywordNotEmpty) { // History list: empty input keyword
            if (isWideWindow) {
                SearchWindow(adjustedPadding) { historyContent() }
            } else {
                Container(
                    modifier = Modifier.padding(adjustedPadding)
                ) {
                    historyContent()
                }
            }
        } else if (showSuggestion) { // Suggestion list: input keyword != submitted keyword
            uiState.suggestion?.let {
                val suggestionContent: @Composable () -> Unit = {
                    SearchSuggestionList(
                        modifier = if (isWideWindow) Modifier.fillMaxWidth() else Modifier.fillMaxSize(),
                        contentPadding = if (isWideWindow) PaddingValues.Zero else adjustedPadding,
                        suggestion = it,
                        onForumClick = { f ->
                            keyboardController?.hide()
                            focusManager.clearFocus(force = true)
                            val transitionKey = f.id.toString() // use forum ID as transition animation key
                            navigator.navigateDebounced(Destination.Forum(forumName = f.name, avatar = f.avatar, transitionKey))
                        },
                        onItemClick = onKeywordSubmit,
                        windowed = isWideWindow,
                    )
                }
                if (isWideWindow) {
                    SearchWindow(adjustedPadding) { suggestionContent() }
                } else {
                    suggestionContent()
                }
            }
        } else if (isKeywordNotEmpty) { // Search result pager
            ProvideNavigator(navigator = navigator) {
                HorizontalPager(
                    state = pagerState,
                    key = { pages[it].titleRes },
                    modifier = Modifier
                        .fillMaxSize()
                        .miuixLayerBackdrop(tabBackdrop),
                    flingBehavior = PagerDefaults.flingBehavior(pagerState, snapPositionalThreshold = 0.75f)
                ) { i ->
                    movablePageContents[i](adjustedPadding, uiState.submittedKeyword, uiState.sortType)
                }
            }
        }
    }
}

/**
 * ITGSA 3.1.5 shallow window: below the search capsule on medium/expanded windows, history and
 * suggestions sit in a centred card capped at 720.dp instead of stretching edge to edge.
 */
@Composable
private fun SearchWindow(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            modifier = modifier
                .padding(top = 8.dp)
                .fillMaxWidth(0.7f)
                .widthIn(max = 720.dp)
                .heightIn(max = 480.dp),
            shape = SquircleShape(GlassDefaults.CornerRadius),
            color = MiuixTheme.colorScheme.surfaceContainer,
            contentColor = MiuixTheme.colorScheme.onSurfaceContainer,
            shadowElevation = 2.dp,
        ) {
            content()
        }
    }
}

@Composable
private fun SearchSuggestionList(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingNone,
    suggestion: SearchSuggestion,
    onForumClick: (SearchForum) -> Unit = {},
    onItemClick: (String) -> Unit = {},
    windowed: Boolean = false,
) {
    LazyColumn(
        // Inside the shallow window the list is already inset by the card, so the extra gutter
        // goes away and the row icons line up with the capsule's leading icon.
        modifier = modifier.padding(horizontal = if (windowed) 0.dp else 16.dp).overScrollVertical(),
        contentPadding = contentPadding
    ) {
        suggestion.forum?.let { forum ->
            item(key = forum.id, contentType = 0) {
                SearchForumItem(forum, transitionKey = forum.id.toString(), onClick = onForumClick)
            }
        }

        items(items = suggestion.suggestions, key = { it }) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .animateItem()
                    .clickable {
                        onItemClick(it)
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = AppIcons.Search,
                    contentDescription = stringResource(id = R.string.desc_search_sug, it),
                    tint = MiuixTheme.colorScheme.onBackgroundVariant,
                )

                Text(
                    text = it,
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Vertical gap between the tab row and the results below it, in dp.
 *
 * The pills already sit 8.dp under the search capsule (the capsule's own bottom padding inside the
 * bar row), while Miuix's `Scaffold` hands the body a `contentPadding.top` equal to the *whole* bar
 * height — so without this the first result card started flush against the pills' bottom edge, with
 * no gap at all. 8.dp is the inset the explore page puts around this same row, which keeps the pills
 * spaced symmetrically inside the bar (8.dp above, 8.dp below).
 */
private val SearchTabRowBottomGap = 8.dp

@Composable
private fun SearchTabRow(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    pages: List<SearchPages>,
    sortTypes: Options<Int>,
    @SearchThreadSortType selectedSortType: Int,
    onSelectSortType: (Int) -> Unit,
    backdrop: Backdrop? = null,
) {
    val coroutineScope = rememberCoroutineScope()

    Box(
        // The gap goes on the strip rather than on the tab row: the sort button is aligned
        // `CenterEnd` inside this Box, so insetting only the row would drop it out of line with
        // the pills. Because the padding is inside the bar, the Scaffold's `contentPadding` grows
        // with it and the results start exactly one gap below the pills.
        // Horizontal padding insets the sort pill to the same trailing edge as the search
        // capsule / the overlay's cancel button (both use GlassTopAppBarDefaults
        // HorizontalPadding); symmetric, so the centred pill group stays centred.
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = GlassTopAppBarDefaults.HorizontalPadding)
            .padding(bottom = SearchTabRowBottomGap),
        contentAlignment = Alignment.Center,
    ) {
        // 官方 miuix-glass GlassSegmentedTabRow（34dp，与动态页同款）；AGSL 不可用时
        // 回退官方 miuix-ui TabRow 平面态
        val searchTabs = pages.map { stringResource(it.titleRes) }
        AppSegmentedTabRow(
            tabs = searchTabs,
            selectedIndex = pagerState.currentPage,
            onSelect = { index ->
                coroutineScope.launch {
                    if (abs(pagerState.currentPage - index) > 1) {
                        pagerState.scrollToPage(index)
                    } else {
                        pagerState.animateScrollToPage(index)
                    }
                }
            },
            backdrop = backdrop,
        )

        // Sorting only affects thread results, but the trigger stays enabled on every tab: the
        // picked order is shared state and applies as soon as the thread tab is shown. Gating it on
        // the thread tab left a trigger that silently swallowed taps (ClickMenu forwards `enabled`
        // to combinedClickable).
        SortMenuButton(
            sortTypes = sortTypes,
            currentSortType = { selectedSortType },
            onSortTypeChanged = onSelectSortType,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
fun SearchHistoryList(
    modifier: Modifier = Modifier,
    history: List<String>,
    onHistoryClick: (String) -> Unit,
    expanded: () -> Boolean,
    onToggleExpand: () -> Unit = {},
    onDelete: (String) -> Unit = {},
    onClear: () -> Unit = {},
    windowed: Boolean = false,
) {
    val hasMore = history.size > 6

    Column(
        modifier = Modifier
            // A window shrinks to the history it holds; the old full-height column only made sense
            // for the full-screen page.
            .then(if (windowed) Modifier else Modifier.fillMaxHeight())
            .overScrollVertical()
            .verticalScroll(rememberScrollState())
            .then(modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Mirrors Miuix SmallTitle's tokens; a Row is needed to seat the clear action beside it.
            Text(
                text = stringResource(id = R.string.title_search_history),
                modifier = Modifier.weight(1f),
                style = MiuixTheme.textStyles.subtitle,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
            if (history.isNotEmpty()) {
                Text(
                    text = stringResource(id = R.string.button_clear_all),
                    modifier = Modifier.clickableNoIndication(onClick = onClear),
                    color = MiuixTheme.colorScheme.primary,
                    style = MiuixTheme.textStyles.button
                )
            }
        }

        FlowRow(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .animateContentSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val maxItemViewSize = if (!expanded() && hasMore) 6 else history.size

            for (i in 0 until maxItemViewSize) {
                val searchHistory = history[i]
                // Miuix has no chip that also handles a long press, so the pill is composed from the
                // squircle shape and Miuix tokens, matching Miuix Button's default secondary surface.
                Box(
                    modifier = Modifier
                        .squircleBackground(
                            color = MiuixTheme.colorScheme.secondaryVariant,
                            cornerRadius = ButtonDefaults.CornerRadius,
                        )
                        .squircleClip(ButtonDefaults.CornerRadius)
                        .combinedClickable(
                            onClick = { onHistoryClick(searchHistory) },
                            onLongClick = { onDelete(searchHistory) }
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = searchHistory,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSecondaryVariant,
                    )
                }
            }
        }

        if (hasMore) {
            Button(
                onClick = onToggleExpand,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Icon(
                    imageVector = if (expanded()) AppIcons.ExpandLess else AppIcons.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (expanded()) {
                        stringResource(id = R.string.button_expand_less_history)
                    } else {
                        stringResource(id = R.string.button_expand_more_history)
                    }
                )
            }
        } else if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(id = R.string.title_empty),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
        }
    }
}

@Preview("SearchTopBar")
@Composable
private fun PreviewSearchTopBar() {
    var keyword by remember { mutableStateOf("") }
    TiebaLiteTheme {
        Surface(
            modifier = Modifier
                .height(TopAppBarDefaults.TopAppBarExpandedHeight)
                .padding(vertical = 8.dp, horizontal = 16.dp)
        ) {
            MiuixSearchTopBar(
                keyword = keyword,
                onKeywordChange = { keyword = it }
            )
        }
    }
}

@Preview("SearchHistoryList")
@Composable
private fun PreviewSearchHistoryList() {
    TiebaLiteTheme {
        var expanded by remember { mutableStateOf(false) }
        Surface {
            SearchHistoryList(
                history = (0..20).map { if (it % 2 == 0) "记录$it" else "搜索记录$it" },
                onHistoryClick = {},
                expanded = { expanded },
                onToggleExpand = { expanded = !expanded },
            )
        }
    }
}

@Preview("SearchSuggestionList", backgroundColor = 0xFFFFFFFF)
@Composable
private fun SearchSuggestionListPreview() = TiebaLiteTheme {
    Surface {
        SearchSuggestionList(
            suggestion = SearchSuggestion(
                forum = SearchForum(name = "吃瓜吧", slogan = "Test"),
                suggestions = listOf("1", "2", "3")
            )
        )
    }
}