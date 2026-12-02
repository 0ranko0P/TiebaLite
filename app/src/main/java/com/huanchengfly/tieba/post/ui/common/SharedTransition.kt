package com.huanchengfly.tieba.post.ui.common

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.OverlayClip
import androidx.compose.animation.SharedTransitionScope.PlaceholderSize
import androidx.compose.animation.SharedTransitionScope.ResizeMode
import androidx.compose.animation.SharedTransitionScope.ResizeMode.Companion.scaleToBounds
import androidx.compose.animation.SharedTransitionScope.SharedContentState
import androidx.compose.animation.core.AnimationConstants
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.huanchengfly.tieba.post.ui.page.thread.SharedViewKitBridge
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource
import com.huanchengfly.tieba.post.ui.models.ThreadItem
import com.huanchengfly.tieba.post.ui.page.Destination
import androidx.compose.ui.unit.dp

val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * 宽屏分栏时列表和帖子同时可见，两边会以相同 key 同时持有共享元素（帖子卡、用户头像等），
 * 互相抢。分栏子树里把这个开关关掉，这些 modifier 直接退回普通布局。
 */
val LocalSharedElementsEnabled = staticCompositionLocalOf { true }

/**
 * Binds a feed card to its thread page for Miuix's Expansion transition.
 *
 * The route value must equal the one the click handler pushes (Destination.Thread is a data class,
 * so every field participates in equality); [ThreadItem.simpleForum] carries the forum id those
 * click routes use. `containerColor` stays unspecified so Expansion falls back to the host's
 * `NavDisplayEffects.backdropColor` — the same surface the destination paints.
 */
fun Modifier.threadExpansionSource(
    thread: ThreadItem,
    cornerRadius: Dp = 16.dp,
    scrollToReply: Boolean = false,
): Modifier = threadExpansionSource(
    route = Destination.Thread(
        threadId = thread.id,
        forumId = thread.simpleForum.first,
        scrollToReply = scrollToReply,
    ),
    cornerRadius = cornerRadius,
    sourceKey = if (scrollToReply) "thread-reply-${thread.id}" else "thread-${thread.id}",
)

/**
 * Bind a card to the exact route its click handler pushes, including its page-specific options.
 * A feed card can register the plain and reply destinations together; the pressed source wins.
 */
fun Modifier.threadExpansionSource(
    route: Destination.Thread,
    cornerRadius: Dp = 16.dp,
    sourceKey: String = if (route.scrollToReply) "thread-reply-${route.threadId}" else "thread-${route.threadId}",
): Modifier = composed {
    navTransitionSource(
        route = route,
        cornerRadius = cornerRadius,
        sourceKey = sourceKey,
    )
}

fun Modifier.localSharedElements(
    key: Any,
    boundsTransform: BoundsTransform = DefaultBoundsTransform,
    placeHolderSize: PlaceholderSize = PlaceholderSize.ContentSize,
    renderInOverlayDuringTransition: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: OverlayClip = ParentClip
): Modifier = composed {
    if (!LocalSharedElementsEnabled.current) return@composed Modifier
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current ?: return@composed Modifier
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: return@composed Modifier

    with(sharedTransitionScope) {
        Modifier.sharedElement(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = animatedVisibilityScope,
            boundsTransform = boundsTransform,
            placeholderSize = placeHolderSize,
            renderInOverlayDuringTransition = renderInOverlayDuringTransition,
            zIndexInOverlay = zIndexInOverlay,
            clipInOverlayDuringTransition = clipInOverlayDuringTransition
        )
    }
}

fun Modifier.localSharedBounds(
    key: Any,
    enter: EnterTransition = fadeIn(),
    exit: ExitTransition = fadeOut(),
    boundsTransform: BoundsTransform = DefaultBoundsTransform,
    resizeMode: ResizeMode = scaleToBounds(ContentScale.FillWidth, Center),
    placeHolderSize: PlaceholderSize = PlaceholderSize.ContentSize,
    renderInOverlayDuringTransition: Boolean = true,
    zIndexInOverlay: Float = 0f,
    clipInOverlayDuringTransition: OverlayClip = ParentClip
): Modifier = composed {
    if (!LocalSharedElementsEnabled.current) return@composed Modifier
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current ?: return@composed Modifier
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: return@composed Modifier

    with(sharedTransitionScope) {
        Modifier.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = animatedVisibilityScope,
            enter = enter,
            exit = exit,
            boundsTransform = boundsTransform,
            resizeMode = resizeMode,
            placeholderSize = placeHolderSize,
            renderInOverlayDuringTransition = renderInOverlayDuringTransition,
            zIndexInOverlay = zIndexInOverlay,
            clipInOverlayDuringTransition = clipInOverlayDuringTransition
        )
    }
}

fun Modifier.animateEnterExit(
    zIndexInOverlay: Float = 1f,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    sharedTransitionScope: SharedTransitionScope?,
    enter: EnterTransition = defaultVerticalEnterTransition(),
    exit: ExitTransition = defaultVerticalExitTransition(),
): Modifier {
    return with(sharedTransitionScope ?: return this) {
        with(animatedVisibilityScope ?: return this@animateEnterExit) {
            this@animateEnterExit
                .renderInSharedTransitionScopeOverlay(zIndexInOverlay)
                .animateEnterExit(enter, exit)
        }
    }
}

fun defaultVerticalEnterTransition(topToBottom: Boolean = true): EnterTransition {
    return fadeIn(
        animationSpec = tween(durationMillis = AnimationConstants.DefaultDurationMillis / 2),
        initialAlpha = 0f
    ) + slideInVertically(
        initialOffsetY = { if (topToBottom) -it else it }
    )
}

fun defaultVerticalExitTransition(topToBottom: Boolean = true): ExitTransition {
    return fadeOut(
        animationSpec = tween(durationMillis = AnimationConstants.DefaultDurationMillis / 2),
        targetAlpha = 0f
    ) + slideOutVertically(
        targetOffsetY = { if (topToBottom) -it else it }
    )
}

private val ParentClip: OverlayClip =
    object : OverlayClip {
        override fun getClipPath(
            sharedContentState: SharedContentState,
            bounds: Rect,
            layoutDirection: LayoutDirection,
            density: Density
        ): Path? {
            return sharedContentState.parentSharedContentState?.clipPathInOverlay
        }
    }

val DefaultBoundsTransform = BoundsTransform { _, _ -> spring(
    stiffness = Spring.StiffnessMediumLow,
    visibilityThreshold = Rect.VisibilityThreshold
) }

val DefaultTextBoundsTransform = BoundsTransform { _, _ -> spring(
    stiffness = Spring.StiffnessLow,
    visibilityThreshold = Rect.VisibilityThreshold
) }