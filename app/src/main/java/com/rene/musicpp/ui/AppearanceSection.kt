package com.rene.musicpp.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rene.musicpp.ui.theme.AccentChoice
import com.rene.musicpp.ui.theme.AccentColor
import com.rene.musicpp.ui.theme.Appearance
import com.rene.musicpp.ui.theme.AppearanceSettings
import com.rene.musicpp.ui.theme.BackgroundMode
import com.rene.musicpp.ui.theme.BgColor
import com.rene.musicpp.ui.theme.BgTone
import com.rene.musicpp.ui.theme.BgTop
import com.rene.musicpp.ui.theme.BuiltInThemes
import com.rene.musicpp.ui.theme.Card2Color
import com.rene.musicpp.ui.theme.CoverShape
import com.rene.musicpp.ui.theme.DesignStyle
import com.rene.musicpp.ui.theme.IridescentColors
import com.rene.musicpp.ui.theme.ListDensity
import com.rene.musicpp.ui.theme.LyricsColor
import com.rene.musicpp.ui.theme.LyricsFont
import com.rene.musicpp.ui.theme.LyricsSize
import com.rene.musicpp.ui.theme.LyricsTextColor
import com.rene.musicpp.ui.theme.MinimalBg
import com.rene.musicpp.ui.theme.MinimalCard
import com.rene.musicpp.ui.theme.SavedTheme
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.ui.theme.TextMain

/** A qué se le está eligiendo un color libre. */
private enum class PickTarget(val title: String) {
    ACCENT("Color de acento"),
    BACKGROUND("Color del fondo"),
    LYRICS("Color de la letra"),
    TEXT("Color del texto"),
}

private val Rainbow = listOf(
    Color(0xFFFF5F6D), Color(0xFFFFC371), Color(0xFF9BE15D), Color(0xFF00E3AE),
    Color(0xFF5B9DF9), Color(0xFFB877F7), Color(0xFFFF5F6D),
)

/**
 * Ajustes de diseño. Todo se aplica al instante:
 * temas guardados, estilo, colores (también libres), fondo vivo, formas y tamaños, letra y texto.
 */
@Composable
fun AppearanceSection() {
    val s = Appearance.current
    val context = LocalContext.current
    var picker by remember { mutableStateOf<PickTarget?>(null) }
    var naming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<String?>(null) }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            // Permiso permanente para seguir viendo la foto al reabrir la app.
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            Appearance.update { it.copy(photoUri = uri.toString(), background = BackgroundMode.PHOTO) }
        }
    }

    // ---------- Temas ----------
    GroupTitle("Temas", "Toca uno para aplicarlo. Mantén presionado uno tuyo para borrarlo.")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(BuiltInThemes.size) { i ->
            val theme = BuiltInThemes[i]
            ThemeCard(theme, onClick = { Appearance.applyTheme(theme, builtIn = true) }, onLongClick = {})
        }
        items(Appearance.themes.size) { i ->
            val theme = Appearance.themes[i]
            ThemeCard(
                theme.copy(gloss = "tuyo"),
                onClick = { Appearance.applyTheme(theme, builtIn = false) },
                onLongClick = { deleting = theme.name },
            )
        }
        item {
            Column(
                Modifier
                    .width(104.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                    .clickable { naming = true }
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = AccentColor, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text("Guardar", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                Text("el actual", style = MaterialTheme.typography.labelSmall, color = TextDim, maxLines = 1)
            }
        }
    }

    // ---------- Estilo ----------
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text("Estilo", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DesignStyle.entries.forEach { style ->
                StylePreview(
                    style = style,
                    selected = s.style == style,
                    modifier = Modifier.weight(1f),
                ) { Appearance.update { it.copy(style = style) } }
            }
        }
    }

    // ---------- Colores ----------
    GroupTitle("Colores", "El último círculo abre el selector para elegir cualquier color.")
    Label("Acento", if (s.accentCustom != 0) "Color libre" else s.accent.label)
    SwatchRow {
        items(AccentChoice.entries.size) { i ->
            val choice = AccentChoice.entries[i]
            Swatch(choice.color, null, selected = s.accentCustom == 0 && s.accent == choice) {
                Appearance.update { it.copy(accent = choice, accentCustom = 0) }
            }
        }
        item { CustomSwatch(s.accentCustom, null) { picker = PickTarget.ACCENT } }
    }
    Label("Fondo", if (s.bgCustom != 0) "Color libre" else s.bgTone.label)
    SwatchRow {
        items(BgTone.entries.size) { i ->
            val tone = BgTone.entries[i]
            Swatch(tone.color, tone.label, selected = s.bgCustom == 0 && s.bgTone == tone, ring = true) {
                Appearance.update { it.copy(bgTone = tone, bgCustom = 0) }
            }
        }
        item { CustomSwatch(s.bgCustom, "Libre") { picker = PickTarget.BACKGROUND } }
    }

    // ---------- Fondo vivo ----------
    GroupTitle("Fondo vivo", "Lo que se ve detrás de todo.")
    ChipRow {
        items(BackgroundMode.entries.size) { i ->
            val mode = BackgroundMode.entries[i]
            GlassChip(mode.label, selected = s.background == mode) {
                if (mode == BackgroundMode.PHOTO && s.photoUri.isEmpty()) pickPhoto.launch(arrayOf("image/*"))
                else Appearance.update { it.copy(background = mode) }
            }
        }
        if (s.background == BackgroundMode.PHOTO) {
            item { GlassChip("Cambiar foto…", selected = false) { pickPhoto.launch(arrayOf("image/*")) } }
        }
    }
    Column(Modifier.padding(horizontal = 16.dp)) {
        if (s.background == BackgroundMode.STYLE) {
            if (s.style == DesignStyle.IRIDESCENT) {
                SliderRow(
                    "Brillos del fondo",
                    when {
                        s.glow < 0.05f -> "Apagados"
                        s.glow < 0.7f -> "Suaves"
                        s.glow < 1.2f -> "Normales"
                        else -> "Intensos"
                    },
                    s.glow, 0f..1.5f,
                ) { v -> Appearance.update { it.copy(glow = v) } }
            }
        } else {
                Text(
                    if (s.background == BackgroundMode.COVER) "El fondo toma los colores de la portada de la canción que suena."
                    else "Tu foto se queda guardada en este celular; no se sube a ningún lado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDim,
                )
                Spacer(Modifier.height(6.dp))
                SliderRow("Oscurecer", "${(s.bgDim * 100).toInt()} %", s.bgDim, 0.2f..0.9f) { v ->
                    Appearance.update { it.copy(bgDim = v) }
                }
                SliderRow("Desenfoque", if (s.bgBlur < 0.5f) "Nítido" else "${s.bgBlur.toInt()}", s.bgBlur, 0f..40f) { v ->
                    Appearance.update { it.copy(bgBlur = v) }
                }
        }
    }

    // ---------- Formas y tamaños ----------
    GroupTitle("Formas y tamaños")
    Label("Portadas", s.coverShape.label)
    ChipRow {
        items(CoverShape.entries.size) { i ->
            val shape = CoverShape.entries[i]
            GlassChip(shape.label, selected = s.coverShape == shape) { Appearance.update { it.copy(coverShape = shape) } }
        }
    }
    if (s.coverShape == CoverShape.ROUNDED) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            SliderRow(
                "Esquinas",
                when {
                    s.coverCorner < 0.15f -> "Rectas"
                    s.coverCorner < 1.3f -> "Suaves"
                    else -> "Muy redondas"
                },
                s.coverCorner, 0f..2f,
            ) { v -> Appearance.update { it.copy(coverCorner = v) } }
        }
    }
    Label("Lista de canciones", s.density.label)
    ChipRow {
        items(ListDensity.entries.size) { i ->
            val d = ListDensity.entries[i]
            GlassChip(d.label, selected = s.density == d) { Appearance.update { it.copy(density = d) } }
        }
        item {
            GlassChip("Con portadas", selected = s.listArt) { Appearance.update { it.copy(listArt = !it.listArt) } }
        }
        item {
            GlassChip("TÍTULO EN MAYÚSCULAS", selected = s.titleCaps) { Appearance.update { it.copy(titleCaps = !it.titleCaps) } }
        }
    }

    // ---------- Letra de las canciones ----------
    Column(Modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("Letra de las canciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        // Vista previa en vivo, sobre el mismo panel oscuro del reproductor.
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Card2Color, BgColor)))
                .padding(16.dp)
        ) {
            val base = LyricsTextColor
            val weight = if (s.lyricsBold) FontWeight.Bold else FontWeight.Normal
            Text(
                "Esta es la línea que suena ahora",
                fontSize = s.lyricsSize.sp.sp,
                lineHeight = (s.lyricsSize.sp + 9).sp,
                fontFamily = s.lyricsFont.family,
                fontWeight = weight,
                color = base,
            )
            Text(
                "Así se ve la siguiente línea",
                fontSize = s.lyricsSize.sp.sp,
                lineHeight = (s.lyricsSize.sp + 9).sp,
                fontFamily = s.lyricsFont.family,
                fontWeight = weight,
                color = base.copy(alpha = 0.62f),
            )
        }

        Text("Color", style = MaterialTheme.typography.titleSmall)
    }
    SwatchRow {
        items(LyricsColor.entries.size) { i ->
            val choice = LyricsColor.entries[i]
            Swatch(choice.color ?: AccentColor, choice.label, selected = s.lyricsCustom == 0 && s.lyricsColor == choice) {
                Appearance.update { it.copy(lyricsColor = choice, lyricsCustom = 0) }
            }
        }
        item { CustomSwatch(s.lyricsCustom, "Libre") { picker = PickTarget.LYRICS } }
    }

    Text("Fuente", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 16.dp))
    ChipRow {
        items(LyricsFont.entries.size) { i ->
            val font = LyricsFont.entries[i]
            GlassChip(font.label, selected = s.lyricsFont == font, fontFamily = font.family) {
                Appearance.update { it.copy(lyricsFont = font) }
            }
        }
    }

    Text("Tamaño", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 16.dp))
    ChipRow {
        items(LyricsSize.entries.size) { i ->
            val size = LyricsSize.entries[i]
            GlassChip(size.label, selected = s.lyricsSize == size) {
                Appearance.update { it.copy(lyricsSize = size) }
            }
        }
        item {
            GlassChip("Negrita", selected = s.lyricsBold) {
                Appearance.update { it.copy(lyricsBold = !it.lyricsBold) }
            }
        }
    }

    // ---------- Texto de la app ----------
    Column(Modifier.padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("Texto de la app", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Títulos, listas, botones e íconos.",
            style = MaterialTheme.typography.bodySmall,
            color = TextDim,
        )
        Spacer(Modifier.height(10.dp))
        Text("Color", style = MaterialTheme.typography.titleSmall)
    }
    SwatchRow {
        items(LyricsColor.entries.size) { i ->
            val choice = LyricsColor.entries[i]
            Swatch(choice.color ?: AccentColor, choice.label, selected = s.textCustom == 0 && s.appTextColor == choice) {
                Appearance.update { it.copy(appTextColor = choice, textCustom = 0) }
            }
        }
        item { CustomSwatch(s.textCustom, "Libre") { picker = PickTarget.TEXT } }
    }
    Text("Fuente", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 16.dp))
    ChipRow {
        items(LyricsFont.entries.size) { i ->
            val font = LyricsFont.entries[i]
            GlassChip(font.label, selected = s.appFontChoice == font, fontFamily = font.family) {
                Appearance.update { it.copy(appFontChoice = font) }
            }
        }
    }
    Spacer(Modifier.height(8.dp))

    // ---------- Diálogos ----------
    val target = picker
    if (target != null) {
        val start = when (target) {
            PickTarget.ACCENT -> AccentColor
            PickTarget.BACKGROUND -> BgColor
            PickTarget.LYRICS -> LyricsTextColor
            PickTarget.TEXT -> TextMain
        }
        ColorPickerDialog(
            title = target.title,
            initial = start,
            // El fondo siempre es oscuro y el texto siempre claro: así todo se sigue leyendo.
            minValue = if (target == PickTarget.BACKGROUND) 0f else 0.55f,
            maxValue = if (target == PickTarget.BACKGROUND) 0.32f else 1f,
            onDismiss = { picker = null },
        ) { color ->
            val argb = color.toArgb()
            Appearance.update {
                when (target) {
                    PickTarget.ACCENT -> it.copy(accentCustom = argb)
                    PickTarget.BACKGROUND -> it.copy(bgCustom = argb)
                    PickTarget.LYRICS -> it.copy(lyricsCustom = argb)
                    PickTarget.TEXT -> it.copy(textCustom = argb)
                }
            }
            picker = null
        }
    }
    if (naming) {
        NameDialog(
            title = "Guardar tema",
            confirmLabel = "Guardar",
            onDismiss = { naming = false },
        ) { name ->
            Appearance.saveTheme(name)
            naming = false
        }
    }
    val toDelete = deleting
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = Card2Color,
            title = { Text("¿Borrar el tema «$toDelete»?") },
            text = { Text("Tu apariencia actual no cambia.", color = TextDim) },
            confirmButton = {
                TextButton(onClick = {
                    Appearance.deleteTheme(toDelete)
                    deleting = null
                }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } },
        )
    }
}

// ---------- Piezas ----------

@Composable
private fun GroupTitle(text: String, hint: String? = null) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp)) {
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
}

@Composable
private fun Label(text: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
}

@Composable
private fun SwatchRow(content: LazyListScope.() -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun ChipRow(content: LazyListScope.() -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun SliderRow(
    title: String,
    value: String,
    current: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
    Slider(
        value = current.coerceIn(range.start, range.endInclusive),
        onValueChange = onChange,
        valueRange = range,
        colors = SliderDefaults.colors(thumbColor = AccentColor, activeTrackColor = AccentColor),
    )
}

/** Círculo de color para elegir. [ring] le pone borde, para colores muy oscuros. */
@Composable
private fun Swatch(color: Color, label: String?, selected: Boolean, ring: Boolean = false, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    if (selected) 3.dp else 1.dp,
                    if (selected) Color.White else Color.White.copy(alpha = if (ring) 0.3f else 0f),
                    CircleShape,
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = label,
                    tint = if (ring) Color.White else Color(0xFF111111),
                )
            }
        }
        if (label != null) Text(label, style = MaterialTheme.typography.labelSmall, color = TextDim)
    }
}

/** Círculo arcoíris: abre el selector de color libre. Si ya hay un color libre, lo muestra dentro. */
@Composable
private fun CustomSwatch(custom: Int, label: String?, onClick: () -> Unit) {
    val active = custom != 0
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Brush.sweepGradient(Rainbow))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(if (active) 30.dp else 22.dp)
                    .clip(CircleShape)
                    .background(if (active) Color(custom) else Color(0xFF15161B))
                    .border(if (active) 2.dp else 0.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (!active) Icon(Icons.Rounded.Add, contentDescription = "Elegir color", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        if (label != null) Text(label, style = MaterialTheme.typography.labelSmall, color = TextDim)
    }
}

private fun AppearanceSettings.previewAccent(): Color = if (accentCustom != 0) Color(accentCustom) else accent.color
private fun AppearanceSettings.previewBg(): Color = if (bgCustom != 0) Color(bgCustom) else bgTone.color

/** Tarjeta de un tema: una mini pantalla con sus colores, su nombre y qué significa. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThemeCard(theme: SavedTheme, onClick: () -> Unit, onLongClick: () -> Unit) {
    val t = theme.settings
    val accent = t.previewAccent()
    val bg = t.previewBg()
    val minimal = t.style == DesignStyle.MINIMAL
    val round = t.coverShape == CoverShape.CIRCLE || t.coverShape == CoverShape.DISC
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier
            .width(104.dp)
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(9.dp))) {
            val w = size.width
            val h = size.height
            drawRect(bg)
            if (!minimal) {
                rotate(-32f, Offset(w * 0.85f, h * 0.5f)) {
                    drawRect(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent) + IridescentColors.map { it.copy(alpha = 0.4f) } + listOf(Color.Transparent),
                            startX = w * 0.7f,
                            endX = w,
                        ),
                        Offset(w * 0.7f, -h),
                        Size(w * 0.3f, h * 3f),
                    )
                }
            }
            // Portada y dos renglones de texto.
            val side = h * 0.5f
            val top = h * 0.25f
            if (round) {
                drawCircle(accent, radius = side / 2f, center = Offset(10f + side / 2f, top + side / 2f))
            } else {
                drawRoundRect(accent, Offset(10f, top), Size(side, side), CornerRadius(6f, 6f))
            }
            drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(22f + side, top + 4f), Size(w * 0.36f, 6f), CornerRadius(3f, 3f))
            drawRoundRect(Color.White.copy(alpha = 0.4f), Offset(22f + side, top + side - 12f), Size(w * 0.24f, 6f), CornerRadius(3f, 3f))
        }
        Spacer(Modifier.height(6.dp))
        Text(theme.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(theme.gloss, style = MaterialTheme.typography.labelSmall, color = TextDim, maxLines = 1)
    }
}

/** Selector de color libre: tono, intensidad y brillo, con vista previa. */
@Composable
private fun ColorPickerDialog(
    title: String,
    initial: Color,
    minValue: Float,
    maxValue: Float,
    onDismiss: () -> Unit,
    onPick: (Color) -> Unit,
) {
    val start = remember {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initial.toArgb(), it) }
    }
    var hue by remember { mutableFloatStateOf(start[0].coerceIn(0f, 360f)) }
    var sat by remember { mutableFloatStateOf(start[1].coerceIn(0f, 1f)) }
    var value by remember { mutableFloatStateOf(start[2].coerceIn(minValue, maxValue)) }
    val color = Color.hsv(hue.coerceIn(0f, 360f), sat.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
    val bar = RoundedCornerShape(5.dp)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Card2Color,
        title = { Text(title) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(String.format("#%06X", color.toArgb() and 0xFFFFFF), fontWeight = FontWeight.SemiBold)
                        Text("Así se verá", style = MaterialTheme.typography.bodySmall, color = TextDim)
                    }
                }
                Spacer(Modifier.height(14.dp))

                Text("Tono", style = MaterialTheme.typography.labelLarge)
                Box(
                    Modifier.fillMaxWidth().height(10.dp).clip(bar)
                        .background(Brush.horizontalGradient((0..6).map { Color.hsv(it * 60f, 1f, 1f) }))
                )
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)

                Text("Intensidad", style = MaterialTheme.typography.labelLarge)
                Box(
                    Modifier.fillMaxWidth().height(10.dp).clip(bar)
                        .background(Brush.horizontalGradient(listOf(Color.hsv(hue, 0f, value), Color.hsv(hue, 1f, value))))
                )
                Slider(value = sat, onValueChange = { sat = it }, valueRange = 0f..1f)

                Text("Brillo", style = MaterialTheme.typography.labelLarge)
                Box(
                    Modifier.fillMaxWidth().height(10.dp).clip(bar)
                        .background(Brush.horizontalGradient(listOf(Color.hsv(hue, sat, minValue), Color.hsv(hue, sat, maxValue))))
                )
                Slider(value = value, onValueChange = { value = it }, valueRange = minValue..maxValue)
            }
        },
        confirmButton = { TextButton(onClick = { onPick(color) }) { Text("Usar este color") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun StylePreview(style: DesignStyle, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val accent = AccentColor
    Column(
        modifier
            .clip(shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) accent else Color.White.copy(alpha = 0.12f), shape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Mini pantalla de ejemplo dibujada con el estilo.
        val bgTop = BgTop
        val bgBase = BgColor
        val minimalBg = MinimalBg
        val minimalCard = MinimalCard
        Canvas(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp))) {
            val w = size.width
            val h = size.height
            if (style == DesignStyle.MINIMAL) {
                drawRect(minimalBg)
                for (r in 0 until 2) for (c in 0 until 2) {
                    val x = 8f + c * (w / 2f)
                    val y = 8f + r * (h / 2f)
                    drawRoundRect(minimalCard, Offset(x, y), Size(w / 2f - 14f, h / 2f - 14f), CornerRadius(10f, 10f))
                    drawRoundRect(accent.copy(alpha = 0.9f), Offset(x + 8f, y + 10f), Size(22f, 16f), CornerRadius(4f, 4f))
                }
            } else {
                drawRect(Brush.verticalGradient(listOf(bgTop, bgBase)))
                rotate(-32f, Offset(w * 0.8f, h * 0.5f)) {
                    drawRect(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent) + IridescentColors.map { it.copy(alpha = 0.35f) } + listOf(Color.Transparent),
                            startX = w * 0.65f,
                            endX = w * 0.95f,
                        ),
                        Offset(w * 0.65f, -h),
                        Size(w * 0.3f, h * 3f),
                    )
                }
                for (r in 0 until 2) for (c in 0 until 2) {
                    val x = 8f + c * (w / 2f)
                    val y = 8f + r * (h / 2f)
                    drawRoundRect(Color.White.copy(alpha = 0.07f), Offset(x, y), Size(w / 2f - 14f, h / 2f - 14f), CornerRadius(10f, 10f))
                    drawRoundRect(
                        Brush.linearGradient(IridescentColors, Offset(x + 8f, y + 10f), Offset(x + 30f, y + 26f)),
                        Offset(x + 8f, y + 10f),
                        Size(22f, 16f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            style.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else TextMain,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
