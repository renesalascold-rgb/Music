package com.rene.musicpp.data

import android.content.ContentUris
import android.net.Uri
import com.rene.musicpp.util.norm

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val uri: Uri,
    val path: String?,
    /** Carpeta (ruta completa) donde está el archivo. */
    val folder: String,
    /** Ruta relativa tipo "Music/Rock/" (Android 10+), para mover archivos. */
    val relativeDir: String?,
    val sizeBytes: Long,
    val dateAdded: Long,
) {
    /** Identificador estable que se guarda en playlists, favoritas y la cola. */
    val key: String get() = uri.toString()

    val artUri: Uri?
        get() = if (albumId > 0) ContentUris.withAppendedId(ALBUM_ART, albumId) else null

    // Se calculan una sola vez al cargar (en segundo plano) para que buscar y ordenar sea rápido.
    val titleKey: String = title.norm()
    val artistKey: String = artist.norm()
    val albumKey: String = album.norm()
    val searchText: String = "$titleKey $artistKey $albumKey"

    companion object {
        private val ALBUM_ART: Uri = Uri.parse("content://media/external/audio/albumart")
    }
}

data class Playlist(
    val id: String,
    val name: String,
    val songKeys: List<String>,
    val created: Long,
)

data class MusicFolder(
    val path: String,
    val name: String,
    val relativeDir: String?,
    val songs: List<Song>,
    val sizeBytes: Long,
    val hidden: Boolean,
    val createdInApp: Boolean,
    val lastAdded: Long,
) {
    val nameKey: String = name.norm()
}

data class Library(
    /** Canciones de las carpetas visibles. */
    val songs: List<Song> = emptyList(),
    /** Todas las carpetas, visibles y ocultas. */
    val folders: List<MusicFolder> = emptyList(),
)
