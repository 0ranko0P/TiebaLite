package com.huanchengfly.tieba.post.ui.widgets.compose

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import com.huanchengfly.tieba.post.theme.ProvideMiuixTextStyle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TooltipAnchorPosition
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.ui.miuix.GlassTopBarScrollIcon
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme


val AppBarHeight: Dp = 56.dp

val MoreMenuItem: @Composable () -> Unit = {
    MiuixIcon(
        imageVector = AppIcons.More,
        contentDescription = stringResource(id = R.string.btn_more),
        tint = MiuixTheme.colorScheme.onSurface,
    )
}


@Composable
fun AccountNavIcon(
    onLoginClicked: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = Sizes.Small
) = Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
) {
    val currentAccount = LocalAccount.current

    if (currentAccount == null) {
        // Not logged in: the old launcher glyph read as a Material placeholder. Use the app brand
        // mark (the same one the welcome flow shows) and make the slot do what it visually promises:
        // open the login screen every caller already wires up.
        Image(
            painter = painterResource(R.drawable.ic_splash),
            contentDescription = stringResource(id = R.string.button_login),
            modifier = Modifier
                .size(size)
                .clickable(onClick = onLoginClicked),
        )
    } else {
        // 顶部账号切换已移除（菜单项与常驻弹层宿主冲突导致状态栏叠影）；账号管理在设置页。
        Avatar(
            data = StringUtil.getAvatarUrl(currentAccount.portrait),
            size = size,
        )
    }
}

@Composable
fun ActionItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    contentDescription: String,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Above,
    enabled: Boolean = true,
    backgroundColor: Color = Color.Unspecified,
    contentColor: Color = LocalContentColor.current,
    onClick: () -> Unit
) {
    PlainTooltipBox(
        modifier = modifier,
        positioning = positioning,
        contentDescription = contentDescription,
    ) {
        MiuixIconButton(
            onClick = onClick,
            enabled = enabled,
            backgroundColor = backgroundColor,
        ) {
            MiuixIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
            )
        }
    }
}

@NonRestartableComposable
@Composable
fun ActionItem(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    @StringRes contentDescription: Int,
    positioning: TooltipAnchorPosition = TooltipAnchorPosition.Above,
    enabled: Boolean = true,
    onClick: () -> Unit
) = ActionItem(
    modifier = modifier,
    icon = icon,
    contentDescription = LocalContext.current.getString(contentDescription),
    positioning = positioning,
    enabled = enabled,
    onClick = onClick
)

@Composable
fun BackNavigationIcon(modifier: Modifier = Modifier, onBackPressed: () -> Unit) {
    val layoutDirection = LocalLayoutDirection.current
    GlassTopBarScrollIcon(
        onClick = onBackPressed,
        isContentScrolled = LocalTopBarScrolled.current,
        backdrop = LocalLiquidGlassBackdrop.current,
        modifier = modifier,
    ) {
        MiuixIcon(
            imageVector = AppIcons.ChevronBackward,
            contentDescription = stringResource(id = R.string.button_back),
            tint = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.graphicsLayer {
                if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
            },
        )
    }
}

@NonRestartableComposable
@Composable
fun TitleCentredToolbar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: (@Composable ColumnScope.() -> Unit)? = null,
) =
    TitleCentredToolbar(
        title = { Text(text = title) },
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        content = content
    )

@Composable
fun TitleCentredToolbar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TiebaLiteTheme.extendedColorScheme.appBarColors,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    TopAppBarContainer(
        modifier = modifier,
        topBar = {
            Box(contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navigationIcon?.invoke()

                    Spacer(modifier = Modifier.weight(1f))

                    actions()
                }

                ProvideMiuixTextStyle(MiuixTheme.textStyles.title2, content = title)
            }
        },
        colors = colors,
        content = content
    )
}

@Composable
fun Toolbar(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    colors: TopAppBarColors = TiebaLiteTheme.extendedColorScheme.appBarColors,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    TopAppBarContainer(
        modifier = modifier,
        topBar = {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    navigationIcon?.invoke()
                }

                Box(modifier = Modifier.weight(1.0f)) {
                    ProvideMiuixTextStyle(MiuixTheme.textStyles.title2, content = title)
                }

                actions()
            }
        },
        colors = colors,
        content = content
    )
}

@Composable
fun TopAppBarContainer(
    modifier: Modifier = Modifier,
    topBar: @Composable BoxScope.() -> Unit,
    colors: TopAppBarColors = TiebaLiteTheme.extendedColorScheme.appBarColors,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.containerColor,
        contentColor = colors.titleContentColor,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                    .padding(horizontal = TopAppBarHorizontalPadding)
                    .height(AppBarHeight),
                content = topBar
            )

            content?.invoke(this)
        }
    }
}