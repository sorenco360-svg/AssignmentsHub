package com.assignmentshub.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object CatalogRepository {
    suspend fun load(catalogUrl: String): List<Assignment> = withContext(Dispatchers.IO) {
        val conn = URL(catalogUrl).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            if (conn.responseCode !in 200..299) error("Server returned ${conn.responseCode}")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONObject(body).getJSONArray("assignments")
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                Assignment(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    course = o.optString("course"),
                    description = o.optString("description"),
                    fileName = o.getString("fileName"),
                    url = o.getString("url"),
                )
            }
        } finally {
            conn.disconnect()
        }
    }
}
