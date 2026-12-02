package com.huanchengfly.tieba.post.ui.common

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.view.View
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.toIntSize
import com.huanchengfly.tieba.post.ui.page.Destination
import com.huanchengfly.tieba.post.ui.page.thread.SharedViewKitBridge
import com.huanchengfly.tieba.post.ui.page.thread.ThreadActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val TAG = "SharedViewKitLaunch"

/**
 * 当前组合是否在 Kit 承载窗口（[ThreadActivity]）里。
 *
 * Kit 的一镜到底会话只覆盖「列表窗口 → 帖子窗口」这一次打开；帖子窗口内部的
 * 二级跳转仍走 Compose 转场。[sharedThreadCard][Modifier.sharedThreadCard]
 * 读它来决定登记 Kit 捕获还是挂共享元素。
 */
val LocalThreadKitWindow = staticCompositionLocalOf { false }

/**
 * 一张卡片的 Kit 源数据：显示列表层（点击时栅格化为 Bitmap）+ 窗口坐标 + 根 View。
 *
 * Kit 的 View 源重载拿不到 Compose 节点，走 Bitmap 源重载
 * （`makeViewAnimationOptions(Bitmap, Rect, float, Bundle, listener)`）。
 */
private class SharedViewCardCapture(
    val layer: GraphicsLayer,
    val root: View,
    var boundsInWindow: Rect,
)

/** 捕获槽按 threadId 登记；卡片离开组合时由 [DisposableEffect] 移除，容量天然受可见卡片数约束。 */
private val kitCaptures = mutableMapOf<Long, SharedViewCardCapture>()

/** Kit 是否可用且该帖子的卡片捕获已登记（同步判断，供点击分流用）。 */
internal fun canLaunchWithKit(threadId: Long): Boolean =
    SharedViewKitBridge.isSupported && kitCaptures.containsKey(threadId)

/**
 * Kit 模式的帖子卡片修饰符：把卡片内容录进显示列表层，并持续同步窗口坐标。
 *
 * 只在「Kit 可用 && 主窗口 && 非分栏」时由 [Modifier.sharedThreadCard] 分支挂上，
 * 其余场景零开销（不录制、不占位）。
 */
internal fun Modifier.kitThreadCard(threadId: Long): Modifier = composed {
    val captureLayer = rememberGraphicsLayer()
    val rootView = LocalView.current

    DisposableEffect(threadId) {
        onDispose { kitCaptures.remove(threadId) }
    }

    this
        .drawWithCache {
            onDrawWithContent {
                // 与 GlassSearchOverlay 同款录制形态：录制显示列表（廉价），
                // 像素只在点击时通过 toImageBitmap() 栅格化（挂起，需协程）。
                captureLayer.record(density = this, size = size.toIntSize()) {
                    this@onDrawWithContent.drawContent()
                }
                drawLayer(captureLayer)
            }
        }
        .onGloballyPositioned { coordinates ->
            val bounds = coordinates.boundsInWindow()
            kitCaptures[threadId] = SharedViewCardCapture(
                layer = captureLayer,
                root = rootView,
                boundsInWindow = Rect(
                    bounds.left.toInt(),
                    bounds.top.toInt(),
                    bounds.right.toInt(),
                    bounds.bottom.toInt(),
                ),
            )
        }
}

/**
 * 主窗口的帖子入口尝试 Kit 一镜到底启动（挂起：Bitmap 栅格化需与渲染线程同步）。
 *
 * 在 [com.huanchengfly.tieba.post.ui.page.LocalThreadOpener] 的协程里调用：返回 true 表示
 * 已用 Kit 启动 [ThreadActivity]，本次不再走导航栈；false（无捕获/构造失败）时
 * 调用方回退原路径。栅格化完成后回主线程执行 startActivity。
 */
internal suspend fun tryLaunchWithKit(activity: Activity, route: Destination.Thread): Boolean {
    if (!SharedViewKitBridge.isSupported) return false
    val capture = kitCaptures[route.threadId] ?: return false
    return runCatching {
        val bitmap: Bitmap = capture.layer.toImageBitmap().asAndroidBitmap()
        withContext(Dispatchers.Main.immediate) {
            // Kit bounds 默认按屏幕坐标消费：窗口坐标 +（根 View 的屏幕/窗口偏移差）换算。
            val windowPos = IntArray(2)
            val screenPos = IntArray(2)
            capture.root.getLocationInWindow(windowPos)
            capture.root.getLocationOnScreen(screenPos)
            val dx = screenPos[0] - windowPos[0]
            val dy = screenPos[1] - windowPos[1]
            val b = capture.boundsInWindow
            val bounds = Rect(b.left + dx, b.top + dy, b.right + dx, b.bottom + dy)
            // Kit 圆角按 px 消费（卡片 ListItemCard = Sizes.CornerRadius = 16dp）：
            // 传 dp 值会被当 px 消费，导致 OPEN/CLOSE 圆角跳闪。
            val radiusPx = 16f * activity.resources.displayMetrics.density
            val options = SharedViewKitBridge.makeBitmapOptions(bitmap, bounds, radiusPx)
                ?: return@withContext false
            activity.startActivity(
                Intent(activity, ThreadActivity::class.java).apply {
                    putExtra(ThreadActivity.EXTRA_ROUTE, Json.encodeToString(route))
                    putExtra(ThreadActivity.EXTRA_OPENED_BY_KIT, true)
                },
                options.toBundle(),
            )
            true
        }
    }.onFailure {
        android.util.Log.w(TAG, "kit launch failed, falling back: ${it.message}")
        false
    }.getOrDefault(false)
}
