package com.huanchengfly.tieba.post.ui.page.main.explore.personalized

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.GlassPopupExitKeepAliveMs
import com.huanchengfly.tieba.post.ui.miuix.GlassPopupPortal
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.models.explore.Dislike
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor

/**
 * 推荐帖右上角的「不感兴趣」菜单（移植自 Oolong 的 FeedMenu + BlockMenu）。
 *
 * 菜单项完全由服务端返回的 [Dislike] 选项驱动：普通选项提交对应 `dislike_ids` / `extra`，
 * 带 `schema` 的选项（如「去举报」）改为打开网页而不提交，id=7 是服务端侧的「屏蔽该吧」。
 * 另有一组本地「屏蔽」快捷项，写入本项目自己的屏蔽规则仓储。
 *
 * 弹层用官方 [GlassIconDropdownMenu] 级联：主面板 + 「屏蔽设置」子面板（GlassSecondaryPopup）
 * 全套契约内置——父行箭头、独立子面板贴父行展开、主面板堆叠缩进、子面板同宽、
 * 返回手势先收子层，与 miuix glass「Sort by」菜单同款。叶子项点击后整组自动收起。
 */
@Composable
fun Dislike(
    reasons: List<Dislike>,
    onDislikeClicked: (List<Dislike>) -> Unit,
    onOpenSchema: (String) -> Unit,
    onBlockUser: () -> Unit,
    onBlockForum: () -> Unit,
    onBlockKeyword: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val keywordDialog = rememberDialogState()
    val anchor = rememberGlassPopupAnchor()
    val hapticFeedback = LocalHapticFeedback.current
    val popupBackdrop = LocalLiquidGlassPopupBackdrop.current

    val mounted = remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (expanded) {
            mounted.value = true
        } else {
            delay(GlassPopupExitKeepAliveMs)
            mounted.value = false
        }
    }

    var triggerSize by remember { mutableStateOf(IntSize.Zero) }
    val collapsedRadius = with(LocalDensity.current) {
        (minOf(triggerSize.width, triggerSize.height) / 2).toDp()
    }

    // GlassPopupPortal 会独立绘制一份 anchorContent；两处必须复用同一个触发内容，
    // 否则弹层接管/交还锚点时，默认 24dp 黑色副本会替换 16dp 灰色图标而闪变。
    val triggerContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.ExpandMore,
                contentDescription = stringResource(id = R.string.btn_more),
                // HyperOS 触发图标约定（同上游 DropdownArrowEndAction）：小尺寸 + 灰色。
                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                modifier = Modifier.size(16.dp),
            )
        }
    }
    Box(
        modifier = Modifier
            .glassPopupAnchor(anchor = anchor, cornerRadius = collapsedRadius)
            .onSizeChanged { triggerSize = it }
            .clickable { expanded = true },
    ) {
        triggerContent()
    }

    // 关键词要走输入框，先收起玻璃弹层再弹对话框，避免两层遮罩互相抢触摸。
    var keywordText by remember { mutableStateOf("") }
    LaunchedEffect(keywordDialog.show) {
        if (keywordDialog.show) keywordText = ""
    }
    val keywordFocusRequester = remember { FocusRequester() }
    val keywordKeyboardController = LocalSoftwareKeyboardController.current
    GlassDialog(
        show = keywordDialog.show,
        onDismissRequest = { keywordDialog.show = false },
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = stringResource(id = R.string.dialog_block_keyword_title),
    ) {
        MiuixText(text = stringResource(id = R.string.dialog_add_blocklist))
        MiuixTextField(
            value = keywordText,
            onValueChange = { keywordText = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    keywordKeyboardController?.hide()
                    keywordDialog.show = false
                    if (keywordText.isNotBlank()) onBlockKeyword(keywordText)
                }
            ),
            modifier = Modifier
                .focusRequester(keywordFocusRequester)
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
        LaunchedEffect(keywordDialog.show) {
            if (keywordDialog.show) keywordFocusRequester.requestFocus()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = { keywordDialog.show = false },
                modifier = Modifier.weight(1f),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    keywordDialog.show = false
                    if (keywordText.isNotBlank()) onBlockKeyword(keywordText)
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

    // 官方级联菜单（视频里 miuix glass「Sort by」的同款组件）：主面板 + 「屏蔽设置」
    // 子面板（GlassSecondaryPopup）自动接好——父行箭头、独立子面板、主面板堆叠缩进、
    // 子面板同宽、返回手势收起子层，全是库内置契约。叶子项点击后整组自动收起。
    GlassPopupPortal(visible = mounted) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlassIconDropdownMenu(
                show = expanded,
                onDismissRequest = { expanded = false },
                anchor = anchor,
                anchorContent = triggerContent,
                entries = listOf(
                    DropdownEntry(
                        items = buildList {
                            if (reasons.isEmpty()) {
                                // 服务端没给选项时保留原来的「直接不感兴趣」行为。
                                add(
                                    DropdownItem(
                                        text = stringResource(id = R.string.button_submit_dislike),
                                        onClick = {
                                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                            onDislikeClicked(emptyList())
                                        },
                                    )
                                )
                            } else {
                                // 服务端原因整体收进「屏蔽原因」子菜单，与「屏蔽设置」同款 Sort-by 级联。
                                add(
                                    DropdownItem(
                                        text = stringResource(id = R.string.menu_block_reasons),
                                        children = reasons.map { reason ->
                                            DropdownItem(
                                                text = reason.reason.trim(),
                                                onClick = {
                                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                                    val schema = reason.schema
                                                    if (schema != null) {
                                                        onOpenSchema(schema)
                                                    } else {
                                                        onDislikeClicked(listOf(reason))
                                                    }
                                                },
                                            )
                                        },
                                    )
                                )
                            }
                            add(
                                DropdownItem(
                                    text = stringResource(id = R.string.title_block_settings),
                                    children = listOf(
                                        DropdownItem(
                                            text = stringResource(id = R.string.menu_block_user),
                                            onClick = {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                                onBlockUser()
                                            },
                                        ),
                                        DropdownItem(
                                            text = stringResource(id = R.string.menu_block_forum),
                                            onClick = {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                                onBlockForum()
                                            },
                                        ),
                                        DropdownItem(
                                            text = stringResource(id = R.string.menu_block_keywords),
                                            onClick = {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                                                keywordDialog.show()
                                            },
                                        ),
                                    ),
                                )
                            )
                        },
                    ),
                ),
                backdrop = popupBackdrop,
                // 主面板行数随服务端选项浮动；放宽上限防裁行（官方默认 416dp）。
                sizing = GlassPopupSizing(maxHeight = 600.dp),
            )
        }
    }
}
