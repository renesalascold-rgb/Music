package com.rene.musicpp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rene.musicpp.data.MusicFolder
import com.rene.musicpp.ui.theme.IridescentFolderIcon
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.ui.theme.TextMain
import com.rene.musicpp.ui.theme.glass
import com.rene.musicpp.util.norm

private enum class FolderFilter(val label: String) { VISIBLE("Visibles"), HIDDEN("Ocultas"), ALL("Todas"), CREATED("Creadas aquí") }
private enum class FolderSort(val label: String) { NAME("Nombre"), COUNT("Canciones"), RECENT("Recientes") }

private fun folderMenu(vm: MainViewModel, f: MusicFolder): List<SongMenuAction> = buildList {
    if (f.songs.isNotEmpty()) {
        add(SongMenuAction("Reproducir") { vm.playSongs(sortSongs(f.songs, SortMode.TITLE), 0, shuffle = false) })
        add(SongMenuAction("Aleatorio") { vm.playSongs(f.songs, shuffle = true) })
    }
    add(
        if (f.hidden) SongMenuAction("Mostrar carpeta") { vm.setFolderHidden(f.path, false) }
        else SongMenuAction("Ocultar carpeta") { vm.setFolderHidden(f.path, true) }
    )
    if (f.createdInApp && f.songs.isEmpty()) {
        add(SongMenuAction("Quitar carpeta vacía") { vm.forgetCreatedFolder(f.path) })
    }
}

@Composable
fun FoldersScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val library by vm.library.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }
    var grid by rememberSaveable { mutableStateOf(true) }
    var creating by remember { mutableStateOf(false) }
    val filter = FolderFilter.entries[filterIndex]
    val sort = FolderSort.entries[sortIndex]

    val folders = library.folders
    val visibleCount = remember(folders) { folders.count { !it.hidden } }
    val hiddenCount = folders.size - visibleCount
    val shown = remember(folders, query, filter, sort) {
        val q = query.norm()
        folders.asSequence()
            .filter {
                when (filter) {
                    FolderFilter.VISIBLE -> !it.hidden
                    FolderFilter.HIDDEN -> it.hidden
                    FolderFilter.ALL -> true
                    FolderFilter.CREATED -> it.createdInApp
                }
            }
            .filter { q.isEmpty() || it.nameKey.contains(q) || it.path.norm().contains(q) }
            .toList()
            .let { list ->
                when (sort) {
                    FolderSort.NAME -> list
                    FolderSort.COUNT -> list.sortedByDescending { it.songs.size }
                    FolderSort.RECENT -> list.sortedByDescending { it.lastAdded }
                }
            }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Mis Carpetas", "$visibleCount carpetas • ${library.songs.size} canciones") {
            IconButton(onClick = { creating = true }) {
                Icon(Icons.Rounded.CreateNewFolder, contentDescription = "Nueva carpeta")
            }
        }
        SearchField(query, { query = it }, "Buscar carpetas…")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(FolderFilter.entries.size) { i ->
                val f = FolderFilter.entries[i]
                val label = if (f == FolderFilter.HIDDEN && hiddenCount > 0) "${f.label} ($hiddenCount)" else f.label
                GlassChip(label, selected = i == filterIndex) { filterIndex = i }
            }
        }

        when {
            loading && folders.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(if (grid) 2 else 1),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                if (shown.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                if (filter == FolderFilter.HIDDEN) Icons.Rounded.VisibilityOff else Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = TextDim,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.size(12.dp))
                            Text(
                                when (filter) {
                                    FolderFilter.HIDDEN -> "No hay carpetas ocultas"
                                    FolderFilter.CREATED -> "Aún no creas carpetas aquí"
                                    else -> "No hay carpetas"
                                },
                                color = TextDim,
                            )
                        }
                    }
                }
                items(shown, key = { it.path }, contentType = { if (grid) "card" else "row" }) { f ->
                    if (grid) {
                        FolderCard(f, onClick = { onOpen(f.path) }, menu = { folderMenu(vm, f) })
                    } else {
                        FolderListRow(f, onClick = { onOpen(f.path) }, menu = { folderMenu(vm, f) })
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FolderFooter(
                        sort = sort,
                        grid = grid,
                        onNewFolder = { creating = true },
                        onCycleSort = { sortIndex = (sortIndex + 1) % FolderSort.entries.size },
                        onToggleView = { grid = !grid },
                    )
                }
            }
        }
    }

    if (creating) {
        NameDialog(title = "Nueva carpeta", confirmLabel = "Crear", onDismiss = { creating = false }) { name ->
            creating = false
            vm.createFolder(name)?.let { onOpen(it.path) }
        }
    }
}

@Composable
private fun FolderFooter(
    sort: FolderSort,
    grid: Boolean,
    onNewFolder: () -> Unit,
    onCycleSort: () -> Unit,
    onToggleView: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        GlassButton("Nueva carpeta", Icons.Rounded.Add, onNewFolder)
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            Row(Modifier.clickable(onClick = onCycleSort).padding(4.dp)) {
                Text("Ordenar por: ", style = MaterialTheme.typography.labelMedium, color = TextDim)
                Text("${sort.label} ↓", style = MaterialTheme.typography.labelMedium, color = TextMain)
            }
            Row(Modifier.clickable(onClick = onToggleView).padding(4.dp)) {
                Text("Vista: ", style = MaterialTheme.typography.labelMedium, color = TextDim)
                Text(if (grid) "Cuadrícula" else "Lista", style = MaterialTheme.typography.labelMedium, color = TextMain)
            }
        }
    }
}

@Composable
private fun FolderListRow(folder: MusicFolder, onClick: () -> Unit, menu: () -> List<SongMenuAction>) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IridescentFolderIcon(Modifier.size(width = 48.dp, height = 40.dp), dimmed = folder.hidden)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                folder.name + if (folder.hidden) "  · oculta" else "",
                fontWeight = FontWeight.SemiBold,
                color = if (folder.hidden) TextDim else TextMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${folder.songs.size} canciones • ${formatSize(folder.sizeBytes)} • ${folder.relativeDir ?: folder.path}",
                style = MaterialTheme.typography.bodySmall,
                color = TextDim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box {
            IconButton(onClick = { expanded = true }) { Icon(Icons.Rounded.MoreVert, contentDescription = "Opciones", tint = TextDim) }
            if (expanded) {
                DropdownMenu(expanded = true, onDismissRequest = { expanded = false }) {
                    menu().forEach { a -> DropdownMenuItem(text = { Text(a.label) }, onClick = { expanded = false; a.onClick() }) }
                }
            }
        }
    }
}

@Composable
fun FolderDetailScreen(vm: MainViewModel, path: String, onBack: () -> Unit) {
    val library by vm.library.collectAsStateWithLifecycle()
    val folder = library.folders.find { it.path == path }
    if (folder == null) {
        // La carpeta se quedó vacía (por ejemplo, después de mover todo) y ya no existe en la biblioteca.
        LaunchedEffect(path) { onBack() }
        return
    }
    val songs = remember(folder) { sortSongs(folder.songs, SortMode.TITLE) }
    var menu by remember { mutableStateOf(false) }

    SongCollection(
        vm = vm,
        songs = songs,
        header = {
            ScreenHeader(
                title = folder.name,
                subtitle = "${folder.songs.size} canciones • ${formatSize(folder.sizeBytes)}",
                navigation = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás") }
                },
            ) {
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, contentDescription = "Opciones") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        folderMenu(vm, folder).forEach { a ->
                            DropdownMenuItem(text = { Text(a.label) }, onClick = { menu = false; a.onClick() })
                        }
                    }
                }
            }
        },
        aboveList = {
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(folder.relativeDir ?: folder.path, style = MaterialTheme.typography.labelMedium, color = TextDim)
                if (folder.hidden) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .glass(RoundedCornerShape(14.dp))
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Carpeta oculta: sus canciones no aparecen en Canciones.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextDim,
                            modifier = Modifier.weight(1f),
                        )
                        GlassButton("Mostrar", null, { vm.setFolderHidden(folder.path, false) })
                    }
                }
            }
        },
        empty = {
            EmptyState(
                icon = Icons.Rounded.MusicNote,
                title = "Carpeta vacía",
                message = "Para traer canciones aquí, abre el menú ⋮ de cualquier canción → «Mover a carpeta…», " +
                    "o mantén presionadas varias y toca el ícono de carpeta.",
            )
        },
    )
}
