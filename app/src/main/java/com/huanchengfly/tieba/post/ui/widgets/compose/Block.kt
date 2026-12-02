package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.theme.ProvideContentColorTextStyle
import com.huanchengfly.tieba.post.ui.miuix.SquircleCornerRadius
import top.yukonga.miuix.kmp.squircle.squircleBackground

@Composable
fun BlockTip(
    modifier: Modifier = Modifier,
    text: @Composable () -> Unit = { Text(text = stringResource(id = R.string.tip_blocked_content)) },
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(MaterialTheme.colorScheme.surfaceContainerHighest, SquircleCornerRadius.ExtraSmall)
            .padding(vertical = 8.dp, horizontal = 16.dp)
    ) {
        ProvideContentColorTextStyle(
            contentColor = MaterialTheme.colorScheme.onSurface,
            textStyle = MaterialTheme.typography.bodyMedium,
            content = text
        )
    }
}

@Composable
inline fun BlockableContent(
    blocked: Boolean,
    modifier: Modifier = Modifier,
    blockedTip: @Composable BoxScope.() -> Unit = { BlockTip() },
    hideBlockedContent: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    if (!blocked) {
        Box(modifier = modifier, content = content)
    } else if (!hideBlockedContent) {
        Box(modifier = modifier, content = blockedTip)
    }
}

@Composable
fun ThreadBlockedTip(verticalPadding: Dp = 4.dp) {
    BlockTip(
        modifier = Modifier.padding(horizontal = CardHorizontalSpacing, vertical = verticalPadding),
        text = {
            Text(text = stringResource(id = R.string.tip_blocked_thread))
        }
    )
}