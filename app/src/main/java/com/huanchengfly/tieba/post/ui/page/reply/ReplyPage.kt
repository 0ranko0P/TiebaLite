package com.huanchengfly.tieba.post.ui.page.reply

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.view.View
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.animation.core.AnimationConstants
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowWidthCompact
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.widget.doAfterTextChanged
import coil3.compose.AsyncImage
import com.huanchengfly.tieba.post.LocalHabitSettings
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.block
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.page.Destination.Reply
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPanelType.EMOJI
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPanelType.IMAGE
import com.huanchengfly.tieba.post.ui.page.reply.ReplyPanelType.NONE
import com.huanchengfly.tieba.post.ui.page.reply.ReplyViewModel.Companion.MAX_SELECTABLE_IMAGE
import com.huanchengfly.tieba.post.ui.utils.imeNestedScroll
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.TextField
import com.huanchengfly.tieba.post.ui.widgets.compose.DefaultDialogContentPadding
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import com.huanchengfly.tieba.post.ui.widgets.compose.EmoticonInlineImage
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.StrongBox
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGestureAwareInsets
import com.huanchengfly.tieba.post.ui.widgets.edittext.widget.UndoableEditText
import com.huanchengfly.tieba.post.utils.DisplayUtil.toDpSize
import com.huanchengfly.tieba.post.utils.Emoticon
import com.huanchengfly.tieba.post.utils.EmoticonUtil
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil
import com.huanchengfly.tieba.post.utils.hideKeyboard
import com.huanchengfly.tieba.post.utils.keyboardAnimationHeight
import com.huanchengfly.tieba.post.utils.keyboardMaxHeight
import com.huanchengfly.tieba.post.utils.showKeyboard
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class ReplyPanelType {
    NONE,
    EMOJI,
    IMAGE,
    VOICE
}

enum class ReplyType {
    NONE, //回贴
    TOPIC_THREAD, //发主题贴
}

private const val ThreadTitleMaxLength = 31

private val threadTitleTextStyle: TextStyle
    @ReadOnlyComposable @Composable get() = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp)

@Composable
fun ReplyPageBottomSheet(
    params: Reply,
    onBack: () -> Unit,
    viewModel: ReplyViewModel,
) {
    // ITGSA 2.2.5.4: on medium/expanded windows the reply editor is a centred modal panel instead
    // of a full-width sheet, so the thread stays visible and the line length stays readable.
    val isCompact = isWindowWidthCompact()
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = if (isCompact) Alignment.BottomStart else Alignment.BottomCenter
    ) {
        // Close when blank area clicked
        Box(modifier = Modifier.matchParentSize().clickableNoIndication(onClick = onBack))

        Surface(
            modifier = if (isCompact) {
                Modifier
            } else {
                Modifier.fillMaxWidth(0.6f).widthIn(max = 640.dp)
            },
            shape = if (isCompact) {
                RectangleShape
            } else {
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            },
            color = MiuixTheme.colorScheme.surface,
            contentColor = MiuixTheme.colorScheme.onSurface,
        ) {
            ReplyPageContent(
                viewModel = viewModel,
                onBack = onBack,
                forumName = params.forumName,
                postId = params.postId,
                subPostId = params.subPostId,
                replyUserName = params.replyUserName,
                tbs = params.tbs
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReplyPageContent(
    viewModel: ReplyViewModel,
    onBack: () -> Unit,
    forumName: String,
    postId: Long? = null,
    subPostId: Long? = null,
    replyUserName: String? = null,
    tbs: String? = null,
) {
    val haptic = LocalHapticFeedback.current
    val pickMediasLauncher = rememberLauncherForActivityResult(PickMultipleVisualMedia(MAX_SELECTABLE_IMAGE)) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        viewModel.send(ReplyUiIntent.AddImage(uris.map { it.toString() }))
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val account = LocalAccount.current
    val curTbs = tbs ?: account?.tbs.orEmpty()
    val colors = MaterialTheme.colorScheme

    val isUploading by viewModel.uiState.collectPartialAsState(
        prop1 = ReplyUiState::isUploading,
        initial = false
    )
    val isSending by viewModel.uiState.collectPartialAsState(
        prop1 = ReplyUiState::isSending,
        initial = false
    )
    val isReplying by remember { derivedStateOf { isUploading || isSending } }
    val selectedImageList by viewModel.uiState.collectPartialAsState(
        prop1 = ReplyUiState::selectedImageList,
        initial = persistentListOf()
    )
    val isOriginImage by viewModel.uiState.collectPartialAsState(
        prop1 = ReplyUiState::isOriginImage,
        initial = false
    )

    val topTitle = when (viewModel.replyType) {
        ReplyType.TOPIC_THREAD -> context.getString(R.string.title_thread)
        else -> context.getString(R.string.title_reply)
    }
    val isTopicThread = viewModel.isTopicThread

    var inputLength by remember { mutableIntStateOf(0) }
    // 官方 miuix TextField 的纯文本状态（整块替换 UndoableEditText）：
    // 表情码不再渲染为内联图片、不再有撤销/重做，其余交互保留。
    var fieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val focusRequester = remember { FocusRequester() }
    val softwareKeyboardController = LocalSoftwareKeyboardController.current
    val (threadTitle, setThreadTitle) = remember { mutableStateOf("") }

    viewModel.onEvent<CommonUiEvent.Toast> {
        Toast.makeText(context, it.message, it.length).show()
    }

    viewModel.onEvent<ReplyUiEvent.ReplySuccess> {
        if (it.expInc.isEmpty()) {
            context.toastShort(R.string.toast_add_thread_success_default)
        } else {
            context.toastShort(R.string.toast_reply_success, it.expInc)
        }
        viewModel.deleteDraft()
        onBack()
    }

    var waitUploadSuccessToSend by remember { mutableStateOf(false) }
    viewModel.onEvent<ReplyUiEvent.UploadSuccess> {
        if (waitUploadSuccessToSend) {
            waitUploadSuccessToSend = false
            viewModel.onSendReplyWithImage(it.resultList, threadTitle, curTbs)
        }
    }

    fun showKeyboard() {
        focusRequester.requestFocus()
        softwareKeyboardController?.show()
    }

    fun hideKeyboard() {
        softwareKeyboardController?.hide()
    }

    var curKeyboardType by remember { mutableStateOf(NONE) }

    fun switchToPanel(type: ReplyPanelType) {
        if (curKeyboardType == type || type == NONE) { // Closing current panel
            if (curKeyboardType != NONE) {
                coroutineScope.launch {
                    showKeyboard()
                    delay(500) // Wait ime animation
                    curKeyboardType = NONE
                }
            } else {
                curKeyboardType = NONE
            }
        } else {
            hideKeyboard()
            curKeyboardType = type
        }
    }

    StrongBox {
        BackHandler(enabled = curKeyboardType != NONE) { // Close current panel when back
            switchToPanel(NONE)
        }
    }

    val density = LocalDensity.current
    val textStyle = LocalTextStyle.current
    val textMeasurer = rememberTextMeasurer()

    val minHeight: Dp = remember(textStyle, density) {
        textMeasurer.measure(
            text = AnnotatedString("\n\n"),
            style = textStyle.copy(fontSize = 14.sp * density.fontScale)
        )
        .size.toDpSize(density).height
    }
    val maxHeight: Dp = minHeight * 3

    val textFieldScrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .background(TiebaLiteTheme.extendedColorScheme.navigationContainer)
            .windowInsetsPadding(rememberGestureAwareInsets(WindowInsets.navigationBars)),
        verticalArrangement = Arrangement.Bottom
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiuixText(
                text = topTitle,
                modifier = Modifier.weight(1f),
                style = MiuixTheme.textStyles.title4,
            )
            MiuixText(
                text = inputLength.toString(),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                style = MiuixTheme.textStyles.footnote2,
            )
        }

        if (isTopicThread) {
            ThreadTitleTextField(value = threadTitle, onValueChange = setThreadTitle)
        }

        // MIUI separator: a hairline in outlineVariant rather than Material's full-strength divider,
        // which split the sheet into hard bands. The input surface below now provides separation too.
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(Dp.Hairline)
                .background(MiuixTheme.colorScheme.onBackgroundVariant.copy(alpha = 0.15f))
        )
        // 官方 miuix TextField：squircle 外壳、焦点态、占位符全内置（整块替换 UndoableEditText）。
        LaunchedEffect(Unit) {
            viewModel.getDraft()?.let { fieldValue = TextFieldValue(it.toString()) }
        }
        val replyHint = when {
            isTopicThread -> stringResource(R.string.tip_thread_content)
            subPostId != null && subPostId != 0L && replyUserName != null ->
                stringResource(R.string.hint_reply, replyUserName)
            else -> stringResource(R.string.tip_reply)
        }
        TextField(
            value = fieldValue,
            onValueChange = {
                fieldValue = it
                inputLength = it.text.length
                viewModel.updateDraft(it.text)
            },
            label = replyHint,
            useLabelAsPlaceholder = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .requiredHeightIn(min = minHeight, max = maxHeight)
                .onFocusChanged { if (it.isFocused) switchToPanel(NONE) }
                .focusRequester(focusRequester),
            singleLine = false,
            maxLines = Int.MAX_VALUE,
            minLines = 2,
        )

        ImeActionRow(
            onPanelClicked = ::switchToPanel,
            selectedImageProvider = { selectedImageList }.takeIf { postId == null || postId == 0L }, // Not reply post
            isReplying = { isReplying },
            canReply = {
                inputLength > 0 || selectedImageList.isNotEmpty()
            },
            onReplyClicked = {
                if (selectedImageList.isEmpty()) {
                    viewModel.onSendReply(threadTitle, curTbs)
                } else {
                    waitUploadSuccessToSend = true
                    viewModel.send(ReplyUiIntent.UploadImages(forumName, selectedImageList, isOriginImage))
                }
            }
        )

        StrongBox {
            val imeMaxHeight by keyboardMaxHeight()
            val imeCurrentHeight by keyboardAnimationHeight()
            val isFloatingIme by remember { derivedStateOf { imeMaxHeight == Dp.Hairline } }
            val panelMaxHeight = if (isFloatingIme) 250.dp else imeMaxHeight
            val panelHeightAni by animateDpAsState(if (curKeyboardType == NONE) imeCurrentHeight else panelMaxHeight)

            when (curKeyboardType) {
                NONE -> {
                    Spacer(
                        modifier = Modifier.block { // use animated height on floating keyboard
                            if (isFloatingIme) height(panelHeightAni) else imePadding()
                        }
                    )
                }

                EMOJI -> {
                    EmoticonPanel(
                        modifier = Modifier.height(panelHeightAni),
                        emoticons = viewModel.emoticons,
                        onEmoticonClick = { emoticon ->
                            val emoText = EmoticonUtil.inlineTextFormat(name = emoticon.name)
                            val start = fieldValue.selection.min
                            val end = fieldValue.selection.max
                            val text = fieldValue.text
                            fieldValue = TextFieldValue(
                                text = text.substring(0, start) + emoText + text.substring(end),
                                selection = TextRange(start + emoText.length),
                            )
                            inputLength = fieldValue.text.length
                            viewModel.updateDraft(fieldValue.text)
                            haptic.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                        }
                    )
                }

                IMAGE -> {
                    ImagePanel(
                        selectedImages = selectedImageList,
                        onAddImageClicked = {
                            pickMediasLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                        },
                        onRemoveImage = {
                            viewModel.send(ReplyUiIntent.RemoveImage(it))
                        },
                        isOriginImage = isOriginImage,
                        onIsOriginImageChange = {
                            viewModel.send(ReplyUiIntent.ToggleIsOriginImage(it))
                        },
                        modifier = Modifier.height(panelHeightAni)
                    )
                }

                else -> {}
            }
        }
    }

    // Show Keyboard or Reply warning
    if (LocalHabitSettings.current.hideReplyWarning) {
        LaunchedEffect(Unit) {
            delay(200)
            showKeyboard()
        }
    } else {
        ReplyWarningDialog(vm = viewModel, onBack = onBack)
    }
}

@Composable
private fun ThreadTitleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = threadTitleTextStyle
) {
    TextField(
        value = value,
        onValueChange = {
            if (it.length <= ThreadTitleMaxLength) onValueChange(it)
        },
        label = stringResource(id = R.string.hint_thread_title),
        useLabelAsPlaceholder = true,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = Dp.Hairline, end = 16.dp, bottom = 8.dp),
        singleLine = true,
        textStyle = textStyle,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
        ),
    )
}

@Composable
private fun ImeActionRow(
    modifier: Modifier = Modifier,
    onPanelClicked: (ReplyPanelType) -> Unit = {},
    selectedImageProvider: (() -> List<String>)?, // Null to disable ImagePanel
    isReplying: () -> Boolean = { false },
    canReply: () -> Boolean = { true },
    onReplyClicked: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        IconButton(
            onClick = { onPanelClicked(EMOJI) },
            modifier = Modifier.size(size = Sizes.Tiny)
        ) {
            Icon(
                imageVector = AppIcons.Smile,
                contentDescription = stringResource(id = R.string.insert_emotions),
            )
        }

        if (selectedImageProvider != null) {
            IconButton(
                onClick = { onPanelClicked(IMAGE) },
                modifier = Modifier.size(size = Sizes.Tiny)
            ) {
                BadgedBox(
                    badge = {
                        val selectedImageList = selectedImageProvider()
                        if (selectedImageList.isNotEmpty()) {
                            Badge(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary,
                                content = { MiuixText(text = selectedImageList.size.toString()) }
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = AppIcons.ImageOutline,
                        contentDescription = stringResource(id = R.string.insert_photo),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (isReplying()) {
            CircularProgressIndicator(
                size = Sizes.Tiny,
                strokeWidth = 2.dp
            )
        } else {
            IconButton(
                onClick = onReplyClicked,
                enabled = canReply(),
                modifier = Modifier.size(Sizes.Tiny)
            ) {
                Icon(
                    imageVector = AppIcons.Send,
                    contentDescription = stringResource(id = R.string.send_reply)
                )
            }
        }
    }
}

@Composable
private fun EmoticonPanel(
    modifier: Modifier = Modifier,
    emoticons: List<Emoticon>,
    onEmoticonClick: (Emoticon) -> Unit,
) {
    val emoSize = Sizes.Small

    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = emoSize),
            modifier = Modifier.fillMaxWidth().overScrollVertical(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(emoticons) { emoticon ->
                EmoticonInlineImage(
                    modifier = Modifier.clickable { onEmoticonClick(emoticon) },
                    id = emoticon.id,
                    size = emoSize,
                    description = emoticon.name,
                )
            }
        }
    }
}

@Composable
private fun ImagePanel(
    selectedImages: List<String>,
    onAddImageClicked: () -> Unit,
    onRemoveImage: (Int) -> Unit,
    isOriginImage: Boolean,
    onIsOriginImageChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconButtonBackground = MiuixTheme.colorScheme.primaryVariant
    val iconButtonContent = MiuixTheme.colorScheme.onPrimaryVariant

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(selectedImages) { index, imageUri ->
                Box(
                    modifier = Modifier.fillMaxHeight().aspectRatio(1f),
                ) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = stringResource(id = R.string.desc_image),
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                    )

                    IconButton(
                        onClick = { onRemoveImage(index) },
                        modifier = Modifier.align(Alignment.TopEnd),
                        backgroundColor = iconButtonBackground,
                    ) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = stringResource(id = R.string.desc_remove_image),
                            tint = iconButtonContent,
                        )
                    }
                }
            }
            if (selectedImages.size < MAX_SELECTABLE_IMAGE) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(1f)
                            .background(MiuixTheme.colorScheme.secondary)
                            .clickable(onClick = onAddImageClicked),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Add,
                            contentDescription = stringResource(id = R.string.desc_add_image),
                            modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                            tint = MiuixTheme.colorScheme.onSecondary
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .padding(vertical = 16.dp)
                .clickableNoIndication {
                    onIsOriginImageChange(!isOriginImage)
                },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                state = ToggleableState(isOriginImage),
                onClick = { onIsOriginImageChange(!isOriginImage) }
            )
            MiuixText(text = stringResource(id = R.string.origin_image))
        }
    }
}

private fun getDispatchUri(threadId: Long, postId: Long?): Uri {
    return if (postId != null) {
        Uri.parse("com.baidu.tieba://unidispatch/pb?obj_locate=comment_lzl_cut_guide&obj_source=wise&obj_name=index&obj_param2=chrome&has_token=0&qd=scheme&refer=tieba.baidu.com&wise_sample_id=3000232_2&hightlight_anchor_pid=${postId}&is_anchor_to_comment=1&comment_sort_type=0&fr=bpush&tid=${threadId}")
    } else {
        Uri.parse("com.baidu.tieba://unidispatch/pb?obj_locate=pb_reply&obj_source=wise&obj_name=index&obj_param2=chrome&has_token=0&qd=scheme&refer=tieba.baidu.com&wise_sample_id=3000232_2-99999_9&fr=bpush&tid=${threadId}")
    }
}

private fun Context.launchOfficialApp(threadId: Long, postId: Long?) {
    val intent = Intent(Intent.ACTION_VIEW).setData(getDispatchUri(threadId, postId))
    val resolveInfos = packageManager
        .queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        .filter { it.activityInfo.packageName != packageName }

    try {
        if (resolveInfos.isNotEmpty()) {
            startActivity(intent)
        } else {
            toastShort(R.string.toast_official_client_not_install)
        }
    } catch (_: ActivityNotFoundException) {
        toastShort(R.string.toast_official_client_not_install)
    }
}

@Composable
private fun ReplyWarningDialog(vm: ReplyViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    // Show warning dialog only once
    var dismissed by rememberSaveable { mutableStateOf(false) }
    if (dismissed) return

    val warningDialogState = rememberDialogState()
    if (warningDialogState.show) {
        ReplyWarningDialog(
            dialogState = warningDialogState,
            onDismiss = { dismissed = true },
            onLaunchOfficialApp = { context.launchOfficialApp(vm.threadId, vm.postId) },
            onBack = onBack
        )
    }

    LaunchedEffect(Unit) {
        delay(AnimationConstants.DefaultDurationMillis.toLong()) // Wait BottomSheet animation
        warningDialogState.show()
    }
}

@Composable
private fun ReplyWarningDialog(
    modifier: Modifier = Modifier,
    dialogState: DialogState,
    onDismiss: () -> Unit,
    onLaunchOfficialApp: () -> Unit,
    onBack: () -> Unit,
) {
    GlassDialog(
        show = dialogState.show,
        onDismissRequest = { dialogState.show = false },
        onDismissFinished = onDismiss,
        // 回复页是导航 dialog 窗口，会继承主窗口的根 Scaffold 通道——renderInRootScaffold=true
        // 会把弹窗注册到主窗口渲染（垫在本窗口评论框下面）。false = 注册进本窗口 Scaffold。
        renderInRootScaffold = false,
        modifier = modifier,
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(id = R.string.title_dialog_reply_warning),
    ) {
        MiuixText(text = stringResource(id = R.string.message_dialog_reply_warning))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassDialogButton(
                onClick = {
                    dialogState.show = false
                    onLaunchOfficialApp()
                },
                modifier = Modifier.fillMaxWidth(),
                role = GlassDialogButtonRole.Primary,
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_official_client_reply),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = { dialogState.show = false },
                modifier = Modifier.fillMaxWidth(),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.btn_continue_reply),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    dialogState.show = false
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.btn_cancel_reply),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}

@Preview("ImeActionRow")
@Composable
private fun ImeActionRowPreview() = TiebaLiteTheme {
    Surface(modifier = Modifier.padding(12.dp)) {
        ImeActionRow(
            onPanelClicked = {},
            selectedImageProvider = null,
            isReplying = { true },
        )
    }
}

@Preview("ImagePanel")
@Composable
private fun ImagePanelPreview() = TiebaLiteTheme {
    Surface(modifier = Modifier.height(260.dp)) { // Normal keyboard height
        ImagePanel(
            selectedImages = listOf("null.jpg"),
            onAddImageClicked = {},
            onRemoveImage = {},
            isOriginImage = false,
            onIsOriginImageChange = {}
        )
    }
}