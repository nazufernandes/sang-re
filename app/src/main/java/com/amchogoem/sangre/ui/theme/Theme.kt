package com.amchogoem.sangre.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NightBg = Color(0xFF090E1A)
val NightSurface = Color(0xFF131B2E)
val NightCard = Color(0xFF1A243D)
val SunsetGold = Color(0xFFFBBF24)
val GoanCoral = Color(0xFFF43F5E)
val OceanCyan = Color(0xFF2DD4BF)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)
val CorrectGreen = Color(0xFF16A34A)
val PassAmber = Color(0xFFEA580C)

private val SangReColorScheme = darkColorScheme(
    primary = SunsetGold,
    onPrimary = Color(0xFF1E1400),
    secondary = GoanCoral,
    onSecondary = TextPrimary,
    tertiary = OceanCyan,
    background = NightBg,
    onBackground = TextPrimary,
    surface = NightSurface,
    onSurface = TextPrimary,
    surfaceVariant = NightCard,
    onSurfaceVariant = TextMuted,
    outline = Color(0xFF283552)
)

@Composable
fun SangReTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SangReColorScheme,
        content = content
    )
}
