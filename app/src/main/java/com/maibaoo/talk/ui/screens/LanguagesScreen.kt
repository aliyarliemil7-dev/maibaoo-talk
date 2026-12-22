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
            it.floresCode.contains(query, ignoreCase = true)
    }

    val usedMB = state.installedCodes.sumOf { LanguageCatalog.byCode(it).sizeMB }
    val savedMB = (LanguageCatalog.totalCatalogMB - usedMB).coerceAtLeast(0)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Dil Paketləri", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Bütün dillər birdən yüklənmir. Yalnız ehtiyacınız olan dili yükləyin.", fontSize = 12.sp, color = Color.Gray)

        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.installedCodes.size}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaibaooOrange)
                    Text("Yüklənmiş", fontSize = 11.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$usedMB MB", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("İstifadə", fontSize = 11.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$savedMB MB", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaibaooGreenText)
                    Text("Qənaət", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Dil axtar (Azərbaycan, Türk, azj...)") },
            singleLine = true
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.code }) { pack ->
                val installed = state.installedCodes.contains(pack.code)
                val progress = state.downloadProgress[pack.code]
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${pack.shortCode} · ${pack.nameAz}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${pack.nativeName} · ${pack.floresCode} · ${pack.sizeMB} MB", fontSize = 11.sp, color = Color.Gray)
                            if (progress != null) {
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaibaooOrange
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        if (installed) {
                            OutlinedButton(onClick = { vm.deleteLanguage(pack.code) }) {
                                Text("Sil", fontSize = 12.sp)
                            }
                        } else if (progress != null) {
                            Text("$progress%", fontWeight = FontWeight.Bold, color = MaibaooOrange, fontSize = 12.sp)
                        } else {
                            Button(
                                onClick = { vm.downloadLanguage(pack) },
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
