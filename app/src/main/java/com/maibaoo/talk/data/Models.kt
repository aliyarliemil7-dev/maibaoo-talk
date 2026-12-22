package com.maibaoo.talk.data

data class LanguagePack(
    val code: String,
    val shortCode: String,
    val floresCode: String,
    val nameAz: String,
    val nativeName: String,
    val region: String,
    val sizeMB: Int,
    val downloadUrl: String = ""
)

data class TranslationResult(
    val translatedText: String,
    val romanization: String = "",
    val latencyMs: Long = 0,
    val isNeuralEngineActive: Boolean = false
)

data class HistoryRecord(
    val id: Long,
    val sourceCode: String,
    val targetCode: String,
    val original: String,
    val translated: String,
    val romanization: String = "",
    val isFavorite: Boolean = false
)

enum class AppTab(val label: String) {
    TRANSLATE("Tərcümə"),
    TALK("Danışıq"),
    LANGUAGES("Dillər"),
    HISTORY("Tarixçə"),
    MORE("Digər")
}
