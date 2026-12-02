package com.huanchengfly.tieba.post.ui.page.login

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.ui.common.theme.compose.clickableNoIndication
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowWidthCompact
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberGestureAwareInsets
import androidx.compose.ui.res.stringResource
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.components.TbWebViewClient
import com.huanchengfly.tieba.post.components.TiebaWebView
import com.huanchengfly.tieba.post.ui.page.webview.WebviewTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.ClickMenu
import com.huanchengfly.tieba.post.ui.widgets.compose.MoreMenuItem
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.StrongBox
import com.huanchengfly.tieba.post.ui.widgets.compose.WebView
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSaveableWebViewState
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberSnackbarHostState
import com.huanchengfly.tieba.post.ui.widgets.compose.SwipeToDismissSnackbarHost
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberWebViewNavigator
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.huanchengfly.tieba.post.utils.AccountUtil.Companion.parseCookie
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LOGIN_URL =
    "https://wappass.baidu.com/passport?login&u=https%3A%2F%2Ftieba.baidu.com%2Findex%2Ftbwise%2Fmine"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginPage(
    navigator: AppNavigator,
    viewModel: LoginViewModel = hiltViewModel(),
    paneMode: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val webViewState = rememberSaveableWebViewState()
    val webViewNavigator = rememberWebViewNavigator()
    val snackbarHostState = rememberSnackbarHostState()

    viewModel.uiEvent.collectUiEventWithLifecycle {
        snackbarHostState.newestSnackbarData()?.dismiss()
        when (it) {
            is LoginUiEvent.Start -> coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = context.getString(R.string.text_please_wait),
                    duration = SnackbarDuration.Indefinite
                )
            }

            is LoginUiEvent.Success -> {
                snackbarHostState.showSnackbar(context.getString(R.string.text_login_success))
                delay(300)
                onBack()
            }

            is LoginUiEvent.Error -> {
                val message = context.getString(R.string.text_login_failed, it.msg)
                snackbarHostState.showSnackbar(message)
                webViewNavigator.loadUrl(LOGIN_URL)
            }
        }
    }

    MyScaffold(
        captureGlassBackdrop = false,
        topBar = {
            WebviewTopAppBar(state = webViewState, onBack = onBack) {
                ClickMenu(
                    menuContent = {
                        TextMenuItem(text = R.string.title_refresh, onClick = webViewNavigator::reload)
                    },
                    content = MoreMenuItem,
                )
            }
        },
        snackbarHostState = snackbarHostState,
        snackbarHost = { SwipeToDismissSnackbarHost(snackbarHostState) },
        // In a modal the card sits below the status bar, so window insets would add a dead gap.
        contentWindowInsets = if (paneMode) WindowInsets(0, 0, 0, 0) else rememberGestureAwareInsets(),
    ) { paddingValues ->
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        StateScreen(
            isLoading = uiState.isLoadingZid,
            error = uiState.error,
            onReload = viewModel::fetchZid,
            screenPadding = paddingValues
        ) {
            WebView(
                state = webViewState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                navigator = webViewNavigator,
                onCreated = {
                    it.settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false
                    }
                },
                onDispose = TiebaWebView::dispose,
                client = remember(navigator) {
                    LoginWebViewClient(context, coroutineScope, onLoggIn = viewModel::onLogin)
                },
            )
        }

        StrongBox {
            if (uiState.zid != null) {
                LaunchedEffect(Unit) {
                    webViewNavigator.loadUrl(LOGIN_URL)
                }
            }
        }
    }

    BackHandler(onBack = onBack) // Navigate to main page on setup
}

/**
 * Modal host for [LoginPage] (ITGSA 2.2.5.4): a full-screen task on compact windows, a centred
 * card on medium/expanded ones so the page the user came from stays visible behind it.
 */
@Composable
fun LoginDialog(navigator: AppNavigator, onBack: () -> Unit) {
    val isCompact = isWindowWidthCompact()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (!isCompact) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickableNoIndication(onClick = onBack)
            )
        }
        Surface(
            modifier = if (isCompact) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxWidth(0.6f)
                    .widthIn(max = 640.dp)
                    .fillMaxHeight(0.9f)
            },
            shape = if (isCompact) RectangleShape else SquircleShape(GlassDefaults.CornerRadius),
            color = MiuixTheme.colorScheme.surface,
        ) {
            LoginPage(
                navigator = navigator,
                paneMode = !isCompact,
                onBack = onBack,
            )
        }
    }
}

private class LoginWebViewClient(
    context: Context,
    coroutineScope: CoroutineScope,
    private val onLoggIn: (bduss: String, sToken: String, baiduId: String?, cookie: String) -> Unit
) : TbWebViewClient(context, coroutineScope, onNavigate = null) {

    override fun injectCookies(url: String) {}

    override fun onPageFinished(view: WebView, url: String?) {
        super.onPageFinished(view, url)
        if (url == null) {
            return
        }

        val cookieStr = CookieManager.getInstance().getCookie(url) ?: return
        val cookies = parseCookie(cookieStr).mapKeys { it.key.uppercase() }
        val bduss = cookies["BDUSS"]
        val sToken = cookies["STOKEN"]
        val baiduId = cookies["BAIDUID"]
        if (url.startsWith("https://tieba.baidu.com/index/tbwise/") || url.startsWith("https://tiebac.baidu.com/index/tbwise/")) {
            if (bduss != null && sToken != null) {
                onLoggIn(bduss, sToken, baiduId, cookieStr)
            }
        }
    }
}