package com.huanchengfly.tieba.post.core.media.util

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.database.Cursor
import android.os.Build
import android.os.Environment
import android.util.Log
import android.webkit.URLUtil
import androidx.annotation.WorkerThread
import androidx.core.net.toUri
import com.huanchengfly.tieba.post.core.data.util.ContextSingletonDelegate
import com.huanchengfly.tieba.post.core.media.R
import com.huanchengfly.tieba.post.core.network.exception.getErrorMessage
import com.huanchengfly.tieba.post.core.ui.util.PermissionUtils.askPermission
import com.huanchengfly.tieba.post.core.ui.util.PermissionUtils.onDenied
import com.huanchengfly.tieba.post.core.ui.util.PermissionUtils.onGranted
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import okhttp3.internal.closeQuietly
import java.io.File

/**
 * 下载工具类
 *
 * 拆分自: com.huanchengfly.tieba.post.utils.FileUtil
 *
 * @author 0Ranko0p
 * @author HuanChengFly
 * */
object DownloadUtil {

    private const val TAG = "DownloadUtil"

    const val FILE_TYPE_DOWNLOAD = 0
    const val FILE_TYPE_VIDEO = 1
    const val FILE_TYPE_AUDIO = 2
    const val FILE_FOLDER = "TiebaLite"

    val Context.downloadManager: DownloadManager by ContextSingletonDelegate {
        getSystemService(DownloadManager::class.java)!!
    }

    private fun Context.downloadBySystemWithPermission(
        fileType: Int,
        url: String,
        fileName: String,
        mimeType: String? = null,
    ): Long {
        // 指定下载地址
        val request = DownloadManager.Request(url.toUri())
        // 允许媒体扫描，根据下载的文件类型被加入相册、音乐等媒体库
        request.allowScanningByMediaScanner()
        // 设置通知的显示类型，下载进行时和完成后显示通知
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        // 允许该记录在下载管理界面可见
        request.setVisibleInDownloadsUi(true)
        // 允许漫游时下载
        request.setAllowedOverRoaming(false)
        // 设置下载文件保存的路径和文件名
        val directory: String = when (fileType) {
            FILE_TYPE_VIDEO -> Environment.DIRECTORY_MOVIES
            FILE_TYPE_AUDIO -> Environment.DIRECTORY_PODCASTS
            FILE_TYPE_DOWNLOAD -> Environment.DIRECTORY_DOWNLOADS
            else -> Environment.DIRECTORY_DOWNLOADS
        }
        mimeType?.let { request.setMimeType(it) }
        request.setDestinationInExternalPublicDir(
            directory,
            FILE_FOLDER + File.separator + fileName
        )
        request.setTitle("${directory}${File.separator}$FILE_FOLDER${File.separator}$fileName")
        // 添加一个下载任务
        return downloadManager.enqueue(request).also { id ->
            toastShort(if (id > 0) R.string.toast_download_mgr_enqueued else R.string.toast_download_mgr_enqueue_err)
        }
    }

    suspend fun downloadBySystem(
        context: Context,
        fileType: Int,
        url: String,
        fileName: String = URLUtil.guessFileName(url, null, null),
        mimeType: String? = null,
    ): Long {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return context.downloadBySystemWithPermission(fileType, url, fileName, mimeType)
        }

        var id = -1L
        context.askPermission(
            desc = R.string.tip_permission_storage_download,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        .onGranted {
            id = context.downloadBySystemWithPermission(fileType, url, fileName, mimeType)
        }
        .onDenied {
            context.toastShort(R.string.toast_no_permission_storage)
        }
        return id
    }

    /**
     * Query the status of the download, as one of the STATUS_* constants.
     */
    @WorkerThread
    fun DownloadManager.queryStatus(downloadId: Long): Int? {
        val query = DownloadManager.Query().setFilterById(downloadId)
        var cursor: Cursor? = null
        return try {
            cursor = this.query(query)
            if (cursor.moveToFirst()) {
                cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            } else {
                null
            }
        } catch (e: Throwable) {
            Log.w(TAG, "onQueryStatus: ${e.getErrorMessage()}")
            null
        } finally {
            cursor?.closeQuietly()
        }
    }

    @WorkerThread
    fun DownloadManager.queryDownloadUri(downloadId: Long): String? {
        val query = DownloadManager.Query().setFilterById(downloadId)
        var cursor: Cursor? = null
        return try {
            cursor = this.query(query)
            if (!cursor.moveToFirst()) return null

            val statusIdx = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
            val localUriIdx = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI)
            val status = if (statusIdx != -1) cursor.getInt(statusIdx) else return null
            if (status == DownloadManager.STATUS_SUCCESSFUL && localUriIdx != -1) {
                cursor.getString(localUriIdx)
            } else {
                null
            }
        } catch (e: Throwable) {
            Log.w(TAG, "onQueryStatus: ${e.getErrorMessage()}")
            return null
        } finally {
            cursor?.closeQuietly()
        }
    }
}
