package com.rene.musicpp.data

import android.content.Context
import android.os.Environment
import com.rene.musicpp.util.norm
import java.io.File

/** Qué carpetas decidió mostrar u ocultar el usuario, y cuáles creó en la app. */
data class FolderPrefs(
    val shown: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
    val created: Set<String> = emptySet(),
) {
    fun isHidden(path: String): Boolean =
        path in hidden || (path !in shown && path !in created && FolderRules.looksLikeSystem(path))

    companion object {
        private const val PREFS = "folders"

        fun load(context: Context): FolderPrefs {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return FolderPrefs(
                shown = p.getStringSet("shown", null)?.toSet() ?: emptySet(),
                hidden = p.getStringSet("hidden", null)?.toSet() ?: emptySet(),
                created = p.getStringSet("created", null)?.toSet() ?: emptySet(),
            )
        }

        fun save(context: Context, prefs: FolderPrefs) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putStringSet("shown", HashSet(prefs.shown))
                .putStringSet("hidden", HashSet(prefs.hidden))
                .putStringSet("created", HashSet(prefs.created))
                .apply()
        }
    }
}

/** Reconoce carpetas de grabaciones, WhatsApp, tonos, etc. para ocultarlas por defecto. */
object FolderRules {
    private val EXACT = setOf(
        "ringtones", "notifications", "alarms", "tonos", "notificaciones", "alarmas",
        "sounds", "voice", "voz", "voicemail", "podcasts", "audiobooks", "audiolibros",
        "sound recorder", "voice recorder", "miui",
    )
    private val CONTAINS = listOf(
        "record", "grabaci", "grabador", "whatsapp", "telegram", "callrec", "call_rec",
        "llamada", "voice note", "nota de voz", "notas de voz",
    )

    fun looksLikeSystem(path: String): Boolean {
        val p = path.norm()
        if (p.contains("/android/media/") || p.contains("/android/data/")) return true
        return p.split('/').any { seg -> seg in EXACT || CONTAINS.any { seg.contains(it) } }
    }
}

/** Ruta relativa al almacenamiento principal, p. ej. "/storage/emulated/0/Music/Rock" → "Music/Rock/". */
@Suppress("DEPRECATION")
fun relativeDirOf(absDir: String): String? {
    val root = Environment.getExternalStorageDirectory().absolutePath.trimEnd('/')
    if (!absDir.startsWith("$root/")) return null
    return absDir.removePrefix("$root/").trimEnd('/') + "/"
}

object LibraryBuilder {
    fun build(all: List<Song>, prefs: FolderPrefs): Library {
        val folders = ArrayList<MusicFolder>()
        val hiddenPaths = HashSet<String>()
        all.groupBy { it.folder }.forEach { (path, songs) ->
            val hidden = prefs.isHidden(path)
            if (hidden) hiddenPaths += path
            folders += MusicFolder(
                path = path,
                name = folderName(path),
                relativeDir = songs.firstNotNullOfOrNull { it.relativeDir } ?: relativeDirOf(path),
                songs = songs,
                sizeBytes = songs.sumOf { it.sizeBytes },
                hidden = hidden,
                createdInApp = path in prefs.created,
                lastAdded = songs.maxOf { it.dateAdded },
            )
        }
        val present = folders.mapTo(HashSet()) { it.path }
        prefs.created.filter { it !in present }.forEach { path ->
            folders += MusicFolder(
                path = path,
                name = folderName(path),
                relativeDir = relativeDirOf(path),
                songs = emptyList(),
                sizeBytes = 0,
                hidden = false,
                createdInApp = true,
                lastAdded = Long.MAX_VALUE, // las recién creadas van primero en "Recientes"
            )
        }
        folders.sortBy { it.nameKey }
        val visible = if (hiddenPaths.isEmpty()) all else all.filter { it.folder !in hiddenPaths }
        return Library(songs = visible, folders = folders)
    }

    @Suppress("DEPRECATION")
    private fun folderName(path: String): String {
        val root = Environment.getExternalStorageDirectory().absolutePath.trimEnd('/')
        if (path.trimEnd('/') == root) return "Almacenamiento interno"
        return File(path).name.ifBlank { path }
    }
}
