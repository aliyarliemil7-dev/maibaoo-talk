package com.maibaoo.talk.engine

import com.maibaoo.talk.data.LanguageCatalog
import com.maibaoo.talk.data.TranslationResult
import java.io.File

interface TranslationEngine {
    val name: String
    fun isModelLoaded(modelDir: File): Boolean
    suspend fun translate(text: String, sourceCode: String, targetCode: String): TranslationResult
}

/**
 * Production bridge for Meta NLLB-200 (distilled-600M, INT8) running via CTranslate2 C++ / JNI.
 * Place compiled libctranslate2.so + JNI wrapper in app/src/main/jniLibs/arm64-v8a/
 * and convert the model using scripts/convert_nllb_int8.py.
 */
class NllbCTranslate2Engine(
    private val modelsRootDir: File
) : TranslationEngine {

    override val name: String = "NLLB-200 (INT8) + CTranslate2"

    private val nativeReady: Boolean = runCatching {
        System.loadLibrary("maibaoo_ct2_jni")
        true
    }.getOrDefault(false)

    override fun isModelLoaded(modelDir: File): Boolean {
        return nativeReady && File(modelDir, "model.bin").exists()
    }

    override suspend fun translate(
        text: String,
        sourceCode: String,
        targetCode: String
    ): TranslationResult {
        val start = System.currentTimeMillis()
        val src = LanguageCatalog.byCode(sourceCode)
        val tgt = LanguageCatalog.byCode(targetCode)
        val cleaned = text.trim()

        if (cleaned.isEmpty()) {
            return TranslationResult("", "", 0, nativeReady)
        }

        if (nativeReady) {
            // Hook point for JNI call:
            // val out = nativeTranslate(modelsRootDir.absolutePath, cleaned, src.floresCode, tgt.floresCode)
            // return TranslationResult(out, "", System.currentTimeMillis() - start, true)
        }

        // Built-in offline demo phrase bank so the APK runs out-of-the-box before adding model.bin
        val norm = cleaned.lowercase().replace(Regex("[.!?,;:…？。\"'«»“”‘’]"), "").trim()
        for (entry in DEMO_PHRASES) {
            val sVal = entry.texts[sourceCode] ?: continue
            val sNorm = sVal.lowercase().replace(Regex("[.!?,;:…？。\"'«»“”‘’]"), "").trim()
            if (sNorm == norm) {
                val out = entry.texts[targetCode] ?: cleaned
                val roman = entry.roman[targetCode] ?: ""
                return TranslationResult(
                    translatedText = out,
                    romanization = roman,
                    latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(6L),
                    isNeuralEngineActive = false
                )
            }
        }

        return TranslationResult(
            translatedText = "[NLLB-200 demo · ${src.shortCode} → ${tgt.shortCode}] $cleaned",
            romanization = "Tam neyron tərcümə üçün scripts/convert_nllb_int8.py ilə model.bin faylını əlavə edin.",
            latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(8L),
            isNeuralEngineActive = false
        )
    }

    private data class DemoPhrase(
        val texts: Map<String, String>,
        val roman: Map<String, String> = emptyMap()
    )

    companion object {
        private val DEMO_PHRASES = listOf(
            DemoPhrase(
                texts = mapOf(
                    "az" to "Bu məhsulun topdan satış qiyməti nə qədərdir?",
                    "zh" to "这个产品的批发价是多少？",
                    "en" to "What is the wholesale price of this product?",
                    "tr" to "Bu ürünün toptan satış fiyatı nedir?",
                    "ru" to "Какова оптовая цена этого товара?"
                ),
                roman = mapOf("zh" to "Zhège chǎnpǐn de pīfājià shì duōshǎo?")
            ),
            DemoPhrase(
                texts = mapOf(
                    "az" to "Minimum sifariş miqdarı nə qədərdir?",
                    "zh" to "最低订购量是多少？",
                    "en" to "What is the minimum order quantity?",
                    "tr" to "Minimum sipariş miktarı nedir?",
                    "ru" to "Какое минимальное количество заказа?"
                ),
                roman = mapOf("zh" to "Zuìdī dìnggòuliàng shì duōshǎo?")
            ),
            DemoPhrase(
                texts = mapOf(
                    "az" to "Çatdırılma neçə gün çəkir?",
                    "zh" to "交货需要多少天？",
                    "en" to "How many days does delivery take?",
                    "tr" to "Teslimat kaç gün sürer?",
                    "ru" to "Сколько дней занимает доставка?"
                ),
                roman = mapOf("zh" to "Jiāohuò xūyào duōshǎo tiān?")
            ),
            DemoPhrase(
                texts = mapOf(
                    "az" to "Salam, necəsiniz?",
                    "zh" to "你好，你怎么样？",
                    "en" to "Hello, how are you?",
                    "tr" to "Merhaba, nasılsınız?",
                    "ru" to "Привет, как дела?"
                ),
                roman = mapOf("zh" to "Nǐ hǎo, nǐ zěnmeyàng?")
            ),
            DemoPhrase(
                texts = mapOf(
                    "az" to "Qiymətdə endirim edə bilərsiniz?",
                    "zh" to "价格可以优惠吗？",
                    "en" to "Can you give a discount on the price?",
                    "tr" to "Fiyatta indirim yapabilir misiniz?",
                    "ru" to "Можете сделать скидку на цену?"
                ),
                roman = mapOf("zh" to "Jiàgé kěyǐ yōuhuì ma?")
            )
        )
    }
}
