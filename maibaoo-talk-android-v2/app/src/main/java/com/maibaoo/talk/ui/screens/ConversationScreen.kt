package com.maibaoo.talk.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maibaoo.talk.data.LanguageCatalog
import com.maibaoo.talk.ui.MainUiState
import com.maibaoo.talk.ui.MainViewModel
import com.maibaoo.talk.ui.theme.*

@Composable
fun ConversationScreen(state: MainUiState, vm: MainViewModel) {
    val langA = LanguageCatalog.byCode(state.talkLangA)
    val langB = LanguageCatalog.byCode(state.talkLangB)
    var activeSide by remember { mutableStateOf("A") }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                vm.handleTalkSpeech(activeSide, spoken)
            }
        }
    }

    fun startMic(side: String) {
        activeSide = side
        val lang = if (side == "A") langA else langB
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang.localeTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "${lang.nameAz} danışın...")
        }
        runCatching { launcher.launch(intent) }
            .onFailure { vm.showMessage("Səs tanıma servisi tapılmadı") }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Canlı danışıq", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)

        // Top Speaker Card (Partner - Dark Mic)
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${langB.shortCode} ${langB.nameAz}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(state.talkTextB, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.speak(state.talkTextB, langB.code) }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Dinlə", tint = MaibaooInk)
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaibaooInk)
                            .clickable { startMic("B") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Tərəf B", tint = Color.White)
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            IconButton(onClick = { vm.swapTalkSides() }) {
                Icon(Icons.Default.SwapVert, contentDescription = "Dilləri dəyiş", tint = MaibaooOrange)
            }
        }

        // Bottom Speaker Card (User - Orange Mic)
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${langA.shortCode} ${langA.nameAz}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaibaooOrange)
                Text(state.talkTextA, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.speak(state.talkTextA, langA.code) }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Dinlə", tint = MaibaooOrange)
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaibaooOrange)
                            .clickable { startMic("A") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Tərəf A", tint = Color.White)
                    }
                }
            }
        }
    }
}
