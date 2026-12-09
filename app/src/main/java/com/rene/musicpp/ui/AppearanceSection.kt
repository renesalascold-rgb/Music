package com.rene.musicpp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rene.musicpp.ui.theme.AccentChoice
import com.rene.musicpp.ui.theme.AccentColor
import com.rene.musicpp.ui.theme.Appearance
import com.rene.musicpp.ui.theme.BgColor
import com.rene.musicpp.ui.theme.BgTop
import com.rene.musicpp.ui.theme.DesignStyle
import com.rene.musicpp.ui.theme.IridescentColors
import com.rene.musicpp.ui.theme.LyricsColor
import com.rene.musicpp.ui.theme.LyricsFont
import com.rene.musicpp.ui.theme.LyricsSize
import com.rene.musicpp.ui.theme.LyricsTextColor
import com.rene.musicpp.ui.theme.MinimalBg
import com.rene.musicpp.ui.theme.MinimalCard
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.ui.theme.TextMain

/** Ajustes de diseño: estilo, color de acento, brillos y tamaño de la letra. Se aplican al instante. */
@Composable
fun AppearanceSection() {
    val s = Appearance.current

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

        Spacer(Modifier.height(18.dp))
        Text("Color de acento", style = MaterialTheme.typography.titleSmall)
        Text(s.accent.label, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(AccentChoice.entries.size) { i ->
            val choice = AccentChoice.entries[i]
            val selected = s.accent == choice
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(choice.color)
                    .then(if (selected) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                    .clickable { Appearance.update { it.copy(accent = choice) } },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) Icon(Icons.Rounded.Check, contentDescription = choice.label, tint = Color(0xFF111111))
            }
        }
    }

    Column(Modifier.padding(horizontal = 16.dp)) {
        if (s.style == DesignStyle.IRIDESCENT) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Brillos del fondo", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(
                    when {
                        s.glow < 0.05f -> "Apagados"
                        s.glow < 0.7f -> "Suaves"
                        s.glow < 1.2f -> "Normales"
                        else -> "Intensos"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextDim,
                )
            }
            Slider(
                value = s.glow,
                onValueChange = { v -> Appearance.update { it.copy(glow = v) } },
                valueRange = 0f..1.5f,
                colors = SliderDefaults.colors(thumbColor = AccentColor, activeTrackColor = AccentColor),
            )
        }

        Spacer(Modifier.height(16.dp))
        Text("Letra de las canciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

        // Vista previa en vivo, sobre el mismo panel oscuro del reproductor.
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1B1C24), Color(0xFF0E0F13))))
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
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(LyricsColor.entries.size) { i ->
            val choice = LyricsColor.entries[i]
            val selected = s.lyricsColor == choice
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(choice.color ?: AccentColor)
                        .then(if (selected) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                        .clickable { Appearance.update { it.copy(lyricsColor = choice) } },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF111111))
                }
                Text(choice.label, style = MaterialTheme.typography.labelSmall, color = TextDim)
            }
        }
    }

    Text("Fuente", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 16.dp))
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(LyricsFont.entries.size) { i ->
            val font = LyricsFont.entries[i]
            GlassChip(font.label, selected = s.lyricsFont == font, fontFamily = font.family) {
                Appearance.update { it.copy(lyricsFont = font) }
            }
        }
    }

    Text("Tamaño", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 16.dp))
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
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
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(LyricsColor.entries.size) { i ->
            val choice = LyricsColor.entries[i]
            val selected = s.appTextColor == choice
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(choice.color ?: AccentColor)
                        .then(if (selected) Modifier.border(3.dp, Color.White, CircleShape) else Modifier)
                        .clickable { Appearance.update { it.copy(appTextColor = choice) } },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF111111))
                }
                Text(choice.label, style = MaterialTheme.typography.labelSmall, color = TextDim)
            }
        }
    }
    Text("Fuente", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 16.dp))
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(LyricsFont.entries.size) { i ->
            val font = LyricsFont.entries[i]
            GlassChip(font.label, selected = s.appFontChoice == font, fontFamily = font.family) {
                Appearance.update { it.copy(appFontChoice = font) }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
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
        Canvas(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp))) {
            val w = size.width
            val h = size.height
            if (style == DesignStyle.MINIMAL) {
                drawRect(MinimalBg)
                for (r in 0 until 2) for (c in 0 until 2) {
                    val x = 8f + c * (w / 2f)
                    val y = 8f + r * (h / 2f)
                    drawRoundRect(MinimalCard, Offset(x, y), Size(w / 2f - 14f, h / 2f - 14f), CornerRadius(10f, 10f))
                    drawRoundRect(accent.copy(alpha = 0.9f), Offset(x + 8f, y + 10f), Size(22f, 16f), CornerRadius(4f, 4f))
                }
            } else {
                drawRect(Brush.verticalGradient(listOf(BgTop, BgColor)))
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
