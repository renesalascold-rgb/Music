package com.rene.musicpp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Guarda la lista de favoritas (la más reciente primero). */
class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun load(): List<String> =
        prefs.getString("keys", null)?.split('\n')?.filter { it.isNotBlank() } ?: emptyList()

    fun save(keys: List<String>) {
        prefs.edit().putString("keys", keys.joinToString("\n")).apply()
    }
}

/** Guarda las playlists en un archivo JSON dentro de la app (no necesita internet). */
class PlaylistStore(context: Context) {
    private val file = File(context.filesDir, "playlists.json")

    fun load(): List<Playlist> = try {
        if (!file.exists()) {
            emptyList()
        } else {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val songs = o.getJSONArray("songs")
                Playlist(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    songKeys = (0 until songs.length()).map { songs.getString(it) },
                    created = o.optLong("created"),
                )
            }
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun save(list: List<Playlist>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("name", p.name)
                    .put("created", p.created)
                    .put("songs", JSONArray(p.songKeys))
            )
        }
        val text = arr.toString()
        val tmp = File(file.parentFile, "playlists.json.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) {
            file.writeText(text)
            tmp.delete()
        }
    }
}
