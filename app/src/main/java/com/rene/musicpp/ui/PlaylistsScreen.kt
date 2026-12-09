package com.rene.musicpp.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rene.musicpp.data.Playlist
import com.rene.musicpp.data.Song
import com.rene.musicpp.ui.theme.AccentColor
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.util.norm

@Composable
fun PlaylistsScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val songs by vm.songs.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Playlist?>(null) }
    var deleting by remember { mutableStateOf<Playlist?>(null) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Playlists", "${playlists.size} playlists") {
            IconButton(onClick = { creating = true }) { Icon(Icons.Rounded.Add, contentDescription = "Nueva playlist") }
        }
        if (playlists.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                title = "Aún no tienes playlists",
                message = "Crea una y agrega canciones con el botón + o desde el menú ⋮ de cada canción.",
                actionLabel = "Nueva playlist",
                onAction = { creating = true },
            )
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(playlists, key = { it.id }) { p ->
                    val list = remember(p, songs) { vm.songsOf(p) }
                    var menu by remember { mutableStateOf(false) }
                    ListItem(
                        headlineContent = { Text(p.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text("Playlist • ${list.size} canciones", color = TextDim) },
                        leadingContent = { Artwork(list.firstOrNull()?.artUri, Modifier.size(56.dp)) },
                        trailingContent = {
                            Box {
                                IconButton(onClick = { menu = true }) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "Opciones", tint = TextDim)
                                }
                                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                    DropdownMenuItem(text = { Text("Renombrar") }, onClick = { menu = false; renaming = p })
                                    DropdownMenuItem(text = { Text("Eliminar") }, onClick = { menu = false; deleting = p })
                                }
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { onOpen(p.id) },
                    )
                }
            }
        }
    }

    if (creating) {
        NameDialog(title = "Nueva playlist", confirmLabel = "Crear", onDismiss = { creating = false }) { name ->
            creating = false
            onOpen(vm.createPlaylist(name))
        }
    }
    renaming?.let { p ->
        NameDialog(title = "Renombrar playlist", confirmLabel = "Guardar", initial = p.name, onDismiss = { renaming = null }) { name ->
            vm.renamePlaylist(p.id, name)
            renaming = null
        }
    }
    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("¿Eliminar «${p.name}»?") },
            text = { Text("Solo se borra la playlist. Tus canciones se quedan en el celular.") },
            confirmButton = {
                TextButton(onClick = { vm.deletePlaylist(p.id); deleting = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
fun PlaylistDetailScreen(vm: MainViewModel, playlistId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    val allSongs by vm.songs.collectAsStateWithLifecycle()
    val player by vm.player.collectAsStateWithLifecycle()

    val playlist = playlists.find { it.id == playlistId }
    if (playlist == null) {
        LaunchedEffect(playlistId) { onBack() }
        return
    }
    val list = remember(playlist, allSongs) { vm.songsOf(playlist) }
    var picking by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var addTarget by remember { mutableStateOf<List<Song>?>(null) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = playlist.name,
            subtitle = "${list.size} canciones",
            navigation = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás") }
            },
        ) {
            IconButton(onClick = { renaming = true }) { Icon(Icons.Rounded.Edit, contentDescription = "Renombrar") }
            IconButton(onClick = { picking = true }) { Icon(Icons.Rounded.Add, contentDescription = "Agregar canciones") }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(onClick = { vm.playSongs(list, 0, shuffle = false) }, enabled = list.isNotEmpty()) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reproducir")
            }
            OutlinedButton(onClick = { vm.playSongs(list, shuffle = true) }, enabled = list.isNotEmpty()) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Aleatorio")
            }
        }
        if (list.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                title = "Playlist vacía",
                message = "Agrega canciones para empezar.",
                actionLabel = "Agregar canciones",
                onAction = { picking = true },
            )
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                itemsIndexed(list, key = { _, s -> s.key }) { i, s ->
                    val actions = buildList {
                        add(SongMenuAction("Reproducir a continuación") { vm.playNext(s) })
                        add(SongMenuAction("Agregar a la cola") { vm.addToQueue(s) })
                        add(SongMenuAction("Agregar a otra playlist…") { addTarget = listOf(s) })
                        if (i > 0) add(SongMenuAction("Subir") { vm.moveInPlaylist(playlist.id, s.key, -1) })
                        if (i < list.lastIndex) add(SongMenuAction("Bajar") { vm.moveInPlaylist(playlist.id, s.key, 1) })
                        add(SongMenuAction("Quitar de la playlist") {
                            vm.removeFromPlaylist(playlist.id, s.key)
                            Toast.makeText(context, "Quitada de «${playlist.name}»", Toast.LENGTH_SHORT).show()
                        })
                    }
                    SongRow(
                        song = s,
                        isCurrent = s.key == player.nowPlaying?.key,
                        onClick = { vm.playSongs(list, i) },
                        menu = actions,
                    )
                }
            }
        }
    }

    if (picking) {
        SongPickerSheet(
            songs = allSongs,
            alreadyIn = playlist.songKeys.toSet(),
            onDismiss = { picking = false },
        ) { keys ->
            val n = vm.addToPlaylist(playlist.id, keys)
            Toast.makeText(context, "$n canciones agregadas", Toast.LENGTH_SHORT).show()
        }
    }
    if (renaming) {
        NameDialog(title = "Renombrar playlist", confirmLabel = "Guardar", initial = playlist.name, onDismiss = { renaming = false }) { name ->
            vm.renamePlaylist(playlist.id, name)
            renaming = false
        }
    }
    addTarget?.let { target -> AddToPlaylistSheet(vm, target) { addTarget = null } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongPickerSheet(
    songs: List<Song>,
    alreadyIn: Set<String>,
    onDismiss: () -> Unit,
    onAdd: (List<String>) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf<String>()) }
    val filtered = remember(songs, query) {
        val q = query.norm()
        if (q.isEmpty()) songs else songs.filter { it.searchText.contains(q) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Agregar canciones",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                enabled = selected.isNotEmpty(),
                onClick = {
                    onAdd(songs.filter { it.key in selected }.map { it.key })
                    onDismiss()
                },
            ) { Text("Agregar (${selected.size})") }
        }
        SearchField(query, { query = it }, "Buscar")
        LazyColumn(Modifier.fillMaxHeight(0.85f)) {
            items(filtered, key = { it.id }) { s ->
                val already = s.key in alreadyIn
                val checked = already || s.key in selected
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !already) {
                            selected = if (s.key in selected) selected - s.key else selected + s.key
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = checked, onCheckedChange = null, enabled = !already)
                    Spacer(Modifier.width(8.dp))
                    Artwork(s.artUri, Modifier.size(40.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            s.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (already) TextDim else if (s.key in selected) AccentColor else Color.White,
                        )
                        Text(
                            if (already) "Ya está en la playlist" else s.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
