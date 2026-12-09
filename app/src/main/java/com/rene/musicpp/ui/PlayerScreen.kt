package com.rene.musicpp.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.rene.musicpp.ui.theme.BgColor
import com.rene.musicpp.ui.theme.PlayerTop
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.util.formatTime
import kotlinx.coroutines.delay

private enum class PlayerSheet { Queue, Equalizer, Timer, AddToPlaylist }

@Composable
fun PlayerScreen(vm: MainViewModel, onClose: () -> Unit) {
    val state by vm.player.collectAsStateWithLifecycle()
    val position by vm.position.collectAsStateWithLifecycle()
    val lyrics by vm.lyrics.collectAsStateWithLifecycle()
    val lyricsLoading by vm.lyricsLoading.collectAsStateWithLifecycle()
    val timerEnd by vm.sleepTimerEndsAt.collectAsStateWithLifecycle()
    val np = state.nowPlaying

    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<PlayerSheet?>(null) }
    var dragging by remember { mutableStateOf<Float?>(null) }

    val now by produceState(System.currentTimeMillis(), timerEnd) {
        while (timerEnd != null) {
            value = System.currentTimeMillis()
            delay(1000)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PlayerTop, BgColor, BgColor)))
            // Evita que los toques pasen a la pantalla de abajo.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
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
                    Text("REPRODUCIENDO", style = MaterialTheme.typography.labelSmall, color = TextDim, letterSpacing = 1.5.sp)
                    Text(
                        np?.album.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { sheet = PlayerSheet.Queue }) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Cola")
                }
            }

            Box(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (showLyrics) {
                    LyricsView(lyrics, position, lyricsLoading, onSeek = vm::seekTo, modifier = Modifier.fillMaxSize())
                } else {
                    Artwork(
                        np?.artUri,
                        Modifier.fillMaxWidth().aspectRatio(1f),
                        corner = 10.dp,
                        iconSize = 96.dp,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        np?.title ?: "Nada sonando",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        np?.artist.orEmpty(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { sheet = PlayerSheet.AddToPlaylist }, enabled = np != null) {
                    Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Agregar a playlist")
                }
            }

            val duration = state.durationMs.coerceAtLeast(1L)
            val fraction = dragging ?: (position.toFloat() / duration).coerceIn(0f, 1f)
            Slider(
                value = fraction,
                onValueChange = { dragging = it },
                onValueChangeFinished = {
                    dragging?.let { vm.seekTo((it * duration).toLong()) }
                    dragging = null
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                ),
            )
            Row(Modifier.fillMaxWidth()) {
                val shown = dragging?.let { (it * duration).toLong() } ?: position
                Text(formatTime(shown), style = MaterialTheme.typography.labelSmall, color = TextDim)
                Spacer(Modifier.weight(1f))
                Text(formatTime(state.durationMs), style = MaterialTheme.typography.labelSmall, color = TextDim)
            }

            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = vm::toggleShuffle) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Aleatorio",
                        tint = if (state.shuffle) AccentColor else Color.White,
                    )
                }
                IconButton(onClick = vm::previous, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Anterior", modifier = Modifier.size(40.dp))
                }
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = vm::togglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pausar" else "Reproducir",
                        tint = Color.Black,
                        modifier = Modifier.size(40.dp),
                    )
                }
                IconButton(onClick = vm::next, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Siguiente", modifier = Modifier.size(40.dp))
                }
                IconButton(onClick = vm::cycleRepeat) {
                    Icon(
                        if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repetir",
                        tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) AccentColor else Color.White,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                ToolButton(Icons.Rounded.FormatQuote, "Letra", active = showLyrics) { showLyrics = !showLyrics }
                ToolButton(Icons.Rounded.Equalizer, "Ecualizador") { sheet = PlayerSheet.Equalizer }
                val timerEndValue = timerEnd
                ToolButton(
                    Icons.Rounded.Timer,
                    if (timerEndValue != null) formatTime(timerEndValue - now) else "Temporizador",
                    active = timerEndValue != null,
                ) { sheet = PlayerSheet.Timer }
            }
            Spacer(Modifier.height(16.dp))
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
private fun ToolButton(icon: ImageVector, label: String, active: Boolean = false, onClick: () -> Unit) {
    val tint = if (active) AccentColor else Color.White
    Column(
        Modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) AccentColor else TextDim)
    }
}

@Composable
fun LyricsView(
    lyrics: Lyrics,
    positionMs: Long,
    loading: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (lyrics) {
        is Lyrics.Synced -> {
            val lines = lyrics.lines
            val current = remember(positionMs, lines) { lines.indexOfLast { it.timeMs <= positionMs } }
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
                        fontSize = 22.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            i == current -> Color.White
                            i < current -> Color.White.copy(alpha = 0.45f)
                            else -> Color.White.copy(alpha = 0.3f)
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
            Text(
                lyrics.text,
                fontSize = 20.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.SemiBold,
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
                            color = if (isCurrent) AccentColor else Color.White,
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
