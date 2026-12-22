package com.maibaoo.talk.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maibaoo.talk.data.AppTab
import com.maibaoo.talk.data.LanguageCatalog
import com.maibaoo.talk.ui.MainUiState
import com.maibaoo.talk.ui.MainViewModel
import com.maibaoo.talk.ui.theme.*

@Composable
fun TranslateScreen(state: MainUiState, vm: MainViewModel) {
    val src = LanguageCatalog.byCode(state.srcCode)
    val tgt = LanguageCatalog.byCode(state.tgtCode)
    val clipboard = LocalClipboardManager.current

    var showSrcMenu by remember { mutableStateOf(false) }
    var showTgtMenu by remember { mutableStateOf(false) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                vm.updateInput(spoken)
                vm.translateNow(speakResult = true)
            }
        }
    }

    fun launchVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, src.localeTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "${src.nameAz} danışın...")
        }
        runCatching { voiceLauncher.launch(intent) }
            .onFailure { vm.showMessage("Telefonda səs tanıma servisi tapılmadı") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaibaooInk, fontWeight = FontWeight.ExtraBold)) { append("maibaoo ") }
                        withStyle(SpanStyle(color = MaibaooOrange, fontWeight = FontWeight.ExtraBold)) { append("talk") }
                    },
                    fontSize = 24.sp
                )
                Spacer(Modifier.height(6.dp))
                Surface(color = MaibaooGreenBg, shape = RoundedCornerShape(999.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaibaooGreenText, modifier = Modifier.size(13.dp))
                        Text(state.modeLabel, color = MaibaooGreenText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            IconButton(onClick = { vm.selectTab(AppTab.MORE) }) {
                Icon(Icons.Default.Settings, contentDescription = "Tənzimləmələr", tint = MaibaooInk)
            }
        }

        // Language selectors with dropdown menus
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { showSrcMenu = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Mənbə dil", fontSize = 11.sp, color = Color.Gray)
                        Text("${src.shortCode} ${src.nameAz}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                DropdownMenu(expanded = showSrcMenu, onDismissRequest = { showSrcMenu = false }) {
                    LanguageCatalog.all.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text("${lang.shortCode} · ${lang.nameAz}") },
                            onClick = { vm.setSourceLang(lang.code); showSrcMenu = false }
                        )
                    }
                }
            }

            IconButton(onClick = { vm.swapLanguages() }) {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Dəyiş", tint = MaibaooOrange)
            }

            Box(modifier = Modifier.weight(1f)) {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { showTgtMenu = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Hədəf dil", fontSize = 11.sp, color = Color.Gray)
                        Text("${tgt.shortCode} ${tgt.nameAz}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                DropdownMenu(expanded = showTgtMenu, onDismissRequest = { showTgtMenu = false }) {
                    LanguageCatalog.all.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text("${lang.shortCode} · ${lang.nameAz}") },
                            onClick = { vm.setTargetLang(lang.code); showTgtMenu = false }
                        )
                    }
                }
            }
        }

        // Source Card
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(src.nativeName, fontSize = 11.sp, color = Color.Gray)
                    if (state.inputText.isNotEmpty()) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Təmizlə",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp).clickable { vm.updateInput("") }
                        )
                    }
                }
                OutlinedTextField(
                    value = state.inputText,
                    onValueChange = { vm.updateInput(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Tərcümə etmək üçün yazın...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    textStyle = LocalTextStyle.current.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaibaooInk)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { vm.speak(state.inputText, src.code) }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Dinlə", tint = MaibaooOrange)
                    }
                    Button(
                        onClick = { vm.translateNow() },
                        enabled = !state.isTranslating && state.inputText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaibaooOrange),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(if (state.isTranslating) "Gözləyin..." else "Tərcümə et", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Target Card
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tgt.nativeName, fontSize = 11.sp, color = Color.Gray)
                    if (state.latencyMs > 0) {
                        Text("${state.latencyMs} ms", fontSize = 11.sp, color = MaibaooGreenText, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    text = state.outputText.ifBlank { "Tərcümə nəticəsi burada görünəcək..." },
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.outputText.isBlank()) Color.LightGray else MaibaooInk
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { vm.speak(state.outputText, tgt.code) }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Dinlə", tint = MaibaooOrange)
                    }
                    Row {
                        IconButton(onClick = { vm.saveCurrentToHistory() }) {
                            Icon(Icons.Default.BookmarkBorder, contentDescription = "Yadda saxla", tint = MaibaooInk)
                        }
                        IconButton(onClick = {
                            if (state.outputText.isNotBlank()) {
                                clipboard.setText(AnnotatedString(state.outputText))
                                vm.showMessage("Kopyalandı")
                            }
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Kopyala", tint = MaibaooInk)
                        }
                    }
                }
            }
        }

        // Action Buttons (Danış / Söhbət)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(MaibaooOrange)
                        .clickable { launchVoice() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Danış", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text("Danış", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(52.dp).clickable { vm.selectTab(AppTab.TALK) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Forum, contentDescription = "Söhbət", tint = MaibaooInk)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Canlı söhbət", fontSize = 12.sp, color = Color.DarkGray)
            }
        }
    }
}
