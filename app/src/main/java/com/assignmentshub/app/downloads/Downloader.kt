package com.assignmentshub.app.downloads

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.core.net.toUri
import com.assignmentshub.app.data.AssignmentFile
import org.json.JSONArray
import org.json.JSONObject

data class DownloadEntry(val id: Long, val title: String, val fileName: String)

data class DownloadStatus(val state: Int, val progress: Float?) {
    val running get() = state == DownloadManager.STATUS_RUNNING ||
        state == DownloadManager.STATUS_PENDING || state == DownloadManager.STATUS_PAUSED
    val done get() = state == DownloadManager.STATUS_SUCCESSFUL
}

object Downloader {
    private fun dm(c: Context) = c.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    /** Queues the file into the public Downloads folder and remembers it for the Downloads screen. */
    fun enqueue(c: Context, f: AssignmentFile) {
        val request = DownloadManager.Request(f.url.toUri())
            .setTitle(f.title)
            .setDescription(f.fileName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, f.fileName)
        val id = dm(c).enqueue(request)
        DownloadsStore.add(c, DownloadEntry(id, f.title, f.fileName))
    }

    /** Null when Android no longer knows this download. */
    fun status(c: Context, id: Long): DownloadStatus? {
        dm(c).query(DownloadManager.Query().setFilterById(id)).use { cur ->
            if (!cur.moveToFirst()) return null
            val state = cur.getInt(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            val soFar = cur.getLong(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
            val total = cur.getLong(cur.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
            val progress = if (total > 0) (soFar.toFloat() / total).coerceIn(0f, 1f) else null
            return DownloadStatus(state, progress)
        }
    }

    fun open(c: Context, id: Long) {
        val uri = dm(c).getUriForDownloadedFile(id)
        val mime = dm(c).getMimeTypeForDownloadedFile(id)
        if (uri == null) {
            Toast.makeText(c, "File not found", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            c.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(c, "No app installed to open this file", Toast.LENGTH_SHORT).show()
        }
    }

    fun remove(c: Context, id: Long) {
        dm(c).remove(id)
        DownloadsStore.remove(c, id)
    }
}

object DownloadsStore {
    private fun prefs(c: Context) = c.getSharedPreferences("downloads", Context.MODE_PRIVATE)

    fun list(c: Context): List<DownloadEntry> {
        val arr = JSONArray(prefs(c).getString("items", "[]"))
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            DownloadEntry(o.getLong("id"), o.getString("title"), o.getString("fileName"))
        }.reversed() // newest first
    }

    private fun save(c: Context, items: List<DownloadEntry>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(JSONObject().put("id", it.id).put("title", it.title).put("fileName", it.fileName))
        }
        prefs(c).edit().putString("items", arr.toString()).apply()
    }

    fun add(c: Context, e: DownloadEntry) = save(c, list(c).reversed() + e)

    fun remove(c: Context, id: Long) = save(c, list(c).reversed().filterNot { it.id == id })
}
