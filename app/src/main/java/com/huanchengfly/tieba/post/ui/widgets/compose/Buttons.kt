package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import top.yukonga.miuix.kmp.basic.ButtonColors
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import top.yukonga.miuix.kmp.basic.TooltipBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.theme.LikeRed
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.theme.MiuixTheme


/**
 * Represents the container color for this button, depending on [enabled].
 *
 * @param enabled whether the button is enabled
 */
@Stable
internal fun ButtonColors.containerColor(enabled: Boolean): Color =
    if (enabled) color else disabledColor

@Composable
private fun outlinedIconButtonColors(): ButtonColors = MiuixButtonDefaults.buttonColors(
    color = Color.Transparent,
    contentColor = MiuixTheme.colorScheme.primary,
)

@Composable
private fun outlinedIconButtonBorder(enabled: Boolean): BorderStroke = BorderStroke(
    1.dp,
    if (enabled) MiuixTheme.colorScheme.outline else MiuixTheme.colorScheme.disabledOnSecondaryVariant,
)


@NonRestartableComposable
@Composable
fun NegativeButton(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit
) = MiuixTextButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
)

@NonRestartableComposable
@Composable
fun PositiveButton(
    @StringRes textRes: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) = MiuixButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    colors = MiuixButtonDefaults.buttonColorsPrimary(),
) {
    MiuixText(
        text = stringResource(textRes),
        color = MiuixTheme.colorScheme.onPrimary,
        style = MiuixTheme.textStyles.button,
    )
}

@Composable
fun PositiveButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) = MiuixButton(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    colors = MiuixButtonDefaults.buttonColorsPrimary(),
) {
    MiuixText(
        text = text,
        color = MiuixTheme.colorScheme.onPrimary,
        style = MiuixTheme.textStyles.button,
    )
}

@Composable
fun FavoriteButton(
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    favorite: Boolean,
    onClick: () -> Unit,
    favoriteCounter: @Composable RowScope.() -> Unit
) {
    val context = LocalContext.current
    val direction = LocalLayoutDirection.current

    Row(
        modifier = modifier
            .clip(shape = CircleShape)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                toggleableState = ToggleableState(favorite)
                contentDescription = context.getString(R.string.button_like)
            }
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 点亮就是红的（固定色），不跟主题色走，否则在蓝色主题下点亮的爱心是蓝的。
        val animatedColor by animateColorAsState(
            targetValue = if (favorite) LikeRed else LocalContentColor.current,
        )

        ProvideContentColor(animatedColor) {
            if (direction == LayoutDirection.Ltr) favoriteCounter()
            Icon(
                imageVector = if (favorite) AppIcons.FavoriteFill else AppIcons.FavoriteOutline,
                modifier = Modifier.size(iconSize),
                contentDescription = null,
                tint = animatedColor
            )
            if (direction == LayoutDirection.Rtl) favoriteCounter()
        }
    }
}

@NonRestartableComposable
@Composable
fun OutlinedIconTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = outlinedIconButtonColors(),
    border: BorderStroke? = outlinedIconButtonBorder(enabled),
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    icon: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) =
    MiuixButton(
        onClick = onClick,
        modifier = modifier.then(
            border?.let {
                Modifier.border(it, SquircleShape(MiuixButtonDefaults.CornerRadius))
            } ?: Modifier
        ),
        enabled = enabled,
        colors = colors,
        insideMargin = contentPadding,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier.size(18.dp),
                contentAlignment = Alignment.Center,
                content = icon
            )
            Spacer(modifier = Modifier.width(4.dp))
        }

        content()
    }

@NonRestartableComposable
@Composable
fun OutlinedIconTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = outlinedIconButtonColors(),
    border: BorderStroke? = outlinedIconButtonBorder(enabled),
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    vectorIcon: ImageVector? = null,
    text: String,
) =
    OutlinedIconTextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        icon = vectorIcon?.let {
            { Icon(vectorIcon, contentDescription = null, modifier = Modifier.matchParentSize()) }
        }
    ) {
        MiuixText(text = text, fontSize = 13.sp) // Button default: MaterialTheme.typography.labelLarge
    }

@Composable
fun DefaultBackToTopFAB(
    modifier: Modifier = Modifier,
    visible: Boolean,
    // Keep the existing 60.dp FAB footprint while using the official glass material.
    size: Dp = 60.dp,
    onClick: () -> Unit,
) {
    TooltipBox(
        text = stringResource(R.string.btn_back_to_top),
        modifier = modifier,
        positioning = TooltipAnchorPosition.Above,
    ) {
        AnimatedVisibility(
            visible = visible,
            // Same hide/show motion as every floating button: fade plus a short vertical travel.
            enter = fadeIn(animationSpec = GlassMotion.default()) +
                slideInVertically(animationSpec = GlassMotion.default()) { it / 2 },
            exit = fadeOut(animationSpec = GlassMotion.default()) +
                slideOutVertically(animationSpec = GlassMotion.default()) { it / 2 },
        ) {
            GlassFloatingActionButton(
                onClick = onClick,
                backdrop = LocalLiquidGlassBackdrop.current,
                size = size,
            ) {
                Icon(
                    imageVector = AppIcons.PageUp,
                    contentDescription = stringResource(R.string.btn_back_to_top),
                    tint = MiuixTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
fun DeleteIconButton(
    modifier: Modifier = Modifier,
    deleting: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val containerColor = MiuixTheme.colorScheme.run { if (enabled && !deleting) error else primary }
    val contentColor = MiuixTheme.colorScheme.run { if (enabled && !deleting) onError else onPrimary }
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = MiuixButtonDefaults.buttonColors(
            color = containerColor,
            contentColor = contentColor,
        ),
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        if (deleting) {
            CircularProgressIndicator(
                size = Sizes.Tiny,
                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = contentColor,
                    backgroundColor = Color.Transparent,
                ),
            )
        } else {
            Icon(
                imageVector = AppIcons.Delete,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        MiuixText(
            text = stringResource(R.string.title_delete),
            style = MiuixTheme.textStyles.button,
        )
    }
}
