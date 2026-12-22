package com.maibaoo.talk.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maibaoo.talk.data.LanguageCatalog
import com.maibaoo.talk.ui.MainUiState
import com.maibaoo.talk.ui.MainViewModel
import com.maibaoo.talk.ui.theme.*

@Composable
fun LanguagesScreen(state: MainUiState, vm: MainViewModel) {
    var query by remember { mutableStateOf("") }
    val filtered = LanguageCatalog.all.filter {
        query.isBlank() ||
            it.nameAz.contains(query, ignoreCase = true) ||
            it.nativeName.contains(query, ignoreCase = true) ||
            it.code.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Dil Paketləri", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Seçdiyin ML Kit dillərini yükləyib internet olmadan işlət. Azərbaycan dili ilk dəfə onlayn tərcümə edib keşə yazır.", fontSize = 12.sp, color = Color.Gray)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Dil axtar...") },
            singleLine = true
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.code }) { pack ->
                val isDownloaded = state.downloadedMlKitCodes.contains(pack.code)
                val isDownloading = state.downloadingCodes.contains(pack.code)

                Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${pack.shortCode} · ${pack.nameAz}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                if (pack.mlKitSupported) "${pack.nativeName} · ~${pack.sizeMB} MB · Oflayn ML Kit"
                                else "${pack.nativeName} · Onlayn + oflayn keş",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        when {
                            !pack.mlKitSupported -> {
                                Text("Hibrid", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaibaooOrange)
                            }
                            isDownloading -> {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = MaibaooOrange)
                            }
                            isDownloaded -> {
                                OutlinedButton(onClick = { vm.deletePack(pack) }) {
                                    Text("Sil", fontSize = 12.sp)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { vm.downloadPack(pack) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaibaooOrange)
                                ) {
                                    Text("Yüklə", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
