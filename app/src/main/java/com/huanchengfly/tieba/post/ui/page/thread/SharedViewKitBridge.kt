package com.huanchengfly.tieba.post.ui.page.thread

import android.app.Activity
import android.app.ActivityOptions
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.View

/**
 * ITGSA SharedView Kit（一镜到底）的宿主侧薄封装。
 *
 * Kit 的实现由 ROM 侧提供，应用只带一个 API 壳 AAR。为了避免把 ROM 私有类硬编进
 * 类型系统（同时让 API 24/25 的设备完全绕开 Kit 代码路径），这里统一走反射：
 * 类不存在时 [isSupported] 恒为 false，调用方回退到 Compose 共享元素转场。
 *
 * 反射目标与 AAR 公开 API 一一对应：
 *  - `com.itgsa.animation.sharedview.ViewAnimationManager`：主入口
 *  - `com.itgsa.animation.sharedview.ViewAnimationConfig`：链式参数（radius，单位 px）
 */
internal object SharedViewKitBridge {

    private const val TAG = "SharedViewKitBridge"

    private const val MANAGER_CLASS = "com.itgsa.animation.sharedview.ViewAnimationManager"
    private const val CONFIG_CLASS = "com.itgsa.animation.sharedview.ViewAnimationConfig"

    /** Kit API 壳类是否可加载且设备声明支持（缓存一次，设备能力不会中途变化）。 */
    val isSupported: Boolean by lazy {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            // Kit 声明 minSdk 26：更早的设备没有 ROM 实现，直接短路。
            false
        } else {
            runCatching {
                val method = Class.forName(MANAGER_CLASS)
                    .getMethod("isViewAnimationSupported")
                val result = method.invoke(null)
                (result as? Int ?: 0) > 0
            }.onFailure {
                Log.i(TAG, "SharedView Kit unavailable on this device: ${it.message}")
            }.getOrDefault(false)
        }
    }

    /**
     * 构造 Kit 的跨 Activity 一镜到底 [ActivityOptions]。
     *
     * @param sourceView 列表里的源卡片（bounds 由 Kit 从 View 上自动采集）
     * @param radiusPx 卡片圆角，**像素**（16.dp × density；Kit 按 px 消费，传 dp 会圆角跳闪）
     * @return Kit 不可用或采集失败时返回 null，调用方走普通 startActivity
     */
    fun makeOptions(sourceView: View, radiusPx: Float): ActivityOptions? {
        if (!isSupported) return null
        return runCatching {
            val config = Class.forName(CONFIG_CLASS).getDeclaredConstructor().newInstance()
            config.javaClass.getMethod("setRadius", Float::class.javaPrimitiveType)
                .invoke(config, radiusPx)
            val bundle = config.javaClass.getMethod("toBundle").invoke(config) as? android.os.Bundle
                ?: return null
            val listener = java.lang.reflect.Proxy.newProxyInstance(
                config.javaClass.classLoader,
                arrayOf(Class.forName("com.itgsa.animation.sharedview.ViewAnimationListener")),
            ) { _, method, args ->
                // 仅日志用途：宿主不依赖动画回调。
                Log.d(TAG, "kit animation ${method.name} mode=${args?.firstOrNull()}")
                null
            }
            @Suppress("UNCHECKED_CAST")
            Class.forName(MANAGER_CLASS)
                .getMethod(
                    "makeViewAnimationOptions",
                    View::class.java,
                    android.os.Bundle::class.java,
                    Class.forName("com.itgsa.animation.sharedview.ViewAnimationListener"),
                )
                .invoke(null, sourceView, bundle, listener) as? ActivityOptions
        }.onFailure {
            Log.w(TAG, "makeViewAnimationOptions failed, falling back: ${it.message}")
            null
        }.getOrNull()
    }

    /**
     * Bitmap 源重载：Compose 卡片没有 View 语义，由宿主栅格化显示列表后显式传参。
     *
     * @param bitmap 卡片内容快照（不可为 null / recycled）
     * @param bounds 屏幕坐标（Kit 默认坐标系；WINDOW 坐标需按能力声明切换，v1 不涉及）
     * @param radiusPx 圆角，**像素**
     */
    fun makeBitmapOptions(bitmap: android.graphics.Bitmap, bounds: Rect, radiusPx: Float): ActivityOptions? {
        if (!isSupported) return null
        return runCatching {
            val config = Class.forName(CONFIG_CLASS).getDeclaredConstructor().newInstance()
            config.javaClass.getMethod("setRadius", Float::class.javaPrimitiveType)
                .invoke(config, radiusPx)
            val bundle = config.javaClass.getMethod("toBundle").invoke(config) as? android.os.Bundle
                ?: return null
            val listener = java.lang.reflect.Proxy.newProxyInstance(
                config.javaClass.classLoader,
                arrayOf(Class.forName("com.itgsa.animation.sharedview.ViewAnimationListener")),
            ) { _, method, args ->
                Log.d(TAG, "kit animation ${method.name} mode=${args?.firstOrNull()}")
                null
            }
            @Suppress("UNCHECKED_CAST")
            Class.forName(MANAGER_CLASS)
                .getMethod(
                    "makeViewAnimationOptions",
                    android.graphics.Bitmap::class.java,
                    Rect::class.java,
                    Float::class.javaPrimitiveType,
                    android.os.Bundle::class.java,
                    Class.forName("com.itgsa.animation.sharedview.ViewAnimationListener"),
                )
                .invoke(null, bitmap, bounds, radiusPx, bundle, listener) as? ActivityOptions
        }.onFailure {
            Log.w(TAG, "bitmap makeViewAnimationOptions failed: ${it.message}")
            null
        }.getOrNull()
    }

    /**
     * 返回前刷新落点（对应 Kit 的 `overrideViewAnimationTransition`）。
     *
     * 详情页 [finish] 前调用；失败静默——Kit 的返回兜底动画由 ROM 处理。
     */
    fun overrideBackTransition(activity: Activity) {
        if (!isSupported) return
        runCatching {
            val config = Class.forName(CONFIG_CLASS).getDeclaredConstructor().newInstance()
            val bundle = config.javaClass.getMethod("toBundle").invoke(config) as? android.os.Bundle
                ?: return
            Class.forName(MANAGER_CLASS)
                .getMethod(
                    "overrideViewAnimationTransition",
                    Activity::class.java,
                    android.os.Bundle::class.java,
                )
                .invoke(null, activity, bundle)
        }.onFailure {
            Log.w(TAG, "overrideViewAnimationTransition failed: ${it.message}")
        }
    }
}
