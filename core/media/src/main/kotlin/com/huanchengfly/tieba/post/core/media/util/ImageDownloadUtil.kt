package com.huanchengfly.tieba.post.core.media.util

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.TextUtils
import android.util.Log
import android.webkit.URLUtil
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.media3.common.MimeTypes
import com.huanchengfly.tieba.post.core.common.ktx.deleteQuietly
import com.huanchengfly.tieba.post.core.common.ktx.ensureParents
import com.huanchengfly.tieba.post.core.network.exception.getErrorMessage
import com.huanchengfly.tieba.post.core.ui.util.CoilUtil
import com.huanchengfly.tieba.post.core.ui.util.PermissionUtils.askPermission
import com.huanchengfly.tieba.post.core.ui.util.PermissionUtils.onDenied
import com.huanchengfly.tieba.post.core.ui.util.PermissionUtils.onGranted
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import com.huanchengfly.tieba.post.core.media.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import okhttp3.internal.closeQuietly
import okio.buffer
import okio.sink
import okio.source
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.nio.file.Files

/**
 * 图片下载工具类
 *
 * 拆分自: com.huanchengfly.tieba.post.utils.ImageUtil
 * */
object ImageDownloadUtil {

    /**
     * Directory where the shared image will be saved, keep it sync with [R.xml.file_paths_share_img]
     *
     * @see downloadForShare
     * */
    const val FILE_PROVIDER_SHARE_DIR = ".shareTemp"

    private const val TAG = "ImageUtil"

    private const val MIME_TYPE_GIF = "image/gif"

    private const val FILE_FOLDER = "TiebaLite"

    private fun isGifFile(body: ResponseBody): Boolean {
        val type = body.contentType()
        return if (type == null) {
            isGifFile(body.byteStream())
        } else {
            type.toString() == MIME_TYPE_GIF
        }
    }

    //判断是否为GIF文件
    private fun isGifFile(inputStream: InputStream?): Boolean {
        if (inputStream == null) return false
        val bytes = ByteArray(4)
        try {
            inputStream.read(bytes)
            val str = String(bytes)
            return str.equals("GIF8", ignoreCase = true)
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            inputStream.closeQuietly()
        }
        return false
    }

    private fun isGifFile(file: File?): Boolean {
        return file?.let { isGifFile(FileInputStream(it)) } == true
    }

    /**
     * Download image and share it via [FileProvider]
     *
     * @see R.xml.file_paths_share_img
     *
     * @return Content URI of this image file
     * */
    suspend fun downloadForShare(context: Context, url: String?): Result<Uri> {
        if (url == null) return Result.failure(NullPointerException())

        val pictureFolder = File(context.cacheDir, FILE_PROVIDER_SHARE_DIR)
        val destFile = File(pictureFolder, "share_${url.hashCode()}")

        try {
            // Check downloaded
            if (!destFile.exists() || destFile.length() < 1) {
                withContext(Dispatchers.IO) {
                    val coilCache = CoilUtil.downloadCancelable(context, url)
                    coilCache.copyTo(destFile, overwrite = true)
                }
            }

            val uri = FileProvider.getUriForFile(context,
                context.packageName + ".share.FileProvider",
                destFile
            )
            return Result.success(uri)
        } catch (e: Exception) {
            Log.w(TAG, "onDownloadForShare", e)
            destFile.deleteQuietly()
            return Result.failure(e)
        }
    }

    /**
     * Download image to external storage
     * */
    fun download(context: Context, url: String?) {
        if (url == null) return

        MainScope().launch {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                downloadCancelable(context.applicationContext, url)
            } else {
                context.askPermission(
                    R.string.tip_permission_storage_save_pic,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
                .onGranted { downloadBelowQ(context.applicationContext, url) }
                .onDenied { context.toastShort(R.string.toast_no_permission_storage) }
            }
        }
    }

    /**
     * Download image to external storage, cancelable
     * */
    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun downloadCancelable(context: Context, url: String) {
        val cr = context.contentResolver
        var uri: Uri? = null
        withContext(Dispatchers.IO) {
            try {
                val coilCache = CoilUtil.downloadCancelable(context, url)
                var mimeType = MimeTypes.IMAGE_JPEG
                var fileName = URLUtil.guessFileName(url, null, mimeType)
                if (isGifFile(coilCache)) {
                    mimeType = MIME_TYPE_GIF
                    fileName = changeFileExtension(fileName, ".gif")
                }

                val relativePath = Environment.DIRECTORY_PICTURES + File.separator + FILE_FOLDER
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                    put(MediaStore.Images.Media.DESCRIPTION, fileName)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)!!
                cr.openOutputStream(uri).use { out ->
                    Files.copy(coilCache.toPath(), out)
                }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                cr.update(uri, values, null, null)
                withContext(Dispatchers.Main) {
                    context.toastShort(R.string.toast_photo_saved, relativePath)
                }
                return@withContext uri
            } catch (e: Exception) {
                Log.w(TAG, "onDownloadCancelable: ", e)
                uri?.let { cr.delete(it, null, null) }
                withContext(Dispatchers.Main) {
                    context.toastShort(e.getErrorMessage())
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun downloadBelowQ(context: Context, url: String) {
        withContext(Dispatchers.IO) {
            var destFile: File? = null
            try {
                val coilCache = CoilUtil.downloadCancelable(context, url)
                val mimeType = MimeTypes.IMAGE_JPEG
                val fileName = URLUtil.guessFileName(url, null, mimeType)
                val pictureFolder =
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val appDir = File(pictureFolder, FILE_FOLDER)
                destFile = if (isGifFile(coilCache)) {
                    File(appDir, changeFileExtension(fileName, ".gif"))
                } else {
                    File(appDir, fileName)
                }

                destFile.ensureParents()
                destFile.sink().buffer().use { bufferedSink ->
                    bufferedSink.writeAll(coilCache.source())
                }
                withContext(Dispatchers.Main) {
                    context.sendBroadcast(
                        Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(destFile))
                    )
                    context.toastShort(R.string.toast_photo_saved, destFile.path)
                }
            } catch (e: Exception) {
                destFile?.deleteQuietly() // Delete file if error occurred
                Log.w(TAG, "onDownloadBelowQ", e)
                withContext(Dispatchers.Main) {
                    context.toastShort(e.getErrorMessage())
                }
            }
        }
    }

    //修改文件扩展名
    fun changeFileExtension(fileName: String, newExtension: String): String {
        if (TextUtils.isEmpty(fileName)) {
            return fileName
        }
        val index = fileName.lastIndexOf(".")
        return if (index == -1) {
            fileName + newExtension
        } else fileName.substring(0, index) + newExtension
    }
}
