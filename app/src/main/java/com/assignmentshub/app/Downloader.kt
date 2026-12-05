package com.assignmentshub.app

import android.app.DownloadManager
import android.content.Context
import android.os.Environment
import androidx.core.net.toUri

object Downloader {
    /** Queues a download into the public Downloads folder; Android shows progress in the notification shade. */
    fun download(context: Context, a: Assignment) {
        val request = DownloadManager.Request(a.url.toUri())
            .setTitle(a.title)
            .setDescription(a.course)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, a.fileName)
        (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
    }
}
