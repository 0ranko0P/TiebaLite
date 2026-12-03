package com.huanchengfly.tieba.post.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.WorkerThread
import androidx.core.content.FileProvider
import com.huanchengfly.tieba.post.BuildConfig
import com.huanchengfly.tieba.post.core.common.ktx.closeQuietly
import com.huanchengfly.tieba.post.core.common.ktx.ensureParents
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.nio.charset.StandardCharsets

object FileUtil {

    private const val TAG = "FileUtil"
    const val FILE_FOLDER = "TiebaLite"

    @JvmStatic
    @WorkerThread
    fun readAssetFile(context: Context, fileName: String): String? {
        try {
            val ins = context.assets.open(fileName)
            BufferedReader(InputStreamReader(ins, StandardCharsets.UTF_8)).use { reader ->
                return reader.readText()
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    @JvmStatic
    @WorkerThread
    fun readFile(file: File): String? {
        try {
            file.bufferedReader(StandardCharsets.UTF_8).use { ins ->
                return ins.readText()
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    @JvmStatic
    @WorkerThread
    fun writeFile(file: File, content: String, append: Boolean): Boolean {
        try {
            file.ensureParents()
            PrintWriter(FileOutputStream(file, append)).use { writer ->
                writer.println(content)
                return true
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return false
    }

    /**
     * Sets the content of the [file] as [texts] encoded using UTF-8. If the file exists, it
     * becomes overwritten.
     *
     * @param file destination file
     * @param texts list of text to write into file.
     * */
    @WorkerThread
    fun writeLines(file: File, texts: List<CharSequence>): Boolean {
        var writer: BufferedWriter? = null
        var outputStreamWriter: OutputStreamWriter? = null
        try {
            file.ensureParents()
            outputStreamWriter = OutputStreamWriter(file.outputStream())
            writer = BufferedWriter(outputStreamWriter)
            texts.forEach {
                writer.appendLine(it)
            }
            return true
        } catch (e: IOException) {
            e.printStackTrace()
        } finally {
            writer?.closeQuietly()
            outputStreamWriter?.closeQuietly()
        }
        return false
    }

    fun File.toSharedUri(context: Context): Uri {
        return FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".share.FileProvider", this)
    }

    fun Context.createFileInCacheDir(file: String) = File(cacheDir, "misc/$file")

    fun deleteWithPrefixSafe(dir: File, prefix: String) {
        val start = System.currentTimeMillis()
        var deleted = 0
        val files = runCatching { dir.listFiles() }.getOrNull() ?: return
        files.forEach { f ->
            try {
                // delete file with prefix
                if (f.isFile && f.name.startsWith(prefix) && f.delete()) {
                    deleted++
                }
            } catch (e: Throwable) {
                Log.w(TAG, "Delete ${f.name} Failed: ${e.message}.")
            }
        }

        if (BuildConfig.DEBUG) {
            val cost = System.currentTimeMillis() - start
            Log.i(TAG, "Delete $deleted files of $prefix, cost ${cost}ms")
        }
    }

    fun File.isCacheExpired(expireMill: Long): Boolean {
        return lastModified() + expireMill < System.currentTimeMillis()
    }
}