package com.rene.musicpp.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.rene.musicpp.util.decodeText
import com.rene.musicpp.util.norm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.EOFException
import java.io.File
import java.io.InputStream

data class LyricLine(val timeMs: Long, val text: String)

sealed interface Lyrics {
    data class Synced(val lines: List<LyricLine>) : Lyrics
    data class Plain(val text: String) : Lyrics
    data object None : Lyrics
}

/** Lee el formato .lrc: líneas como "[01:23.45]Texto". Si no tiene tiempos, es letra simple. */
object LrcParser {
    private val timeTag = Regex("""\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?]""")
    private val wordTag = Regex("""<\d{1,3}:\d{1,2}(?:[.:]\d{1,3})?>""")
    private val metaTag = Regex("""^\[[A-Za-z#]+:.*]$""")
    private val offsetTag = Regex("""^\[offset:\s*([+-]?\d+)\s*]$""", RegexOption.IGNORE_CASE)

    fun parse(raw: String): Lyrics {
        val text = raw.replace("\r\n", "\n").replace('\r', '\n')
        val synced = mutableListOf<LyricLine>()
        val plain = mutableListOf<String>()
        var offset = 0L

        for (original in text.lines()) {
            val line = original.trim()
            val off = offsetTag.find(line)
            if (off != null) {
                offset = off.groupValues[1].toLongOrNull() ?: 0L
                continue
            }
            var rest = line
            val times = mutableListOf<Long>()
            while (true) {
                val m = timeTag.find(rest)
                if (m == null || m.range.first != 0) break
                val min = m.groupValues[1].toLong()
                val sec = m.groupValues[2].toLong()
                val fracStr = m.groupValues[3]
                val frac = when (fracStr.length) {
                    0 -> 0L
                    1 -> fracStr.toLong() * 100
                    2 -> fracStr.toLong() * 10
                    else -> fracStr.take(3).toLong()
                }
                times += min * 60_000 + sec * 1_000 + frac
                rest = rest.substring(m.range.last + 1).trimStart()
            }
            if (times.isNotEmpty()) {
                val clean = rest.replace(wordTag, "").trim()
                times.forEach { synced += LyricLine(it, clean) }
            } else if (!metaTag.matches(line)) {
                plain += original.trimEnd()
            }
        }

        if (synced.isNotEmpty()) {
            return Lyrics.Synced(
                synced.map { it.copy(timeMs = (it.timeMs - offset).coerceAtLeast(0)) }
                    .sortedBy { it.timeMs }
            )
        }
        val p = plain.joinToString("\n").trim()
        return if (p.isEmpty()) Lyrics.None else Lyrics.Plain(p)
    }
}

/**
 * Busca la letra de una canción, en este orden:
 * 1. Un .lrc con el mismo nombre junto a la canción (funciona en Android 12 o anterior).
 * 2. Un .lrc en la carpeta de letras elegida en Ajustes.
 * 3. La letra guardada dentro del MP3 (etiqueta ID3 USLT).
 */
object LyricsLoader {
    private val lock = Any()
    private var indexedTree: Uri? = null
    private var index: Map<String, Uri> = emptyMap()

    fun invalidate() = synchronized(lock) {
        indexedTree = null
        index = emptyMap()
    }

    suspend fun load(context: Context, song: Song, tree: Uri?): Lyrics = withContext(Dispatchers.IO) {
        val baseName = song.path?.let { File(it).nameWithoutExtension }

        if (song.path != null && baseName != null) {
            val parent = File(song.path).parentFile
            if (parent != null) {
                for (ext in listOf("lrc", "LRC", "txt")) {
                    readFile(File(parent, "$baseName.$ext"))?.let { return@withContext LrcParser.parse(it) }
                }
            }
        }

        if (tree != null) {
            val idx = indexFor(context, tree)
            val candidates = listOfNotNull(baseName, "${song.artist} - ${song.title}", song.title)
                .map { it.norm() }
            for (c in candidates) {
                val uri = idx[c] ?: continue
                readUri(context, uri)?.let { return@withContext LrcParser.parse(it) }
            }
        }

        try {
            val embedded = context.contentResolver.openInputStream(song.uri)?.use { Id3Lyrics.read(it) }
            if (!embedded.isNullOrBlank()) return@withContext LrcParser.parse(embedded)
        } catch (_: Exception) {
        }

        Lyrics.None
    }

    private fun readFile(f: File): String? = try {
        if (f.isFile && f.canRead()) decodeText(f.readBytes()) else null
    } catch (_: Exception) {
        null
    }

    private fun readUri(context: Context, uri: Uri): String? = try {
        context.contentResolver.openInputStream(uri)?.use { decodeText(it.readBytes()) }
    } catch (_: Exception) {
        null
    }

    private fun indexFor(context: Context, tree: Uri): Map<String, Uri> = synchronized(lock) {
        if (indexedTree == tree) return index
        val map = HashMap<String, Uri>()
        val root = try {
            DocumentFile.fromTreeUri(context, tree)
        } catch (_: Exception) {
            null
        }
        if (root != null) walk(root, map, 0)
        indexedTree = tree
        index = map
        map
    }

    private fun walk(dir: DocumentFile, map: HashMap<String, Uri>, depth: Int) {
        if (depth > 6) return
        val children = try {
            dir.listFiles()
        } catch (_: Exception) {
            return
        }
        for (f in children) {
            val name = f.name ?: continue
            if (f.isDirectory) {
                walk(f, map, depth + 1)
            } else if (name.endsWith(".lrc", ignoreCase = true) || name.endsWith(".txt", ignoreCase = true)) {
                map.putIfAbsent(name.substringBeforeLast('.').norm(), f.uri)
            }
        }
    }
}

/** Lector mínimo de etiquetas ID3v2 (2.2, 2.3 y 2.4) para sacar la letra guardada en un MP3. */
object Id3Lyrics {
    fun read(input: InputStream): String? {
        val s = DataInputStream(BufferedInputStream(input))
        val h = ByteArray(10)
        try {
            s.readFully(h)
        } catch (_: EOFException) {
            return null
        }
        if (h[0] != 'I'.code.toByte() || h[1] != 'D'.code.toByte() || h[2] != '3'.code.toByte()) return null
        val major = h[3].toInt()
        if (major !in 2..4) return null
        val flags = h[5].toInt() and 0xFF
        val size = syncsafe(h, 6)
        if (size <= 0 || size > 40_000_000) return null

        var tag = ByteArray(size)
        try {
            s.readFully(tag)
        } catch (_: EOFException) {
            return null
        }
        if (major <= 3 && (flags and 0x80) != 0) tag = unsync(tag)

        var pos = 0
        if ((flags and 0x40) != 0 && major >= 3 && tag.size >= 4) {
            pos = if (major == 3) 4 + int32(tag, 0) else syncsafe(tag, 0)
        }
        val idLen = if (major == 2) 3 else 4
        val hdrLen = if (major == 2) 6 else 10

        while (pos >= 0 && pos + hdrLen <= tag.size) {
            if (tag[pos].toInt() == 0) break
            val id = String(tag, pos, idLen, Charsets.ISO_8859_1)
            val frameSize = when (major) {
                2 -> int24(tag, pos + 3)
                3 -> int32(tag, pos + 4)
                else -> syncsafe(tag, pos + 4)
            }
            val frameFlags = if (major >= 3) {
                ((tag[pos + 8].toInt() and 0xFF) shl 8) or (tag[pos + 9].toInt() and 0xFF)
            } else {
                0
            }
            val start = pos + hdrLen
            if (frameSize <= 0 || start + frameSize > tag.size) break

            if (id == "USLT" || id == "ULT") {
                val compressedOrEncrypted = when (major) {
                    3 -> (frameFlags and 0x00C0) != 0
                    4 -> (frameFlags and 0x000C) != 0
                    else -> false
                }
                if (!compressedOrEncrypted) {
                    var body = tag.copyOfRange(start, start + frameSize)
                    if (major == 4) {
                        if ((frameFlags and 0x0002) != 0) body = unsync(body)
                        if ((frameFlags and 0x0001) != 0 && body.size > 4) body = body.copyOfRange(4, body.size)
                    }
                    val text = decodeUslt(body)
                    if (!text.isNullOrBlank()) return text
                }
            }
            pos = start + frameSize
        }
        return null
    }

    private fun decodeUslt(b: ByteArray): String? {
        if (b.size < 5) return null
        val enc = b[0].toInt()
        var i = 4 // codificación (1) + idioma (3)
        if (enc == 1 || enc == 2) {
            while (i + 1 < b.size && !(b[i].toInt() == 0 && b[i + 1].toInt() == 0)) i += 2
            i += 2
        } else {
            while (i < b.size && b[i].toInt() != 0) i++
            i += 1
        }
        if (i >= b.size) return null
        val cs = when (enc) {
            0 -> Charsets.ISO_8859_1
            1 -> Charsets.UTF_16
            2 -> Charsets.UTF_16BE
            else -> Charsets.UTF_8
        }
        return String(b, i, b.size - i, cs).trimEnd('\u0000').trim()
    }

    private fun unsync(b: ByteArray): ByteArray {
        val out = java.io.ByteArrayOutputStream(b.size)
        var i = 0
        while (i < b.size) {
            out.write(b[i].toInt())
            if (b[i] == 0xFF.toByte() && i + 1 < b.size && b[i + 1].toInt() == 0) i++
            i++
        }
        return out.toByteArray()
    }

    private fun syncsafe(b: ByteArray, o: Int): Int =
        ((b[o].toInt() and 0x7F) shl 21) or ((b[o + 1].toInt() and 0x7F) shl 14) or
            ((b[o + 2].toInt() and 0x7F) shl 7) or (b[o + 3].toInt() and 0x7F)

    private fun int32(b: ByteArray, o: Int): Int =
        ((b[o].toInt() and 0xFF) shl 24) or ((b[o + 1].toInt() and 0xFF) shl 16) or
            ((b[o + 2].toInt() and 0xFF) shl 8) or (b[o + 3].toInt() and 0xFF)

    private fun int24(b: ByteArray, o: Int): Int =
        ((b[o].toInt() and 0xFF) shl 16) or ((b[o + 1].toInt() and 0xFF) shl 8) or (b[o + 2].toInt() and 0xFF)
}
