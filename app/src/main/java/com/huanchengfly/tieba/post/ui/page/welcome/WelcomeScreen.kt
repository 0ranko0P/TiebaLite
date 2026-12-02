package com.huanchengfly.tieba.post.ui.page.welcome

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import android.webkit.WebResourceRequest
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.huanchengfly.tieba.post.repository.user.Settings
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.models.settings.HabitSettings
import com.huanchengfly.tieba.post.ui.models.settings.UISettings
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.settings.collectSeeLzPreference
import com.huanchengfly.tieba.post.ui.page.settings.darkImagePreference
import com.huanchengfly.tieba.post.ui.page.settings.darkThemeModePreference
import com.huanchengfly.tieba.post.ui.page.settings.forumSortPreference
import com.huanchengfly.tieba.post.ui.page.settings.hideReplyPreference
import com.huanchengfly.tieba.post.ui.page.settings.imageLoadPreference
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.WebView
import com.huanchengfly.tieba.post.ui.widgets.compose.WebViewState
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPrefsScreen
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberWebViewNavigator
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberWebViewState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.absoluteValue
import com.huanchengfly.tieba.post.ui.common.AppNavigator

private fun PagerState.nextPage(scope: CoroutineScope) {
    scope.launch {
        animateScrollToPage(currentPage + 1, animationSpec = tween(durationMillis = 420))
    }
}

@Composable
fun WelcomeScreen(navigator: AppNavigator, viewModel: WelcomeViewModel = hiltViewModel()) {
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
        // The setup flow replaces the whole stack: land on the start destination (or the login
        // modal on top of it) instead of leaving the wizard behind in history.
        navigator.popToRoot()
        if (login) navigator.navigate(Destination.Login)
        viewModel.onSetupFinished()
    }

    val proceedBtnEnabled by remember {
        derivedStateOf {
            when (pages[pagerState.currentPage]) {
                R.string.welcome_intro -> true
                R.string.title_disclaimer -> state.uaAccepted
                else -> state.essentialGranted
            }
        }
    }

    val backBtnEnabled by remember {
        derivedStateOf { !pagerState.isFirstPage }
    }

    val onProceedClicked: () -> Unit = {
        if (pagerState.isLastPage) {
            finishSetup(login = false)
        } else {
            pagerState.nextPage(scope)
        }
    }

    val onBackClicked: () -> Unit = {
        scope.launch {
            pagerState.animateScrollToPage(
                pagerState.currentPage - 1,
                animationSpec = tween(durationMillis = 420),
            )
        }
    }
    val onLoginClicked: () -> Unit = { finishSetup(login = true) }

    Box(modifier = Modifier.fillMaxSize()) {
        WelcomeBackdrop(page = pagerState.currentPage)
        MyScaffold(
            backgroundColor = Color.Transparent,
            // The disclaimer contains a hardware WebView; do not record it into a glass layer.
            captureGlassBackdrop = false,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                BottomBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 12.dp, bottom = 18.dp),
                    onBack = onBackClicked.takeIf { backBtnEnabled },
                    onLogin = onLoginClicked.takeIf { pagerState.isLastPage },
                    onProceed = onProceedClicked.takeIf { proceedBtnEnabled },
                )
            },
        ) { contentPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                SetupHeader(
                    page = pagerState.currentPage,
                    pageCount = pages.size,
                    permissionSubtitle = when {
                        state.essentialGranted && state.permissionOptional.isNullOrEmpty() ->
                            R.string.welcome_permission_done
                        state.essentialGranted -> R.string.welcome_permission_essential
                        else -> R.string.welcome_permission_subtitle
                    },
                )
                Box(modifier = Modifier.weight(1f)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        beyondViewportPageCount = 1,
                        userScrollEnabled = false,
                        overscrollEffect = null,
                    ) { i ->
                        val pageOffset = (
                                pagerState.currentPage - i + pagerState.currentPageOffsetFraction
                                ).absoluteValue.coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = 1f - pageOffset * 0.22f
                                    val pageScale = 1f - pageOffset * 0.035f
                                    scaleX = pageScale
                                    scaleY = pageScale
                                },
                        ) {
                            when (pages[i]) {
                                R.string.welcome_intro -> Unit

                                R.string.title_disclaimer -> UaPage(
                                    accepted = state.uaAccepted,
                                    onAcceptChanged = viewModel::onUaAcceptStateChanged,
                                )

                                R.string.welcome_permission -> PermissionPage(
                                    settings = settingsRepo.privacySettings,
                                    uiState = state,
                                ) { permission, granted ->
                                    viewModel.onPermissionResult(permission = permission)
                                    if (!granted) context.toastShort(R.string.tip_no_permission)
                                }

                                R.string.welcome_habit -> HabitPage(
                                    habitSettings = settingsRepo.habitSettings,
                                )

                                R.string.title_settings_custom -> CustomPage(
                                    uiSettings = settingsRepo.uiSettings,
                                )

                                R.string.welcome_completed -> Unit
                            }
                        }
                    }
                }
            }
        }
    }

    BackHandler(enabled = backBtnEnabled, onBack = onBackClicked)
}

@Composable
private fun WelcomeBackdrop(page: Int) {
    val dark = TiebaLiteTheme.extendedColorScheme.darkTheme
    val accent by animateColorAsState(
        targetValue = when (page) {
            0 -> Color(0xFF8B7CF6)
            1 -> Color(0xFF5B8DEF)
            2 -> Color(0xFF56B4C5)
            3 -> Color(0xFFE59B72)
            4 -> Color(0xFFD889C5)
            else -> Color(0xFF65BEA0)
        },
        animationSpec = tween(durationMillis = 700),
        label = "welcomeAccent",
    )
    val baseColors = if (dark) {
        listOf(Color(0xFF090B14), Color(0xFF111426), Color(0xFF080A11))
    } else {
        listOf(Color(0xFFF5F6FD), Color(0xFFEDF0FC), Color(0xFFF8F9FD))
    }
    val primary = MiuixTheme.colorScheme.primary
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(brush = Brush.verticalGradient(baseColors))
        val topCenter = Offset(size.width * 0.84f, size.height * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = if (dark) 0.34f else 0.30f),
                    Color.Transparent,
                ),
                center = topCenter,
                radius = size.width * 0.95f,
            ),
            center = topCenter,
            radius = size.width * 0.95f,
        )
        val bottomCenter = Offset(size.width * 0.04f, size.height * 0.78f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = if (dark) 0.16f else 0.12f),
                    Color.Transparent,
                ),
                center = bottomCenter,
                radius = size.width * 0.90f,
            ),
            center = bottomCenter,
            radius = size.width * 0.90f,
        )
    }
}

@Composable
private fun BottomBar(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)?,
    onLogin: (() -> Unit)?,
    onProceed: (() -> Unit)?,
) {
    val none: () -> Unit = {}
    Column(
        modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (onLogin != null) {
            PrimaryButton(
                text = stringResource(R.string.button_login),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                onClick = onLogin,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuietButton(
                    text = stringResource(R.string.button_previous),
                    onClick = onBack ?: none,
                )
                QuietButton(
                    text = stringResource(R.string.button_no_login),
                    onClick = onProceed ?: none,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedVisibility(
                    visible = onBack != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    QuietButton(
                        text = stringResource(R.string.button_previous),
                        modifier = Modifier.widthIn(min = 92.dp),
                        onClick = onBack ?: none,
                    )
                }
                if (onBack != null) Spacer(modifier = Modifier.width(12.dp))
                PrimaryButton(
                    text = stringResource(
                        if (onBack == null) R.string.welcome_start else R.string.button_next
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    enabled = onProceed != null,
                    onClick = onProceed ?: none,
                )
            }
        }
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) = Button(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    colors = ButtonDefaults.buttonColorsPrimary(),
) {
    Text(
        text = text,
        color = MiuixTheme.colorScheme.onPrimary,
        style = MiuixTheme.textStyles.button,
    )
}

@Composable
private fun QuietButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) = TextButton(
    text = text,
    onClick = onClick,
    modifier = modifier,
    colors = ButtonDefaults.textButtonColors(
        color = Color.Transparent,
        disabledColor = Color.Transparent,
        textColor = MiuixTheme.colorScheme.primary,
    ),
)

private data class SetupHeaderUi(
    val title: Int,
    val subtitle: Int,
)

private fun setupHeaderUi(page: Int, permissionSubtitle: Int): SetupHeaderUi = when (page) {
    0 -> SetupHeaderUi(R.string.welcome_intro, R.string.welcome_intro_subtitle)
    1 -> SetupHeaderUi(R.string.title_disclaimer, R.string.welcome_disclaimer_subtitle)
    2 -> SetupHeaderUi(R.string.welcome_permission, permissionSubtitle)
    3 -> SetupHeaderUi(R.string.welcome_habit, R.string.welcome_habit_subtitle)
    4 -> SetupHeaderUi(R.string.title_settings_custom, R.string.welcome_custom_subtitle)
    else -> SetupHeaderUi(R.string.welcome_completed, R.string.welcome_completed_subtitle)
}

private fun setupGlyph(page: Int): Pair<ImageVector, ImageVector?> = when (page) {
    0 -> AppIcons.Rocket to null
    1 -> AppIcons.Document to null
    2 -> AppIcons.LockOutline to AppIcons.UnlockFill
    3 -> AppIcons.SettingsOutline to AppIcons.SettingsFill
    4 -> AppIcons.Theme to null
    else -> AppIcons.Smile to null
}

/**
 * Shared HyperOS-style step header: a single glyph slot that morphs between
 * steps above a crossfading title. Content pages carry only their cards,
 * which anchor to the bottom of the page just above the action bar.
 */
@Composable
private fun SetupHeader(page: Int, pageCount: Int, permissionSubtitle: Int) {
    val spacious = page == 0 || page == pageCount - 1
    // Keep the hero at the same visual anchor after removing the page counter
    // and progress chrome; only the system status-bar inset is applied above it.
    val topSpacing by animateDpAsState(
        targetValue = if (spacious) 116.dp else 72.dp,
        animationSpec = tween(durationMillis = 400),
        label = "headerTopSpacing",
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(topSpacing))
        SetupHero(size = 96.dp, page = page)
        Spacer(modifier = Modifier.height(22.dp))
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)).togetherWith(fadeOut(animationSpec = tween(200)))
            },
            label = "headerTitle",
        ) { p ->
            Text(
                text = stringResource(setupHeaderUi(p, permissionSubtitle).title),
                color = MiuixTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                style = MiuixTheme.textStyles.title1.copy(
                    fontSize = 30.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)).togetherWith(fadeOut(animationSpec = tween(200)))
            },
            label = "headerSubtitle",
        ) { p ->
            Text(
                text = stringResource(setupHeaderUi(p, permissionSubtitle).subtitle),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                textAlign = TextAlign.Center,
                style = MiuixTheme.textStyles.body1,
            )
        }
    }
}

@Composable
private fun SetupHero(size: Dp, page: Int) {
    val primary = MiuixTheme.colorScheme.primary
    // A short blur pulse accompanies the glyph crossfade: soften the outgoing
    // shape, then resolve the incoming glyph cleanly without moving its slot.
    val blurRadius = remember { Animatable(0f) }
    LaunchedEffect(page) {
        blurRadius.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 420
                10f at 140
                0f at 420
            },
        )
    }
    Box(
        modifier = Modifier
            .size(size)
            .blur(blurRadius.value.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Standalone HyperOS-style glyph: no circular badge or surrounding ring.
        // The icon transforms smoothly and settles into its fill variant on arrival.
        Box(
            modifier = Modifier.size(size * 0.58f),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = page,
                modifier = Modifier.matchParentSize(),
                transitionSpec = {
                    (
                            fadeIn(animationSpec = tween(300)) +
                                    scaleIn(
                                        initialScale = 0.72f,
                                        animationSpec = tween(360, easing = FastOutSlowInEasing),
                                    )
                            ).togetherWith(
                        fadeOut(animationSpec = tween(200)) +
                                scaleOut(targetScale = 0.72f, animationSpec = tween(240))
                    )
                },
                label = "heroGlyph",
            ) { p ->
                val (glyph, glyphFill) = setupGlyph(p)
                val fillAlpha by animateFloatAsState(
                    targetValue = if (p == page) 1f else 0f,
                    animationSpec = tween(durationMillis = 450),
                    label = "heroGlyphFill",
                )
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = glyph,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = if (glyphFill == null) {
                                    1f
                                } else {
                                    (1f - fillAlpha).coerceIn(0f, 1f)
                                }
                            },
                        tint = primary,
                    )
                    if (glyphFill != null) {
                        Icon(
                            imageVector = glyphFill,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = fillAlpha.coerceIn(0f, 1f) },
                            tint = primary,
                        )
                    }
                }
            }
        }
    }
}

/** About-page glass tint, scoped to the welcome flow only. */
@Composable
internal fun welcomePreferenceContainerColor(): Color {
    val isDark = TiebaLiteTheme.extendedColorScheme.darkTheme
    return MiuixTheme.colorScheme.surfaceContainer.copy(alpha = if (isDark) 0.55f else 0.42f)
}

@Composable
internal fun welcomePreferenceBorderColor(): Color {
    val isDark = TiebaLiteTheme.extendedColorScheme.darkTheme
    return Color.White.copy(alpha = if (isDark) 0.14f else 0.5f)
}

@Composable
private fun Modifier.welcomeGlassCard(): Modifier {
    val shape = RoundedCornerShape(28.dp)
    val isDark = TiebaLiteTheme.extendedColorScheme.darkTheme
    return clip(shape)
        .background(welcomePreferenceContainerColor())
        .border(
            width = 1.dp,
            color = Color.White.copy(alpha = if (isDark) 0.14f else 0.5f),
            shape = shape,
        )
}

@Composable
private fun UaPage(
    modifier: Modifier = Modifier,
    accepted: Boolean,
    onAcceptChanged: (Boolean) -> Unit,
) {
    var uaAcceptable by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .welcomeGlassCard()
                .padding(horizontal = 16.dp),
        ) {
            UaWebView(
                modifier = Modifier.fillMaxSize(),
                uaAcceptable = uaAcceptable,
            ) {
                uaAcceptable = true
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .welcomeGlassCard()
                .toggleable(
                    value = accepted,
                    enabled = uaAcceptable,
                    role = Role.Checkbox,
                    onValueChange = onAcceptChanged,
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.btn_disclaimer_accept),
                color = if (uaAcceptable) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.onBackgroundVariant
                },
                style = MiuixTheme.textStyles.body1,
                textDecoration = TextDecoration.LineThrough.takeUnless { uaAcceptable },
            )
            Spacer(modifier = Modifier.width(12.dp))
            Checkbox(
                state = ToggleableState(accepted),
                onClick = null,
                enabled = uaAcceptable,
            )
        }
    }
}

@Composable
private fun HabitPage(
    modifier: Modifier = Modifier,
    habitSettings: Settings<HabitSettings>,
) {
    // HyperOS setup geometry: the header sits at the top, option cards anchor
    // to the bottom just above the action bar.
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        SegmentedPrefsScreen(
            modifier = Modifier.fillMaxWidth(),
            settings = habitSettings,
            initialValue = HabitSettings(),
            contentPadding = PaddingValues(bottom = 8.dp),
            containerColor = welcomePreferenceContainerColor(),
            containerBorderColor = welcomePreferenceBorderColor(),
            // 选项文案在小屏 / 大字体下会换行溢出，禁滚动会把最后几项裁掉且点不到。
            scrollEnabled = true,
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
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        SegmentedPrefsScreen(
            modifier = Modifier.fillMaxWidth(),
            settings = uiSettings,
            initialValue = UISettings(),
            contentPadding = PaddingValues(bottom = 8.dp),
            containerColor = welcomePreferenceContainerColor(),
            containerBorderColor = welcomePreferenceBorderColor(),
            // 深浅色预览卡 + 跟随系统开关让内容可能超出一屏；关掉滚动会把下方选项裁掉且点不到。
            scrollEnabled = true,
        ) {
            darkThemeModePreference(uiSettings)
            darkImagePreference()
            toggleablePreference(
                property = UISettings::bottomNavFloating,
                title = R.string.settings_nav_floating,
            )
        }
    }
}

@Composable
fun UaWebView(
    modifier: Modifier = Modifier,
    state: WebViewState = rememberWebViewState("file:///android_asset/disclaimer.html"),
    uaAcceptable: Boolean = true,
    onUaAcceptable: () -> Unit = {},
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
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest,
                ): Boolean {
                    launchCustomTab(context, request.url)
                    return true
                }
            }
        },
        factory = { context -> TiebaWebView(context) },
    )

    if (uaAcceptable || state.webView == null) return
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        coroutineScope.launch {
            delay(1000)
            if (!(state.webView as TiebaWebView).isContentVerticalScrollable) {
                onUaAcceptable()
            }
        }
    }
}
