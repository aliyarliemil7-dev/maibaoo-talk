package com.maibaoo.talk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MaibaooOrange = Color(0xFFF54A00)
val MaibaooCream = Color(0xFFFFF5E5)
val MaibaooInk = Color(0xFF171717)
val MaibaooSurface = Color(0xFFFFFFFF)
val MaibaooBorder = Color(0xFFF2E4CE)
val MaibaooGreenBg = Color(0xFFDCFCE7)
val MaibaooGreenText = Color(0xFF166534)

private val MaibaooLightColors = lightColorScheme(
    primary = MaibaooOrange,
    onPrimary = Color.White,
    background = MaibaooCream,
    onBackground = MaibaooInk,
    surface = MaibaooSurface,
    onSurface = MaibaooInk,
    outline = MaibaooBorder
)

@Composable
fun MaibaooTalkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaibaooLightColors,
        content = content
    )
}
