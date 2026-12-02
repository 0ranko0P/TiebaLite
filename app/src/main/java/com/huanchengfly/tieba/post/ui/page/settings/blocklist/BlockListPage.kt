package com.huanchengfly.tieba.post.ui.page.settings.blocklist

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.isScrolling
import com.huanchengfly.tieba.post.models.database.BlockKeyword
import com.huanchengfly.tieba.post.models.database.BlockUser
import com.huanchengfly.tieba.post.plus
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.FloatingActionButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.miuix.miuixLayerBackdrop
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixBarBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop as kyantLayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop as kyantRememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import com.huanchengfly.tieba.post.ui.common.FadedVisibility
import com.huanchengfly.tieba.post.ui.icons.RegularExpression
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.CenterAlignedTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.GlassFabMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.DeleteIconButton
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.PlainTooltipBox
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import com.huanchengfly.tieba.post.ui.miuix.AppSegmentedTabRow
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import kotlinx.coroutines.launch
import kotlin.random.Random
import com.huanchengfly.tieba.post.ui.miuix.rememberMiuixPinnedScrollBehavior

private sealed class BlockType(val title: Int, val contentDescription: Int) {
    object Blacklist: BlockType(R.string.title_black_list, R.string.title_add_black)

    object Whitelist: BlockType(R.string.title_white_list, R.string.title_add_white)
}

private class BlockKeywordOption(val isRegex: Boolean, val isWhitelisted: Boolean)

// Keep the standalone block FAB optically aligned with the list inset.
private fun Modifier.fabMenuOffset(): Modifier = this then Modifier.offset(x = -(16).dp, y = -(16).dp)

/**
 * Inner padding of one block-list card: the same 16.dp horizontal inset the Material list rows
 * used, with a slightly tighter vertical rhythm so one-line (keyword / forum) and two-line (user)
 * rows read evenly.
 */
private val BlockRowInsideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

@Composable
private fun KeywordBlockDialog(
    modifier: Modifier = Modifier,
    dialogState: DialogState = rememberDialogState(),
    option: BlockKeywordOption? = null,
    isError: ((String) -> Boolean)? = null,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit
) {
    LaunchedEffect(option) {
        if (option != null) dialogState.show()
    }

    var keywordText by remember { mutableStateOf("") }
    LaunchedEffect(dialogState.show) {
        if (dialogState.show) keywordText = ""
    }
    val keywordError by remember { derivedStateOf { isError?.invoke(keywordText) == true } }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val titleRes = option?.let { (if (it.isWhitelisted) BlockType.Whitelist else BlockType.Blacklist).contentDescription }
    val contentRes = option?.let {
        when {
            it.isWhitelisted && it.isRegex -> R.string.dialog_add_whitelist_regex
            it.isWhitelisted && !it.isRegex -> R.string.dialog_add_whitelist
            !it.isWhitelisted && it.isRegex -> R.string.dialog_add_blocklist_regex
            else -> R.string.dialog_add_blocklist
        }
    }

    GlassDialog(
        show = dialogState.show && option != null,
        onDismissRequest = { dialogState.show = false },
        onDismissFinished = { if (option == null) onCancel() },
        modifier = modifier,
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = titleRes?.let { stringResource(id = it) },
        summary = contentRes?.let { stringResource(id = it) },
    ) {
        MiuixTextField(
            value = keywordText,
            onValueChange = { keywordText = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    if (!keywordError) {
                        dialogState.show = false
                        onConfirm(keywordText)
                    }
                }
            ),
            modifier = Modifier
                .focusRequester(focusRequester)
                .fillMaxWidth(),
        )
        LaunchedEffect(dialogState.show) {
            if (dialogState.show) focusRequester.requestFocus()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = {
                    dialogState.show = false
                    onCancel()
                },
                modifier = Modifier.weight(1f),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    dialogState.show = false
                    onConfirm(keywordText)
                },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                enabled = !keywordError,
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_sure),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}

@Composable
private fun ForumBlockDialog(
    modifier: Modifier = Modifier,
    dialogState: DialogState = rememberDialogState(),
    type: BlockType? = null,
    isError: ((String) -> Boolean)? = null,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit
) {
    LaunchedEffect(type) {
        if (type != null) dialogState.show()
    }

    var keywordText by remember { mutableStateOf("") }
    LaunchedEffect(dialogState.show) {
        if (dialogState.show) keywordText = ""
    }
    val keywordError by remember { derivedStateOf { isError?.invoke(keywordText) == true } }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    GlassDialog(
        show = dialogState.show && type != null,
        onDismissRequest = { dialogState.show = false },
        onDismissFinished = { if (type == null) onCancel() },
        modifier = modifier,
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = type?.let { stringResource(id = it.contentDescription) },
        summary = stringResource(id = R.string.dialog_add_blocklist_forum),
    ) {
        MiuixTextField(
            value = keywordText,
            onValueChange = { if (!it.contains(' ')) keywordText = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    if (!keywordError) {
                        dialogState.show = false
                        onConfirm(keywordText)
                    }
                }
            ),
            modifier = Modifier
                .focusRequester(focusRequester)
                .fillMaxWidth(),
        )
        LaunchedEffect(dialogState.show) {
            if (dialogState.show) focusRequester.requestFocus()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = {
                    dialogState.show = false
                    onCancel()
                },
                modifier = Modifier.weight(1f),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    dialogState.show = false
                    onConfirm(keywordText)
                },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
                enabled = !keywordError,
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_sure),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}

@Composable
fun ForumBlockListPage(
    onBack: () -> Unit,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页不再画自己的顶栏。 */
    paneMode: Boolean = false,
    viewModel: ForumBlockListViewModel = hiltViewModel(),
) {
    val blackList by viewModel.blackList.collectAsStateWithLifecycle()
    val isUpdating by viewModel.updating.collectAsStateWithLifecycle()
    val (addBlockForum, setBlockForum) = remember { mutableStateOf<BlockType?>(null) }

    if (addBlockForum != null) {
        ForumBlockDialog(
            type = addBlockForum,
            isError = viewModel::isForumInvalid,
            onConfirm = viewModel::upsert,
            onCancel = { setBlockForum(null) },
        )
    }

    BlockListScaffold(
        title = R.string.settings_block_forum,
        pages = listOf(BlockType.Blacklist),
        blackList = { blackList },
        whitelist = { null },
        onBack = onBack,
        paneMode = paneMode,
        onSelectItems = viewModel::delete,
        isUpdating = { isUpdating },
        itemKeyProvider = { _, keyword -> keyword },
        floatingActionButton = { visible, blockType ->
            PlainTooltipBox(
                contentDescription = stringResource(blockType.contentDescription),
            ) {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = GlassMotion.default()) +
                        slideInVertically(animationSpec = GlassMotion.default()) { it / 2 },
                    exit = fadeOut(animationSpec = GlassMotion.default()) +
                        slideOutVertically(animationSpec = GlassMotion.default()) { it / 2 },
                ) {
                    GlassFloatingActionButton(
                        modifier = Modifier.fabMenuOffset(),
                        backdrop = LocalLiquidGlassBackdrop.current,
                        onClick = {
                            setBlockForum(blockType)
                        }
                    ) {
                        Icon(
                            imageVector = AppIcons.Add,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    ) { forumName ->
        ForumItem(forumName = forumName)
    }
}

@Composable
fun KeywordBlockListPage(
    onBack: () -> Unit,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页不再画自己的顶栏。 */
    paneMode: Boolean = false,
    viewModel: KeywordBlockListViewModel = hiltViewModel(),
) {
    val (addKeywordOpt, setKeywordOpt) = remember { mutableStateOf<BlockKeywordOption?>(null) }

    KeywordBlockDialog(
        option = addKeywordOpt,
        isError = {
            viewModel.isInvalid(keyword = it.trim(), isRegex = addKeywordOpt!!.isRegex)
        },
        onConfirm = { keyword ->
            addKeywordOpt?.apply {
                viewModel.upsert(BlockKeyword(-1, keyword, isRegex, isWhitelisted))
            }
        },
        onCancel = { setKeywordOpt(null) },
    )

    val blackList by viewModel.blackList.collectAsStateWithLifecycle()
    val whitelist by viewModel.whiteList.collectAsStateWithLifecycle()
    val isUpdating by viewModel.updating.collectAsStateWithLifecycle()

    BlockListScaffold(
        blackList = { blackList },
        whitelist = { whitelist },
        onBack = onBack,
        paneMode = paneMode,
        onSelectItems = viewModel::delete,
        isUpdating = { isUpdating },
        floatingActionButton = { visible, blockType ->
            BlockFloatingActionButtonMenu(visible = visible) { isRegex ->
                val isWhitelisted = blockType === BlockType.Whitelist
                setKeywordOpt(BlockKeywordOption(isRegex, isWhitelisted))
            }
        },
        itemKeyProvider = { _, item -> item.id },
    ) { item ->
        KeywordItem(keyword = item.keyword, isRegex = item.isRegex)
    }
}

@Composable
fun UserBlockListPage(
    onBack: () -> Unit,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页不再画自己的顶栏。 */
    paneMode: Boolean = false,
    viewModel: UserBlockListViewModel = hiltViewModel(),
) {
    val blackList by viewModel.blackList.collectAsStateWithLifecycle()
    val whitelist by viewModel.whiteList.collectAsStateWithLifecycle()
    val isUpdating by viewModel.updating.collectAsStateWithLifecycle()

    BlockListScaffold(
        title = R.string.settings_block_user,
        blackList = { blackList },
        whitelist = { whitelist },
        onBack = onBack,
        paneMode = paneMode,
        onSelectItems = viewModel::delete,
        isUpdating = { isUpdating },
        itemKeyProvider = { _, item -> item.uid },
    ) {
        UserItem(user = it)
    }
}

@Composable
private fun <T> BlockListScaffold(
    title: Int = R.string.settings_block_keyword,
    pages: List<BlockType> = remember { listOf(BlockType.Blacklist, BlockType.Whitelist) },
    blackList: () -> List<T>?,
    whitelist: () -> List<T>?,
    onBack: () -> Unit = {},
    /** 面板模式：平板设置页的右栏自己画标题栏，本页不再画自己的顶栏。 */
    paneMode: Boolean = false,
    onSelectItems: (List<T>) -> Unit = {},
    isUpdating: () -> Boolean = { false },
    floatingActionButton: (@Composable (visible: Boolean, BlockType) -> Unit)? = null,
    itemKeyProvider: (Int, item: T) -> Any = { _, it -> it.toString() },
    itemContent: @Composable (item: T) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = rememberMiuixPinnedScrollBehavior()
    val pagerState = rememberPagerState { pages.size }

    // Miuix cards are separate surfaces, so consecutive rows need air between them; the Material
    // segmented list this replaced packed the rows 1.dp apart (its inner corners were square).
    val listContentPadding = PaddingValues(
        start = 16.dp,
        top = 16.dp,
        end = 16.dp,
        bottom = 48.dp + FloatingActionButtonDefaults.MinHeight,
    )

    val selectedItems = remember { mutableStateSetOf<T>() }
    var selectMode by remember { mutableStateOf(false) }
    BackHandler(enabled = selectMode) {
        selectMode = false
        selectedItems.clear()
    }
    // Feeds the liquid glass fill of the tab row's pills
    val tabBackdrop = rememberMiuixBarBackdrop()
    // 底栏同款液态玻璃走 Kyant 捕获：只包内容区，顶栏在外面采样。
    val glassBackdrop = if (isRuntimeShaderSupported()) kyantRememberLayerBackdrop() else null

    MyScaffold(
        topBar = {
            if (paneMode) return@MyScaffold
            CenterAlignedTopAppBar(
                titleRes = title,
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = onBack)
                },
                actions = {
                    FadedVisibility(visible = selectMode || isUpdating()) {
                        DeleteIconButton(deleting = isUpdating(), enabled = selectedItems.isNotEmpty()) {
                            selectMode = false
                            onSelectItems(selectedItems.toList())
                            selectedItems.clear()
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                backdrop = tabBackdrop
            ) {
                if (pagerState.pageCount <= 1) return@CenterAlignedTopAppBar
                AnimatedVisibility(visible = !selectMode) {
                    AppSegmentedTabRow(
                        tabs = pages.map { stringResource(id = it.title) },
                        selectedIndex = pagerState.currentPage,
                        onSelect = { i ->
                            coroutineScope.launch { pagerState.animateScrollToPage(i) }
                        },
                        backdrop = tabBackdrop,
                    )
                }
            }
        },
        floatingActionButton = {
            if (floatingActionButton == null) return@MyScaffold

            val fabVisibleState by remember {
                derivedStateOf { !isUpdating() && !selectMode && !pagerState.isScrolling }
            }
            floatingActionButton(fabVisibleState, pages[pagerState.currentPage])
        },
    ) { contentPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .miuixLayerBackdrop(tabBackdrop)
                .then(
                    if (glassBackdrop != null) {
                        Modifier.kyantLayerBackdrop(glassBackdrop)
                    } else {
                        Modifier
                    }
                ),
            key = { it },
            userScrollEnabled = !selectMode
        ) { index ->
            val items = if (pages[index] == BlockType.Blacklist) blackList() else whitelist()
            StateScreen(
                isEmpty = items.isNullOrEmpty(),
                isError = false,
                isLoading = items == null,
                screenPadding = contentPadding,
            ) {
                if (items == null) return@StateScreen
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .overScrollVertical(onOffsetChanged = { scrollBehavior.state.overscrollOffset = it })
                        .nestedScroll(scrollBehavior.nestedScrollConnection),
                    contentPadding = contentPadding + listContentPadding,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(items, key = itemKeyProvider) { _, item ->
                        val selected = selectedItems.contains(item)
                        // One Miuix card per row (`CardDefaults.CornerRadius` = 16.dp, drawn with
                        // squircleSurface's continuous curvature). The Material `SegmentedListItem`
                        // this replaces rendered a ~4.dp circular arc, which read as a flat
                        // rectangle next to the rest of the HyperOS UI.
                        // Card's clickable overload owns tap and long-press together, so select
                        // mode keeps working without a hand-built gesture wrapper.
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(fadeInSpec = null, fadeOutSpec = null),
                            insideMargin = BlockRowInsideMargin,
                            colors = if (selected) {
                                CardDefaults.defaultColors(
                                    color = MiuixTheme.colorScheme.secondaryContainer,
                                )
                            } else {
                                CardDefaults.defaultColors()
                            },
                            showIndication = true,
                            onClick = if (selectMode) {
                                {
                                    if (selected) selectedItems -= item else selectedItems += item
                                }
                            } else {
                                null
                            },
                            onLongPress = {
                                if (!isUpdating() && !selectMode) {
                                    selectedItems += item
                                    selectMode = true
                                }
                            },
                        ) {
                            // fillMaxWidth: Card's inner Column hands children minWidth = 0, so
                            // without it the row would collapse to its intrinsic width.
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    itemContent(item)
                                }
                                if (selectMode) {
                                    Spacer(modifier = Modifier.width(12.dp))
                                    MiuixCheckbox(
                                        state = if (selected) {
                                            ToggleableState.On
                                        } else {
                                            ToggleableState.Off
                                        },
                                        onClick = null,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockFloatingActionButtonMenu(
    modifier: Modifier = Modifier,
    visible: Boolean,
    onAdd: (isRegex: Boolean) -> Unit
) {
    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }

    val items = listOf(
        DropdownItem(
            text = stringResource(R.string.button_add_keyword),
            icon = { iconModifier ->
                Icon(
                    imageVector = AppIcons.NotesOutline,
                    contentDescription = null,
                    modifier = iconModifier,
                )
            },
            onClick = { onAdd(false) },
        ),
        DropdownItem(
            text = stringResource(R.string.button_add_regex),
            icon = { iconModifier ->
                Icon(
                    imageVector = Icons.Rounded.RegularExpression,
                    contentDescription = null,
                    modifier = iconModifier,
                )
            },
            onClick = { onAdd(true) },
        ),
    )

    GlassFabMenu(
        modifier = modifier,
        expanded = fabMenuExpanded,
        onExpandedChange = { fabMenuExpanded = it },
        visible = visible,
        items = items,
    )
}

/**
 * One row inside a block-list card.
 *
 * The title runs on the Miuix type scale (`headline1`) and `MiuixText` resolves its color from the
 * card's `onSurfaceContainer`; both replace the Material `titleMedium` + `LocalContentColor` pair
 * this page used while it was still a Material list.
 */
@NonRestartableComposable
@Composable
private fun BaseBlockRuleItem(
    modifier: Modifier = Modifier,
    contentDescription: String,
    icon: @Composable RowScope.() -> Unit,
    content: @Composable RowScope.() -> Unit = {
        MiuixText(text = contentDescription, style = MiuixTheme.textStyles.headline1)
    },
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
            },
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()

        content()
    }
}

@Composable
private fun ForumItem(modifier: Modifier = Modifier, forumName: String) {
    BaseBlockRuleItem(
        modifier = modifier,
        contentDescription = forumName,
        icon = {
            Icon(imageVector = AppIcons.Community, contentDescription = null)
        },
    )
}

@Composable
private fun UserItem(modifier: Modifier = Modifier, user: BlockUser) {
    val uidText = remember { "UID: " + user.uid }
    BaseBlockRuleItem(
        modifier = modifier,
        contentDescription = user.name ?: uidText,
        icon = {
            Icon(imageVector = AppIcons.ContactsCircle, contentDescription = null)
        },
        content = {
            Column {
                if (!user.name.isNullOrEmpty()) {
                    MiuixText(text = user.name, style = MiuixTheme.textStyles.headline1)
                    Spacer(modifier = Modifier.height(2.dp))
                }

                MiuixText(
                    text = uidText,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    )
}

@Composable
private fun KeywordItem(modifier: Modifier = Modifier, keyword: String, isRegex: Boolean) {
    BaseBlockRuleItem(
        modifier = modifier,
        contentDescription = keyword,
        icon = {
            if (isRegex) {
                Icon(imageVector = Icons.Rounded.RegularExpression, contentDescription = null)
            } else {
                Icon(imageVector = AppIcons.NotesOutline, contentDescription = null)
            }
        },
    )
}

@Preview("BlockListScaffold Keyword")
@Composable
private fun BlockListScaffoldKeywordPreview() = TiebaLiteTheme {
    val blackList = (0..10).map { "Test keyword: $it" }
    BlockListScaffold(
        blackList = { blackList },
        whitelist = { emptyList() },
        itemContent = { KeywordItem(keyword = it, isRegex = Random.nextBoolean()) }
    )
}

@Preview("BlockListScaffold User")
@Composable
private fun BlockListScaffoldUserPreview() = TiebaLiteTheme {
    val blackList = (0..10L).map { BlockUser(uid = it, name = "User: $it", whitelisted = false) }
    BlockListScaffold(
        blackList = { blackList },
        whitelist = { emptyList() },
        itemContent = { UserItem(user = it) }
    )
}