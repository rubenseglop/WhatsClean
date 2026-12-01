package es.rubenseglop.whatsclean

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class WhatsCleanUpdate(val version: String, val notes: String, val apkUrl: String)

object WhatsCleanUpdateManager {
    private const val RELEASE_URL = "https://api.github.com/repos/rubenseglop/WhatsClean/releases/latest"

    suspend fun check(currentVersion: String): WhatsCleanUpdate? = withContext(Dispatchers.IO) {
        val connection = (URL(RELEASE_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10000
            readTimeout = 12000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "WhatsClean-Android")
        }
        try {
            if (connection.responseCode !in 200..299) return@withContext null
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            if (json.optBoolean("draft") || json.optBoolean("prerelease")) return@withContext null
            val version = json.optString("tag_name").removePrefix("v").removePrefix("V")
            if (version.isBlank() || compare(version, currentVersion) <= 0) return@withContext null
            val assets = json.optJSONArray("assets") ?: return@withContext null
            var apkUrl = ""
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                if (asset.optString("name").endsWith(".apk", true)) {
                    apkUrl = asset.optString("browser_download_url")
                    break
                }
            }
            if (apkUrl.isBlank()) return@withContext null
            WhatsCleanUpdate(version, json.optString("body"), apkUrl)
        } finally { connection.disconnect() }
    }

    private fun compare(a: String, b: String): Int {
        val left = a.substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
        val right = b.substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(left.size, right.size)) {
            val result = left.getOrElse(i) { 0 }.compareTo(right.getOrElse(i) { 0 })
            if (result != 0) return result
        }
        return 0
    }

    suspend fun downloadAndInstall(context: Context, apkUrl: String, onProgress: (Long, Long) -> Unit = { _, _ -> }) = withContext(Dispatchers.IO) {
        if (!context.packageManager.canRequestPackageInstalls()) {
            withContext(Dispatchers.Main) {
                context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            throw IllegalStateException("Autoriza a WhatsClean a instalar aplicaciones desde esta fuente y vuelve a intentarlo.")
        }
        val folder = File(context.cacheDir, "updates").apply { mkdirs() }
        val apk = File(folder, "WhatsClean-update.apk")
        val connection = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 45000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "WhatsClean-Android")
        }
        try {
            if (connection.responseCode !in 200..299) error("GitHub no ha permitido descargar el APK.")
            connection.inputStream.use { input ->
                apk.outputStream().use { output ->
                    val total = connection.contentLengthLong
                    var downloaded = 0L
                    var lastReported = 0L
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        downloaded += count
                        if (downloaded - lastReported >= 256 * 1024L || (total > 0 && downloaded >= total)) {
                            onProgress(downloaded, total)
                            lastReported = downloaded
                        }
                    }
                    output.flush()
                }
            }
        } finally { connection.disconnect() }
        if (apk.length() < 100_000) { apk.delete(); error("El APK descargado está incompleto.") }
        withContext(Dispatchers.Main) {
            val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", apk)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
