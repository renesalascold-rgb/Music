package com.rene.musicpp.util

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.text.Normalizer

private val DIACRITICS = Regex("\\p{Mn}+")
private val SPACES = Regex("\\s+")

/** Minúsculas, sin acentos y con espacios normalizados: para buscar y comparar nombres. */
fun String.norm(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
        .replace(DIACRITICS, "")
        .replace(SPACES, " ")
        .trim()

fun formatTime(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

/** Lee texto en UTF-8 (con o sin BOM), UTF-16 o, si falla, Windows-1252 (común en .lrc viejos). */
fun decodeText(bytes: ByteArray): String {
    var b = bytes
    if (b.size >= 3 && b[0] == 0xEF.toByte() && b[1] == 0xBB.toByte() && b[2] == 0xBF.toByte()) {
        b = b.copyOfRange(3, b.size)
    }
    if (b.size >= 2 &&
        ((b[0] == 0xFF.toByte() && b[1] == 0xFE.toByte()) || (b[0] == 0xFE.toByte() && b[1] == 0xFF.toByte()))
    ) {
        return String(b, Charsets.UTF_16)
    }
    return try {
        Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(b))
            .toString()
    } catch (e: CharacterCodingException) {
        String(b, Charset.forName("windows-1252"))
    }
}
