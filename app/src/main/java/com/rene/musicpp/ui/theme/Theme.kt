package com.rene.musicpp.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ---------- Apariencia personalizable ----------

enum class DesignStyle(val label: String) {
    IRIDESCENT("Tornasol"),
    MINIMAL("Minimalista"),
}

enum class AccentChoice(val label: String, val color: Color) {
    LAVANDA("Lavanda", Color(0xFFC8B8FF)),
    MENTA("Menta", Color(0xFF94F2DA)),
    ROSA("Rosa", Color(0xFFFF9AD9)),
    AZUL("Azul", Color(0xFF8CC8FF)),
    AMBAR("Ámbar", Color(0xFFFFC978)),
    ROJO("Rojo", Color(0xFFFF7B7B)),
    BLANCO("Blanco", Color(0xFFF2F2F2)),
}

enum class LyricsSize(val label: String, val sp: Int) {
    NORMAL("Normal", 22),
    LARGE("Grande", 26),
    XLARGE("Muy grande", 31),
}

enum class LyricsFont(val label: String, val family: FontFamily) {
    DEFAULT("Moderna", FontFamily.SansSerif),
    SERIF("Clásica", FontFamily.Serif),
    MONO("Máquina", FontFamily.Monospace),
    CURSIVE("Manuscrita", FontFamily.Cursive),
}

enum class LyricsColor(val label: String, val color: Color?) {
    WHITE("Blanco", Color.White),
    ACCENT("Acento", null),
    CREAM("Crema", Color(0xFFFFF1C9)),
    GOLD("Dorado", Color(0xFFFFD36E)),
    PINK("Rosa", Color(0xFFFFB3E2)),
    MINT("Menta", Color(0xFFA8F5E0)),
    SKY("Celeste", Color(0xFFA9D8FF)),
}

data class AppearanceSettings(
    val style: DesignStyle = DesignStyle.IRIDESCENT,
    val accent: AccentChoice = AccentChoice.LAVANDA,
    /** 0 = sin brillos, 1 = normal, 1.5 = intenso. */
    val glow: Float = 1f,
    val lyricsSize: LyricsSize = LyricsSize.NORMAL,
    val lyricsFont: LyricsFont = LyricsFont.DEFAULT,
    val lyricsColor: LyricsColor = LyricsColor.WHITE,
    val lyricsBold: Boolean = true,
    /** Color y fuente del texto de la app (títulos, listas, botones). */
    val appTextColor: LyricsColor = LyricsColor.WHITE,
    val appFontChoice: LyricsFont = LyricsFont.DEFAULT,
)

/** Ajustes de diseño. Al cambiarlos, toda la app se actualiza al instante. */
object Appearance {
    var current by mutableStateOf(AppearanceSettings())
        private set

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        val p = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
        prefs = p
        current = AppearanceSettings(
            style = DesignStyle.entries.getOrNull(p.getInt("style", 0)) ?: DesignStyle.IRIDESCENT,
            accent = AccentChoice.entries.getOrNull(p.getInt("accent", 0)) ?: AccentChoice.LAVANDA,
            glow = p.getFloat("glow", 1f),
            lyricsSize = LyricsSize.entries.getOrNull(p.getInt("lyrics", 0)) ?: LyricsSize.NORMAL,
            lyricsFont = LyricsFont.entries.getOrNull(p.getInt("lyricsFont", 0)) ?: LyricsFont.DEFAULT,
            lyricsColor = LyricsColor.entries.getOrNull(p.getInt("lyricsColor", 0)) ?: LyricsColor.WHITE,
            lyricsBold = p.getBoolean("lyricsBold", true),
            appTextColor = LyricsColor.entries.getOrNull(p.getInt("appTextColor", 0)) ?: LyricsColor.WHITE,
            appFontChoice = LyricsFont.entries.getOrNull(p.getInt("appFontChoice", 0)) ?: LyricsFont.DEFAULT,
        )
    }

    fun update(transform: (AppearanceSettings) -> AppearanceSettings) {
        val s = transform(current)
        current = s
        prefs?.edit()
            ?.putInt("style", s.style.ordinal)
            ?.putInt("accent", s.accent.ordinal)
            ?.putFloat("glow", s.glow)
            ?.putInt("lyrics", s.lyricsSize.ordinal)
            ?.putInt("lyricsFont", s.lyricsFont.ordinal)
            ?.putInt("lyricsColor", s.lyricsColor.ordinal)
            ?.putBoolean("lyricsBold", s.lyricsBold)
            ?.putInt("appTextColor", s.appTextColor.ordinal)
            ?.putInt("appFontChoice", s.appFontChoice.ordinal)
            ?.apply()
    }

    val isMinimal: Boolean get() = current.style == DesignStyle.MINIMAL
}

// ---------- Colores ----------
val BgTop = Color(0xFF16171F)
val BgColor = Color(0xFF0C0D11)
val MinimalBg = Color(0xFF0A0A0A)
val MinimalCard = Color(0xFF161617)
val SheetColor = Color(0xFF17181F)
val Card2Color = Color(0xFF22232B)
/** Color principal del texto de la app. */
val TextMain: Color get() = Appearance.current.appTextColor.color ?: AccentColor

/** Texto secundario: el mismo color, más tenue pero legible. */
val TextDim: Color get() = TextMain.copy(alpha = 0.68f)
val GlassFill = Color.White.copy(alpha = 0.055f)
val GlassFillStrong = Color.White.copy(alpha = 0.10f)
val GlassBorder = Color.White.copy(alpha = 0.12f)

/** Color de acento elegido por el usuario. */
val AccentColor: Color get() = Appearance.current.accent.color

/** Color elegido para la letra de las canciones. */
val LyricsTextColor: Color get() = Appearance.current.lyricsColor.color ?: AccentColor

/** Color para resaltar (canción actual, botones activos). */
val MintColor: Color get() = AccentColor

/** Colores tornasol (rosa → lila → azul → menta → amarillo). */
val IridescentColors = listOf(
    Color(0xFFFF8AD8),
    Color(0xFFB79CFF),
    Color(0xFF8CC8FF),
    Color(0xFF94F2DA),
    Color(0xFFFFE59A),
)

/** En estilo minimalista los degradados se vuelven del color de acento. */
val IridescentBrush: Brush
    get() = if (Appearance.isMinimal) SolidColor(AccentColor) else Brush.linearGradient(IridescentColors)

@Composable
fun MusicPPTheme(content: @Composable () -> Unit) {
    val accent = AccentColor
    val minimal = Appearance.isMinimal
    val textColor = TextMain
    val scheme = remember(accent, minimal, textColor) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF14121F),
            secondary = accent,
            onSecondary = Color.Black,
            background = if (minimal) MinimalBg else BgColor,
            onBackground = textColor,
            surface = if (minimal) MinimalBg else BgColor,
            onSurface = textColor,
            surfaceVariant = Card2Color,
            onSurfaceVariant = TextDim,
            surfaceContainerLowest = BgColor,
            surfaceContainerLow = if (minimal) MinimalCard else SheetColor,
            surfaceContainer = if (minimal) MinimalCard else SheetColor,
            surfaceContainerHigh = Card2Color,
            surfaceContainerHighest = Color(0xFF2C2D36),
            secondaryContainer = accent.copy(alpha = 0.22f),
            onSecondaryContainer = textColor,
            outline = Color(0xFF3A3B45),
            outlineVariant = Color(0xFF2A2B33),
        )
    }
    val font = Appearance.current.appFontChoice
    val typography = remember(font) { Typography().withFont(font.family) }
    MaterialTheme(colorScheme = scheme, typography = typography) {
        // Color por defecto de todo texto e ícono: así nada sale negro sobre el fondo oscuro.
        CompositionLocalProvider(LocalContentColor provides textColor, content = content)
    }
}

private fun Typography.withFont(f: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = f),
    displayMedium = displayMedium.copy(fontFamily = f),
    displaySmall = displaySmall.copy(fontFamily = f),
    headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f),
    headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f),
    titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f),
    bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f),
    bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f),
    labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f),
)

// ---------- Vidrio ----------

fun Modifier.glass(
    shape: Shape = RoundedCornerShape(16.dp),
    fill: Color = GlassFill,
    border: Color = GlassBorder,
): Modifier =
    if (Appearance.isMinimal) {
        // Minimalista: tarjetas planas, sin transparencias ni brillos.
        val flat = if (fill == Color.Transparent) Color.Transparent else MinimalCard
        this.clip(shape).background(flat, shape).border(1.dp, Color.White.copy(alpha = 0.05f), shape)
    } else {
        this.clip(shape).background(fill, shape).border(1.dp, border, shape)
    }

fun Modifier.iridescentBorder(shape: Shape, width: Dp = 1.5.dp): Modifier =
    this.border(width, IridescentBrush, shape)

// ---------- Fondo con destellos tornasol ----------

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    content: @Composable BoxScope.() -> Unit,
) {
    val settings = Appearance.current
    if (settings.style == DesignStyle.MINIMAL) {
        Box(modifier.background(MinimalBg), content = content)
    } else {
        val strength = intensity * settings.glow
        Box(
            modifier
                .background(Brush.verticalGradient(listOf(BgTop, BgColor)))
                .drawBehind { if (strength > 0f) drawAurora(strength) },
            content = content,
        )
    }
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
    if (Appearance.isMinimal) {
        MinimalFolderIcon(modifier, dimmed)
        return
    }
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

@Composable
private fun MinimalFolderIcon(modifier: Modifier, dimmed: Boolean) {
    val color = if (dimmed) TextDim.copy(alpha = 0.5f) else AccentColor
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val r = CornerRadius(w * 0.09f, w * 0.09f)
        val tabH = h * 0.18f
        drawRoundRect(color.copy(alpha = 0.55f), Offset(0f, 0f), Size(w * 0.44f, tabH * 2f), r)
        drawRoundRect(color.copy(alpha = 0.9f), Offset(0f, tabH), Size(w, h - tabH), r)
    }
}
