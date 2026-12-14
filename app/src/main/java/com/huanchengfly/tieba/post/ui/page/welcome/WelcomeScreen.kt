package com.huanchengfly.tieba.post.ui.page.welcome

import android.os.Build
import android.webkit.WebResourceRequest
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.PsychologyAlt
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.Modifier
import androidx.compose.ui.derivedMediaQuery
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.isFirstPage
import com.huanchengfly.tieba.post.arch.isLastPage
import com.huanchengfly.tieba.post.components.TbWebViewClient
import com.huanchengfly.tieba.post.components.TiebaWebView
import com.huanchengfly.tieba.post.components.TiebaWebView.Companion.launchCustomTab
import com.huanchengfly.tieba.post.core.data.model.settings.HabitSettings
import com.huanchengfly.tieba.post.core.data.model.settings.Settings
import com.huanchengfly.tieba.post.core.data.model.settings.UISettings
import com.huanchengfly.tieba.post.core.designsystem.icon.TbIcons
import com.huanchengfly.tieba.post.core.designsystem.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.core.ui.component.NegativeButton
import com.huanchengfly.tieba.post.core.ui.component.containerColor
import com.huanchengfly.tieba.post.core.ui.component.contentColor
import com.huanchengfly.tieba.post.core.ui.layout.isWindowWidthCompact
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import com.huanchengfly.tieba.post.ui.page.settings.collectSeeLzPreference
import com.huanchengfly.tieba.post.ui.page.settings.darkImagePreference
import com.huanchengfly.tieba.post.ui.page.settings.darkThemeModePreference
import com.huanchengfly.tieba.post.ui.page.settings.forumListPreference
import com.huanchengfly.tieba.post.ui.page.settings.forumSortPreference
import com.huanchengfly.tieba.post.ui.page.settings.hideReplyPreference
import com.huanchengfly.tieba.post.ui.page.settings.imageLoadPreference
import com.huanchengfly.tieba.post.ui.page.settings.reduceEffectPreference
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.ui.widgets.compose.WebView
import com.huanchengfly.tieba.post.ui.widgets.compose.WebViewState
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPrefsScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedTextPrefsScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberWebViewNavigator
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberWebViewState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun PagerState.nextPage(scope: CoroutineScope) {
    scope.launch {
        animateScrollToPage(currentPage + 1, animationSpec = tween())
    }
}

@Composable
fun WelcomeScreen(
    onNavigateAppTheme: () -> Unit,
    onNavigateLogin: () -> Unit,
    onNavigateMain: () -> Unit,
    viewModel: WelcomeViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settingsRepo = viewModel.settingsRepository

    val pages = remember {
        listOf(
            R.string.welcome_intro,
            R.string.title_disclaimer,
            R.string.welcome_permission,
            R.string.welcome_habit,
            R.string.title_settings_custom,
            R.string.welcome_completed,
        )
    }
    val pagerState = rememberPagerState { pages.size }

    fun finishSetup(login: Boolean) {
        if (login) onNavigateLogin() else onNavigateMain()
        viewModel.onSetupFinished()
    }

    val proceedBtnEnabled by remember {
        computedStateOf {
            when (pages[pagerState.currentPage]) {
                R.string.welcome_intro -> true
                R.string.title_disclaimer -> state.uaAccepted
                else -> state.essentialGranted
            }
        }
    }

    val backBtnEnabled by remember {
        computedStateOf { !pagerState.isFirstPage && !pagerState.isLastPage }
    }

    // Setup nullable button click listeners
    val onProceedClicked: () -> Unit = {
        if (pagerState.isLastPage) {
            finishSetup(login = false)
        } else {
            pagerState.nextPage(scope)
        }
    }

    val onBackClicked: () -> Unit = {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1, animationSpec = tween())
        }
    }
    val onLoginClicked: () -> Unit = { finishSetup(login = true) }

    MyScaffold(
        bottomBar = {
            val isWindowWidthCompact = isWindowWidthCompact()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(NavigationBarDefaults.windowInsets),
                contentAlignment = Alignment.TopEnd
            ) {
                BottomBar(
                    modifier = Modifier
                        .fillMaxWidth(if (isWindowWidthCompact) 1.0f else 0.5f)
                        // Make buttons visually aligned with dual title's box content
                        .padding(if (isWindowWidthCompact) {
                            PaddingValues(16.dp, Dp.Hairline, 16.dp, 30.dp)
                        } else {
                            PaddingValues(12.dp, Dp.Hairline, 48.dp, 30.dp)
                        }),
                    onBack = onBackClicked.takeIf { backBtnEnabled },
                    onLogin = onLoginClicked.takeIf { pagerState.isLastPage },
                    onProceed = onProceedClicked.takeIf { proceedBtnEnabled }
                )
            }
        },
    ) { contentPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            beyondViewportPageCount = 1,
            userScrollEnabled = false,
            overscrollEffect = null,
        ) { i ->
            when (pages[i]) {
                R.string.welcome_intro -> IntroPage()

                R.string.title_disclaimer -> {
                    UaPage(accepted = state.uaAccepted, onAcceptChanged = viewModel::onUaAcceptStateChanged)
                }

                R.string.welcome_permission -> PermissionPage(
                    settings = settingsRepo.privacySettings,
                    uiState = state,
                ) { it, granted ->
                    viewModel.onPermissionResult(permission = it)
                    if (!granted) context.toastShort(R.string.tip_no_permission)
                }

                R.string.welcome_habit -> HabitPage(habitSettings = settingsRepo.habitSettings)

                R.string.title_settings_custom -> CustomPage(
                    uiSettings = settingsRepo.uiSettings,
                    onThemeClicked = onNavigateAppTheme
                )

                R.string.welcome_completed -> CompletePage()
            }
        }
    }

    BackHandler(enabled = backBtnEnabled, onBack = onBackClicked)
}

@Composable
private fun BottomBar(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)?,
    onLogin: (() -> Unit)?,
    onProceed: (() -> Unit)?
) = Row(
    modifier = modifier
) {
    val none: () -> Unit = { }

    // Back button is invisible on fist page
    AnimatedVisibility(visible = onBack != null, enter = fadeIn(), exit = fadeOut()) {
        NegativeButton(text = stringResource(R.string.button_previous), onClick = onBack ?: none)
    }

    Spacer(modifier = Modifier.weight(1.0f))

    // Login button only visible on last page
    AnimatedVisibility(visible = onLogin != null, enter = fadeIn(), exit = fadeOut()) {
        NegativeButton(text = stringResource(R.string.button_login), onClick = onLogin ?: none)
    }

    Spacer(modifier = Modifier.width(8.dp))

    // Proceed button always visible
    Button(
        enabled = onProceed != null,
        onClick = onProceed ?: none
    ) {
        Text(
            text = stringResource(if (onLogin == null) R.string.button_next else R.string.button_no_login),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DualTitleContent(
    modifier: Modifier = Modifier,
    icon: @Composable BoxScope.() -> Unit,
    @StringRes title: Int,
    @StringRes subtitle: Int,
    content: (@Composable BoxScope.() -> Unit)? = null
) {
    val movableTitleContent = remember {
        movableContentOf<Alignment.Horizontal> { horizontalAlignment ->
            val largerText by derivedMediaQuery { windowHeight >= 800.dp }
            Column(
                modifier = Modifier.padding(30.dp),
                horizontalAlignment = horizontalAlignment,
            ) {
                Box(
                    modifier = Modifier.size(size = if (largerText) Sizes.Large else Sizes.Small),
                    content = icon
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.run {
                        if (largerText) headlineMediumEmphasized else headlineSmallEmphasized
                    },
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(subtitle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.run {
                        if (largerText) titleLarge else titleMedium
                    }
                )
            }
        }
    }

    if (isWindowWidthCompact()) {
        Column(
            modifier = modifier.fillMaxSize(),
        ) {
            movableTitleContent(Alignment.Start)
            if (content != null) {
                Spacer(modifier = Modifier.weight(0.75f))
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    content = content
                )
                Spacer(modifier = Modifier.weight(0.25f))
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxSize(),
        ) {
            Box(Modifier.weight(1.0f), contentAlignment = Alignment.TopCenter) {
                movableTitleContent(Alignment.CenterHorizontally)
            }
            if (content != null) {
                Box(
                    modifier = Modifier
                        .weight(1.0f)
                        .padding(start = 12.dp, top = 30.dp, end = 48.dp, bottom = 24.dp)
                        .align(Alignment.Bottom),
                    content = content
                )
            }
        }
    }
}

@NonRestartableComposable
@Composable
fun DualTitleContent(
    modifier: Modifier = Modifier,
    icon: Painter,
    @StringRes title: Int,
    @StringRes subtitle: Int,
    content: (@Composable BoxScope.() -> Unit)? = null
) = DualTitleContent(
    modifier = modifier,
    icon = {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            tint = MaterialTheme.colorScheme.primary
        )
    },
    title = title,
    subtitle = subtitle,
    content = content
)

@NonRestartableComposable
@Composable
private fun IntroPage(modifier: Modifier = Modifier) {
    DualTitleContent(
        modifier = modifier,
        icon = {
            Image(painterResource(R.drawable.ic_splash), null, Modifier.matchParentSize())
        },
        title = R.string.welcome_intro,
        subtitle = R.string.welcome_intro_subtitle
    )
}

@Composable
private fun UaPage(modifier: Modifier = Modifier, accepted: Boolean, onAcceptChanged: (Boolean) -> Unit) {
    var uaAcceptable by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = if (isWindowWidthCompact()) 16.dp else 42.dp),
    ) {
        UaWebView(modifier = Modifier.weight(1.0f), uaAcceptable = uaAcceptable) {
            uaAcceptable = true
        }

        Surface(
            color = ButtonDefaults.textButtonColors().containerColor(uaAcceptable),
            contentColor = ButtonDefaults.textButtonColors().contentColor(uaAcceptable),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.btn_disclaimer_accept),
                    style = MaterialTheme.typography.labelLarge,
                    textDecoration = TextDecoration.LineThrough.takeUnless { uaAcceptable },
                )
                Checkbox(accepted, onCheckedChange = onAcceptChanged, enabled = uaAcceptable)
            }
        }
    }
}

@Composable
private fun HabitPage(modifier: Modifier = Modifier, habitSettings: Settings<HabitSettings>) {
    DualTitleContent(
        modifier = modifier,
        icon = rememberVectorPainter(Icons.Rounded.PsychologyAlt),
        title = R.string.welcome_habit,
        subtitle = R.string.welcome_habit_subtitle,
    ) {
        SegmentedPrefsScreen(
            settings = habitSettings,
            initialValue = HabitSettings(),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            forumSortPreference()

            collectSeeLzPreference()

            hideReplyPreference()

            imageLoadPreference()
        }
    }
}

@Composable
private fun CustomPage(
    modifier: Modifier = Modifier,
    uiSettings: Settings<UISettings>,
    onThemeClicked: () -> Unit
) {
    DualTitleContent(
        icon = rememberVectorPainter(Icons.Rounded.FormatPaint),
        title = R.string.title_settings_custom,
        modifier = modifier,
        subtitle = R.string.welcome_custom_subtitle,
    ) {
        SegmentedPrefsScreen(
            settings = uiSettings,
            initialValue = UISettings(),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            preference(
                title = {
                    Text(text = stringResource(id = R.string.title_theme))
                },
                onClick = onThemeClicked,
                icon = {
                    Icon(ImageVector.vectorResource(id = R.drawable.ic_brush_24), contentDescription = null)
                }
            )

            darkThemeModePreference()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                reduceEffectPreference()
            } else {
                darkImagePreference()
            }

            forumListPreference()
        }
    }
}

@Composable
private fun CompletePage(modifier: Modifier = Modifier) {
    DualTitleContent(
        modifier = modifier,
        icon = rememberVectorPainter(Icons.Rounded.SentimentVerySatisfied),
        title = R.string.welcome_completed,
        subtitle = R.string.welcome_completed_subtitle,
    )
}

@Composable
fun UaWebView(
    modifier: Modifier = Modifier,
    state: WebViewState = rememberWebViewState("file:///android_asset/disclaimer.html"),
    uaAcceptable: Boolean = true,
    onUaAcceptable: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val webViewNavigator = rememberWebViewNavigator()

    WebView(
        state = state,
        modifier = modifier,
        navigator = webViewNavigator,
        onCreated = {
            it.setBackgroundColor(android.graphics.Color.TRANSPARENT)
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(it.settings, true)
            }
            it.setOnScrollChangeListener { v, _, _, _, _ ->
                if (!v.canScrollVertically(1)) {
                    onUaAcceptable()
                    it.setOnScrollChangeListener(null)
                }
            }
        },
        client = remember {
            object : TbWebViewClient(context, coroutineScope) {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    launchCustomTab(context, request.url)
                    return true
                }
            }
        },
        factory = { context -> TiebaWebView(context) }
    )

    if (uaAcceptable || state.webView == null) return
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        coroutineScope.launch {
            delay(1000)
            // Make UA acceptable immediately when WebView non-scrollable
            if (!(state.webView as TiebaWebView).isContentVerticalScrollable) {
                onUaAcceptable()
            }
        }
    }
}

@Preview("DualTitleContent")
@Preview("DualTitleContentExpanded", device = Devices.PIXEL_FOLD)
@Composable
private fun DualTitleContentPreview() = TiebaLiteTheme {
    ComposeUiFlags.isMediaQueryIntegrationEnabled = true
    Surface {
        DualTitleContent(
            modifier = Modifier.fillMaxSize(),
            icon = rememberVectorPainter(Icons.Rounded.PsychologyAlt),
            title = R.string.welcome_habit,
            subtitle = R.string.welcome_habit_subtitle,
        ) {
            SegmentedTextPrefsScreen {
                repeat(5) { i ->
                    preference(title = "Item $i", icon = TbIcons.RegularExpression)
                }
            }
        }
    }
}
