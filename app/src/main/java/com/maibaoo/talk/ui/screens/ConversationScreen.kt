package com.maibaoo.talk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Canlı danışıq", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Icon(Icons.Default.WifiOff, contentDescription = "Oflayn", tint = MaibaooGreenText)
        }

        // Top Speaker Card (Partner - Dark Mic)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${langB.shortCode} ${langB.nameAz}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.talkTextB, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                    if (state.talkRomanB.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(state.talkRomanB, fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaibaooInk),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Tərəf B", tint = Color.White)
                }
            }
        }

        // Center Swap Arrow
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            IconButton(onClick = { vm.swapTalkSides() }) {
                Icon(Icons.Default.SwapVert, contentDescription = "Dilləri dəyiş", tint = MaibaooOrange)
            }
        }

        // Bottom Speaker Card (User - Orange Mic)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${langA.shortCode} ${langA.nameAz}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaibaooOrange)
                Text(state.talkTextA, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaibaooOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Tərəf A", tint = Color.White)
                }
            }
        }
    }
}
