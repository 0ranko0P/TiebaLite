package com.huanchengfly.tieba.post

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Resources
import androidx.annotation.ColorRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import com.huanchengfly.tieba.post.utils.MD5Util
import kotlin.math.roundToInt

private val Context.scaledDensity: Float
    get() = resources.displayMetrics.scaledDensity

/** The screen's density, as the system's resources have it, which need no context to read. */
private val density: Float
    get() = Resources.getSystem().displayMetrics.density

fun Float.dpToPx(): Int =
    dpToPxFloat().roundToInt()

fun Float.dpToPxFloat(): Float =
    this * density + 0.5f

fun Float.spToPxFloat(context: Context = App.INSTANCE): Float =
    this * context.scaledDensity + 0.5f

fun Float.pxToDp(): Int =
    (this / density + 0.5f).roundToInt()

fun Float.pxToDpFloat(): Float =
    this / density + 0.5f

fun Float.pxToSp(context: Context): Int =
    (this / context.scaledDensity + 0.5f).roundToInt()

fun Int.dpToPx(): Int = this.toFloat().dpToPx()

fun Int.pxToDp(): Int = this.toFloat().pxToDp()

fun Int.pxToSp(context: Context): Int = this.toFloat().pxToSp(context)

fun Float.pxToSpFloat(context: Context): Float = this / context.scaledDensity + 0.5f

fun Int.pxToDpFloat(): Float =
    this.toFloat().pxToDpFloat()

fun String.toMD5(): String = MD5Util.toMd5(this)

fun ByteArray.toMD5(): String = MD5Util.toMd5(this)

fun Context.getColorCompat(@ColorRes id: Int): Int {
    return ContextCompat.getColor(this, id)
}

fun Context.getColorStateListCompat(id: Int): ColorStateList {
    return AppCompatResources.getColorStateList(this, id)
}
