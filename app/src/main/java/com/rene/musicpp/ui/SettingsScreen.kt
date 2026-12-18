package com.rene.musicpp.ui

import android.net.Uri
import android.provider.DocumentsContract
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rene.musicpp.ui.theme.AccentColor
import com.rene.musicpp.ui.theme.TextDim

private fun folderLabel(uri: Uri): String = try {
    val id = DocumentsContract.getTreeDocumentId(uri) // p. ej. "primary:Music/Letras"
    val path = id.substringAfter(':', id)
    if (path.isBlank()) "Almacenamiento interno" else path
} catch (e: Exception) {
    uri.toString()
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = AccentColor,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp),
    )
}

@Composable
fun SettingsScreen(vm: MainViewModel, onPickLyricsFolder: () -> Unit) {
    val folder by vm.lyricsFolder.collectAsStateWithLifecycle()
    val library by vm.library.collectAsStateWithLifecycle()
    val hiddenCount = library.folders.count { it.hidden }
    val loading by vm.loading.collectAsStateWithLifecycle()
    val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenHeader("Ajustes")

        SectionTitle("Apariencia")
        AppearanceSection()

        SectionTitle("Letras")
        ListItem(
            headlineContent = { Text("Carpeta de letras (.lrc)") },
            supportingContent = {
                Text(folder?.let(::folderLabel) ?: "Sin elegir. Toca para escoger la carpeta donde guardas tus .lrc", color = TextDim)
            },
            leadingContent = { Icon(Icons.Rounded.Folder, contentDescription = null) },
            colors = itemColors,
            modifier = Modifier.clickable(onClick = onPickLyricsFolder),
        )
        if (folder != null) {
            ListItem(
                headlineContent = { Text("Quitar carpeta de letras") },
                leadingContent = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                colors = itemColors,
                modifier = Modifier.clickable { vm.setLyricsFolder(null) },
            )
        }
        Text(
            "Nombra cada archivo igual que la canción (por ejemplo «Cielito lindo.mp3» → «Cielito lindo.lrc») " +
                "o como «Artista - Título.lrc». Los .lrc con tiempos se resaltan mientras suena la canción. " +
                "También se lee la letra guardada dentro de los MP3.",
            style = MaterialTheme.typography.bodySmall,
            color = TextDim,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )

        SectionTitle("Biblioteca")
        ListItem(
            headlineContent = { Text("Volver a buscar canciones") },
            supportingContent = {
                Text(if (loading) "Buscando…" else "${library.songs.size} canciones visibles en ${library.folders.size - hiddenCount} carpetas", color = TextDim)
            },
            leadingContent = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
            colors = itemColors,
            modifier = Modifier.clickable { vm.loadSongs(force = true) },
        )

        ListItem(
            headlineContent = { Text("Restablecer carpetas ocultas") },
            supportingContent = {
                Text(
                    "Ahora hay $hiddenCount ocultas. Vuelve a ocultar solo grabaciones, WhatsApp y tonos del sistema.",
                    color = TextDim,
                )
            },
            leadingContent = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
            colors = itemColors,
            modifier = Modifier.clickable { vm.resetFolderVisibility() },
        )

        SectionTitle("Acerca de")
        ListItem(
            headlineContent = { Text("Cuicacalli 1.5") },
            supportingContent = { Text("«Casa del canto», en náhuatl. Sin anuncios, sin cuentas y sin internet. Solo tu música.", color = TextDim) },
            leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
            colors = itemColors,
        )
    }
}
