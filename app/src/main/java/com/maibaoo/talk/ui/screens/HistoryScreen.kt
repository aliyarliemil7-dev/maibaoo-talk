package com.maibaoo.talk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maibaoo.talk.ui.MainUiState
import com.maibaoo.talk.ui.MainViewModel
import com.maibaoo.talk.ui.theme.MaibaooOrange

@Composable
fun HistoryScreen(state: MainUiState, vm: MainViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tarixçə", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        if (state.history.isEmpty()) {
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Hələ saxlanılmış tərcümə yoxdur.", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.history, key = { it.id }) { item ->
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${item.sourceCode.uppercase()} → ${item.targetCode.uppercase()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaibaooOrange)
                                Row {
                                    IconButton(onClick = { vm.toggleFavorite(item.id) }) {
                                        Icon(Icons.Default.Star, contentDescription = "Seçilmiş", tint = if (item.isFavorite) MaibaooOrange else Color.LightGray)
                                    }
                                    IconButton(onClick = { vm.deleteHistoryItem(item.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.Gray)
                                    }
                                }
                            }
                            Text(item.original, fontSize = 12.sp, color = Color.Gray)
                            Text(item.translated, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            if (item.romanization.isNotBlank()) {
                                Text(item.romanization, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}
