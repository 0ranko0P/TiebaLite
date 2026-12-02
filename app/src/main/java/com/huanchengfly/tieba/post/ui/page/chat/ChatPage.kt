package com.huanchengfly.tieba.post.ui.page.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.im.ImManager
import com.huanchengfly.tieba.post.im.ImStatus
import com.huanchengfly.tieba.post.models.database.ImMessage
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import com.huanchengfly.tieba.post.ui.widgets.compose.Avatar
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.utils.StringUtil
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 1v1 文本私信聊天页。 */
@Composable
fun ChatPage(
    peerUid: Long,
    peerName: String,
    peerPortrait: String,
    navigator: AppNavigator,
    viewModel: ChatViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val imStatus by ImManager.imStatus.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val snackbarHostState = rememberSnackbarHostState()

    LaunchedEffect(viewModel, peerUid) {
        viewModel.send(ChatUiIntent.Load(peerUid))
    }
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) listState.animateScrollToItem(uiState.messages.lastIndex)
    }
    LaunchedEffect(viewModel) {
        viewModel.uiEventFlow.collect { event ->
            if (event is ChatUiEvent.SendFailed) {
                if (input.isEmpty()) input = event.content
                snackbarHostState.newestSnackbarData()?.dismiss()
                snackbarHostState.showSnackbar(context.getString(R.string.toast_chat_send_failed, event.message))
            }
        }
    }

    val fallbackName = stringResource(R.string.chat_user_fallback, peerUid.toString())
    val displayName = uiState.session?.peerName?.ifEmpty { peerName }?.ifEmpty { fallbackName }
        ?: peerName.ifEmpty { fallbackName }
    val displayPortrait = uiState.session?.peerPortrait?.ifEmpty { peerPortrait } ?: peerPortrait

    MyScaffold(
        backgroundColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = displayName,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = { BackNavigationIcon(onBackPressed = navigator::navigateUp) },
            )
        },
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.messages, key = { "${it.uid}-${it.peerUid}-${it.msgId}" }) { message ->
                    ChatMessageItem(
                        message = message,
                        peerName = displayName,
                        peerPortrait = displayPortrait,
                        isRead = message.isMine && message.msgId <= (uiState.session?.peerReadMsgId ?: 0L),
                    )
                }
            }
            ChatInputBar(
                value = input,
                onValueChange = { input = it },
                sending = uiState.sending,
                connected = imStatus == ImStatus.Ready,
                onSend = {
                    val content = input.trim()
                    if (content.isEmpty() || uiState.sending) return@ChatInputBar
                    viewModel.send(ChatUiIntent.Send(peerUid, content))
                    input = ""
                },
            )
        }
    }
}

@Composable
private fun ChatMessageItem(
    message: ImMessage,
    peerName: String,
    peerPortrait: String,
    isRead: Boolean,
) {
    val isMine = message.isMine
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!isMine) {
            Avatar(
                data = StringUtil.getAvatarUrl(peerPortrait),
                size = 34.dp,
                contentDescription = peerName,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        Column(horizontalAlignment = if (isMine) Alignment.End else Alignment.Start) {
            Text(
                text = message.content,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = if (isMine) 18.dp else 6.dp,
                            topEnd = if (isMine) 6.dp else 18.dp,
                            bottomStart = 18.dp,
                            bottomEnd = 18.dp,
                        )
                    )
                    .background(
                        if (isMine) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.surfaceVariant
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                color = if (isMine) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurface,
            )
            if (isRead) {
                Text(
                    text = stringResource(R.string.chat_message_read),
                    modifier = Modifier.padding(top = 3.dp, end = 3.dp),
                    fontSize = 11.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    sending: Boolean,
    connected: Boolean,
    onSend: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.surface)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            label = stringResource(if (connected) R.string.chat_input_hint else R.string.chat_connecting),
            useLabelAsPlaceholder = true,
            enabled = connected && !sending,
            maxLines = 4,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        )
        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            if (sending) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
            } else {
                IconButton(
                    onClick = onSend,
                    enabled = connected && value.isNotBlank(),
                    modifier = Modifier.size(40.dp),
                    minWidth = 40.dp,
                    minHeight = 40.dp,
                ) {
                    Icon(
                        imageVector = AppIcons.Send,
                        contentDescription = stringResource(R.string.chat_send_message),
                        tint = if (connected && value.isNotBlank()) {
                            MiuixTheme.colorScheme.primary
                        } else {
                            MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.45f)
                        },
                    )
                }
            }
        }
    }
}

