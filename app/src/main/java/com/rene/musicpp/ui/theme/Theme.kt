package com.rene.musicpp.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ---------- Colores ----------
val BgTop = Color(0xFF16171F)
val BgColor = Color(0xFF0C0D11)
val SheetColor = Color(0xFF17181F)
val Card2Color = Color(0xFF22232B)
val AccentColor = Color(0xFFC8B8FF)   // lavanda
val MintColor = Color(0xFF94F2DA)
val TextDim = Color(0xFF9C9EAB)
val GlassFill = Color.White.copy(alpha = 0.055f)
val GlassFillStrong = Color.White.copy(alpha = 0.10f)
val GlassBorder = Color.White.copy(alpha = 0.12f)

/** Colores tornasol (rosa → lila → azul → menta → amarillo). */
val IridescentColors = listOf(
    Color(0xFFFF8AD8),
    Color(0xFFB79CFF),
    Color(0xFF8CC8FF),
    Color(0xFF94F2DA),
    Color(0xFFFFE59A),
)
val IridescentBrush: Brush = Brush.linearGradient(IridescentColors)
val IridescentSweep: Brush = Brush.sweepGradient(IridescentColors + IridescentColors.first())

private val Scheme = darkColorScheme(
    primary = AccentColor,
    onPrimary = Color(0xFF14121F),
    secondary = MintColor,
    onSecondary = Color.Black,
    background = BgColor,
    onBackground = Color.White,
    surface = BgColor,
    onSurface = Color.White,
    surfaceVariant = Card2Color,
    onSurfaceVariant = TextDim,
    surfaceContainerLowest = BgColor,
    surfaceContainerLow = SheetColor,
    surfaceContainer = SheetColor,
    surfaceContainerHigh = Card2Color,
    surfaceContainerHighest = Color(0xFF2C2D36),
    secondaryContainer = Color(0xFF2C2840),
    onSecondaryContainer = Color.White,
    outline = Color(0xFF3A3B45),
    outlineVariant = Color(0xFF2A2B33),
)

@Composable
fun MusicPPTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = Typography(), content = content)
}

// ---------- Vidrio ----------

fun Modifier.glass(
    shape: Shape = RoundedCornerShape(16.dp),
    fill: Color = GlassFill,
    border: Color = GlassBorder,
): Modifier = this.clip(shape).background(fill, shape).border(1.dp, border, shape)

fun Modifier.iridescentBorder(shape: Shape, width: Dp = 1.5.dp): Modifier =
    this.border(width, IridescentBrush, shape)

// ---------- Fondo con destellos tornasol ----------

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .background(Brush.verticalGradient(listOf(BgTop, BgColor)))
            .drawBehind { drawAurora(intensity) },
        content = content,
    )
}

private fun DrawScope.drawAurora(intensity: Float) {
    val w = size.width
    val h = size.height
    fun streak(cx: Float, bandWidth: Float, alpha: Float) {
        rotate(degrees = -32f, pivot = Offset(cx, h * 0.5f)) {
            val left = cx - bandWidth / 2f
            val colors = listOf(Color.Transparent) +
                IridescentColors.map { it.copy(alpha = (alpha * intensity).coerceAtMost(1f)) } +
                listOf(Color.Transparent)
            drawRect(
                brush = Brush.horizontalGradient(colors, startX = left, endX = left + bandWidth),
                topLeft = Offset(left, -h),
                size = Size(bandWidth, h * 3f),
            )
        }
    }
    streak(w * 1.0f, w * 0.32f, 0.10f)
    streak(w * 0.02f, w * 0.20f, 0.06f)
    val glowCenter = Offset(w * 0.85f, h * 0.10f)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF7B63FF).copy(alpha = 0.12f * intensity), Color.Transparent),
            center = glowCenter,
            radius = w * 0.8f,
        ),
        radius = w * 0.8f,
        center = glowCenter,
    )
}

// ---------- Ícono de carpeta tornasol ----------

@Composable
fun IridescentFolderIcon(modifier: Modifier = Modifier, dimmed: Boolean = false) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val alpha = if (dimmed) 0.35f else 0.9f
        val r = CornerRadius(w * 0.09f, w * 0.09f)
        val tabH = h * 0.18f
        drawRoundRect(
            color = Color.White.copy(alpha = if (dimmed) 0.12f else 0.28f),
            topLeft = Offset(0f, 0f),
            size = Size(w * 0.44f, tabH * 2f),
            cornerRadius = r,
        )
        val bodyTop = tabH
        val bodySize = Size(w, h - bodyTop)
        drawRoundRect(
            brush = Brush.linearGradient(
                IridescentColors.map { it.copy(alpha = alpha) },
                start = Offset(0f, bodyTop),
                end = Offset(w, h),
            ),
            topLeft = Offset(0f, bodyTop),
            size = bodySize,
            cornerRadius = r,
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.04f)),
                startY = bodyTop,
                endY = h,
            ),
            topLeft = Offset(0f, bodyTop),
            size = bodySize,
            cornerRadius = r,
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(0f, bodyTop),
            size = bodySize,
            cornerRadius = r,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}
