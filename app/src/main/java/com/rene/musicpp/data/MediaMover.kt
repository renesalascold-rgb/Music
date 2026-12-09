package com.rene.musicpp.data

import android.app.PendingIntent
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume

/**
 * Mueve archivos de música entre carpetas del celular.
 * - Android 11+: Android muestra un aviso para dar permiso y luego se cambia la carpeta del archivo.
 * - Android 8 a 10: se mueve el archivo directamente y se avisa a la galería de medios.
 */
object MediaMover {

    data class Result(val moved: Int, val failed: Int, val keyChanges: Map<String, String>)

    val needsWriteRequest: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    @RequiresApi(Build.VERSION_CODES.R)
    fun writeRequest(context: Context, songs: List<Song>): PendingIntent =
        MediaStore.createWriteRequest(context.contentResolver, songs.map { it.uri })

    suspend fun move(context: Context, songs: List<Song>, target: MusicFolder): Result =
        withContext(Dispatchers.IO) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                moveScoped(context, songs, target)
            } else {
                moveLegacy(context, songs, target)
            }
        }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun moveScoped(context: Context, songs: List<Song>, target: MusicFolder): Result {
        val rel = target.relativeDir ?: return Result(0, songs.size, emptyMap())
        var moved = 0
        var failed = 0
        for (s in songs) {
            try {
                val values = ContentValues().apply { put(MediaStore.MediaColumns.RELATIVE_PATH, rel) }
                if (context.contentResolver.update(s.uri, values, null, null) > 0) moved++ else failed++
            } catch (e: Exception) {
                failed++
            }
        }
        return Result(moved, failed, emptyMap())
    }

    private suspend fun moveLegacy(context: Context, songs: List<Song>, target: MusicFolder): Result {
        val dir = File(target.path)
        if (!dir.exists()) dir.mkdirs()
        val movedFiles = LinkedHashMap<Song, File>()
        var failed = 0
        for (s in songs) {
            val src = s.path?.let(::File)
            if (src == null || !src.exists()) {
                failed++
                continue
            }
            val dest = uniqueFile(dir, src.name)
            val ok = src.renameTo(dest) || copyThenDelete(src, dest)
            if (ok) movedFiles[s] = dest else failed++
        }
        val paths = movedFiles.keys.mapNotNull { it.path } + movedFiles.values.map { it.absolutePath }
        val uris = scan(context, paths.toTypedArray())
        val changes = HashMap<String, String>()
        for ((song, file) in movedFiles) {
            val uri = uris[file.absolutePath] ?: continue
            val id = try {
                ContentUris.parseId(uri)
            } catch (e: Exception) {
                continue
            }
            changes[song.key] = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id).toString()
        }
        return Result(movedFiles.size, failed, changes)
    }

    private fun uniqueFile(dir: File, name: String): File {
        var f = File(dir, name)
        if (!f.exists()) return f
        val base = name.substringBeforeLast('.')
        val ext = name.substringAfterLast('.', "")
        var i = 1
        while (f.exists()) {
            f = File(dir, if (ext.isEmpty()) "$base ($i)" else "$base ($i).$ext")
            i++
        }
        return f
    }

    private fun copyThenDelete(src: File, dest: File): Boolean = try {
        src.copyTo(dest)
        if (src.delete()) {
            true
        } else {
            dest.delete()
            false
        }
    } catch (e: Exception) {
        false
    }

    private suspend fun scan(context: Context, paths: Array<String>): Map<String, Uri> {
        if (paths.isEmpty()) return emptyMap()
        val results = ConcurrentHashMap<String, Uri>()
        withTimeoutOrNull(20_000L) {
            suspendCancellableCoroutine<Unit> { cont ->
                val remaining = AtomicInteger(paths.size)
                MediaScannerConnection.scanFile(context, paths, null) { path, uri ->
                    if (uri != null) results[path] = uri
                    if (remaining.decrementAndGet() == 0 && cont.isActive) cont.resume(Unit)
                }
            }
        }
        return results
    }
}
