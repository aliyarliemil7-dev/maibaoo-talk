package com.maibaoo.talk.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.maibaoo.talk.data.*
import com.maibaoo.talk.engine.NllbCTranslate2Engine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class MainUiState(
    val activeTab: AppTab = AppTab.TRANSLATE,
    val installedCodes: Set<String> = setOf("az", "zh"),
    val downloadProgress: Map<String, Int> = emptyMap(),
    val srcCode: String = "az",
    val tgtCode: String = "zh",
    val inputText: String = "Bu məhsulun topdan satış qiyməti nə qədərdir?",
    val outputText: String = "这个产品的批发价是多少？",
    val romanization: String = "Zhège chǎnpǐn de pīfājià shì duōshǎo?",
    val latencyMs: Long = 8,
    val talkLangA: String = "az",
    val talkLangB: String = "zh",
    val talkTextA: String = "Minimum sifariş miqdarı nə qədərdir?",
    val talkTextB: String = "最低订购量是多少？",
    val talkRomanB: String = "Zuìdī dìnggòuliàng shì duōshǎo?",
    val history: List<HistoryRecord> = emptyList(),
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val packManager = PackDownloadManager(application)
    private val engine = NllbCTranslate2Engine(File(application.filesDir, "models"))

    private val _uiState = MutableStateFlow(
        MainUiState(installedCodes = packManager.getInstalledCodes())
    )
    val uiState: StateFlow<MainUiState> = _uiState

    fun selectTab(tab: AppTab) = _uiState.update { it.copy(activeTab = tab) }

    fun setSourceLang(code: String) = _uiState.update { it.copy(srcCode = code) }
    fun setTargetLang(code: String) = _uiState.update { it.copy(tgtCode = code) }

    fun swapLanguages() {
        _uiState.update {
            it.copy(
                srcCode = it.tgtCode,
                tgtCode = it.srcCode,
                inputText = if (it.outputText.startsWith("[")) it.inputText else it.outputText,
                outputText = it.inputText,
                romanization = ""
            )
        }
    }

    fun updateInput(text: String) = _uiState.update { it.copy(inputText = text) }

    fun translateNow() {
        val state = _uiState.value
        if (!state.installedCodes.contains(state.srcCode) || !state.installedCodes.contains(state.tgtCode)) {
            _uiState.update { it.copy(statusMessage = "Əvvəlcə seçilmiş dil paketini yükləyin.") }
            return
        }
        viewModelScope.launch {
            val res = engine.translate(state.inputText, state.srcCode, state.tgtCode)
            _uiState.update {
                it.copy(
                    outputText = res.translatedText,
                    romanization = res.romanization,
                    latencyMs = res.latencyMs
                )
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
            romanization = s.romanization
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

    fun downloadLanguage(pack: LanguagePack) {
        if (_uiState.value.installedCodes.contains(pack.code)) return
        if (_uiState.value.downloadProgress.containsKey(pack.code)) return
        viewModelScope.launch {
            _uiState.update { it.copy(downloadProgress = it.downloadProgress + (pack.code to 5)) }
            val result = packManager.downloadPack(pack) { prog ->
                _uiState.update { it.copy(downloadProgress = it.downloadProgress + (pack.code to prog)) }
            }
            _uiState.update {
                it.copy(
                    installedCodes = packManager.getInstalledCodes(),
                    downloadProgress = it.downloadProgress - pack.code,
                    statusMessage = if (result.isSuccess) "${pack.nameAz} paketi yükləndi" else "Yükləmə xətası"
                )
            }
        }
    }

    fun deleteLanguage(code: String) {
        val ok = packManager.deletePack(code)
        _uiState.update {
            it.copy(
                installedCodes = packManager.getInstalledCodes(),
                statusMessage = if (ok) "Dil paketi silindi" else "Ən azı 1 dil qalmalıdır"
            )
        }
    }

    fun swapTalkSides() {
        _uiState.update {
            it.copy(
                talkLangA = it.talkLangB,
                talkLangB = it.talkLangA,
                talkTextA = it.talkTextB,
                talkTextB = it.talkTextA,
                talkRomanB = ""
            )
        }
    }

    fun clearMessage() = _uiState.update { it.copy(statusMessage = null) }
}
