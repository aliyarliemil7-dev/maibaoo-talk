package com.maibaoo.talk.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maibaoo.talk.ui.theme.*

@Composable
fun MoreScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Brend və Mühərrik", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)

        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = MaibaooInk, fontWeight = FontWeight.ExtraBold)) { append("maibaoo ") }
                        withStyle(SpanStyle(color = MaibaooOrange, fontWeight = FontWeight.ExtraBold)) { append("talk") }
                    },
                    fontSize = 24.sp
                )
                Text("Speak freely. Anywhere.", fontSize = 12.sp, color = Color.Gray)
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColorChip("Primary", "#F54A00", MaibaooOrange, Modifier.weight(1f))
                    ColorChip("Background", "#FFF5E5", MaibaooCream, Modifier.weight(1f))
                    ColorChip("Text", "#171717", MaibaooInk, Modifier.weight(1f))
                }
            }
        }

        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Mühərrik v2.0 (Hibrid + Səsli)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("• Çin, Türk, İngilis, Rus və s. dillər: real ML Kit oflayn paketlər", fontSize = 12.sp, color = Color.DarkGray)
                Text("• Azərbaycan dili: real onlayn tərcümə + lokal oflayn keş", fontSize = 12.sp, color = Color.DarkGray)
                Text("• Səsli tərcümə (Danış & Dinlə): real Android Speech + TTS", fontSize = 12.sp, color = Color.DarkGray)
            }
        }
    }
}

@Composable
private fun ColorChip(label: String, hex: String, color: Color, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.fillMaxWidth().height(34.dp).background(color, RoundedCornerShape(10.dp)))
        Spacer(Modifier.height(4.dp))
        Text(hex, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}
