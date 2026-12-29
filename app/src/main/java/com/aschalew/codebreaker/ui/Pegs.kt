package com.aschalew.codebreaker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aschalew.codebreaker.domain.PegColour
import com.aschalew.codebreaker.ui.theme.CbColors
import com.aschalew.codebreaker.ui.theme.color

/** An empty hole on the board. */
@Composable
fun Hole(size: Dp, modifier: Modifier = Modifier, highlighted: Boolean = false) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(CbColors.HoleDark, CbColors.HoleLight)))
            .border(if (highlighted) 2.dp else 1.dp, if (highlighted) CbColors.Accent else CbColors.TrayEdge, CircleShape),
    )
}

/** A coloured peg. With [showSymbol] the colour number is drawn on it for colour-blind players. */
@Composable
fun Peg(colour: PegColour, size: Dp, showSymbol: Boolean, modifier: Modifier = Modifier) {
    val base = colour.color()
    Box(
        modifier
            .size(size)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(lighten(base), base, base.darken())))
            .border(1.dp, base.darken(), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (showSymbol) {
            Text(
                colour.number.toString(),
                color = if (base.luminance() > 0.45f) Color.Black.copy(alpha = 0.75f) else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.45f).sp,
            )
        }
    }
}

/** A feedback pin: black (exact) or white (misplaced). */
@Composable
fun Pin(black: Boolean, size: Dp) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (black) CbColors.BlackPin else CbColors.WhitePin)
            .border(1.dp, if (black) Color(0xFFDDE2F5) else Color(0xFF9AA3C2), CircleShape),
    )
}

private fun lighten(c: Color) = Color(
    red = c.red + (1f - c.red) * 0.45f,
    green = c.green + (1f - c.green) * 0.45f,
    blue = c.blue + (1f - c.blue) * 0.45f,
)

private fun Color.darken() = Color(red * 0.6f, green * 0.6f, blue * 0.6f)
