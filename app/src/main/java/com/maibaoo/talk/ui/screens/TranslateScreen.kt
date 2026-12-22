package com.maibaoo.talk.ui.screens

import androidx.compose.foundation.background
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
    val srcInstalled = state.installedCodes.contains(src.code)
    val tgtInstalled = state.installedCodes.contains(tgt.code)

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
                        withStyle(SpanStyle(color = MaibaooInk, fontWeight = FontWeight.ExtraBold)) {
                            append("maibaoo ")
                        }
                        withStyle(SpanStyle(color = MaibaooOrange, fontWeight = FontWeight.ExtraBold)) {
                            append("talk")
                        }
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
                        Icon(Icons.Default.WifiOff, contentDescription = null, tint = MaibaooGreenText, modifier = Modifier.size(13.dp))
                        Text("Oflayn hazırdır", color = MaibaooGreenText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            IconButton(onClick = { vm.selectTab(AppTab.MORE) }) {
                Icon(Icons.Default.Settings, contentDescription = "Tənzimləmələr", tint = MaibaooInk)
            }
        }

        // Language selectors
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                onClick = { vm.selectTab(AppTab.LANGUAGES) }
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Mənbə dil", fontSize = 11.sp, color = Color.Gray)
                    Text("${src.shortCode} ${src.nameAz}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            IconButton(onClick = { vm.swapLanguages() }) {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Dəyiş", tint = MaibaooOrange)
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                onClick = { vm.selectTab(AppTab.LANGUAGES) }
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("Hədəf dil", fontSize = 11.sp, color = Color.Gray)
                    Text("${tgt.shortCode} ${tgt.nameAz}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Missing pack notice
        if (!srcInstalled || !tgtInstalled) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaibaooOrange.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Seçilmiş dil paketi yüklənməyib.", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    TextButton(onClick = { vm.selectTab(AppTab.LANGUAGES) }) {
                        Text("Dillər", color = MaibaooOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Source Card
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("${src.nativeName} · ${src.floresCode}", fontSize = 11.sp, color = Color.Gray)
                Spacer(Modifier.height(6.dp))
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
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Dinlə", tint = MaibaooOrange)
                    }
                    Button(
                        onClick = { vm.translateNow() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaibaooOrange),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text("Tərcümə et", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Target Card
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${tgt.nativeName} · ${tgt.floresCode}", fontSize = 11.sp, color = Color.Gray)
                    Text("${state.latencyMs} ms · Oflayn", fontSize = 11.sp, color = MaibaooGreenText, fontWeight = FontWeight.SemiBold)
                }
                Text(state.outputText, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = MaibaooInk)
                if (state.romanization.isNotBlank()) {
                    Text(state.romanization, fontSize = 13.sp, color = Color.Gray)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Dinlə", tint = MaibaooOrange)
                    }
                    IconButton(onClick = { vm.saveCurrentToHistory() }) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = "Yadda saxla", tint = MaibaooInk)
                    }
                }
            }
        }

        // Action Buttons Row (Camera / Speak / Conversation)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Kamera", tint = MaibaooInk)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Kamera", fontSize = 12.sp, color = Color.DarkGray)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaibaooOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Danış", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text("Danış", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(48.dp),
                    onClick = { vm.selectTab(AppTab.TALK) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Forum, contentDescription = "Söhbət", tint = MaibaooInk)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Söhbət", fontSize = 12.sp, color = Color.DarkGray)
            }
        }
    }
}
