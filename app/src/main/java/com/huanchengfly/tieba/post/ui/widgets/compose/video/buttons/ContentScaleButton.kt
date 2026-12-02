package com.huanchengfly.tieba.post.ui.widgets.compose.video.buttons

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.video.LocalPlayerGestureState
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A Miuix [IconButton] that, when clicked, displays a [GlassBottomSheet] for selecting the
 * video [ContentScale] type.
 *
 * The button's icon displays the current [ContentScale]. When the button is clicked, a
 * [ContentScaleBottomSheet] is shown.
 *
 * @param contentScale The selected [ContentScale].
 * @param onContentScaleSelected Called when new [ContentScale] is selected.
 * @param modifier The [Modifier] to be applied to the button.
 * @param presetsContentScale A list of all available [ContentScale].
 * @param colors Optional background color for the Miuix button. Disabled buttons use the same
 *   color at reduced opacity.
 * @param interactionSource Retained for source compatibility; Miuix IconButton owns its interaction
 *   source.
 */
@Composable
@NonRestartableComposable
@Suppress("UNUSED_PARAMETER")
fun ContentScaleButton(
    contentScale: ContentScale,
    onContentScaleSelected: (ContentScale) -> Unit,
    modifier: Modifier = Modifier,
    presetsContentScale: List<ContentScale> =
        listOf(ContentScale.Fit, ContentScale.Crop, ContentScale.FillHeight, ContentScale.FillWidth, ContentScale.FillBounds),
    colors: Color? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val gestureState = LocalPlayerGestureState.current
    val enabled = gestureState?.isEnabled ?: true
    val contentColor = if (enabled) {
        LocalContentColor.current
    } else {
        MiuixTheme.colorScheme.disabledOnSurface
    }
    val backgroundColor = colors?.let { color ->
        color.copy(alpha = if (enabled) color.alpha else color.alpha * 0.38f)
    } ?: Color.Unspecified

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        IconButton(
            onClick = {
                gestureState?.showControls(autoHide = false)
                showBottomSheet = true
            },
            modifier = modifier,
            enabled = enabled,
            backgroundColor = backgroundColor,
        ) {
            Icon(
                imageVector = contentScale.icon,
                contentDescription = stringResource(contentScale.nameRes),
            )
        }
    }

    ContentScaleBottomSheet(
        show = showBottomSheet,
        contentScale = contentScale,
        onContentScaleSelected = {
            gestureState?.showControls(autoHide = true)
            showBottomSheet = false
            onContentScaleSelected(it)
        },
        onDismissRequest = {
            gestureState?.showControls(autoHide = true)
            showBottomSheet = false
        },
        presetsContentScale = presetsContentScale,
    )
}

/**
 * The content displayed inside a glass bottom sheet for video [ContentScale] type selection.
 *
 * @param show Whether the sheet is shown.
 * @param contentScale The selected [ContentScale].
 * @param onContentScaleSelected Called when new [ContentScale] is selected.
 * @param onDismissRequest A lambda to be executed to dismiss the sheet.
 * @param presetsContentScale A list of all available [ContentScale].
 */
@Composable
private fun ContentScaleBottomSheet(
    show: Boolean,
    contentScale: ContentScale,
    onContentScaleSelected: (ContentScale) -> Unit,
    onDismissRequest: () -> Unit,
    presetsContentScale: List<ContentScale>,
) {
    GlassBottomSheet(
        onDismissRequest = onDismissRequest,
        show = show,
        backdrop = LocalLiquidGlassPopupBackdrop.current,
        renderInRootScaffold = true,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.title_content_scale),
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.primary,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                presetsContentScale.chunked(3).fastForEach { rowScales ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        rowScales.fastForEach {
                            val selected = contentScale == it
                            Button(
                                onClick = {
                                    onContentScaleSelected(it)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    color = if (selected) {
                                        MiuixTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    } else {
                                        MiuixTheme.colorScheme.secondaryVariant
                                    },
                                    contentColor = if (selected) {
                                        MiuixTheme.colorScheme.primary
                                    } else {
                                        MiuixTheme.colorScheme.onSecondaryVariant
                                    },
                                ),
                                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Icon(imageVector = it.icon, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(it.nameRes),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val ContentScale.nameRes: Int
    @StringRes get() = when (this) {
        ContentScale.Crop -> R.string.text_scale_crop
        ContentScale.Fit -> R.string.text_scale_fit
        ContentScale.FillHeight -> R.string.text_scale_fill_height
        ContentScale.FillWidth -> R.string.text_scale_fill_width
        ContentScale.FillBounds -> R.string.text_scale_fill
        ContentScale.Inside -> R.string.text_scale_inside
        else -> throw IllegalArgumentException()
    }

private val ContentScale.icon: ImageVector
    get() = when (this) {
        ContentScale.Crop -> AppIcons.Cut
        ContentScale.Fit -> AppIcons.FitToScreen
        ContentScale.FillHeight -> AppIcons.HorizontalSplit
        ContentScale.FillWidth -> AppIcons.VerticalSplit
        ContentScale.FillBounds -> AppIcons.FullScreen
        ContentScale.Inside -> AppIcons.ZoomRing
        else -> throw IllegalArgumentException()
    }
