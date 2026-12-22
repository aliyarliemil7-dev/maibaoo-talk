package com.maibaoo.talk.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

/**
 * Manages on-demand local language pack storage in filesDir/models/<lang>/.
 * When baseModelUrl is configured, streams real CTranslate2 INT8 files over HTTPS.
 */
class PackDownloadManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("maibaoo_packs", Context.MODE_PRIVATE)
    private val modelsRoot = File(context.filesDir, "models").apply { mkdirs() }
    private val client = OkHttpClient()

    /** Default pre-selected languages: Azerbaijani + Chinese (matching UI concept). */
    fun getInstalledCodes(): Set<String> {
        val saved = prefs.getStringSet("installed", null)
        return if (saved.isNullOrEmpty()) setOf("az", "zh") else saved.toSet()
    }

    private fun saveInstalledCodes(codes: Set<String>) {
        prefs.edit().putStringSet("installed", codes).apply()
    }

    fun getPackDir(code: String): File = File(modelsRoot, code)

    suspend fun downloadPack(
        pack: LanguagePack,
        remoteUrl: String? = null,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val targetDir = getPackDir(pack.code).apply { mkdirs() }
            if (!remoteUrl.isNullOrBlank()) {
                val req = Request.Builder().url(remoteUrl).build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                    }
                    val body = resp.body ?: return@withContext Result.failure(Exception("Empty body"))
                    val total = body.contentLength().coerceAtLeast(1L)
                    val outFile = File(targetDir, "model.bin")
                    var copied = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(outFile).use { output ->
                            val buf = ByteArray(16 * 1024)
                            var read: Int
                            while (input.read(buf).also { read = it } != -1) {
                                output.write(buf, 0, read)
                                copied += read
                                onProgress(((copied * 100) / total).toInt().coerceIn(0, 100))
                            }
                        }
                    }
                }
            } else {
                // Local pack simulation until your CTranslate2 INT8 CDN URL is configured.
                for (p in listOf(12, 28, 46, 65, 84, 100)) {
                    delay(180)
                    onProgress(p)
                }
                File(targetDir, "pack_ready.marker").writeText("flores=${pack.floresCode}")
            }

            saveInstalledCodes(getInstalledCodes() + pack.code)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deletePack(code: String): Boolean {
        val current = getInstalledCodes()
        if (current.size <= 1) return false
        getPackDir(code).deleteRecursively()
        saveInstalledCodes(current - code)
        return true
    }
}
