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
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Canvas as GfxCanvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntSize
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

/** Tono del fondo de toda la app (siempre oscuro, para que el texto se lea). */
enum class BgTone(val label: String, val color: Color) {
    OBSIDIANA("Obsidiana", Color(0xFF0C0D11)),
    NOCHE("Noche", Color(0xFF080E1E)),
    VINO("Vino", Color(0xFF180A12)),
    BOSQUE("Bosque", Color(0xFF07140F)),
    CACAO("Cacao", Color(0xFF150E09)),
    GRAFITO("Grafito", Color(0xFF16171A)),
}

/** Qué se ve detrás de todo. */
enum class BackgroundMode(val label: String) {
    STYLE("Del estilo"),
    COVER("Portada"),
    PHOTO("Tu foto"),
}

enum class CoverShape(val label: String) {
    ROUNDED("Redondeada"),
    SQUARE("Cuadrada"),
    CIRCLE("Círculo"),
    DISC("Disco que gira"),
}

/** Tamaño de las filas de canciones: portada y espacio vertical, en dp. */
enum class ListDensity(val label: String, val art: Int, val pad: Int) {
    COMPACT("Compacta", 40, 3),
    NORMAL("Normal", 48, 6),
    COMFY("Amplia", 58, 10),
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
    // ----- Color libre: 0 = usar la opción de la lista; otro valor = color ARGB elegido a mano -----
    val accentCustom: Int = 0,
    val textCustom: Int = 0,
    val lyricsCustom: Int = 0,
    val bgTone: BgTone = BgTone.OBSIDIANA,
    val bgCustom: Int = 0,
    // ----- Fondo vivo -----
    val background: BackgroundMode = BackgroundMode.STYLE,
    /** Foto elegida por el usuario (content://…), o vacío. */
    val photoUri: String = "",
    /** Qué tanto se oscurece la imagen de fondo (0.2 a 0.9). */
    val bgDim: Float = 0.6f,
    /** Desenfoque de la imagen de fondo, en dp (Android 12 o más nuevo). */
    val bgBlur: Float = 18f,
    // ----- Formas y tamaños -----
    val coverShape: CoverShape = CoverShape.ROUNDED,
    /** Redondez de las esquinas de las portadas: 0 = rectas, 1 = normal, 2 = muy redondas. */
    val coverCorner: Float = 1f,
    val density: ListDensity = ListDensity.NORMAL,
    val listArt: Boolean = true,
    val titleCaps: Boolean = true,
)

private inline fun <reified T : Enum<T>> JSONObject.enumOr(key: String, default: T): T {
    val name = optString(key, "")
    return enumValues<T>().firstOrNull { it.name == name } ?: default
}

fun AppearanceSettings.toJson(): JSONObject = JSONObject()
    .put("style", style.name)
    .put("accent", accent.name)
    .put("glow", glow.toDouble())
    .put("lyricsSize", lyricsSize.name)
    .put("lyricsFont", lyricsFont.name)
    .put("lyricsColor", lyricsColor.name)
    .put("lyricsBold", lyricsBold)
    .put("appTextColor", appTextColor.name)
    .put("appFontChoice", appFontChoice.name)
    .put("accentCustom", accentCustom)
    .put("textCustom", textCustom)
    .put("lyricsCustom", lyricsCustom)
    .put("bgTone", bgTone.name)
    .put("bgCustom", bgCustom)
    .put("background", background.name)
    .put("photoUri", photoUri)
    .put("bgDim", bgDim.toDouble())
    .put("bgBlur", bgBlur.toDouble())
    .put("coverShape", coverShape.name)
    .put("coverCorner", coverCorner.toDouble())
    .put("density", density.name)
    .put("listArt", listArt)
    .put("titleCaps", titleCaps)

fun appearanceFromJson(o: JSONObject): AppearanceSettings {
    val d = AppearanceSettings()
    return AppearanceSettings(
        style = o.enumOr("style", d.style),
        accent = o.enumOr("accent", d.accent),
        glow = o.optDouble("glow", d.glow.toDouble()).toFloat().coerceIn(0f, 1.5f),
        lyricsSize = o.enumOr("lyricsSize", d.lyricsSize),
        lyricsFont = o.enumOr("lyricsFont", d.lyricsFont),
        lyricsColor = o.enumOr("lyricsColor", d.lyricsColor),
        lyricsBold = o.optBoolean("lyricsBold", d.lyricsBold),
        appTextColor = o.enumOr("appTextColor", d.appTextColor),
        appFontChoice = o.enumOr("appFontChoice", d.appFontChoice),
        accentCustom = o.optInt("accentCustom", 0),
        textCustom = o.optInt("textCustom", 0),
        lyricsCustom = o.optInt("lyricsCustom", 0),
        bgTone = o.enumOr("bgTone", d.bgTone),
        bgCustom = o.optInt("bgCustom", 0),
        background = o.enumOr("background", d.background),
        photoUri = o.optString("photoUri", ""),
        bgDim = o.optDouble("bgDim", d.bgDim.toDouble()).toFloat().coerceIn(0.2f, 0.9f),
        bgBlur = o.optDouble("bgBlur", d.bgBlur.toDouble()).toFloat().coerceIn(0f, 40f),
        coverShape = o.enumOr("coverShape", d.coverShape),
        coverCorner = o.optDouble("coverCorner", d.coverCorner.toDouble()).toFloat().coerceIn(0f, 2f),
        density = o.enumOr("density", d.density),
        listArt = o.optBoolean("listArt", d.listArt),
        titleCaps = o.optBoolean("titleCaps", d.titleCaps),
    )
}

/** Un tema: una combinación completa de ajustes con nombre. */
data class SavedTheme(val name: String, val settings: AppearanceSettings, val gloss: String = "")

/** Temas de fábrica, con nombres en náhuatl. */
val BuiltInThemes: List<SavedTheme> = listOf(
    SavedTheme("Cozamalotl", AppearanceSettings(), "arcoíris"),
    SavedTheme(
        "Itztli",
        AppearanceSettings(style = DesignStyle.MINIMAL, accent = AccentChoice.BLANCO, coverShape = CoverShape.SQUARE),
        "obsidiana",
    ),
    SavedTheme(
        "Tonatiuh",
        AppearanceSettings(
            accent = AccentChoice.AMBAR, bgTone = BgTone.VINO, glow = 1.3f,
            lyricsColor = LyricsColor.CREAM, appTextColor = LyricsColor.CREAM,
        ),
        "sol",
    ),
    SavedTheme(
        "Cuauhtla",
        AppearanceSettings(accent = AccentChoice.MENTA, bgTone = BgTone.BOSQUE, lyricsColor = LyricsColor.MINT),
        "bosque",
    ),
    SavedTheme(
        "Yohualli",
        AppearanceSettings(
            accent = AccentChoice.AZUL, bgTone = BgTone.NOCHE, glow = 0.6f,
            lyricsColor = LyricsColor.SKY, coverShape = CoverShape.CIRCLE,
        ),
        "noche",
    ),
    SavedTheme(
        "Teponaztli",
        AppearanceSettings(
            style = DesignStyle.MINIMAL, accent = AccentChoice.AMBAR, bgTone = BgTone.CACAO,
            background = BackgroundMode.COVER, coverShape = CoverShape.DISC, lyricsColor = LyricsColor.GOLD,
        ),
        "tambor",
    ),
)

/** Portada de la canción que suena: la usa el fondo «Portada». */
object NowArt {
    var uri by mutableStateOf<Uri?>(null)
}

/** Ajustes de diseño. Al cambiarlos, toda la app se actualiza al instante. */
object Appearance {
    var current by mutableStateOf(AppearanceSettings())
        private set

    /** Temas guardados por el usuario. */
    var themes by mutableStateOf<List<SavedTheme>>(emptyList())
        private set

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        val p = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
        prefs = p
        val json = p.getString("json", null)
        current = if (json != null) {
            try {
                appearanceFromJson(JSONObject(json))
            } catch (e: Exception) {
                AppearanceSettings()
            }
        } else {
            // Ajustes guardados por versiones anteriores (1.4 o menos).
            AppearanceSettings(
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
        themes = try {
            val arr = JSONArray(p.getString("themes", null) ?: "[]")
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SavedTheme(o.getString("name"), appearanceFromJson(o.getJSONObject("settings")))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun update(transform: (AppearanceSettings) -> AppearanceSettings) {
        val s = transform(current)
        current = s
        prefs?.edit()?.putString("json", s.toJson().toString())?.apply()
    }

    /** Aplica un tema. La foto de fondo y el tamaño de la letra del usuario se conservan si el tema no trae los suyos. */
    fun applyTheme(theme: SavedTheme, builtIn: Boolean) {
        update { now ->
            val t = theme.settings
            t.copy(
                photoUri = t.photoUri.ifEmpty { now.photoUri },
                lyricsSize = if (builtIn) now.lyricsSize else t.lyricsSize,
                lyricsBold = if (builtIn) now.lyricsBold else t.lyricsBold,
                density = if (builtIn) now.density else t.density,
            )
        }
    }

    fun saveTheme(name: String) {
        themes = themes.filterNot { it.name.equals(name, ignoreCase = true) } + SavedTheme(name, current)
        persistThemes()
    }

    fun deleteTheme(name: String) {
        themes = themes.filterNot { it.name == name }
        persistThemes()
    }

    private fun persistThemes() {
        val arr = JSONArray()
        themes.forEach { arr.put(JSONObject().put("name", it.name).put("settings", it.settings.toJson())) }
        prefs?.edit()?.putString("themes", arr.toString())?.apply()
    }

    val isMinimal: Boolean get() = current.style == DesignStyle.MINIMAL
}

// ---------- Colores ----------
/** Color base del fondo (tono elegido o color libre). */
val BgColor: Color
    get() = Appearance.current.let { if (it.bgCustom != 0) Color(it.bgCustom) else it.bgTone.color }
val BgTop: Color get() = lerp(BgColor, Color.White, 0.045f)
val MinimalBg: Color get() = lerp(BgColor, Color.Black, 0.3f)
val MinimalCard: Color get() = lerp(MinimalBg, Color.White, 0.055f)
val SheetColor: Color get() = lerp(BgColor, Color.White, 0.05f)
val Card2Color: Color get() = lerp(BgColor, Color.White, 0.095f)

/** Color principal del texto de la app. */
val TextMain: Color
    get() = Appearance.current.let {
        if (it.textCustom != 0) Color(it.textCustom) else it.appTextColor.color ?: AccentColor
    }

/** Texto secundario: el mismo color, más tenue pero legible. */
val TextDim: Color get() = TextMain.copy(alpha = 0.68f)
val GlassFill = Color.White.copy(alpha = 0.055f)
val GlassFillStrong = Color.White.copy(alpha = 0.10f)
val GlassBorder = Color.White.copy(alpha = 0.12f)

/** Color de acento elegido por el usuario. */
val AccentColor: Color
    get() = Appearance.current.let { if (it.accentCustom != 0) Color(it.accentCustom) else it.accent.color }

/** Color elegido para la letra de las canciones. */
val LyricsTextColor: Color
    get() = Appearance.current.let {
        if (it.lyricsCustom != 0) Color(it.lyricsCustom) else it.lyricsColor.color ?: AccentColor
    }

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

/** Forma de las portadas según lo elegido en Apariencia. [corner] es la redondez normal de ese lugar. */
fun coverShapeFor(corner: Dp): Shape {
    val s = Appearance.current
    return when (s.coverShape) {
        CoverShape.CIRCLE, CoverShape.DISC -> CircleShape
        CoverShape.SQUARE -> RoundedCornerShape(2.dp)
        CoverShape.ROUNDED -> RoundedCornerShape(corner * s.coverCorner)
    }
}

@Composable
fun MusicPPTheme(content: @Composable () -> Unit) {
    val accent = AccentColor
    val minimal = Appearance.isMinimal
    val textColor = TextMain
    val bg = BgColor
    val scheme = remember(accent, minimal, textColor, bg) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF14121F),
            secondary = accent,
            onSecondary = Color.Black,
            background = if (minimal) MinimalBg else bg,
            onBackground = textColor,
            surface = if (minimal) MinimalBg else bg,
            onSurface = textColor,
            surfaceVariant = Card2Color,
            onSurfaceVariant = TextDim,
            surfaceContainerLowest = bg,
            surfaceContainerLow = if (minimal) MinimalCard else SheetColor,
            surfaceContainer = if (minimal) MinimalCard else SheetColor,
            surfaceContainerHigh = Card2Color,
            surfaceContainerHighest = lerp(bg, Color.White, 0.14f),
            secondaryContainer = accent.copy(alpha = 0.22f),
            onSecondaryContainer = textColor,
            outline = lerp(bg, Color.White, 0.2f),
            outlineVariant = lerp(bg, Color.White, 0.13f),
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
    val minimal = settings.style == DesignStyle.MINIMAL
    // Imagen de fondo: la portada de lo que suena o la foto del usuario. Si no hay, se usa el fondo del estilo.
    val image: Any? = when (settings.background) {
        BackgroundMode.COVER -> NowArt.uri
        BackgroundMode.PHOTO -> settings.photoUri.takeIf { it.isNotEmpty() }?.let { Uri.parse(it) }
        BackgroundMode.STYLE -> null
    }
    val showImage = settings.background != BackgroundMode.STYLE
    Box(modifier.background(if (minimal) MinimalBg else BgColor)) {
        if (!minimal && image == null) {
            val strength = intensity * settings.glow
            // Los destellos se pintan UNA vez en una imagen a media resolución y luego solo se copia:
            // antes eran 5 capas de degradado a pantalla completa en cada cuadro del scroll.
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer()
                    .drawWithCache {
                        val top = BgTop
                        val bottom = BgColor
                        val w = (size.width / 2f).toInt()
                        val h = (size.height / 2f).toInt()
                        val img = if (w > 0 && h > 0) {
                            ImageBitmap(w, h).also { bmp ->
                                CanvasDrawScope().draw(this, layoutDirection, GfxCanvas(bmp), Size(w.toFloat(), h.toFloat())) {
                                    drawRect(Brush.verticalGradient(listOf(top, bottom)))
                                    if (strength > 0f) drawAurora(strength)
                                }
                            }
                        } else null
                        onDrawBehind {
                            if (img != null) {
                                drawImage(
                                    img,
                                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                    filterQuality = FilterQuality.Low,
                                )
                            }
                        }
                    }
            )
        }
        if (showImage) {
            Backdrop(
                image = image,
                // La portada se pide diminuta: al estirarla ya queda difuminada, también en Android viejo.
                sizePx = if (settings.background == BackgroundMode.COVER) 96 else 1400,
                blur = if (settings.background == BackgroundMode.COVER) settings.bgBlur.coerceAtLeast(12f) else settings.bgBlur,
                dim = settings.bgDim,
                modifier = Modifier.matchParentSize(),
            )
        }
        content()
    }
}

@Composable
private fun Backdrop(image: Any?, sizePx: Int, blur: Float, dim: Float, modifier: Modifier) {
    val context = LocalContext.current
    Crossfade(targetState = image, animationSpec = tween(700), label = "fondo", modifier = modifier) { model ->
        if (model != null) {
            val request = remember(model, sizePx) { ImageRequest.Builder(context).data(model).size(sizePx).build() }
            Box(Modifier.fillMaxSize()) {
                AsyncImage(
                    model = request,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        // Capa propia: el fondo no se vuelve a desenfocar cada vez que la lista se mueve.
                        .graphicsLayer()
                        .then(if (blur > 0.5f) Modifier.blur(blur.dp) else Modifier),
                )
                Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = dim.coerceIn(0f, 0.95f))))
            }
        }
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
