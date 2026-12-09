package com.rene.musicpp.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rene.musicpp.data.Song
import com.rene.musicpp.util.norm

enum class SortMode(val label: String) {
    TITLE("Título"),
    ARTIST("Artista"),
    RECENT("Agregadas recientemente"),
}

@Composable
fun SongsScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val songs by vm.songs.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val player by vm.player.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }
    var sortMenu by remember { mutableStateOf(false) }
    var addTarget by remember { mutableStateOf<List<Song>?>(null) }
    val sort = SortMode.entries[sortIndex]

    val visible = remember(songs, query, sort) {
        val q = query.norm()
        val filtered = if (q.isEmpty()) songs else songs.filter { it.searchText.contains(q) }
        when (sort) {
            SortMode.TITLE -> filtered.sortedBy { it.title.norm() }
            SortMode.ARTIST -> filtered.sortedWith(
                compareBy<Song>({ it.artist.norm() }, { it.album.norm() }, { it.title.norm() })
            )
            SortMode.RECENT -> filtered.sortedByDescending { it.dateAdded }
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Canciones",
            subtitle = if (loading) "Buscando música…" else "${songs.size} canciones",
        ) {
            Box {
                IconButton(onClick = { sortMenu = true }) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Ordenar")
                }
                DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                    SortMode.entries.forEachIndexed { i, mode ->
                        DropdownMenuItem(
                            text = { Text(mode.label) },
                            onClick = {
                                sortIndex = i
                                sortMenu = false
                            },
                            trailingIcon = {
                                if (i == sortIndex) Icon(Icons.Rounded.Check, contentDescription = null)
                            },
                        )
                    }
                }
            }
            IconButton(onClick = { vm.loadSongs(force = true) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Volver a buscar canciones")
            }
        }

        when {
            loading && songs.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            songs.isEmpty() -> EmptyState(
                icon = Icons.Rounded.LibraryMusic,
                title = "No encontré canciones",
                message = "Copia tus MP3, M4A o FLAC al celular (por ejemplo en la carpeta Música) y vuelve a buscar.",
                actionLabel = "Volver a buscar",
                onAction = { vm.loadSongs(force = true) },
            )

            else -> {
                SearchField(query, { query = it }, "Buscar canción, artista o álbum")
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(onClick = { vm.playSongs(visible, 0, shuffle = false) }, enabled = visible.isNotEmpty()) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reproducir")
                    }
                    OutlinedButton(onClick = { vm.playSongs(visible, shuffle = true) }, enabled = visible.isNotEmpty()) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Aleatorio")
                    }
                }
                if (visible.isEmpty()) {
                    EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "Sin resultados",
                        message = "No hay canciones que coincidan con «$query».",
                    )
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        itemsIndexed(visible, key = { _, s -> s.id }) { i, s ->
                            SongRow(
                                song = s,
                                isCurrent = s.key == player.nowPlaying?.key,
                                onClick = { vm.playSongs(visible, i) },
                                menu = listOf(
                                    SongMenuAction("Reproducir a continuación") {
                                        vm.playNext(s)
                                        Toast.makeText(context, "Sonará después de la actual", Toast.LENGTH_SHORT).show()
                                    },
                                    SongMenuAction("Agregar a la cola") {
                                        vm.addToQueue(s)
                                        Toast.makeText(context, "Agregada a la cola", Toast.LENGTH_SHORT).show()
                                    },
                                    SongMenuAction("Agregar a playlist…") { addTarget = listOf(s) },
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    addTarget?.let { target -> AddToPlaylistSheet(vm, target) { addTarget = null } }
}
