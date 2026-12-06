package com.huanchengfly.tieba.post.ui.page.history

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.sharp.Close
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemElevation
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberContainedSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.isScrolling
import com.huanchengfly.tieba.post.core.database.model.ForumHistory
import com.huanchengfly.tieba.post.core.database.model.History
import com.huanchengfly.tieba.post.core.database.model.ThreadHistory
import com.huanchengfly.tieba.post.core.designsystem.icon.TbIcons
import com.huanchengfly.tieba.post.core.navigation.LocalBackButtonState
import com.huanchengfly.tieba.post.core.ui.ProvideContentColorTextStyle
import com.huanchengfly.tieba.post.core.ui.animation.FadedVisibility
import com.huanchengfly.tieba.post.core.ui.animation.LocalSharedTransitionScope
import com.huanchengfly.tieba.post.core.ui.animation.animateEnterExit
import com.huanchengfly.tieba.post.core.ui.animation.localSharedBounds
import com.huanchengfly.tieba.post.core.ui.component.ActionItem
import com.huanchengfly.tieba.post.core.ui.component.DeleteIconButton
import com.huanchengfly.tieba.post.core.ui.modifier.onCase
import com.huanchengfly.tieba.post.core.ui.modifier.withNonNull
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import com.huanchengfly.tieba.post.repository.UserHistory
import com.huanchengfly.tieba.post.ui.ForumAvatarSharedBoundsKey
import com.huanchengfly.tieba.post.ui.ForumTitleSharedBoundsKey
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.thread.ThreadFrom
import com.huanchengfly.tieba.post.ui.page.user.sharedUserAvatar
import com.huanchengfly.tieba.post.ui.page.user.sharedUserNickname
import com.huanchengfly.tieba.post.ui.page.user.sharedUsername
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.DefaultBackToTopFAB
import com.huanchengfly.tieba.post.ui.widgets.compose.ExtendedFabHeight
import com.huanchengfly.tieba.post.ui.widgets.compose.FancyAnimatedIndicatorWithModifier
import com.huanchengfly.tieba.post.ui.widgets.compose.MoreMenuItem
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBarPaged
import com.huanchengfly.tieba.post.ui.widgets.compose.UserHeaderPlaceholder
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedListItemColors
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberPagerListStates
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.utils.DateTimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Date Header -> Null
 * History Item -> String
 * else -> [androidx.paging.compose.PagingPlaceholderContentType]
 * */
private const val HistoryItemContentType = "history"

private val SearchBarState.isSearching
    get() = this.targetValue == SearchBarValue.Expanded

private enum class HistoryType {
    THREAD, FORUM, USER;
}

@Composable
fun HistoryPage(
    onBack: () -> Unit,
    onNavigateHistory: (NavKey) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = rememberSnackbarHostState()
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val scaffoldContentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp + ExtendedFabHeight)

    val onHistoryClicked: (History) -> Unit = {
        val navKey = when(it) {
            is ThreadHistory -> {
                Destination.Thread(threadId = it.id, postId = it.pid, seeLz = it.isSeeLz, from = ThreadFrom.History)
            }

            is ForumHistory -> Destination.Forum(forumName = it.name, avatar = it.avatar)

            is UserHistory -> {
                Destination.UserProfile(
                    uid = it.id,
                    avatar = it.avatar,
                    nickname = it.name,
                    username = it.username,
                    transitionKey = it.id.toString(), // Avoid duplicate nickname
                    recordHistory = false
                )
            }

            else -> throw RuntimeException("Unknow history type: ${ it::class.simpleName }")
        }
        onNavigateHistory(navKey)
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val isUpdating by viewModel.updating.collectAsStateWithLifecycle()
    val searchBarState = rememberContainedSearchBarState()

    val selectedItems = remember { mutableStateSetOf<History>() }
    var selectMode by remember { mutableStateOf(false) }
    BackHandler(enabled = selectMode) {
        selectMode = false
        selectedItems.clear()
    }

    val listStates = rememberPagerListStates(HistoryType.entries.size)
    val pagerState = rememberPagerState { listStates.size }

    MyScaffold(
        topBar = {
            TopAppBarPaged(
                modifier = Modifier.withNonNull(sharedTransitionScope) {
                    Modifier.animateEnterExit(LocalNavAnimatedContentScope.current)
                },
                title = {
                    Text(text = stringResource(R.string.title_history))
                    val queryString by viewModel.queryString.collectAsStateWithLifecycle()
                    if (searchBarState.isSearching) {
                        CompositionLocalProvider(
                            LocalSharedTransitionScope provides null,
                            LocalTextStyle provides MaterialTheme.typography.titleMedium,
                        ) {
                            SearchDialog(
                                state = searchBarState,
                                currentPage = pagerState.currentPage,
                                query = { queryString },
                                onQueryChange = viewModel::onQueryChange,
                                onHistoryClicked = onHistoryClicked,
                                pagingDataProvider = {
                                    when (it) {
                                        HistoryType.THREAD -> viewModel.queryThread
                                        HistoryType.FORUM -> viewModel.queryForum
                                        HistoryType.USER -> viewModel.queryUser
                                    }
                                }
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (LocalBackButtonState.current && sharedTransitionScope?.isTransitionActive != true) {
                        BackNavigationIcon(onBackPressed = onBack)
                    } else {
                        Spacer(modifier = Modifier.minimumInteractiveComponentSize())
                    }
                },
                actions = {
                    val deleteVisible by remember { derivedStateOf { isUpdating || selectMode } }
                    if (!deleteVisible) {
                        ActionItem(
                            icon = TbIcons.Search,
                            contentDescription = R.string.title_search,
                        ) {
                            coroutineScope.launch {
                                searchBarState.animateToExpanded()
                            }
                        }
                    }
                    FadedVisibility(visible = deleteVisible) {
                        DeleteIconButton(deleting = isUpdating, enabled = selectedItems.isNotEmpty()) {
                            selectMode = false
                            viewModel.onDelete(selectedItems.toList())
                            selectedItems.clear()
                        }
                    }

                    ClickMenu(
                        menuContent = {
                            TextIconMenuItem(
                                text = stringResource(R.string.button_clear_all),
                                icon = Icons.Rounded.DeleteSweep,
                                enabled = !isUpdating,
                            ) {
                                viewModel.onDeleteAll()
                                context.toastShort(R.string.toast_clear_success)
                                onBack()
                            }
                        },
                        triggerShape = CircleShape,
                        content = MoreMenuItem,
                    )
                },
                scrollBehavior = scrollBehavior,
                canScrollBackward = {
                    sharedTransitionScope?.isTransitionActive != true && listStates[pagerState.currentPage].canScrollBackward
                },
                content = {
                    AnimatedVisibility(visible = !selectMode) {
                        HistoryTabRow(
                            selected = HistoryType.entries[pagerState.currentPage],
                            onTabChanged = {
                                coroutineScope.launch { pagerState.animateScrollToPage(it.ordinal) }
                            }
                        )
                    }
                },
            )
        },
        snackbarHostState = snackbarHostState,
        floatingActionButton = {
            val visible by remember {
                derivedStateOf { !pagerState.isScrolling && listStates[pagerState.currentPage].canScrollBackward }
            }
            DefaultBackToTopFAB(visible = visible) {
                coroutineScope.launch {
                    listStates[pagerState.currentPage].scrollToItem(0)
                    scrollBehavior.state.contentOffset = 0f
                    scrollBehavior.state.heightOffset = 0f
                }
            }
        },
    ) { paddingValues ->
        val contentPadding = paddingValues + scaffoldContentPadding
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.onCase(!selectMode) {
                nestedScroll(scrollBehavior.nestedScrollConnection)
            },
            key = { it },
            userScrollEnabled = !selectMode
        ) { index ->
            val pagingData = when (HistoryType.entries[index]) {
                HistoryType.THREAD -> viewModel.threadHistory

                HistoryType.FORUM -> viewModel.forumHistory

                HistoryType.USER -> viewModel.userHistory
            }

            HistoryColumn(
                state = listStates[index],
                contentPadding = contentPadding,
                pagedItems = pagingData.collectAsLazyPagingItems(),
                selectedItems = selectedItems,
                onClick = { it: History ->
                    if (selectMode) {
                        if (selectedItems.contains(it)) selectedItems -= it else selectedItems += it
                    } else {
                        onHistoryClicked(it)
                    }
                },
                onLongClick = { history ->
                    if (!isUpdating && !selectMode) {
                        selectedItems += history
                        selectMode = true
                    }
                }
            )
        }
    }
}

@Composable
private fun HistoryTabRow(
    modifier: Modifier = Modifier,
    selected: HistoryType,
    onTabChanged: (HistoryType) -> Unit
) {
    PrimaryTabRow(
        modifier = modifier,
        selectedTabIndex = selected.ordinal,
        indicator = {
            FancyAnimatedIndicatorWithModifier(selected.ordinal)
        },
        containerColor = Color.Transparent,
    ) {
        HistoryType.entries.fastForEach { type ->
            Tab(
                text = {
                    Text(
                        text = stringResource(when (type) {
                            HistoryType.THREAD -> R.string.title_history_thread

                            HistoryType.FORUM -> R.string.title_history_forum

                            HistoryType.USER -> R.string.title_history_user
                        }),
                        letterSpacing = 0.75.sp
                    )
                },
                selected = selected == type,
                onClick = {
                    onTabChanged(type)
                },
                unselectedContentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SearchDialog(
    modifier: Modifier = Modifier,
    state: SearchBarState,
    currentPage: Int,
    query: () -> String,
    onQueryChange: (String) -> Unit,
    onHistoryClicked: (History) -> Unit,
    pagingDataProvider: (HistoryType) -> Flow<PagingData<HistoryUiModel>>,
) {
    val pagerState = rememberPagerState(initialPage = currentPage) { HistoryType.entries.size }
    val coroutineScope = rememberCoroutineScope()
    val closeSearch: () -> Unit = {
        onQueryChange("")
        coroutineScope.launch {
            state.snapTo(0f)
        }
    }
    ExpandedFullScreenContainedSearchBar(
        state = state,
        modifier = modifier,
        inputField = {
            SearchBarDefaults.InputField(
                query = query(),
                onQueryChange = onQueryChange,
                onSearch = {},
                expanded = false,
                onExpandedChange = {  },
                placeholder = { Text(stringResource(R.string.title_search)) },
                leadingIcon = {
                    BackNavigationIcon(onBackPressed = closeSearch)
                },
                trailingIcon = {
                    if (query().isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Sharp.Close,
                                contentDescription = stringResource(R.string.button_clear)
                            )
                        }
                    }
                }
            )
        },
    ) {
        HistoryTabRow(
            selected = HistoryType.entries[pagerState.currentPage],
            onTabChanged = {
                coroutineScope.launch { pagerState.animateScrollToPage(it.ordinal) }
            }
        )

        Container(fluid = LocalBackButtonState.current) {
            HorizontalPager(state = pagerState, key = { it }) { index ->
                val currentType = HistoryType.entries[index]
                val pagedItems = pagingDataProvider(currentType).collectAsLazyPagingItems()
                if (pagedItems.itemCount == 0) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (query().isEmpty()) return@Box
                        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_empty_box))
                        LottieAnimation(
                            composition = composition,
                            modifier = Modifier
                                .width(280.dp)
                                .aspectRatio(2f)
                        )
                    }
                    return@HorizontalPager
                }

                HistoryColumn(
                    contentPadding = PaddingValues(16.dp),
                    pagedItems = pagedItems,
                    selectedItems = emptySet(),
                    onClick = onHistoryClicked,
                    onLongClick = {}
                )
            }
        }
    }

    BackHandler(enabled = state.isSearching, onBack = closeSearch)
}

@Composable
private fun TimeText(modifier: Modifier = Modifier, time: Long) {
    val context = LocalContext.current
    Text(
        text = remember(time) { DateTimeUtils.getRelativeTimeString(context, time) },
        modifier = modifier
    )
}

@Composable
private fun HistoryBaseItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    avatar: @Composable BoxScope.() -> Unit,
    name: @Composable () -> Unit,
    etc: (@Composable () -> Unit)? = null,
    time: @Composable () -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(Sizes.Small), contentAlignment = Alignment.Center) {
            avatar()
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(0.65f), CircleShape)
                        .padding(6.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            ProvideTextStyle(MaterialTheme.typography.titleSmallEmphasized, content = name)

            if (etc != null) {
                ProvideContentColorTextStyle(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    content = etc
                )
            }
        }

        ProvideTextStyle(MaterialTheme.typography.bodyMedium, content = time)
    }
}

@NonRestartableComposable
@Composable
private fun ForumItem(modifier: Modifier = Modifier, item: ForumHistory, selected: Boolean) {
    HistoryBaseItem(
        modifier = modifier,
        selected = selected,
        avatar = {
            Avatar(
                modifier = Modifier
                    .matchParentSize()
                    .localSharedBounds(key = ForumAvatarSharedBoundsKey(item.name, null)),
                data = item.avatar,
            )
        },
        name = {
            Text(
                text = stringResource(R.string.title_forum, item.name),
                modifier = Modifier.localSharedBounds(key = ForumTitleSharedBoundsKey(item.name, null)),
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
        },
        time = { TimeText(time = item.timestamp) }
    )
}

@Composable
private fun ThreadItem(modifier: Modifier = Modifier, item: ThreadHistory, selected: Boolean) {
    val context = LocalContext.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(Sizes.Tiny)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = item.title, overflow = TextOverflow.Ellipsis, maxLines = 2)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(modifier = Modifier.size(20.dp), data = item.avatar)
                Text(
                    text = remember(item) {
                        buildAnnotatedString {
                            append(item.name)
                            if (!item.forum.isNullOrEmpty()) {
                                append(" • ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
                                    append(context.getString(R.string.title_forum, item.forum))
                                }
                            }
                        }
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = remember(item.timestamp) {
                    val timeText = DateTimeUtils.getRelativeTimeString(context, item.timestamp)
                    if (item.floor > 0) {
                        context.getString(R.string.history_read_up_to_floor, timeText, item.floor)
                    } else {
                        timeText
                    }
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                style = MaterialTheme.typography.bodySmallEmphasized,
            )
        }

        if (!item.thumbnail.isNullOrEmpty()) {
            Spacer(modifier = Modifier.size(8.dp))
            Avatar(
                modifier = Modifier
                    .align(Alignment.Top)
                    .size(Sizes.Large),
                data = item.thumbnail,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

@NonRestartableComposable
@Composable
private fun UserItem(modifier: Modifier = Modifier, item: UserHistory, selected: Boolean) {
    val extraKey = item.id
    HistoryBaseItem(
        modifier = modifier,
        selected = selected,
        avatar = {
            Avatar(
                modifier = Modifier.matchParentSize().sharedUserAvatar(uid = item.id, extraKey),
                data = item.avatar,
            )
        },
        name = {
            Text(
                text = item.name,
                modifier = Modifier.sharedUserNickname(nickname = item.name, extraKey),
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
        },
        etc = item.username?.let { {
            Text(
                text = remember { "($it)" },
                modifier = Modifier.sharedUsername(username = it, extraKey)
            )
        } },
        time = { TimeText(time = item.timestamp) }
    )
}

@NonRestartableComposable
@Composable
private fun DateHeader(modifier: Modifier = Modifier, time: String) {
    val isToday = time.length <= 5
    Text(
        text = time,
        modifier = modifier.padding(vertical = 12.dp),
        color = if (isToday) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
private fun <T : HistoryUiModel> HistoryColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues,
    pagedItems: LazyPagingItems<T>,
    selectedItems: Set<History>,
    onClick: (History) -> Unit,
    onLongClick: (History) -> Unit,
) {
    val listItemColors = SegmentedListItemColors
    val listItemElevation = ListItemElevation(Dp.Hairline, Dp.Hairline)
    val listItemContentPadding = PaddingValues(10.dp) // ListItem.InteractiveListStartPadding

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(1.5.dp),
    ) {
        items(
            count = pagedItems.itemCount,
            key = pagedItems.itemKey { if (it is HistoryUiModel.Item) it.history.id else it.toString() },
            contentType = pagedItems.itemContentType {
                if (it is HistoryUiModel.Item) HistoryItemContentType else null
            }
        ) { i ->
            when (val item = pagedItems[i]) {
                is HistoryUiModel.Item -> item.history.let { history ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val selected = selectedItems.contains(history)
                    SegmentedListItem(
                        selected = selected,
                        onClick = {
                            onClick(history)
                        },
                        shapes = historySegmentedShapes(index = i, pagedItems = pagedItems),
                        modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null),
                        verticalAlignment = Alignment.CenterVertically,
                        onLongClick = {
                            onLongClick(history)
                        },
                        colors = listItemColors,
                        elevation = listItemElevation,
                        contentPadding = listItemContentPadding,
                        interactionSource = interactionSource,
                    ) {
                        when (history) {
                            is ThreadHistory -> ThreadItem(item = history, selected = selected)

                            is ForumHistory -> ForumItem(item = history, selected = selected)

                            is UserHistory -> UserItem(item = history, selected = selected)

                            else -> throw RuntimeException()
                        }
                    }
                }

                is HistoryUiModel.DateHeader -> {
                    DateHeader(modifier = Modifier.animateItem(), time = item.date)
                }

                null -> UserHeaderPlaceholder(
                    modifier = Modifier
                        .background(listItemColors.containerColor, ListItemDefaults.shapes().shape)
                        .padding(listItemContentPadding)
                )
            }
        }
    }
}

@NonRestartableComposable
@Composable
private fun <T: HistoryUiModel> historySegmentedShapes(index: Int, pagedItems: LazyPagingItems<T>): ListItemShapes {
    val count = pagedItems.itemCount
    val isFirstItem = index > 0 && pagedItems.peek(index - 1) is HistoryUiModel.DateHeader
    val isLastItem = index + 1 == count || pagedItems.peek(index + 1) is HistoryUiModel.DateHeader

    return when {
        isFirstItem && isLastItem -> ListItemDefaults.shapes().run { copy(shape = selectedShape) }

        isFirstItem -> ListItemDefaults.segmentedShapes(index = 0, count = count)

        isLastItem -> ListItemDefaults.segmentedShapes(index = index, count = index + 1)

        else -> ListItemDefaults.segmentedShapes(index, count)
    }
}
