package com.rene.musicpp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AccentColor = Color(0xFF1DB9A0)
val BgColor = Color(0xFF0B0B0B)
val CardColor = Color(0xFF181818)
val Card2Color = Color(0xFF242424)
val TextDim = Color(0xFFA7A7A7)
val PlayerTop = Color(0xFF1B4A42)

private val Scheme = darkColorScheme(
    primary = AccentColor,
    onPrimary = Color.Black,
    secondary = AccentColor,
    onSecondary = Color.Black,
    background = BgColor,
    onBackground = Color.White,
    surface = BgColor,
    onSurface = Color.White,
    surfaceVariant = Card2Color,
    onSurfaceVariant = TextDim,
    surfaceContainerLowest = BgColor,
    surfaceContainerLow = CardColor,
    surfaceContainer = CardColor,
    surfaceContainerHigh = Card2Color,
    surfaceContainerHighest = Color(0xFF2E2E2E),
    secondaryContainer = Color(0xFF15433B),
    onSecondaryContainer = Color.White,
    outline = Color(0xFF3A3A3A),
    outlineVariant = Color(0xFF2A2A2A),
)

@Composable
fun MusicPPTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = Typography(), content = content)
}
