package com.huanchengfly.tieba.post.ui.page.photoview.editor

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import coil3.BitmapImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Scale
import coil3.size.Size
import com.huanchengfly.tieba.post.utils.FileUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * 编辑器要用的图：从网络地址取一张能编辑的位图，编辑完再写回相册。
 *
 * 取图走 Coil 的同一份缓存，所以从看图页点进编辑时通常不用重新下载；[allowHardware] 关掉，
 * 因为马赛克与抠字要读像素，硬件位图读不了。
 * */
suspend fun loadEditorBitmap(
    context: Context,
    url: String,
    maxSide: Int = 4096,
): Result<Bitmap> = withContext(Dispatchers.IO) {
    runCatching {
        val request = ImageRequest.Builder(context)
            .data(url)
            .size(Size(maxSide, maxSide))
            .scale(Scale.FIT)
            .build()
        val result = context.imageLoader.execute(request)
        val image = (result as? SuccessResult)?.image
        val loaded = (image as? BitmapImage)?.bitmap
            ?: image?.let { bitmapOf(it) }
            ?: error("无法读取这张图片")
        // 硬件位图读不了像素（马赛克、抠字都要读），先落成软件位图
        if (loaded.config == Bitmap.Config.HARDWARE) {
            loaded.copy(Bitmap.Config.ARGB_8888, false) ?: loaded
        } else {
            loaded
        }
    }
}

private fun bitmapOf(image: coil3.Image): Bitmap? =
    runCatching { (image as BitmapImage).bitmap }.getOrNull()

/** 把编辑结果存进相册，返回它的地址；Android 10 以下存到应用自己的图片目录。 */
suspend fun saveEditedBitmap(
    context: Context,
    bitmap: Bitmap,
    fileName: String = "tieba_edit_" + System.currentTimeMillis() + ".jpg",
): Result<Uri> = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val relativePath = Environment.DIRECTORY_PICTURES + File.separator + FileUtil.FILE_FOLDER
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.DESCRIPTION, fileName)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("无法写入相册")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                } ?: error("无法写入相册")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } catch (e: Throwable) {
                resolver.delete(uri, null, null)
                throw e
            }
        } else {
            @Suppress("DEPRECATION")
            val folder = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                FileUtil.FILE_FOLDER,
            )
            if (!folder.exists()) folder.mkdirs()
            val file = File(folder, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            @Suppress("DEPRECATION")
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(file.absolutePath),
                arrayOf("image/jpeg"),
                null,
            )
            Uri.fromFile(file)
        }
    }
}
