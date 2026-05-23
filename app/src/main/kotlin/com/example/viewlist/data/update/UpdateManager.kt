package com.example.viewlist.data.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class UpdateManager(private val context: Context) {

    data class UpdateInfo(val version: String, val apkUrl: String)

    fun checkForUpdate(currentVersion: String): UpdateInfo? {
        val conn = URL("https://api.github.com/repos/melnychuka/view-list/releases/latest")
            .openConnection() as HttpURLConnection
        conn.setRequestProperty("Accept", "application/vnd.github.v3+json")
        conn.connectTimeout = 10_000
        conn.readTimeout    = 10_000

        val body = conn.inputStream.bufferedReader().readText()
        conn.disconnect()

        val json    = JSONObject(body)
        val tagName = json.getString("tag_name")
        val latest  = tagName.removePrefix("v")

        if (!isNewer(latest, currentVersion)) return null

        val assets = json.getJSONArray("assets")
        for (i in 0 until assets.length()) {
            val asset = assets.getJSONObject(i)
            if (asset.getString("name").endsWith(".apk")) {
                return UpdateInfo(latest, asset.getString("browser_download_url"))
            }
        }
        return null
    }

    fun downloadApk(url: String, onProgress: (Float) -> Unit): File {
        val dir  = File(context.cacheDir, "updates").also { it.mkdirs() }
        val file = File(dir, "update.apk")

        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connect()
        val total      = conn.contentLength.toLong()
        var downloaded = 0L

        conn.inputStream.use { input ->
            file.outputStream().use { output ->
                val buf = ByteArray(8_192)
                var n: Int
                while (input.read(buf).also { n = it } != -1) {
                    output.write(buf, 0, n)
                    downloaded += n
                    if (total > 0) onProgress(downloaded.toFloat() / total)
                }
            }
        }
        conn.disconnect()
        return file
    }

    fun triggerInstall(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    private fun isNewer(latest: String, current: String): Boolean {
        val l = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val c = current.split(".").map { it.toIntOrNull() ?: 0 }
        repeat(maxOf(l.size, c.size)) { i ->
            val lv = l.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (lv != cv) return lv > cv
        }
        return false
    }
}
