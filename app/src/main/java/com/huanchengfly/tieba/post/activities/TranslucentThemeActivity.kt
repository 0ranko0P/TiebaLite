package com.huanchengfly.tieba.post.activities

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.viewModels
import androidx.annotation.ColorInt
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import coil3.compose.rememberAsyncImagePainter
import coil3.compose.rememberConstraintsSizeResolver
import coil3.imageLoader
import coil3.memory.MemoryCache
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.crossfade
import coil3.request.transformations
import com.huanchengfly.tieba.post.LocalWindowAdaptiveInfo
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.activities.TranslucentThemeViewModel.Companion.CROP_FILE_PREFIX
import com.huanchengfly.tieba.post.activities.UCropActivity.Companion.registerUCropResult
import com.huanchengfly.tieba.post.arch.unsafeLazy
import com.huanchengfly.tieba.post.theme.DefaultColors
import com.huanchengfly.tieba.post.theme.DefaultDarkColors
import com.huanchengfly.tieba.post.theme.ExtendedColorScheme
import com.huanchengfly.tieba.post.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.theme.isTranslucent
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.FadedVisibility
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isLooseWindowWidth
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalTopBarScrolled
import com.huanchengfly.tieba.post.ui.miuix.GlassTopBarScrollIcon
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassBackdrop
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.miuix.SquircleShape
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Icon
import com.huanchengfly.tieba.post.ui.widgets.compose.DialogState
import com.huanchengfly.tieba.post.ui.widgets.compose.Scaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.DisplayUtil
import com.huanchengfly.tieba.post.utils.ThemeUtil
import com.huanchengfly.tieba.post.utils.ThemeUtil.setAppearanceLightNavigationBars
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class TranslucentThemeActivity : AppCompatActivity() {

    private val windowInsetsController by unsafeLazy {
        WindowCompat.getInsetsController(window, window.decorView)
    }

    private val vm: TranslucentThemeViewModel by viewModels()

    private var placeHolder: MemoryCache.Key? = null

    private val mediaPickerActivityLauncher = registerForActivityResult(PickVisualMedia()) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            delay(240L) // Wait exit animation of MediaPicker Activity

            val primaryColor = vm.uiState.first().primaryColor
            val uCrop = buildUCropOptions(uri, primaryColor.toArgb())
            ucropActivityLauncher.launch(uCrop)
        }
    }

    // Launch UCropActivity for result (cropped theme wallpaper)
    private val ucropActivityLauncher = registerUCropResult { result ->
        result?.run { // null when RESULT_CANCELED, do nothing
            onSuccess { uri ->
                vm.onNewWallpaperSelected(uri)
            }
            onFailure { e ->
                toastShort(e.message ?: getString(R.string.error_unknown))
            }
        }
    }

    private val coilWallpaperListener: (ImageRequest, SuccessResult) -> Unit = { _, result ->
        placeHolder = result.memoryCacheKey ?: placeHolder
        vm.onWallpaperDecoded(result.image)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val colorSchemeExt = currentThemeNoTrans()
            val savingDialogState = rememberDialogState()

            LaunchedEffect(colorSchemeExt) {
                windowInsetsController.run {
                    val colorScheme = colorSchemeExt.colorScheme
                    windowInsetsController.setAppearanceLightStatusBars(ThemeUtil.isStatusBarFontDark(colorScheme))
                    windowInsetsController.setAppearanceLightNavigationBars(window, colorScheme)
                }
            }

            TiebaLiteTheme(colorSchemeExt = colorSchemeExt) {
                Scaffold(
                    topBar = {
                        TitleCentredToolbar(
                            title = stringResource(id = R.string.activity_translucent),
                            navigationIcon = { BackNavigationIcon(onBackPressed = ::finish) },
                            actions = {
                                val configChanged by vm.configChanged.collectAsStateWithLifecycle()
                                FadedVisibility(visible = configChanged) {
                                    GlassTopBarScrollIcon(
                                        onClick = {
                                            savingDialogState.show()
                                            onSavingTheme()
                                        },
                                        isContentScrolled = LocalTopBarScrolled.current,
                                        backdrop = LocalLiquidGlassBackdrop.current,
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Save,
                                            contentDescription = stringResource(R.string.button_save_profile),
                                            tint = MiuixTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        )
                    },
                ) { paddingValues ->
                    val windowSize = LocalWindowAdaptiveInfo.current.windowSizeClass
                    val state by vm.uiState.collectAsStateWithLifecycle()

                    val wallpaperContent = remember(windowSize) {
                        movableContentOf<Modifier> { modifier ->
                            val sizeResolver = rememberConstraintsSizeResolver()
                            val painter = rememberAsyncImagePainter(
                                model = ImageRequest.Builder(this)
                                    .data(state.wallpaper)
                                    .crossfade(false)
                                    .apply {
                                        state.wallpaperTransformation?.let { transformations(it) }
                                        placeholderMemoryCacheKey(placeHolder)
                                    }
                                    .size(sizeResolver)
                                    .diskCachePolicy(coil3.request.CachePolicy.DISABLED)
                                    .listener(onSuccess = coilWallpaperListener)
                                    .build()
                            )

                            val painterState by painter.state.collectAsStateWithLifecycle()
                            SideBySideWallpaper(
                                modifier = modifier.padding(16.dp),
                                painter = painterState.painter,
                                sizeResolver = sizeResolver,
                                alpha = state.alpha,
                                primary = state.primaryColor,
                                isDarkTheme = state.isDarkTheme,
                            )
                        }
                    }

                    val themeContent = remember {
                        movableContentOf<Modifier, Shape> { modifier, shape ->
                            Surface(
                                modifier = modifier.overScrollVertical().verticalScroll(rememberScrollState()),
                                shape = shape,
                                color = MiuixTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MiuixTheme.colorScheme.onSurfaceContainerHigh,
                            ) {
                                TranslucentThemeContent(
                                    modifier = Modifier.padding(16.dp),
                                    viewModel = vm,
                                    state = state,
                                    onSelectWallpaper = {
                                        mediaPickerActivityLauncher.launch(
                                            PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (windowSize.isLooseWindowWidth()) {
                        Row(modifier = Modifier.padding(paddingValues)) {
                            wallpaperContent(Modifier.weight(1.0f).fillMaxHeight())
                            themeContent(Modifier.weight(1.0f).fillMaxHeight(), RectangleShape)
                        }
                    } else {
                        Column(modifier = Modifier.padding(paddingValues)) {
                            wallpaperContent(Modifier.weight(1.0f).fillMaxWidth())
                            themeContent(
                                Modifier.weight(1.0f).fillMaxWidth(),
                                SquircleShape(BottomSheetDefaults.cornerRadius)
                            )
                        }
                    }
                }

                SavingDialog(dialogState = savingDialogState)
            }
        }
    }

    private fun onSavingTheme() = lifecycleScope.launch {
        vm.saveWallpaper()
            .await()
            .onSuccess {
                setResult(RESULT_OK)
                finish()
            }
            .onFailure { toastShort(it.message ?: getString(R.string.error_unknown)) }
    }

    override fun onStop() {
        super.onStop()
        applicationContext.imageLoader.memoryCache?.clear()
    }

    companion object {

        // Do not use App Theme if it's translucent
        @Composable
        @ReadOnlyComposable
        fun currentThemeNoTrans(dark: Boolean = isSystemInDarkTheme()): ExtendedColorScheme {
            val current by ThemeUtil.colorState
            return if (current.colorScheme.isTranslucent) {
                if (dark) DefaultDarkColors else DefaultColors
            } else {
                current
            }
        }

        @Composable
        private fun SavingDialog(modifier: Modifier = Modifier, dialogState: DialogState) {
            GlassDialog(
                modifier = modifier,
                show = dialogState.show,
                onDismissRequest = { dialogState.show = false },
                backdrop = LocalLiquidGlassPopupBackdrop.current,
                title = stringResource(R.string.theme_dialog_saving),
                summary = stringResource(id = R.string.dialog_content_wait),
                content = {},
            )
        }

        /**
         * @return UCrop to launch [UCropActivity]
         * */
        private fun Context.buildUCropOptions(sourceUri: Uri, @ColorInt accent: Int): UCrop {
            // Save cropped image to cache dir temporary
            val destUri = Uri.fromFile(File(cacheDir, "$CROP_FILE_PREFIX${System.currentTimeMillis()}.webp"))

            // Restrict image to screen aspect ratio
            val screen = DisplayUtil.getScreenPixels(this)
            val aspectRatio = screen.width / screen.height.toFloat()

            return UCrop.of(sourceUri, destUri)
                .withAspectRatio(aspectRatio, 1f)
                .withMaxResultSize(screen.width, screen.height)
                .withOptions(UCrop.Options().apply {
                    setToolbarColor(accent)
                    setLogoColor(accent)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        setCompressionFormat(Bitmap.CompressFormat.WEBP_LOSSY)
                    } else {
                        setCompressionFormat(Bitmap.CompressFormat.WEBP)
                    }
                    setCompressionQuality(99)
                })
        }
    }
}