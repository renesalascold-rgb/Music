package com.rene.musicpp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.background
import androidx.compose.material3.LocalTextStyle
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import com.rene.musicpp.ui.theme.Appearance
import com.rene.musicpp.ui.theme.BgColor
import com.rene.musicpp.ui.theme.CoverShape
import com.rene.musicpp.ui.theme.LyricsTextColor
import com.rene.musicpp.ui.theme.coverShapeFor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.rene.musicpp.data.Lyrics
import com.rene.musicpp.ui.theme.AccentColor
import com.rene.musicpp.ui.theme.AuroraBackground
import com.rene.musicpp.ui.theme.MintColor
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.ui.theme.TextMain
import com.rene.musicpp.ui.theme.glass
import com.rene.musicpp.util.formatTime
import kotlinx.coroutines.delay

private val LyricShadow = Shadow(color = Color.Black.copy(alpha = 0.7f), offset = Offset(0f, 2f), blurRadius = 8f)

private enum class PlayerSheet { Queue, Equalizer, Timer, AddToPlaylist }

@Composable
fun PlayerScreen(vm: MainViewModel, onClose: () -> Unit) {
    val state by vm.player.collectAsStateWithLifecycle()
    // La posición se pasa como State: solo la barra y la letra se actualizan cada instante.
    val position = vm.position.collectAsStateWithLifecycle()
    val lyrics by vm.lyrics.collectAsStateWithLifecycle()
    val lyricsLoading by vm.lyricsLoading.collectAsStateWithLifecycle()
    val timerEnd by vm.sleepTimerEndsAt.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val np = state.nowPlaying
    val isFavorite = np != null && np.key in favorites

    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<PlayerSheet?>(null) }

    BackHandler(onBack = onClose)

    val now by produceState(System.currentTimeMillis(), timerEnd) {
        while (timerEnd != null) {
            value = System.currentTimeMillis()
            delay(1000)
        }
    }

    AuroraBackground(
        Modifier
            .fillMaxSize()
            // Evita que los toques pasen a la pantalla de abajo.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        intensity = if (showLyrics) 0.7f else 1.6f,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Cerrar", modifier = Modifier.size(32.dp))
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Reproduciendo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (!np?.album.isNullOrBlank()) {
                        Text(
                            np?.album.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = { sheet = PlayerSheet.Queue }) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Cola")
                }
            }

            Box(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (showLyrics) {
                    // Panel oscuro detrás de la letra para que nunca se pierda en el fondo.
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.Black.copy(alpha = if (Appearance.isMinimal) 0f else 0.55f))
                            .padding(horizontal = 16.dp)
                    ) {
                        LyricsView(lyrics, position, lyricsLoading, onSeek = vm::seekTo, modifier = Modifier.fillMaxSize())
                    }
                } else {
                    // Forma de la portada: Ajustes → Apariencia. «Disco que gira» da vueltas mientras suena.
                    val isDisc = Appearance.current.coverShape == CoverShape.DISC
                    val frame = coverShapeFor(22.dp)
                    val spin = remember { Animatable(0f) }
                    LaunchedEffect(isDisc, state.isPlaying) {
                        if (isDisc && state.isPlaying) {
                            while (true) {
                                spin.animateTo(spin.value + 360f, tween(durationMillis = 26000, easing = LinearEasing))
                            }
                        }
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .graphicsLayer { rotationZ = if (isDisc) spin.value % 360f else 0f }
                            .glass(frame, fill = Color.White.copy(alpha = 0.04f), border = Color.White.copy(alpha = 0.22f))
                            .padding(1.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Artwork(np?.artUri, Modifier.fillMaxSize(), corner = 21.dp, iconSize = 96.dp, sizePx = 900)
                        if (isDisc) {
                            // El centro del disco.
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(BgColor)
                                    .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { np?.let { vm.toggleFavorite(it.key) } }, enabled = np != null) {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritas" else "Agregar a favoritas",
                        tint = if (isFavorite) Color(0xFFFF8AD8) else TextMain,
                    )
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        (np?.title ?: "Nada sonando").let { if (Appearance.current.titleCaps) it.uppercase() else it },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        np?.artist.orEmpty().let { if (Appearance.current.titleCaps) it.uppercase() else it },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDim,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { sheet = PlayerSheet.AddToPlaylist }, enabled = np != null) {
                    Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Agregar a playlist")
                }
            }

            Spacer(Modifier.height(12.dp))
            SeekBar(position, state.durationMs, vm::seekTo)

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = vm::previous, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", modifier = Modifier.size(42.dp))
                }
                GlowPlayButton(isPlaying = state.isPlaying, onClick = vm::togglePlay)
                IconButton(onClick = vm::next, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Siguiente", modifier = Modifier.size(42.dp))
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ToolButton(Icons.Rounded.Shuffle, "Aleatorio", active = state.shuffle, onClick = vm::toggleShuffle)
                ToolButton(
                    if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    when (state.repeatMode) {
                        Player.REPEAT_MODE_ONE -> "Una"
                        Player.REPEAT_MODE_ALL -> "Todas"
                        else -> "Repetir"
                    },
                    active = state.repeatMode != Player.REPEAT_MODE_OFF,
                    onClick = vm::cycleRepeat,
                )
                ToolButton(Icons.Rounded.ChatBubbleOutline, "Letra", active = showLyrics) { showLyrics = !showLyrics }
                ToolButton(Icons.Rounded.Equalizer, "Ecualizador") { sheet = PlayerSheet.Equalizer }
                val timerEndValue = timerEnd
                ToolButton(
                    Icons.Rounded.Timer,
                    if (timerEndValue != null) formatTime(timerEndValue - now) else "Dormir",
                    active = timerEndValue != null,
                ) { sheet = PlayerSheet.Timer }
            }
        }
    }

    when (sheet) {
        PlayerSheet.Queue -> QueueSheet(vm) { sheet = null }
        PlayerSheet.Equalizer -> EqualizerSheet(vm) { sheet = null }
        PlayerSheet.Timer -> TimerSheet(vm, now) { sheet = null }
        PlayerSheet.AddToPlaylist -> {
            val song = remember { vm.currentSong() }
            if (song != null) AddToPlaylistSheet(vm, listOf(song)) { sheet = null }
            else LaunchedEffect(Unit) { sheet = null }
        }
        null -> Unit
    }
}

@Composable
private fun SeekBar(position: State<Long>, durationMs: Long, onSeek: (Long) -> Unit) {
    var dragging by remember { mutableStateOf<Float?>(null) }
    val duration = durationMs.coerceAtLeast(1L)
    val fraction = dragging ?: (position.value.toFloat() / duration).coerceIn(0f, 1f)
    Slider(
        value = fraction,
        onValueChange = { dragging = it },
        onValueChangeFinished = {
            dragging?.let { onSeek((it * duration).toLong()) }
            dragging = null
        },
        colors = SliderDefaults.colors(
            thumbColor = Color(0xFFE9E2FF),
            activeTrackColor = Color.White.copy(alpha = 0.85f),
            inactiveTrackColor = Color.White.copy(alpha = 0.18f),
        ),
    )
    Row(Modifier.fillMaxWidth()) {
        val shown = dragging?.let { (it * duration).toLong() } ?: position.value
        Text(formatTime(shown), style = MaterialTheme.typography.labelSmall, color = TextDim)
        Spacer(Modifier.weight(1f))
        Text(formatTime(durationMs), style = MaterialTheme.typography.labelSmall, color = TextDim)
    }
}

@Composable
private fun ToolButton(icon: ImageVector, label: String, active: Boolean = false, onClick: () -> Unit) {
    Column(
        Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = if (active) MintColor else Color.White.copy(alpha = 0.85f))
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) MintColor else TextDim, maxLines = 1)
    }
}

@Composable
fun LyricsView(
    lyrics: Lyrics,
    position: State<Long>,
    loading: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (lyrics) {
        is Lyrics.Synced -> {
            val lines = lyrics.lines
            val fontSp = Appearance.current.lyricsSize.sp
            val base = LyricsTextColor
            val family = Appearance.current.lyricsFont.family
            val weight = if (Appearance.current.lyricsBold) FontWeight.Bold else FontWeight.Normal
            // Solo cambia cuando cambia la línea, no cada cuarto de segundo.
            val current by remember(lines) {
                derivedStateOf { lines.indexOfLast { it.timeMs <= position.value } }
            }
            val listState = rememberLazyListState()
            LaunchedEffect(current) {
                if (current >= 0) listState.animateScrollToItem(current)
            }
            LazyColumn(
                state = listState,
                modifier = modifier,
                contentPadding = PaddingValues(top = 120.dp, bottom = 260.dp),
            ) {
                itemsIndexed(lines) { i, line ->
                    Text(
                        line.text.ifBlank { "♪" },
                        fontSize = fontSp.sp,
                        lineHeight = (fontSp + 9).sp,
                        fontWeight = weight,
                        fontFamily = family,
                        style = LocalTextStyle.current.copy(shadow = LyricShadow),
                        color = when {
                            i == current -> base
                            i < current -> base.copy(alpha = 0.55f)
                            else -> base.copy(alpha = 0.62f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onSeek(line.timeMs) }
                            .padding(vertical = 8.dp),
                    )
                }
            }
        }

        is Lyrics.Plain -> {
            val fontSp = Appearance.current.lyricsSize.sp - 2
            Text(
                lyrics.text,
                fontSize = fontSp.sp,
                lineHeight = (fontSp + 10).sp,
                color = LyricsTextColor,
                fontFamily = Appearance.current.lyricsFont.family,
                style = LocalTextStyle.current.copy(shadow = LyricShadow),
                fontWeight = if (Appearance.current.lyricsBold) FontWeight.SemiBold else FontWeight.Normal,
                modifier = modifier.verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
            )
        }

        Lyrics.None -> {
            Column(
                modifier,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator()
                } else {
                    Text("No encontré la letra de esta canción", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Pon un archivo .lrc con el mismo nombre que la canción en tu carpeta de letras (Ajustes), o guarda la letra dentro del MP3.",
                        color = TextDim,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QueueSheet(vm: MainViewModel, onDismiss: () -> Unit) {
    val state by vm.player.collectAsStateWithLifecycle()
    val queue = state.queue
    val startAt = remember { queue.indexOfFirst { it.index == state.currentIndex }.coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startAt)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Text(
            "Cola de reproducción",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Text(
            if (state.shuffle) "${queue.size} canciones • en orden aleatorio" else "${queue.size} canciones",
            style = MaterialTheme.typography.bodySmall,
            color = TextDim,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        LazyColumn(state = listState, modifier = Modifier.fillMaxHeight(0.8f)) {
            itemsIndexed(queue, key = { _, e -> e.index }) { pos, e ->
                val isCurrent = e.index == state.currentIndex
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { vm.skipToQueue(e.index) }
                        .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Artwork(e.artUri, Modifier.size(40.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            e.title,
                            color = if (isCurrent) AccentColor else TextMain,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(e.artist, style = MaterialTheme.typography.bodySmall, color = TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (!state.shuffle) {
                        IconButton(onClick = { vm.moveQueue(e.index, e.index - 1) }, enabled = pos > 0) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Subir")
                        }
                        IconButton(onClick = { vm.moveQueue(e.index, e.index + 1) }, enabled = pos < queue.lastIndex) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Bajar")
                        }
                    }
                    IconButton(onClick = { vm.removeFromQueue(e.index) }, enabled = !isCurrent) {
                        Icon(Icons.Rounded.Close, contentDescription = "Quitar de la cola")
                    }
                }
            }
        }
    }
}

private val PRESET_NAMES = mapOf(
    "Normal" to "Normal",
    "Classical" to "Clásica",
    "Dance" to "Dance",
    "Flat" to "Plano",
    "Folk" to "Folk",
    "Heavy Metal" to "Metal",
    "Hip Hop" to "Hip hop",
    "Jazz" to "Jazz",
    "Pop" to "Pop",
    "Rock" to "Rock",
)

private fun hzLabel(hz: Int): String =
    if (hz >= 1000) {
        val k = hz / 1000f
        if (k % 1f == 0f) "${k.toInt()} kHz" else "%.1f kHz".format(k)
    } else {
        "$hz Hz"
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EqualizerSheet(vm: MainViewModel, onDismiss: () -> Unit) {
    val eq by vm.equalizer.collectAsStateWithLifecycle()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ecualizador", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Switch(checked = eq.enabled, onCheckedChange = vm::setEqEnabled, enabled = eq.available)
            }
            if (!eq.available) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "El ecualizador aparece cuando empieza a sonar una canción. Si no aparece, tu celular no lo permite.",
                    color = TextDim,
                )
            } else {
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(eq.presets) { i, name ->
                        FilterChip(
                            selected = eq.preset == i,
                            onClick = { vm.useEqPreset(i) },
                            label = { Text(PRESET_NAMES[name] ?: name) },
                            enabled = eq.enabled,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                eq.bands.forEach { band ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(hzLabel(band.centerHz), style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(64.dp))
                        Slider(
                            value = band.level.toFloat(),
                            onValueChange = { vm.setEqBand(band.index, it.toInt()) },
                            valueRange = eq.minLevel.toFloat()..eq.maxLevel.toFloat(),
                            enabled = eq.enabled,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "%+.0f dB".format(band.level / 100f),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextDim,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(56.dp),
                        )
                    }
                }
                TextButton(onClick = vm::resetEq, enabled = eq.enabled) { Text("Restablecer") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimerSheet(vm: MainViewModel, now: Long, onDismiss: () -> Unit) {
    val end by vm.sleepTimerEndsAt.collectAsStateWithLifecycle()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(bottom = 24.dp)) {
            Text(
                "Temporizador para dormir",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            val endValue = end
            if (endValue != null) {
                Text(
                    "La música se detiene en ${formatTime(endValue - now)}",
                    color = AccentColor,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
                TextButton(onClick = { vm.cancelSleepTimer() }, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text("Cancelar temporizador")
                }
            } else {
                Text(
                    "Al terminar, el volumen baja poco a poco y la música se pausa.",
                    color = TextDim,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            listOf(5, 15, 30, 45, 60, 90).forEach { minutes ->
                ListItem(
                    headlineContent = { Text("$minutes minutos") },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable {
                        vm.startSleepTimer(minutes)
                        onDismiss()
                    },
                )
            }
        }
    }
}
