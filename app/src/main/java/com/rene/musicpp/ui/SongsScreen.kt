package com.rene.musicpp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rene.musicpp.data.Song
import com.rene.musicpp.util.norm

enum class SortMode(val label: String) {
    TITLE("Título"),
    ARTIST("Artista"),
    RECENT("Agregadas recientemente"),
}

fun sortSongs(list: List<Song>, mode: SortMode): List<Song> = when (mode) {
    SortMode.TITLE -> list.sortedBy { it.titleKey }
    SortMode.ARTIST -> list.sortedWith(compareBy<Song>({ it.artistKey }, { it.albumKey }, { it.titleKey }))
    SortMode.RECENT -> list.sortedByDescending { it.dateAdded }
}

@Composable
fun SongsScreen(vm: MainViewModel) {
    val library by vm.library.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val songs = library.songs

    var query by rememberSaveable { mutableStateOf("") }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }
    var sortMenu by remember { mutableStateOf(false) }
    val sort = SortMode.entries[sortIndex]

    val visible = remember(songs, query, sort) {
        val q = query.norm()
        sortSongs(if (q.isEmpty()) songs else songs.filter { it.searchText.contains(q) }, sort)
    }

    SongCollection(
        vm = vm,
        songs = visible,
        header = {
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
        },
        aboveList = {
            if (songs.isNotEmpty()) SearchField(query, { query = it }, "Buscar canción, artista o álbum")
        },
        empty = {
            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                songs.isEmpty() -> EmptyState(
                    icon = Icons.Rounded.LibraryMusic,
                    title = "No hay canciones visibles",
                    message = "Copia tu música al celular, o en «Carpetas» muestra las carpetas que estén ocultas.",
                    actionLabel = "Volver a buscar",
                    onAction = { vm.loadSongs(force = true) },
                )
                else -> EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = "Sin resultados",
                    message = "No hay canciones que coincidan con «$query».",
                )
            }
        },
    )
}

@Composable
fun FavoritesScreen(vm: MainViewModel) {
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val library by vm.library.collectAsStateWithLifecycle()
    val songs = remember(favorites, library) { vm.favoriteSongs(favorites) }

    SongCollection(
        vm = vm,
        songs = songs,
        header = { ScreenHeader("Favoritas", "${songs.size} canciones") },
        empty = {
            EmptyState(
                icon = Icons.Rounded.Favorite,
                title = "Aún no tienes favoritas",
                message = "Toca el corazón en el reproductor o usa el menú ⋮ de una canción.",
            )
        },
    )
}
