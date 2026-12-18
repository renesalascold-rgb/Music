package com.rene.musicpp.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rene.musicpp.data.MusicFolder
import com.rene.musicpp.data.Song
import com.rene.musicpp.ui.theme.AccentColor
import com.rene.musicpp.ui.theme.Appearance
import com.rene.musicpp.ui.theme.Card2Color
import com.rene.musicpp.ui.theme.GlassFill
import com.rene.musicpp.ui.theme.GlassFillStrong
import com.rene.musicpp.ui.theme.IridescentBrush
import com.rene.musicpp.ui.theme.IridescentFolderIcon
import com.rene.musicpp.ui.theme.MintColor
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.ui.theme.TextMain
import com.rene.musicpp.ui.theme.coverShapeFor
import com.rene.musicpp.ui.theme.glass
import com.rene.musicpp.ui.theme.iridescentBorder
import com.rene.musicpp.util.formatTime

fun formatSize(bytes: Long): String = when {
    bytes >= 1_000_000_000L -> "%.1f GB".format(bytes / 1_000_000_000.0)
    bytes >= 1_000_000L -> "${bytes / 1_000_000} MB"
    bytes >= 1_000L -> "${bytes / 1_000} KB"
    else -> "$bytes B"
}

/** Portada del álbum. Se pide en el tamaño justo para no gastar memoria ni tiempo. */
@Composable
fun Artwork(
    uri: Uri?,
    modifier: Modifier = Modifier,
    corner: Dp = 8.dp,
    iconSize: Dp = 22.dp,
    sizePx: Int = 160,
) {
    val context = LocalContext.current
    // La forma (redondeada, cuadrada, círculo o disco) se elige en Ajustes → Apariencia.
    Box(
        modifier.clip(coverShapeFor(corner)).background(Card2Color),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = TextDim, modifier = Modifier.size(iconSize))
        if (uri != null) {
            val request = remember(uri, sizePx) {
                ImageRequest.Builder(context).data(uri).size(sizePx).build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = if (navigation != null) 4.dp else 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        navigation?.invoke()
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        actions()
    }
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, color = TextDim) },
        singleLine = true,
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextDim) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) { Icon(Icons.Rounded.Close, contentDescription = "Borrar") }
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = GlassFill,
            unfocusedContainerColor = GlassFill,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .glass(RoundedCornerShape(14.dp), fill = Color.Transparent),
    )
}

@Composable
fun GlassChip(label: String, selected: Boolean, fontFamily: FontFamily? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val base = Modifier.clip(shape)
    val styled = if (selected) {
        base.background(GlassFillStrong, shape).iridescentBorder(shape)
    } else {
        base.glass(shape)
    }
    Box(styled.clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, fontFamily = fontFamily, color = if (selected) TextMain else TextDim)
    }
}

@Composable
fun GlassButton(
    label: String,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(50)
    val base = if (highlighted) {
        modifier.clip(shape).background(GlassFillStrong, shape).iridescentBorder(shape)
    } else {
        modifier.glass(shape)
    }
    Row(
        base.clickable(enabled = enabled, onClick = onClick).padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (enabled) TextMain else TextDim)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (enabled) TextMain else TextDim)
    }
}

class SongMenuAction(val label: String, val onClick: () -> Unit)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SongRow(
    song: Song,
    isCurrent: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    menu: () -> List<SongMenuAction>,
    selectionMode: Boolean = false,
    selected: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    // Tamaño de fila y portadas: Ajustes → Apariencia → Formas y tamaños.
    val density = Appearance.current.density
    val showArt = Appearance.current.listArt
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (selected) GlassFillStrong else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 16.dp, end = 4.dp, top = density.pad.dp, bottom = density.pad.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showArt) {
            Box(Modifier.size(density.art.dp)) {
                Artwork(song.artUri, Modifier.matchParentSize())
                if (selected) {
                    Box(
                        Modifier.matchParentSize().clip(coverShapeFor(8.dp)).background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.Check, contentDescription = "Seleccionada", tint = MintColor) }
                }
            }
            Spacer(Modifier.width(12.dp))
        } else if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = "Seleccionada", tint = MintColor)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                song.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isCurrent) MintColor else TextMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${song.artist} • ${formatTime(song.durationMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextDim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!selectionMode) {
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Opciones", tint = TextDim)
                }
                if (expanded) {
                    DropdownMenu(expanded = true, onDismissRequest = { expanded = false }) {
                        menu().forEach { action ->
                            DropdownMenuItem(
                                text = { Text(action.label) },
                                onClick = {
                                    expanded = false
                                    action.onClick()
                                },
                            )
                        }
                    }
                }
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
    }
}

/** Mini reproductor. Lee la posición por su cuenta para que el resto de la pantalla no se redibuje. */
@Composable
fun MiniPlayer(vm: MainViewModel, onOpen: () -> Unit) {
    val state by vm.player.collectAsStateWithLifecycle()
    val position = vm.position.collectAsStateWithLifecycle()
    val np = state.nowPlaying ?: return
    val duration = state.durationMs
    Column(
        Modifier
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .glass(RoundedCornerShape(16.dp), fill = Card2Color.copy(alpha = 0.92f))
            .clickable(onClick = onOpen)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Artwork(np.artUri, Modifier.size(44.dp), corner = 8.dp, iconSize = 20.dp, sizePx = 128)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(np.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(np.artist, style = MaterialTheme.typography.bodySmall, color = TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = vm::togglePlay) {
                Icon(
                    if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (state.isPlaying) "Pausar" else "Reproducir",
                )
            }
            IconButton(onClick = vm::next) { Icon(Icons.Rounded.SkipNext, contentDescription = "Siguiente") }
        }
        // Barra tornasol: solo se vuelve a pintar, no a componer.
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .drawBehind {
                    val p = if (duration > 0) (position.value.toFloat() / duration).coerceIn(0f, 1f) else 0f
                    drawRect(Color.White.copy(alpha = 0.10f))
                    drawRect(IridescentBrush, size = Size(size.width * p, size.height))
                }
        )
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = TextDim, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = TextDim, textAlign = TextAlign.Center)
        if (actionLabel != null) {
            Spacer(Modifier.height(20.dp))
            GlassButton(actionLabel, null, onAction, highlighted = true)
        }
    }
}

@Composable
fun NameDialog(
    title: String,
    confirmLabel: String,
    initial: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Card2Color,
        title = { Text(title) },
        text = {
            OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, label = { Text("Nombre") })
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text.trim()) }, enabled = text.isNotBlank()) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun SheetTitle(text: String, subtitle: String? = null) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
        Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextDim)
    }
}

@Composable
private fun SheetRow(title: String, subtitle: String?, leading: @Composable () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SquareIcon(icon: ImageVector) {
    Box(Modifier.size(48.dp).glass(RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistSheet(vm: MainViewModel, songs: List<Song>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    val keys = remember(songs) { songs.map { it.key } }

    fun done(name: String, added: Int) {
        val msg = when (added) {
            0 -> "Ya estaba en «$name»"
            1 -> "Agregada a «$name»"
            else -> "$added canciones agregadas a «$name»"
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        onDismiss()
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        SheetTitle("Agregar a playlist", if (songs.size > 1) "${songs.size} canciones" else songs.firstOrNull()?.title)
        LazyColumn {
            item { SheetRow("Nueva playlist", null, { SquareIcon(Icons.Rounded.Add) }) { creating = true } }
            items(playlists, key = { it.id }) { p ->
                val first = remember(p) { vm.songsOf(p).firstOrNull() }
                SheetRow(p.name, "${p.songKeys.size} canciones", { Artwork(first?.artUri, Modifier.size(48.dp)) }) {
                    done(p.name, vm.addToPlaylist(p.id, keys))
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (creating) {
        NameDialog(title = "Nueva playlist", confirmLabel = "Crear", onDismiss = { creating = false }) { name ->
            val id = vm.createPlaylist(name)
            val added = vm.addToPlaylist(id, keys)
            creating = false
            done(name, added)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveToFolderSheet(vm: MainViewModel, songs: List<Song>, onDismiss: () -> Unit) {
    val library by vm.library.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    val targets = remember(library, songs) {
        library.folders.filter { f -> (!f.hidden || f.createdInApp) && songs.any { it.folder != f.path } }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        SheetTitle(
            if (songs.size == 1) "Mover «${songs.first().title}» a…" else "Mover ${songs.size} canciones a…",
            "Los archivos se mueven de verdad en tu celular. Android te pedirá permiso.",
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxHeight(0.75f)) {
            item { SheetRow("Nueva carpeta", "Se crea dentro de Música", { SquareIcon(Icons.Rounded.CreateNewFolder) }) { creating = true } }
            items(targets, key = { it.path }) { f ->
                SheetRow(
                    f.name,
                    "${f.songs.size} canciones • ${f.relativeDir ?: f.path}",
                    { IridescentFolderIcon(Modifier.size(width = 48.dp, height = 40.dp)) },
                ) {
                    vm.requestMove(songs, f)
                    onDismiss()
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (creating) {
        NameDialog(title = "Nueva carpeta", confirmLabel = "Crear y mover", onDismiss = { creating = false }) { name ->
            creating = false
            val folder = vm.createFolder(name)
            if (folder != null) {
                vm.requestMove(songs, folder)
                onDismiss()
            }
        }
    }
}

@Composable
private fun SelectionBar(
    count: Int,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onMove: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onFavorite: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Cancelar selección") }
        Text(
            if (count == 1) "1 seleccionada" else "$count seleccionadas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onSelectAll) { Icon(Icons.Rounded.SelectAll, contentDescription = "Seleccionar todo") }
        IconButton(onClick = onFavorite) { Icon(Icons.Rounded.Favorite, contentDescription = "Agregar a favoritas") }
        IconButton(onClick = onAddToPlaylist) { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Agregar a playlist") }
        IconButton(onClick = onMove) { Icon(Icons.Rounded.Folder, contentDescription = "Mover a carpeta") }
    }
}

/**
 * Lista de canciones reutilizable: botones Reproducir/Aleatorio, menú ⋮ de cada canción y
 * selección múltiple (mantén presionada una canción) para mover, agregar a playlist o a favoritas.
 */
@Composable
fun SongCollection(
    vm: MainViewModel,
    songs: List<Song>,
    header: @Composable () -> Unit,
    aboveList: @Composable () -> Unit = {},
    empty: @Composable () -> Unit = {},
    extraMenu: (Song, Int) -> List<SongMenuAction> = { _, _ -> emptyList() },
) {
    val context = LocalContext.current
    val nowKey by vm.nowPlayingKey.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var addTarget by remember { mutableStateOf<List<Song>?>(null) }
    var moveTarget by remember { mutableStateOf<List<Song>?>(null) }
    val selecting = selected.isNotEmpty()

    BackHandler(enabled = selecting) { selected = emptySet() }

    fun toggle(key: String) {
        selected = if (key in selected) selected - key else selected + key
    }
    fun selectedSongs() = songs.filter { it.key in selected }
    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    Column(Modifier.fillMaxSize()) {
        if (selecting) {
            SelectionBar(
                count = selected.size,
                onClose = { selected = emptySet() },
                onSelectAll = { selected = songs.mapTo(HashSet()) { it.key } },
                onMove = { moveTarget = selectedSongs(); selected = emptySet() },
                onAddToPlaylist = { addTarget = selectedSongs(); selected = emptySet() },
                onFavorite = { vm.addFavorites(selectedSongs().map { it.key }); selected = emptySet() },
            )
        } else {
            header()
        }
        aboveList()
        if (songs.isEmpty()) {
            empty()
        } else {
            if (!selecting) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlassButton("Reproducir", Icons.Rounded.PlayArrow, { vm.playSongs(songs, 0, shuffle = false) }, highlighted = true)
                    GlassButton("Aleatorio", Icons.Rounded.Shuffle, { vm.playSongs(songs, shuffle = true) })
                }
            }
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                itemsIndexed(songs, key = { _, s -> s.key }, contentType = { _, _ -> "song" }) { i, s ->
                    SongRow(
                        song = s,
                        isCurrent = s.key == nowKey,
                        selectionMode = selecting,
                        selected = s.key in selected,
                        onClick = { if (selecting) toggle(s.key) else vm.playSongs(songs, i) },
                        onLongClick = { toggle(s.key) },
                        menu = {
                            listOf(
                                SongMenuAction("Reproducir a continuación") { vm.playNext(s); toast("Sonará después de la actual") },
                                SongMenuAction("Agregar a la cola") { vm.addToQueue(s); toast("Agregada a la cola") },
                                SongMenuAction(if (s.key in favorites) "Quitar de favoritas" else "Agregar a favoritas") {
                                    vm.toggleFavorite(s.key)
                                },
                                SongMenuAction("Agregar a playlist…") { addTarget = listOf(s) },
                                SongMenuAction("Mover a carpeta…") { moveTarget = listOf(s) },
                                SongMenuAction("Seleccionar varias") { toggle(s.key) },
                            ) + extraMenu(s, i)
                        },
                    )
                }
            }
        }
    }

    addTarget?.let { target -> AddToPlaylistSheet(vm, target) { addTarget = null } }
    moveTarget?.let { target -> MoveToFolderSheet(vm, target) { moveTarget = null } }
}

/** Botón de play con brillo y borde tornasol, como en el diseño. */
@Composable
fun GlowPlayButton(isPlaying: Boolean, onClick: () -> Unit, size: Dp = 76.dp) {
    val icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
    val description = if (isPlaying) "Pausar" else "Reproducir"
    if (Appearance.isMinimal) {
        // Minimalista: círculo sólido del color de acento.
        Box(Modifier.size(size + 28.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(size).clip(CircleShape).background(AccentColor).clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = description, tint = Color(0xFF111111), modifier = Modifier.size(size * 0.5f))
            }
        }
        return
    }
    val density = LocalDensity.current
    val glowRadius = with(density) { (size * 0.95f).toPx() }
    val glowColor = AccentColor
    Box(
        Modifier
            .size(size + 28.dp)
            .drawBehind {
                drawCircle(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        listOf(glowColor.copy(alpha = 0.35f), Color.Transparent),
                        center = center,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .iridescentBorder(CircleShape, 2.dp)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = description, tint = TextMain, modifier = Modifier.size(size * 0.5f))
        }
    }
}

/** Tarjeta de carpeta para la cuadrícula de "Mis Carpetas". */
@Composable
fun FolderCard(
    folder: MusicFolder,
    onClick: () -> Unit,
    menu: () -> List<SongMenuAction>,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier
            .glass(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IridescentFolderIcon(Modifier.padding(top = 4.dp).size(width = 60.dp, height = 50.dp), dimmed = folder.hidden)
            Spacer(Modifier.weight(1f))
            val badge = when {
                folder.hidden -> "Oculta"
                folder.createdInApp && folder.songs.isEmpty() -> "Nueva"
                else -> null
            }
            if (badge != null) {
                Text(
                    badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                    modifier = Modifier.padding(top = 10.dp).glass(RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Box {
                IconButton(onClick = { expanded = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Opciones", tint = TextDim, modifier = Modifier.size(20.dp))
                }
                if (expanded) {
                    DropdownMenu(expanded = true, onDismissRequest = { expanded = false }) {
                        menu().forEach { action ->
                            DropdownMenuItem(text = { Text(action.label) }, onClick = { expanded = false; action.onClick() })
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            folder.name.uppercase(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (folder.hidden) TextDim else TextMain,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 10.dp),
        )
        Text(
            "${folder.songs.size} canciones • ${formatSize(folder.sizeBytes)}",
            style = MaterialTheme.typography.labelMedium,
            color = TextDim,
            maxLines = 1,
        )
    }
}
