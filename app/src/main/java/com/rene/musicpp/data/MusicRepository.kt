package com.rene.musicpp.data

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Busca todas las canciones del celular usando la base de datos de medios de Android. */
object MusicRepository {

    /** Se ignoran audios más cortos (notas de voz, tonos, audios muy breves). */
    private const val MIN_DURATION_MS = 30_000

    @Suppress("DEPRECATION")
    suspend fun loadSongs(context: Context): List<Song> = withContext(Dispatchers.IO) {
        val q = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val collection = if (q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = buildList {
            add(MediaStore.Audio.Media._ID)
            add(MediaStore.Audio.Media.TITLE)
            add(MediaStore.Audio.Media.ARTIST)
            add(MediaStore.Audio.Media.ALBUM)
            add(MediaStore.Audio.Media.ALBUM_ID)
            add(MediaStore.Audio.Media.DURATION)
            add(MediaStore.Audio.Media.DATA)
            add(MediaStore.Audio.Media.SIZE)
            add(MediaStore.Audio.Media.DATE_ADDED)
            if (q) add(MediaStore.MediaColumns.RELATIVE_PATH)
        }.toTypedArray()

        fun notFlag(col: String) = " AND ($col IS NULL OR $col = 0)"
        val selection = buildString {
            append("${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?")
            append(notFlag(MediaStore.Audio.Media.IS_RINGTONE))
            append(notFlag(MediaStore.Audio.Media.IS_NOTIFICATION))
            append(notFlag(MediaStore.Audio.Media.IS_ALARM))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                append(notFlag(MediaStore.Audio.Media.IS_RECORDING))
            }
        }
        val args = arrayOf(MIN_DURATION_MS.toString())
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val result = ArrayList<Song>()
        context.contentResolver.query(collection, projection, selection, args, sort)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val sizeCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val dateCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val relCol = c.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)

            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val path = c.getString(dataCol)
                val rel = if (relCol >= 0) c.getString(relCol) else null
                val folder = path?.let { File(it).parent } ?: rel ?: "Desconocida"
                val title = c.getString(titleCol)?.takeUnless { it.isBlank() }
                    ?: path?.let { File(it).nameWithoutExtension }
                    ?: "Sin título"
                val artist = c.getString(artistCol)
                    ?.takeUnless { it.isBlank() || it == "<unknown>" }
                    ?: "Artista desconocido"
                val album = c.getString(albumCol)
                    ?.takeUnless { it.isBlank() || it == "<unknown>" }
                    ?: "Álbum desconocido"
                result += Song(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    albumId = c.getLong(albumIdCol),
                    durationMs = c.getLong(durCol),
                    uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id),
                    path = path,
                    folder = folder,
                    relativeDir = rel ?: relativeDirOf(folder),
                    sizeBytes = c.getLong(sizeCol),
                    dateAdded = c.getLong(dateCol),
                )
            }
        }
        result
    }
}
