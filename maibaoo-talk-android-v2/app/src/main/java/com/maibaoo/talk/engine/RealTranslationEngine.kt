package com.maibaoo.talk.engine

import android.content.Context
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.maibaoo.talk.data.TranslationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * Working Hybrid Translation Engine:
 * 1) For 59 ML Kit languages (CN, EN, TR, RU, DE, FR, ES, AR, FA, KA, JA, KO...):
 *    Downloads real neural language packs ON DEMAND and translates 100% OFFLINE.
 * 2) For Azerbaijani (az) — not in Google ML Kit on-device list:
 *    Translates live via MyMemory public REST API and caches every result locally
 *    so repeated phrases work completely offline!
 */
class RealTranslationEngine(private val context: Context) {

    private val modelManager = RemoteModelManager.getInstance()
    private val cachePrefs = context.getSharedPreferences("maibaoo_offline_cache", Context.MODE_PRIVATE)
    private val http = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun isMlKitSupported(code: String): Boolean {
        return TranslateLanguage.fromLanguageTag(code) != null
    }

    suspend fun getDownloadedMlKitModels(): Set<String> = suspendCancellableCoroutine { cont ->
        modelManager.getDownloadedModels(TranslateRemoteModel::class.java)
            .addOnSuccessListener { models ->
                cont.resume(models.map { it.language }.toSet())
            }
            .addOnFailureListener {
                cont.resume(emptySet())
            }
    }

    suspend fun downloadMlKitModel(code: String): Result<Unit> = suspendCancellableCoroutine { cont ->
        val mlCode = TranslateLanguage.fromLanguageTag(code)
        if (mlCode == null) {
            cont.resume(Result.failure(Exception("Bu dil ML Kit-də yoxdur")))
            return@suspendCancellableCoroutine
        }
        val model = TranslateRemoteModel.Builder(mlCode).build()
        val conditions = DownloadConditions.Builder().build() // Works on Wi-Fi or mobile data
        modelManager.download(model, conditions)
            .addOnSuccessListener { cont.resume(Result.success(Unit)) }
            .addOnFailureListener { e -> cont.resume(Result.failure(e)) }
    }

    suspend fun deleteMlKitModel(code: String): Result<Unit> = suspendCancellableCoroutine { cont ->
        val mlCode = TranslateLanguage.fromLanguageTag(code)
        if (mlCode == null) {
            cont.resume(Result.success(Unit))
            return@suspendCancellableCoroutine
        }
        val model = TranslateRemoteModel.Builder(mlCode).build()
        modelManager.deleteDownloadedModel(model)
            .addOnSuccessListener { cont.resume(Result.success(Unit)) }
            .addOnFailureListener { e -> cont.resume(Result.failure(e)) }
    }

    suspend fun translate(text: String, sourceCode: String, targetCode: String): TranslationResult {
        val start = System.currentTimeMillis()
        val clean = text.trim()
        if (clean.isEmpty()) return TranslationResult("", "", 0, true)
        if (sourceCode == targetCode) return TranslationResult(clean, "Eyni dil", 1, true)

        val cacheKey = "${sourceCode}_${targetCode}_${clean.lowercase()}"
        val cached = cachePrefs.getString(cacheKey, null)

        val srcMl = TranslateLanguage.fromLanguageTag(sourceCode)
        val tgtMl = TranslateLanguage.fromLanguageTag(targetCode)

        // Path 1: Both languages supported by Google ML Kit -> 100% OFFLINE on-device neural translation
        if (srcMl != null && tgtMl != null) {
            val mlResult = runMlKitTranslate(clean, srcMl, tgtMl)
            if (mlResult.isSuccess) {
                val out = mlResult.getOrThrow()
                cachePrefs.edit().putString(cacheKey, out).apply()
                return TranslationResult(
                    translatedText = out,
                    modeLabel = "Oflayn (ML Kit)",
                    latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(1L),
                    isOffline = true
                )
            }
        }

        // Path 2: Azerbaijani (or fallback) -> Check local offline cache first, then MyMemory API
        if (cached != null) {
            return TranslationResult(
                translatedText = cached,
                modeLabel = "Oflayn keş",
                latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(1L),
                isOffline = true
            )
        }

        val online = runMyMemoryTranslate(clean, sourceCode, targetCode)
        return if (online.isSuccess) {
            val out = online.getOrThrow()
            cachePrefs.edit().putString(cacheKey, out).apply()
            TranslationResult(
                translatedText = out,
                modeLabel = "Onlayn → Keşə yazıldı",
                latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(1L),
                isOffline = false
            )
        } else {
            TranslationResult(
                translatedText = "Tərcümə alınmadı. İnterneti yoxlayın (AZ üçün ilk tərcümədə internet lazımdır) və ya Dillər bölməsindən ML Kit paketini yükləyin.",
                modeLabel = "Xəta",
                latencyMs = System.currentTimeMillis() - start,
                isOffline = false
            )
        }
    }

    private suspend fun runMlKitTranslate(text: String, src: String, tgt: String): Result<String> =
        suspendCancellableCoroutine { cont ->
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(src)
                .setTargetLanguage(tgt)
                .build()
            val translator = Translation.getClient(options)
            val conditions = DownloadConditions.Builder().build()

            translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    translator.translate(text)
                        .addOnSuccessListener { translated ->
                            translator.close()
                            cont.resume(Result.success(translated))
                        }
                        .addOnFailureListener { e ->
                            translator.close()
                            cont.resume(Result.failure(e))
                        }
                }
                .addOnFailureListener { e ->
                    translator.close()
                    cont.resume(Result.failure(e))
                }
        }

    private suspend fun runMyMemoryTranslate(
        text: String,
        srcCode: String,
        tgtCode: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val q = URLEncoder.encode(text, "UTF-8")
            val src = if (srcCode == "zh") "zh-CN" else srcCode
            val tgt = if (tgtCode == "zh") "zh-CN" else tgtCode
            val url = "https://api.mymemory.translated.net/get?q=$q&langpair=$src|$tgt"
            val req = Request.Builder().url(url).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                }
                val body = resp.body?.string() ?: return@withContext Result.failure(Exception("Boş cavab"))
                val json = JSONObject(body)
                val translated = json.getJSONObject("responseData").getString("translatedText")
                Result.success(translated)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
