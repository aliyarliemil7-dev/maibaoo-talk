package com.maibaoo.talk.ui

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.maibaoo.talk.data.*
import com.maibaoo.talk.engine.RealTranslationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class MainUiState(
    val activeTab: AppTab = AppTab.TRANSLATE,
    val downloadedMlKitCodes: Set<String> = emptySet(),
    val downloadingCodes: Set<String> = emptySet(),
    val srcCode: String = "az",
    val tgtCode: String = "zh",
    val inputText: String = "",
    val outputText: String = "",
    val modeLabel: String = "Hazırdır",
    val latencyMs: Long = 0,
    val isTranslating: Boolean = false,
    val talkLangA: String = "az",
    val talkLangB: String = "zh",
    val talkTextA: String = "Mikrofona toxunub danışın...",
    val talkTextB: String = "点击麦克风说话...",
    val history: List<HistoryRecord> = emptyList(),
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = RealTranslationEngine(application)
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState

    init {
        tts = TextToSpeech(application) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }
        refreshDownloadedModels()
    }

    fun refreshDownloadedModels() {
        viewModelScope.launch {
            val models = engine.getDownloadedMlKitModels()
            _uiState.update { it.copy(downloadedMlKitCodes = models) }
        }
    }

    fun selectTab(tab: AppTab) = _uiState.update { it.copy(activeTab = tab) }
    fun setSourceLang(code: String) = _uiState.update { it.copy(srcCode = code) }
    fun setTargetLang(code: String) = _uiState.update { it.copy(tgtCode = code) }
    fun setTalkLangA(code: String) = _uiState.update { it.copy(talkLangA = code) }
    fun setTalkLangB(code: String) = _uiState.update { it.copy(talkLangB = code) }

    fun updateInput(text: String) = _uiState.update { it.copy(inputText = text) }

    fun swapLanguages() {
        _uiState.update {
            it.copy(
                srcCode = it.tgtCode,
                tgtCode = it.srcCode,
                inputText = it.outputText,
                outputText = it.inputText,
                modeLabel = "Hazırdır"
            )
        }
    }

    fun translateNow(speakResult: Boolean = false) {
        val s = _uiState.value
        val input = s.inputText.trim()
        if (input.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isTranslating = true) }
            val res = engine.translate(input, s.srcCode, s.tgtCode)
            _uiState.update {
                it.copy(
                    outputText = res.translatedText,
                    modeLabel = res.modeLabel,
                    latencyMs = res.latencyMs,
                    isTranslating = false
                )
            }
            if (speakResult && res.modeLabel != "Xəta") {
                speak(res.translatedText, s.tgtCode)
            }
        }
    }

    fun handleTalkSpeech(side: String, spokenText: String) {
        val s = _uiState.value
        val src = if (side == "A") s.talkLangA else s.talkLangB
        val tgt = if (side == "A") s.talkLangB else s.talkLangA

        if (side == "A") {
            _uiState.update { it.copy(talkTextA = spokenText, talkTextB = "Tərcümə edilir...") }
        } else {
            _uiState.update { it.copy(talkTextB = spokenText, talkTextA = "Tərcümə edilir...") }
        }

        viewModelScope.launch {
            val res = engine.translate(spokenText, src, tgt)
            if (side == "A") {
                _uiState.update { it.copy(talkTextB = res.translatedText) }
            } else {
                _uiState.update { it.copy(talkTextA = res.translatedText) }
            }
            if (res.modeLabel != "Xəta") {
                speak(res.translatedText, tgt)
            }
        }
    }

    fun swapTalkSides() {
        _uiState.update {
            it.copy(
                talkLangA = it.talkLangB,
                talkLangB = it.talkLangA,
                talkTextA = it.talkTextB,
                talkTextB = it.talkTextA
            )
        }
    }

    fun speak(text: String, langCode: String) {
        if (text.isBlank()) return
        if (!ttsReady || tts == null) {
            _uiState.update { it.copy(statusMessage = "Səsli oxuma (TTS) hazır deyil") }
            return
        }
        val tag = LanguageCatalog.byCode(langCode).localeTag
        val locale = Locale.forLanguageTag(tag)
        val res = tts?.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            _uiState.update { it.copy(statusMessage = "Telefon ayarlarında bu dilin səs paketini yükləyin ($tag)") }
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "maibaoo_tts")
    }

    fun downloadPack(pack: LanguagePack) {
        if (!pack.mlKitSupported) {
            _uiState.update { it.copy(statusMessage = "AZ dili ilk tərcümədə onlayn işləyib keşə yazılır") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(downloadingCodes = it.downloadingCodes + pack.code) }
            val result = engine.downloadMlKitModel(pack.code)
            val refreshed = engine.getDownloadedMlKitModels()
            _uiState.update {
                it.copy(
                    downloadedMlKitCodes = refreshed,
                    downloadingCodes = it.downloadingCodes - pack.code,
                    statusMessage = if (result.isSuccess) "${pack.nameAz} oflayn paketi yükləndi!" else "Yükləmə alınmadı: interneti yoxlayın"
                )
            }
        }
    }

    fun deletePack(pack: LanguagePack) {
        viewModelScope.launch {
            engine.deleteMlKitModel(pack.code)
            val refreshed = engine.getDownloadedMlKitModels()
            _uiState.update {
                it.copy(downloadedMlKitCodes = refreshed, statusMessage = "${pack.nameAz} paketi silindi")
            }
        }
    }

    fun saveCurrentToHistory() {
        val s = _uiState.value
        if (s.inputText.isBlank() || s.outputText.isBlank()) return
        val record = HistoryRecord(
            id = System.currentTimeMillis(),
            sourceCode = s.srcCode,
            targetCode = s.tgtCode,
            original = s.inputText.trim(),
            translated = s.outputText.trim(),
            modeLabel = s.modeLabel
        )
        _uiState.update { it.copy(history = listOf(record) + it.history, statusMessage = "Tarixçəyə əlavə edildi") }
    }

    fun toggleFavorite(id: Long) {
        _uiState.update { st ->
            st.copy(history = st.history.map { if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it })
        }
    }

    fun deleteHistoryItem(id: Long) {
        _uiState.update { st -> st.copy(history = st.history.filterNot { it.id == id }) }
    }

    fun showMessage(msg: String) = _uiState.update { it.copy(statusMessage = msg) }
    fun clearMessage() = _uiState.update { it.copy(statusMessage = null) }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }
}
