package com.huanchengfly.tieba.post.ui.page.photoview.window

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.os.Build
import android.view.Window
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import java.util.WeakHashMap

/**
 * 全色域 / HDR 窗口（移植自 Oolong 的 FullColorWindow）。
 *
 * 只在「看图」与「编辑」这两处把窗口切到全色域：一张广色域的图在支持广色域的屏幕上，
 * 能显示到 sRGB 之外的颜色；Android 14 起，[hdr] 为真时窗口进入 HDR 模式，高于白的亮度
 * 才算真的亮起来。
 *
 * 为什么不全局打开：广色域窗口更费内存和电，而应用其它部分都是 sRGB；HDR 模式还会把整块
 * 屏幕的亮度抬上去，所以必须「有 HDR 图在显示」时才进。
 * */
@Composable
fun FullColorWindow(hdr: Boolean = false) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val view = LocalView.current
    val ask = remember { Ask(hdr) }
    val window = remember(view) { view.context.findActivity()?.window } ?: return
    val wideGamut = view.display?.isWideColorGamut == true
    DisposableEffect(window) {
        val asks = asking.getOrPut(window) { mutableListOf() }
        asks += ask
        window.applyColorMode(asks, wideGamut)
        onDispose {
            asks -= ask
            if (asks.isEmpty()) asking.remove(window)
            window.applyColorMode(asks, wideGamut)
        }
    }
    DisposableEffect(window, hdr) {
        if (ask.hdr != hdr) {
            ask.hdr = hdr
            asking[window]?.let { window.applyColorMode(it, wideGamut) }
        }
        onDispose {}
    }
}

/** 图里有没有 HDR 增益图：只有 HDR 窗口才会把它显示得比白更亮。 */
fun Bitmap.isHdr(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hasGainmap()

/** 画面上有没有 HDR 内容，界面据此决定要不要进 HDR 模式。 */
fun Bitmap?.showsHdr(): Boolean {
    val bitmap = this ?: return false
    return runCatching { !bitmap.isRecycled && bitmap.isHdr() }.getOrDefault(false)
}

private class Ask(var hdr: Boolean)

/** 每个窗口有谁在要求全色域。 */
private val asking = WeakHashMap<Window, MutableList<Ask>>()

@RequiresApi(Build.VERSION_CODES.O)
private fun Window.applyColorMode(asks: List<Ask>, wideGamut: Boolean) {
    colorMode = when {
        asks.isEmpty() -> ActivityInfo.COLOR_MODE_DEFAULT
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && asks.any { it.hdr } ->
            ActivityInfo.COLOR_MODE_HDR
        wideGamut -> ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT
        else -> ActivityInfo.COLOR_MODE_DEFAULT
    }
}

internal fun Context.findActivity(): Activity? {
    var context: Context? = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}
