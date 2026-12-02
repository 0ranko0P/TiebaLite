package com.huanchengfly.tieba.post.ui.widgets.compose.dialogs

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowHeightCompact
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.extension.toHexString
import top.yukonga.miuix.kmp.basic.ColorPalette
import top.yukonga.miuix.kmp.basic.ColorPicker
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ColorPickerDialog(
    state: DialogState = rememberDialogState(),
    @StringRes title: Int? = null,
    initial: Color = Color.Red,
    onColorChanged: (Color) -> Unit,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    var color by remember { mutableStateOf(initial) }
    val isHeightCompat = isWindowHeightCompact()

    GlassDialog(
        show = state.show,
        onDismissRequest = { state.show = false },
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        title = if (!isHeightCompat && title != null) stringResource(title) else null,
    ) {
        val density = LocalDensity.current
        Column(modifier = Modifier.overScrollVertical().verticalScroll(rememberScrollState())) {
            val focusManager = LocalFocusManager.current

            // Paddings to align widgets with button visually
            val paddingModifier = Modifier.padding(start = 8.dp)

            val isKeyboardOpen by rememberUpdatedState(WindowInsets.ime.getBottom(density) > 0)
            // Hide picker to make room for soft keyboard
            if (!isKeyboardOpen && !isHeightCompat) {
                // HyperOS style pickers (Miuix ColorPalette + ColorPicker)
                ColorPalette(
                    color = color,
                    onColorChanged = { color = it },
                    showPreview = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 12.dp),
                )

                ColorPicker(
                    color = color,
                    onColorChanged = { color = it },
                    showPreview = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 12.dp),
                )
            }

            ColorHexTextField(paddingModifier, initial = initial, color = color) {
                color = it
            }

            extraContent?.invoke(this)

            if (!isKeyboardOpen) { // Clear focus on soft keyboard close
                focusManager.clearFocus()
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                onClick = { state.show = false },
                modifier = Modifier.weight(1f),
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_cancel),
                    style = MiuixTheme.textStyles.button,
                )
            }
            GlassDialogButton(
                onClick = {
                    onColorChanged(color)
                    state.show = false
                },
                modifier = Modifier.weight(1f),
                role = GlassDialogButtonRole.Primary,
            ) {
                MiuixText(
                    text = stringResource(id = R.string.button_finish),
                    style = MiuixTheme.textStyles.button,
                )
            }
        }
    }
}

@Composable
private fun ColorHexTextField(
    modifier: Modifier = Modifier,
    initial: Color = Color.Red,
    color: Color = initial,
    onColorChanged: (Color) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var isError: Boolean by remember { mutableStateOf(false) }
    var userInput by remember { mutableStateOf(color.toHexString()) }
    val userInputChangeListener: (String) -> Unit = {
        userInput = it.uppercase()

        try {
            val inputColor = Color(userInput.toColorInt())
            if (inputColor != color) {
                onColorChanged(inputColor)
            }
            isError = false
        } catch (_: Exception) {
            isError = true
        }
    }

    LaunchedEffect(color) { // Update hex text too if color changed
        userInput = color.toHexString().uppercase()
    }

    Column(modifier = modifier) {
        val border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Color box for initial color
            Box(
                modifier = Modifier
                    .size(64.dp, 32.dp)
                    .background(color = initial)
                    .border(border),
            )

            Icon(imageVector = AppIcons.ChevronForward, contentDescription = null)

            // Color box for picked color
            Box(
                modifier = Modifier
                    .size(64.dp, 32.dp)
                    .background(color = color)
                    .border(border)
            )

            // Miuix TextField 没有 isError 参数：校验态外部管理，边框/光标换 error 色，
            // 下方再补一行文字提示——不能只靠颜色传达错误（0.9.4 规范）
            MiuixTextField(
                value = userInput,
                onValueChange = userInputChangeListener,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    focusManager.clearFocus()
                    userInputChangeListener(userInput)
                }),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp),
                colors = if (isError) {
                    TextFieldDefaults.textFieldColors(
                        borderColor = MiuixTheme.colorScheme.error,
                    )
                } else {
                    TextFieldDefaults.textFieldColors()
                },
            )
        }

        if (isError) {
            MiuixText(
                text = stringResource(id = R.string.color_picker_invalid_color),
                color = MiuixTheme.colorScheme.error,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Preview("ColorHexTextField", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun ColorHexTextFiledPreview() = TiebaLiteTheme {
    ColorHexTextField(initial = Color.Cyan, color = Color.Blue) {  }
}
