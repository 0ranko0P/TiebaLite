package com.huanchengfly.tieba.post.ui.page.settings

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import coil3.compose.AsyncImage
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.components.TiebaWebView
import com.huanchengfly.tieba.post.core.designsystem.icon.TbIcons
import com.huanchengfly.tieba.post.core.designsystem.layout.LocalWindowAdaptiveInfo
import com.huanchengfly.tieba.post.core.designsystem.shape.SquircleShape
import com.huanchengfly.tieba.post.core.designsystem.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.core.ui.component.NegativeButton
import com.huanchengfly.tieba.post.getColorCompat
import com.huanchengfly.tieba.post.ui.page.welcome.UaWebView
import com.huanchengfly.tieba.post.ui.widgets.compose.AlertDialog
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val URL_PROJECT_GITHUB = "https://github.com/0ranko0P/TiebaLite"

@Composable
fun AboutPage(
    modifier: Modifier = Modifier,
    onBackClicked: () -> Unit = {},
    onDisclaimerClicked: () -> Unit = {},
    onHomePageClicked: () -> Unit = {},
    onLicenseClicked: () -> Unit = {},
) {
    val context = LocalContext.current
    val windowSizeClass = LocalWindowAdaptiveInfo.current.windowSizeClass
    val isWindowHeightExpanded = windowSizeClass.isHeightAtLeastBreakpoint(
        heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND
    )
    val adaptiveIcons: List<Pair<Color, Int>> = remember {
        listOf(
            R.color.ic_launcher_new_background to R.drawable.ic_launcher_new_foreground,                // R.mipmap.ic_launcher_new_round
            R.color.ic_launcher_new_invert_background to R.drawable.ic_launcher_new_invert_foreground,  // R.mipmap.ic_launcher_new_invert_round
            R.color.ic_launcher_background to R.mipmap.ic_launcher_foreground,                          // R.mipmap.ic_launcher_round
        ).map {
            Color(context.getColorCompat(it.first)) to it.second
        }
    }

    val buildTime = remember {
        val buildDate = Date(BuildConfig.BUILD_TIME * 1000)
        // DateTimeFormatter#ISO_INSTANT
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).format(buildDate)
    }

    SettingsScaffold(
        modifier = modifier,
        titleRes = R.string.title_about,
        titleHorizontalAlignment = Alignment.CenterHorizontally,
        onBack = onBackClicked,
    ) {
        customPreference {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isWindowHeightExpanded) {
                    Spacer(modifier = Modifier.height(48.dp))
                } else {
                    Spacer(modifier = Modifier.height(36.dp))
                }

                var iconIndex by remember { mutableIntStateOf(0) }
                val (backgroundColor, @DrawableRes foreground: Int) = adaptiveIcons[iconIndex]
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer {
                            clip = true
                            shape = SquircleShape.Classic
                            shadowElevation = 1.dp.toPx()
                        }
                        .background(color = backgroundColor)
                        .clickable {
                            iconIndex = (iconIndex + 1).takeIf { it in adaptiveIcons.indices } ?: 0 // Loop icons
                        }
                ) {
                    AsyncImage(
                        model = foreground,
                        contentDescription = null,
                        modifier = Modifier.requiredSize(126.dp)
                    )
                }

                Image(
                    painter = painterResource(R.drawable.ic_splash_text),
                    contentDescription = null,
                    modifier = Modifier
                        .size(240.dp, 96.dp)
                        .offset(y = (-8).dp),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
                )

                Text(
                    text = stringResource(R.string.welcome_intro_subtitle),
                    modifier = Modifier.offset(y = (-24).dp),
                    style = MaterialTheme.typography.titleMedium
                )

                ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                    Column(
                        modifier = Modifier.offset(y = -(20).dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(text = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                        Text(text = "${BuildConfig.BUILD_TYPE.uppercase()}#${BuildConfig.BUILD_GIT}")
                        Text(text = buildTime)
                    }
                }
            }
        }

        customPreference {
            if (isWindowHeightExpanded){
                Spacer(modifier = Modifier.height(96.dp))
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        group {
            preference(
                title = context.getString(R.string.title_disclaimer),
                icon = Icons.Rounded.Info,
                onClick = onDisclaimerClicked
            )

            preference(
                title = context.getString(R.string.about_source_code),
                summary = URL_PROJECT_GITHUB,
                icon = TbIcons.GitHub,
                onClick = onHomePageClicked,
            )

            preference(
                title = context.getString(R.string.about_license),
                summary = "GNU GENERAL PUBLIC LICENSE Version 3",
                icon = TbIcons.License,
                onClick = onLicenseClicked,
            )
        }
    }
}

@Composable
fun AboutPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val disclaimerDialogState = rememberDialogState()

    fun launchCustomTab(url: String) {
        TiebaWebView.launchCustomTab(context, Uri.parse(url))
    }

    Container {
        AboutPage(
            onBackClicked = onBack,
            onDisclaimerClicked = disclaimerDialogState::show,
            onHomePageClicked = { launchCustomTab(URL_PROJECT_GITHUB) },
            onLicenseClicked = { launchCustomTab("${URL_PROJECT_GITHUB}/blob/main/LICENSE") },
        )
    }

    AlertDialog(
        dialogState = disclaimerDialogState,
        buttons = {
            NegativeButton(text = stringResource(R.string.btn_close)) {
                disclaimerDialogState.show = false
            }
        }
    ) {
        UaWebView(modifier = Modifier.height(480.dp))
    }
}

@Preview("AboutPage", showBackground = true, backgroundColor = -1L)
@Composable
private fun AboutPagePreview() = TiebaLiteTheme {
    AboutPage()
}