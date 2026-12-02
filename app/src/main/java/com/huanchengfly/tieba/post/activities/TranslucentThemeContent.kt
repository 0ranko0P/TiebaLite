package com.huanchengfly.tieba.post.activities

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonColors
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import coil3.compose.ConstraintsSizeResolver
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.theme.Grey800
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.theme.colorscheme.translucentColorScheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.PaletteBackground
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.page.settings.AboutPage
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.dialogs.ColorPickerDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.ColorUtils
import com.huanchengfly.tieba.post.utils.DisplayUtil
import com.huanchengfly.tieba.post.utils.DisplayUtil.toDpSize
import kotlin.math.abs

private val ColorThumbSize = DpSize(4.dp, 38.dp)

@Composable
fun TranslucentThemeContent(
    modifier: Modifier = Modifier,
    viewModel: TranslucentThemeViewModel,
    state: UiState,
    onSelectWallpaper: () ->Unit
) {
    val colorPickerState = rememberDialogState()

    TranslucentThemeContent(
        modifier = modifier,
        accent = state.primaryColor,
        onColorPicked = viewModel::onColorPicked,
        colorPalette = state.colorPalette,
        isDarkTheme = state.isDarkTheme,
        onColorModeChanged = viewModel::onColorModeChanged,
        alpha = state.alpha,
        onAlphaChanged = viewModel::onAlphaChanged,
        blur = state.blur,
        onBlurChanged = viewModel::onBlurChanged,
        onSelectWallpaper = onSelectWallpaper,
        onLaunchColorPicker = colorPickerState::show
    )

    if (colorPickerState.show) {
        ColorPickerDialog(
            state = colorPickerState,
            title = R.string.title_color_picker_primary,
            initial = state.primaryColor,
            onColorChanged = viewModel::onColorPicked
        )
    }
}

@Composable
private fun TranslucentThemeContent(
    modifier: Modifier = Modifier,
    accent: Color,
    onColorPicked: (Color) -> Unit = {},
    colorPalette: List<Color>,
    isDarkTheme: Boolean,
    onColorModeChanged: () -> Unit = {},
    alpha: Float,
    onAlphaChanged: (Float) -> Unit = {},
    blur: Float,
    onBlurChanged: (Float) -> Unit = {},
    onSelectWallpaper: () -> Unit = {},
    onLaunchColorPicker: () -> Unit = {}
) {
    val maxWidth = Modifier.fillMaxWidth()
    Column(modifier = modifier) {
        val buttonColor = ButtonDefaults.buttonColors(
            color = MiuixTheme.colorScheme.surface,
            disabledColor = MiuixTheme.colorScheme.primary,
            contentColor = MiuixTheme.colorScheme.primary,
            disabledContentColor = MiuixTheme.colorScheme.onPrimary,
        )

        Button(
            onClick = onSelectWallpaper,
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = SquircleCornerRadius.Medium,
            colors = buttonColor,
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.title_select_pic),
                style = MiuixTheme.textStyles.button,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SelectableTextButton(
                modifier = Modifier.weight(0.5f),
                text = R.string.dark_color,
                colors = buttonColor,
                selected = isDarkTheme,
                onClick = onColorModeChanged
            )

            Spacer(modifier = Modifier.width(12.dp))

            SelectableTextButton(
                modifier = Modifier.weight(0.5f),
                text = R.string.light_color,
                colors = buttonColor,
                selected = !isDarkTheme,
                onClick = onColorModeChanged
            )
        }

        AnimatedVisibility(visible = colorPalette.isNotEmpty()) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = stringResource(R.string.title_select_color),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                ColorPanel(colorPalette, accent, onColorPicked, onLaunchColorPicker)
            }
        }

        ImageFilterPanel(
            color = accent,
            alpha = alpha,
            onAlphaChanged = onAlphaChanged,
            blur = blur,
            onBlurChanged = onBlurChanged,
        )

        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            color = MiuixTheme.colorScheme.secondaryContainer,
            contentColor = MiuixTheme.colorScheme.onSecondaryContainer,
            shape = SquircleShape(SquircleCornerRadius.Small),
        ) {
            Row(
                modifier = maxWidth.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = AppIcons.Error,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.Red
                )
                Text(
                    text = stringResource(R.string.title_translucent_theme_experimental_feature),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/**
 * Display picked background wallpaper side by side, but later one having an [AboutPage] as overlay
 *
 * @see WallpaperOverlay
 * */
@Composable
fun SideBySideWallpaper(
    modifier: Modifier = Modifier,
    painter: Painter?,
    sizeResolver: ConstraintsSizeResolver,
    alpha: Float,
    primary: Color,
    isDarkTheme: Boolean,
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val screen: DpSize = remember { DisplayUtil.getScreenPixels(context).toDpSize(density) }

    val movableWallpaperContent = remember {
        movableContentOf<Modifier, Painter?, Float> { modifier, painter, alpha ->
            if (painter != null) {
                Image(
                    painter = painter,
                    contentDescription = null,
                    modifier = modifier,
                    colorFilter = if (alpha < 1) {
                        ColorFilter.tint(Color.Black.copy(1 - alpha), BlendMode.SrcAtop)
                    } else {
                        null
                    }
                )
            } else {
                PaletteBackground(modifier, shape = SquircleShape(SquircleCornerRadius.Medium), blurRadius = 100.dp)
            }
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
    ) {
        // Constraint size by screen aspect ratio
        val wallpaperModifier = Modifier
            .weight(1f, false)
            .aspectRatio(ratio = screen.width / screen.height)
            .shadow(6.dp, shape = SquircleShape(SquircleCornerRadius.Medium))

        movableWallpaperContent(wallpaperModifier, painter, alpha)

        BoxWithConstraints(modifier = wallpaperModifier then sizeResolver) {
            movableWallpaperContent(Modifier.matchParentSize(), painter, alpha)

            val targetSize = DpSize(maxWidth, maxHeight)
            WallpaperOverlay(screen, targetSize, primary, isDarkTheme)
        }
    }
}

/**
 * Compose [AboutPage] as overlay and scale to the [targetSize]
 *
 * @param isDarkColor Dark/Light text to simulate
 * */
@Composable
private fun WallpaperOverlay(
    screen: DpSize,
    targetSize: DpSize,
    primary: Color,
    isDarkColor: Boolean
) {
    val colors = remember(primary, isDarkColor) {
        translucentColorScheme(primary, colorMode = isDarkColor).lightColor
    }
    val typography = MaterialTheme.typography.run { // Scale font size up
        copy(
            labelLarge = labelLarge.copy(fontSize = labelLarge.fontSize * 1.3f),
            bodySmall = bodySmall.copy(fontSize = bodySmall.fontSize * 1.3f)
        )
    }

    MaterialTheme(colorScheme = colors, typography = typography) {
        val scale = ScaleFactor(targetSize.width / screen.width, targetSize.height / screen.height)
        AboutPage(
            modifier = Modifier
                .size(targetSize)
                .requiredSize(screen)
                .graphicsLayer {
                    scaleX = scale.scaleX
                    scaleY = scale.scaleY
                }
        )
    }
}

@Composable
private fun SelectableTextButton(
    modifier: Modifier = Modifier,
    @StringRes text: Int,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        color = MiuixTheme.colorScheme.surface,
        contentColor = MiuixTheme.colorScheme.primary,
    ),
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scaleAnim by animateFloatAsState(
        targetValue = if (selected) 1.025f else 1f,
        animationSpec = TweenSpec(easing = LinearOutSlowInEasing),
        label = "SelectableTextButtonAnimation"
    )

    Button(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scaleAnim
            scaleY = scaleAnim
        },
        enabled = !selected,
        cornerRadius = SquircleCornerRadius.Medium,
        colors = colors,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        if (selected) {
            Icon(
                imageVector = AppIcons.Ok,
                contentDescription = null,
            )
        } else {
            val indicatorColor = LocalContentColor.current
            Canvas(modifier = Modifier.size(24.dp)) {
                val strokeWidth = 2.dp.toPx()
                drawCircle(
                    color = indicatorColor,
                    radius = size.minDimension / 2f - strokeWidth / 2f,
                    style = Stroke(strokeWidth),
                )
            }
        }
        Text(
            text = stringResource(text),
            color = LocalContentColor.current,
            modifier = Modifier.fillMaxWidth(),
            style = MiuixTheme.textStyles.button,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ColorSliderResetButton(modifier: Modifier = Modifier, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = modifier.size(ColorThumbSize.height).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = AppIcons.Refresh, contentDescription = null, tint = tint)
    }
}

@Composable
private fun ImageFilterPanel(
    color: Color,
    alpha: Float,
    onAlphaChanged: (Float) -> Unit = {},
    blur: Float,
    onBlurChanged: (Float) -> Unit = {},
) {
    val titleStyle = MaterialTheme.typography.titleSmall
    val accentColorAnim by animateColorAsState(color, spring(stiffness = Spring.StiffnessLow))
    val thumbColor = remember(color) { Color(ColorUtils.getDarkerColor(color.toArgb())) }
    val sliderColors = SliderDefaults.sliderColors(
        foregroundColor = accentColorAnim,
        backgroundColor = accentColorAnim.copy(0.3f),
        thumbColor = thumbColor,
    )

    // Keep the drag value local and publish blur only when the gesture finishes.
    var blurValue by rememberSaveable { mutableFloatStateOf(blur) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(R.string.title_translucent_theme_alpha), style = titleStyle)
        Box(
            modifier = Modifier
                .weight(1.0f)
                .height(48.dp)
                .padding(start = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Slider(
                value = alpha,
                onValueChange = onAlphaChanged,
                modifier = Modifier.fillMaxWidth(),
                colors = sliderColors,
            )
        }
        ColorSliderResetButton(tint = thumbColor) {
            onAlphaChanged(1.0f)
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(R.string.title_translucent_theme_blur), style = titleStyle)
        Box(
            modifier = Modifier
                .weight(1.0f)
                .height(48.dp)
                .padding(start = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Slider(
                value = blurValue,
                onValueChange = { blurValue = it },
                onValueChangeFinished = { onBlurChanged(blurValue) },
                modifier = Modifier.fillMaxWidth(),
                valueRange = 0f..125f,
                steps = 124,
                colors = sliderColors,
            )
        }
        ColorSliderResetButton(tint = thumbColor) {
            onBlurChanged(0f)
        }

        // Sync after vm initialize saved blur value
        LaunchedEffect(blur) {
            if (abs(blur - blurValue) > 0.01f) blurValue = blur
        }
    }
}

@Composable
private fun ColorPanel(
    list: List<Color>,
    selected: Color,
    onSelect: (Color) -> Unit,
    onColorPickerClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        IconButton(
            onClick = onColorPickerClicked,
            modifier = Modifier.padding(end = 4.dp),
            backgroundColor = MiuixTheme.colorScheme.primary,
            cornerRadius = SquircleCornerRadius.Small,
        ) {
            Icon(
                imageVector = AppIcons.Theme,
                contentDescription = stringResource(R.string.title_custom_color),
                modifier = Modifier.size(size = Sizes.Tiny),
                tint = MiuixTheme.colorScheme.onPrimary,
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(list, key = { _, item -> item.value.toString() }) { _, item ->
                val contentColor = if (ColorUtils.isColorLight(item.toArgb())) Grey800 else Color.White
                IconButton(
                    onClick = { if (item != selected) onSelect(item) },
                    backgroundColor = item,
                    cornerRadius = if (item == selected) 20.dp else SquircleCornerRadius.Small,
                    modifier = Modifier.semantics(mergeDescendants = true) {
                        role = Role.Checkbox
                        toggleableState = ToggleableState(item == selected)
                    },
                ) {
                    if (item == selected) {
                        Icon(
                            imageVector = AppIcons.Ok,
                            contentDescription = null,
                            modifier = Modifier.size(Sizes.Tiny),
                            tint = contentColor,
                        )
                    }
                }
            }
        }
    }
}

@Preview("TranslucentThemeContent")
@Composable
private fun TranslucentThemeContentPreview() = TiebaLiteTheme {
    val palette = TranslucentThemeViewModel.DefaultColors.toList()
    TranslucentThemeContent(
        accent = palette[1],
        colorPalette = palette,
        isDarkTheme = false,
        alpha = 1.0f,
        blur = 0f
    )
}

@Preview("ColorPanel", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun AccentColorPanelPreview() = TiebaLiteTheme {
    val colors = TranslucentThemeViewModel.DefaultColors.toList()
    ColorPanel(colors, colors[2], onSelect = {}, onColorPickerClicked = {})
}

@Preview("SelectableTextButton")
@Composable
private fun SelectableTextButtonPreview() = TiebaLiteTheme {
    SelectableTextButton(text = R.string.light_color, selected = true) { }
}