package com.huanchengfly.tieba.post.ui.widgets.compose.preference

import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme

val PreferenceItemPaddingCompact = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

val PreferenceItemPadding = PaddingValues(16.dp)

/**
 * 所有偏好行的统一最小行高 = 开关行的自然高度（MiuixSwitch 28dp + 上下 16dp 内边距）。
 * 不设的话，带开关的行 60dp、纯标题行 56dp（BasicComponent 默认），两种行混排时节距忽大忽小。
 */
val PreferenceRowMinHeight = 60.dp

/** 偏好行 leading icon 的固定槽宽：不依赖各图标矢量自己声明的固有尺寸。 */
private val PreferenceIconSlot = 24.dp

/**
 * Position of a preference row inside its group.
 *
 * Consecutive rows of one group join into a single continuous HyperOS card: only the first row of
 * a group rounds its top corners and only the last row rounds its bottom corners, while the rows
 * in between stay square. Miuix does not draw separators between the rows of one card.
 */
enum class PreferenceGroupPosition {
    Single,
    First,
    Middle,
    Last;

    /** `true` for the first row of a group, including a group that holds a single row. */
    val isFirstRow: Boolean get() = this == Single || this == First

    /** `true` for the last row of a group, including a group that holds a single row. */
    val isLastRow: Boolean get() = this == Single || this == Last
}

/**
 * The group-card material of one preference row, drawn with miuix-squircle's continuous corners.
 *
 * Rounds only the outer corners of the group (see [PreferenceGroupPosition]) so consecutive rows
 * read as one continuous card. Replaces the old `clip(preferenceRowShape(position)).background(...)`
 * pair: the squircle module has no `Shape`, so the per-corner `squircleSurface` — fill *and* clip in
 * one node — is the equivalent, and it keeps the row's ripple inside the rounded silhouette.
 *
 * Zero-radius corners fall through to the module's own `RoundedCornerShape` fallback, which is how
 * the middle rows stay square.
 *
 * @param containerColor the row's fill; pass [Color.Transparent] when a glass layer (e.g.
 *   `textureBlur`) supplies the material instead.
 */
@Composable
fun Modifier.preferenceRowSurface(
    position: PreferenceGroupPosition,
    containerColor: Color,
    containerBorderColor: Color? = null,
): Modifier {
    val radius = CardDefaults.CornerRadius
    val topRadius = if (position.isFirstRow) radius else 0.dp
    val bottomRadius = if (position.isLastRow) radius else 0.dp
    val surface = squircleSurface(
        color = containerColor,
        topStart = topRadius,
        topEnd = topRadius,
        bottomEnd = bottomRadius,
        bottomStart = bottomRadius,
    )
    if (containerBorderColor == null) return surface
    return surface.drawBehind {
        val strokeWidth = 1.dp.toPx()
        val inset = strokeWidth / 2f
        val left = inset
        val right = size.width - inset
        val top = inset
        val bottom = size.height - inset
        val corner = radius.toPx()
        val borderPath = Path()
        when (position) {
            PreferenceGroupPosition.Single -> {
                borderPath.moveTo(left, top + corner)
                borderPath.arcTo(Rect(left, top, left + corner * 2, top + corner * 2), 180f, 90f, false)
                borderPath.lineTo(right - corner, top)
                borderPath.arcTo(Rect(right - corner * 2, top, right, top + corner * 2), 270f, 90f, false)
                borderPath.lineTo(right, bottom - corner)
                borderPath.arcTo(Rect(right - corner * 2, bottom - corner * 2, right, bottom), 0f, 90f, false)
                borderPath.lineTo(left + corner, bottom)
                borderPath.arcTo(Rect(left, bottom - corner * 2, left + corner * 2, bottom), 90f, 90f, false)
                borderPath.close()
            }
            PreferenceGroupPosition.First -> {
                borderPath.moveTo(left, size.height)
                borderPath.lineTo(left, top + corner)
                borderPath.arcTo(Rect(left, top, left + corner * 2, top + corner * 2), 180f, 90f, false)
                borderPath.lineTo(right - corner, top)
                borderPath.arcTo(Rect(right - corner * 2, top, right, top + corner * 2), 270f, 90f, false)
                borderPath.lineTo(right, size.height)
            }
            PreferenceGroupPosition.Last -> {
                borderPath.moveTo(left, 0f)
                borderPath.lineTo(left, bottom - corner)
                borderPath.arcTo(Rect(left, bottom - corner * 2, left + corner * 2, bottom), 180f, -90f, false)
                borderPath.lineTo(right - corner, bottom)
                borderPath.arcTo(Rect(right - corner * 2, bottom - corner * 2, right, bottom), 90f, -90f, false)
                borderPath.lineTo(right, 0f)
            }
            PreferenceGroupPosition.Middle -> {
                borderPath.moveTo(left, 0f)
                borderPath.lineTo(left, size.height)
                borderPath.moveTo(right, 0f)
                borderPath.lineTo(right, size.height)
            }
        }
        drawPath(
            path = borderPath,
            color = containerBorderColor,
            style = Stroke(width = strokeWidth),
        )
    }
}

/**
 * HyperOS style preference row: a Miuix [BasicComponent] painted on the group card surface.
 *
 * Rows belonging to the same group are laid out back to back and only round their outer corners,
 * so a group reads as one continuous card instead of one floating card per row.
 */
@NonRestartableComposable
@Composable
fun SegmentedPreference(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    position: PreferenceGroupPosition = PreferenceGroupPosition.Single,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    summary: @Composable (() -> Unit)? = null,
    contentPadding: PaddingValues = if (summary == null) {
        PreferenceItemPadding
    } else {
        PreferenceItemPaddingCompact
    },
    containerColor: Color = MiuixTheme.colorScheme.surfaceContainer,
    containerBorderColor: Color? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onClick: () -> Unit = {},
) {
    BasicComponent(
        modifier = modifier
            .heightIn(min = PreferenceRowMinHeight)
            .preferenceRowSurface(position, containerColor, containerBorderColor),
        startAction = leadingIcon,
        endActions = { trailingContent?.invoke() },
        insideMargin = contentPadding,
        onClick = onClick.takeIf { enabled },
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        PreferenceTitle(enabled = enabled, content = title)
        summary?.let { PreferenceSummary(enabled = enabled, content = it) }
    }
}

/** Applies the Miuix [BasicComponent] title role to the caller supplied title content. */
@Composable
private fun PreferenceTitle(enabled: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalContentColor provides if (enabled) {
            MiuixTheme.colorScheme.onBackground
        } else {
            MiuixTheme.colorScheme.disabledOnSecondaryVariant
        },
        LocalTextStyle provides MiuixTheme.textStyles.headline1.copy(fontWeight = FontWeight.Medium),
        content = content,
    )
}

/** Applies the Miuix [BasicComponent] summary role to the caller supplied summary content. */
@Composable
private fun PreferenceSummary(enabled: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalContentColor provides if (enabled) {
            MiuixTheme.colorScheme.onSurfaceVariantSummary
        } else {
            MiuixTheme.colorScheme.disabledOnSecondaryVariant
        },
        LocalTextStyle provides MiuixTheme.textStyles.body2,
        content = content,
    )
}

/** Tint of a leading icon inside a preference row. */
@Composable
internal fun preferenceIconTint(enabled: Boolean): Color = if (enabled) {
    MiuixTheme.colorScheme.onBackground
} else {
    MiuixTheme.colorScheme.disabledOnSecondaryVariant
}

@Composable
fun SegmentedPreference(
    modifier: Modifier = Modifier,
    title: String,
    position: PreferenceGroupPosition = PreferenceGroupPosition.Single,
    leadingIcon: ImageVector? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    summary: String? = null,
    contentPadding: PaddingValues = if (summary == null) {
        PreferenceItemPadding
    } else {
        PreferenceItemPaddingCompact
    },
    containerColor: Color = MiuixTheme.colorScheme.surfaceContainer,
    containerBorderColor: Color? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onClick: () -> Unit = {},
) =
    SegmentedPreference(
        modifier = modifier,
        title = {
            Text(text = title)
        },
        position = position,
        leadingIcon = leadingIcon?.let { imageVector ->
            {
                Icon(
                    imageVector = imageVector,
                    contentDescription = null,
                    tint = preferenceIconTint(enabled),
                    modifier = Modifier.size(PreferenceIconSlot),
                )
            }
        },
        trailingContent = trailingContent,
        summary = summary?.let { { Text(text = it) } },
        contentPadding = contentPadding,
        containerColor = containerColor,
        containerBorderColor = containerBorderColor,
        enabled = enabled,
        interactionSource = interactionSource,
        onClick = onClick,
    )

@Composable
fun SegmentedPreference(
    modifier: Modifier = Modifier,
    @StringRes title: Int,
    position: PreferenceGroupPosition = PreferenceGroupPosition.Single,
    leadingIcon: ImageVector? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    @StringRes summary: Int? = null,
    contentPadding: PaddingValues = if (summary == null) {
        PreferenceItemPadding
    } else {
        PreferenceItemPaddingCompact
    },
    containerColor: Color = MiuixTheme.colorScheme.surfaceContainer,
    containerBorderColor: Color? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onClick: () -> Unit,
) =
    SegmentedPreference(
        modifier = modifier,
        title = {
            Text(text = stringResource(id = title))
        },
        position = position,
        leadingIcon = leadingIcon?.let { imageVector ->
            {
                Icon(
                    imageVector = imageVector,
                    contentDescription = null,
                    tint = preferenceIconTint(enabled),
                    modifier = Modifier.size(PreferenceIconSlot),
                )
            }
        },
        trailingContent = trailingContent,
        summary = summary?.let {
            { Text(text = stringResource(id = it)) }
        },
        contentPadding = contentPadding,
        containerColor = containerColor,
        containerBorderColor = containerBorderColor,
        enabled = enabled,
        interactionSource = interactionSource,
        onClick = onClick,
    )
