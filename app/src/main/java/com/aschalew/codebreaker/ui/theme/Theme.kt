package com.aschalew.codebreaker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.aschalew.codebreaker.domain.PegColour

object CbColors {
    val BgTop = Color(0xFF1B2036)
    val BgBottom = Color(0xFF0D101C)
    val Tray = Color(0xFF262D47)
    val TrayDim = Color(0xFF1E2439)
    val TrayEdge = Color(0xFF343D5E)
    val HoleDark = Color(0xFF0C0F1A)
    val HoleLight = Color(0xFF1C2238)
    val Accent = Color(0xFFF5B942)
    val Text = Color(0xFFE8ECF8)
    val TextMuted = Color(0xFF8B95B5)
    val Win = Color(0xFF3DDC84)
    val Lose = Color(0xFFFF6B6B)
    val BlackPin = Color(0xFF07080D)
    val WhitePin = Color(0xFFF4F6FF)
}

fun PegColour.color(): Color = when (this) {
    PegColour.GREEN -> Color(0xFF3DDC84)
    PegColour.YELLOW -> Color(0xFFFFD23F)
    PegColour.RED -> Color(0xFFFF4D5A)
    PegColour.GRAY -> Color(0xFFA3AEC4)
    PegColour.ORANGE -> Color(0xFFFF8A3D)
    PegColour.BLUE -> Color(0xFF4D8DFF)
}

private val Scheme = darkColorScheme(
    primary = CbColors.Accent,
    onPrimary = Color(0xFF1B1300),
    background = CbColors.BgBottom,
    onBackground = CbColors.Text,
    surface = CbColors.Tray,
    onSurface = CbColors.Text,
    onSurfaceVariant = CbColors.TextMuted,
    secondaryContainer = CbColors.TrayEdge,
    onSecondaryContainer = CbColors.Text,
)

@Composable
fun CodeBreakerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
