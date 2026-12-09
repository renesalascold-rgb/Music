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
    val dateAdded: Long,
) {
    /** Identificador estable que se guarda en playlists y en la cola. */
    val key: String get() = uri.toString()

    val artUri: Uri?
        get() = if (albumId > 0) ContentUris.withAppendedId(ALBUM_ART, albumId) else null

    val searchText: String by lazy { "$title $artist $album".norm() }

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
