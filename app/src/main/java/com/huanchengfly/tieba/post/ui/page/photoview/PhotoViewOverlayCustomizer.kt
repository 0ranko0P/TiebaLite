package com.huanchengfly.tieba.post.ui.page.photoview

import android.view.View
import android.view.ViewGroup
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.derivedMediaQuery
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.github.iielse.imageviewer.core.OverlayCustomizer
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.core.designsystem.component.navigationsuite.HeightSizeClasses
import com.huanchengfly.tieba.post.core.designsystem.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.core.ui.component.ActionItem
import com.huanchengfly.tieba.post.core.ui.layout.isWindowWidthExpanded
import com.huanchengfly.tieba.post.core.ui.modifier.onCase
import com.huanchengfly.tieba.post.core.ui.util.ThemeUtil
import com.huanchengfly.tieba.post.core.ui.util.findActivity
import com.huanchengfly.tieba.post.ui.widgets.compose.FilledTonalBackNavigation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.huanchengfly.tieba.post.core.ui.R as CoreUiR

// Icon, Content Description and OnClick Listener
private typealias ButtonAction = Triple<ImageVector, Int, () -> Unit>

private val PhotoViewItem.isEmptyPostText: Boolean
    get() = author.isNullOrEmpty() && text.isNullOrEmpty()

@Stable
class PhotoViewOverlayCustomizer(
    private val uiStateFlow: StateFlow<PhotoViewUiState>,
    private val onEdit: ((PhotoViewItem) -> Unit)?,
    private val onDownload: (PhotoViewItem) -> Unit,
    private val onShare: (PhotoViewItem) -> Unit,
    private val onOpenThread: ((PhotoViewItem) -> Unit)?,
    private val onBackPressed: () -> Unit,
): OverlayCustomizer {

    private lateinit var coroutineScope: CoroutineScope

    private lateinit var windowInsetsController: WindowInsetsControllerCompat

    private var overlayAlphaAni = Animatable(initialValue = 1f)

    private val hideOverLay by computedStateOf { overlayAlphaAni.value == 0f }

    var currentPage: Int by mutableIntStateOf(0)
        private set

    override fun provideView(parent: ViewGroup): View {
        windowInsetsController = parent.context.findActivity()!!.run {
            WindowCompat.getInsetsController(window, window.decorView)
        }
        return ComposeView(parent.context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                coroutineScope = rememberCoroutineScope()
                if (hideOverLay) return@setContent

                TiebaLiteTheme(colorSchemeExt = ThemeUtil.colorState.value) {
                    val state by uiStateFlow.collectAsStateWithLifecycle()
                    val photoItem = state.data.getOrNull(currentPage)
                    val actions = remember(photoItem) { buildButtonActions(photoItem) }
                    val useTopAppBarActions by derivedMediaQuery {
                        windowHeight <= WindowSizeClass.HeightSizeClasses.Medium || actions.size < 3
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = overlayAlphaAni.value },
                    ) {
                        PhotoViewTopAppBar(
                            titleProvider = { "${photoItem?.overallIndex ?: "?"} / ${state.totalAmount}" },
                            onBackPressed = onBackPressed,
                            actions = if (useTopAppBarActions) actions else emptyList(),
                        )

                        if (photoItem != null) {
                            PhotoFlexibleBottomAppBar(
                                modifier = Modifier.align(Alignment.BottomStart),
                                photoItem = photoItem,
                                actions = if (useTopAppBarActions) emptyList() else actions,
                            )
                        }
                    }
                }
            }
        }
    }

    fun onPageSelected(position: Int) {
        currentPage = position
    }

    fun toggleOverlayVisibility() {
        if (overlayAlphaAni.targetValue == 1f) {
            coroutineScope.launch {
                overlayAlphaAni.animateTo(0f)
            }
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
            coroutineScope.launch {
                overlayAlphaAni.animateTo(1f, tween())
            }
        }
    }

    private fun buildButtonActions(item: PhotoViewItem?): List<ButtonAction> {
        return if (item != null) {
            listOfNotNull(
                onEdit?.let {
                    ButtonAction(Icons.Rounded.Edit, R.string.btn_edit, { onEdit(item) })
                },
                ButtonAction(Icons.Rounded.FileDownload, CoreUiR.string.core_ui_btn_download, { onDownload(item) }),
                onOpenThread?.let {
                    ButtonAction(Icons.AutoMirrored.Rounded.OpenInNew, R.string.btn_go_to_floor, { onOpenThread(item) })
                },
                ButtonAction(Icons.Rounded.Share, R.string.title_share_pic, { onShare }),
            )
        } else {
            emptyList()
        }
    }
}

@Composable
private fun PhotoViewTopAppBar(
    titleProvider: () -> String,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier,
    actions: List<ButtonAction> = emptyList(),
) {
    val actionColors = IconButtonDefaults.filledIconButtonColors()
    TopAppBar(
        modifier = modifier
            .onCase(isWindowWidthExpanded()) { padding(horizontal = 16.dp) },
        title = {
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = ButtonDefaults.MinWidth, minHeight = 40.dp, maxHeight = 40.dp)
                    .background(actionColors.containerColor, CircleShape)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = titleProvider(), color = actionColors.contentColor)
            }
        },
        navigationIcon = {
            FilledTonalBackNavigation(onBackPressed = onBackPressed)
        },
        actions = {
            if (actions.isEmpty()) return@TopAppBar

            actions.fastForEach { (icon, titleRes, onClickListener) ->
                ActionItem(
                    icon = icon,
                    contentDescription = stringResource(titleRes),
                    colors = actionColors,
                    onClick = onClickListener,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
    )
}

@Composable
private fun PhotoPostText(item: PhotoViewItem?, modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier.fillMaxWidth() then modifier
    ) {
        if (item?.isEmptyPostText == false) {
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (!item?.author.isNullOrEmpty()) {
            Text(
                text = "By ${item.author}",
                overflow = TextOverflow.MiddleEllipsis,
                maxLines = 1,
                style = MaterialTheme.typography.labelLarge,
            )
        }

        if (!item?.text.isNullOrEmpty()) {
            Text(
                text = item.text,
                modifier = Modifier.padding(top = 8.dp),
                overflow = TextOverflow.Ellipsis,
                maxLines = 3,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun PhotoFlexibleBottomAppBar(
    photoItem: PhotoViewItem,
    modifier: Modifier = Modifier,
    actions: List<ButtonAction> = emptyList(),
) {
    if (actions.isEmpty() && photoItem.isEmptyPostText) return

    val containerColor = BottomAppBarDefaults.containerColor
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                .padding(BottomAppBarDefaults.FlexibleContentPadding),
        ) {
            PhotoPostText(modifier = Modifier.animateContentSize(), item = photoItem)

            if (actions.isNotEmpty()) {
                FlexibleBottomAppBar(
                    modifier = modifier,
                    horizontalArrangement = BottomAppBarDefaults.FlexibleHorizontalArrangement,
                    containerColor = Color.Unspecified,
                    contentColor = MaterialTheme.colorScheme.contentColorFor(containerColor),
                    contentPadding = PaddingValues.Zero,
                    windowInsets = WindowInsets(),
                ) {
                    val actionColors = IconButtonDefaults.iconButtonColors()
                    actions.fastForEach { (icon, titleRes, onClickListener) ->
                        ActionItem(
                            icon = icon,
                            contentDescription = stringResource(titleRes),
                            colors = actionColors,
                            onClick = onClickListener,
                        )
                    }
                }
            }
        }
    }
}
