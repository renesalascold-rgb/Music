package com.rene.musicpp.ui

import android.app.Application
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.rene.musicpp.data.FavoritesStore
import com.rene.musicpp.data.FolderPrefs
import com.rene.musicpp.data.Library
import com.rene.musicpp.data.LibraryBuilder
import com.rene.musicpp.data.Lyrics
import com.rene.musicpp.data.LyricsLoader
import com.rene.musicpp.data.MediaMover
import com.rene.musicpp.data.MusicFolder
import com.rene.musicpp.data.MusicRepository
import com.rene.musicpp.data.Playlist
import com.rene.musicpp.data.PlaylistStore
import com.rene.musicpp.data.Song
import com.rene.musicpp.data.relativeDirOf
import com.rene.musicpp.playback.EqualizerManager
import com.rene.musicpp.playback.PlaybackService
import com.rene.musicpp.playback.SleepTimer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class NowPlaying(
    val key: String,
    val title: String,
    val artist: String,
    val album: String,
    val artUri: Uri?,
)

data class QueueEntry(
    val index: Int,
    val key: String,
    val title: String,
    val artist: String,
    val artUri: Uri?,
)

data class PlayerUiState(
    val nowPlaying: NowPlaying? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    /** La cola en el orden en que va a sonar (respeta el modo aleatorio). */
    val queue: List<QueueEntry> = emptyList(),
    val currentIndex: Int = -1,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val appContext: Context = app.applicationContext
    private val playlistStore = PlaylistStore(appContext)
    private val prefs = appContext.getSharedPreferences("musicpp", Context.MODE_PRIVATE)
    private val saveMutex = Mutex()

    // ---------- Biblioteca y carpetas ----------
    private val _allSongs = MutableStateFlow<List<Song>>(emptyList())
    private val _folderPrefs = MutableStateFlow(FolderPrefs.load(appContext))

    /** Canciones visibles + todas las carpetas. Se calcula fuera del hilo principal. */
    val library: StateFlow<Library> = combine(_allSongs, _folderPrefs) { all, fp -> LibraryBuilder.build(all, fp) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, Library())

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private var songsByKey: Map<String, Song> = emptyMap()
    private var loadedOnce = false

    // ---------- Favoritas ----------
    private val favoritesStore = FavoritesStore(appContext)
    private val _favorites = MutableStateFlow(favoritesStore.load())
    val favorites: StateFlow<List<String>> = _favorites.asStateFlow()

    // ---------- Mover archivos ----------
    data class MoveJob(val songs: List<Song>, val target: MusicFolder, val intent: PendingIntent?)

    private val _pendingMove = MutableStateFlow<MoveJob?>(null)
    val pendingMove: StateFlow<MoveJob?> = _pendingMove.asStateFlow()
    var moveDialogLaunched = false

    private val _busy = MutableStateFlow<String?>(null)
    val busy: StateFlow<String?> = _busy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // ---------- Playlists ----------
    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    // ---------- Reproductor ----------
    private val _player = MutableStateFlow(PlayerUiState())
    val player: StateFlow<PlayerUiState> = _player.asStateFlow()

    private val _position = MutableStateFlow(0L)
    val position: StateFlow<Long> = _position.asStateFlow()

    /** Solo la canción actual: las listas se actualizan aquí sin redibujarse por play/pausa. */
    val nowPlayingKey: StateFlow<String?> = _player.map { it.nowPlaying?.key }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // ---------- Letras ----------
    private val _lyrics = MutableStateFlow<Lyrics>(Lyrics.None)
    val lyrics: StateFlow<Lyrics> = _lyrics.asStateFlow()

    private val _lyricsLoading = MutableStateFlow(false)
    val lyricsLoading: StateFlow<Boolean> = _lyricsLoading.asStateFlow()

    private val _lyricsFolder = MutableStateFlow(prefs.getString(KEY_LYRICS_FOLDER, null)?.let(Uri::parse))
    val lyricsFolder: StateFlow<Uri?> = _lyricsFolder.asStateFlow()

    private var lyricsJob: Job? = null
    private var lyricsKey: String? = null

    // ---------- Ecualizador y temporizador ----------
    val equalizer: StateFlow<EqualizerManager.State> = EqualizerManager.state
    val sleepTimerEndsAt: StateFlow<Long?> = SleepTimer.endsAt

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            val rebuild = events.containsAny(
                Player.EVENT_TIMELINE_CHANGED,
                Player.EVENT_SHUFFLE_MODE_ENABLED_CHANGED,
            )
            syncState(rebuild)
        }
    }

    init {
        viewModelScope.launch {
            _playlists.value = withContext(Dispatchers.IO) { playlistStore.load() }
        }

        val token = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val c = (try { future.get() } catch (e: Exception) { null }) ?: return@addListener
            controller = c
            c.addListener(listener)
            syncState(rebuildQueue = true)
        }, ContextCompat.getMainExecutor(appContext))

        viewModelScope.launch {
            while (isActive) {
                val c = controller
                if (c != null) _position.value = c.currentPosition.coerceAtLeast(0)
                delay(if (c?.isPlaying == true) 250L else 1000L)
            }
        }
    }

    override fun onCleared() {
        controller?.removeListener(listener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        super.onCleared()
    }

    // ================= Biblioteca =================

    fun loadSongs(force: Boolean = false) {
        if (_loading.value) return
        if (loadedOnce && !force) return
        loadedOnce = true
        viewModelScope.launch {
            _loading.value = true
            val list = try {
                MusicRepository.loadSongs(appContext)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emptyList()
            }
            songsByKey = list.associateBy { it.key }
            _allSongs.value = list
            _loading.value = false
            lyricsKey = null
            maybeLoadLyrics(_player.value.nowPlaying)
        }
    }

    fun songsOf(p: Playlist): List<Song> = p.songKeys.mapNotNull { songsByKey[it] }

    fun currentSong(): Song? = _player.value.nowPlaying?.let { songsByKey[it.key] }

    // ================= Reproducción =================

    private fun toMediaItem(song: Song): MediaItem =
        MediaItem.Builder()
            .setMediaId(song.key)
            .setUri(song.uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(song.title)
                    .setArtist(song.artist)
                    .setAlbumTitle(song.album)
                    .setArtworkUri(song.artUri)
                    .build()
            )
            .build()

    /**
     * Pone una lista en la cola y empieza a sonar desde [startIndex].
     * [shuffle] = true activa aleatorio, false lo apaga, null lo deja como estaba.
     */
    fun playSongs(list: List<Song>, startIndex: Int = 0, shuffle: Boolean? = null) {
        val c = controller ?: return
        if (list.isEmpty()) return
        val start = if (shuffle == true) list.indices.random() else startIndex.coerceIn(0, list.lastIndex)
        if (shuffle != null) c.shuffleModeEnabled = shuffle
        c.setMediaItems(list.map(::toMediaItem), start, 0L)
        c.prepare()
        c.play()
    }

    fun playNext(song: Song) {
        val c = controller ?: return
        if (c.mediaItemCount == 0) {
            playSongs(listOf(song))
            return
        }
        c.addMediaItem(c.currentMediaItemIndex + 1, toMediaItem(song))
    }

    fun addToQueue(song: Song) {
        val c = controller ?: return
        if (c.mediaItemCount == 0) {
            playSongs(listOf(song))
            return
        }
        c.addMediaItem(toMediaItem(song))
    }

    fun togglePlay() {
        val c = controller ?: return
        if (c.isPlaying) {
            c.pause()
        } else {
            when (c.playbackState) {
                Player.STATE_IDLE -> c.prepare()
                Player.STATE_ENDED -> c.seekToDefaultPosition(0)
                else -> Unit
            }
            c.play()
        }
    }

    fun next() {
        controller?.seekToNext()
    }

    fun previous() {
        controller?.seekToPrevious()
    }

    fun seekTo(ms: Long) {
        val c = controller ?: return
        c.seekTo(ms)
        _position.value = ms
    }

    fun toggleShuffle() {
        val c = controller ?: return
        c.shuffleModeEnabled = !c.shuffleModeEnabled
    }

    fun cycleRepeat() {
        val c = controller ?: return
        c.repeatMode = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun skipToQueue(index: Int) {
        val c = controller ?: return
        if (index !in 0 until c.mediaItemCount) return
        c.seekToDefaultPosition(index)
        c.play()
    }

    fun removeFromQueue(index: Int) {
        val c = controller ?: return
        if (index in 0 until c.mediaItemCount) c.removeMediaItem(index)
    }

    fun moveQueue(from: Int, to: Int) {
        val c = controller ?: return
        if (from in 0 until c.mediaItemCount && to in 0 until c.mediaItemCount) c.moveMediaItem(from, to)
    }

    private fun syncState(rebuildQueue: Boolean) {
        val c = controller ?: return
        val item = c.currentMediaItem
        val np = item?.let {
            NowPlaying(
                key = it.mediaId,
                title = it.mediaMetadata.title?.toString() ?: "Sin título",
                artist = it.mediaMetadata.artist?.toString() ?: "",
                album = it.mediaMetadata.albumTitle?.toString() ?: "",
                artUri = it.mediaMetadata.artworkUri,
            )
        }
        val duration = c.duration.let { if (it == C.TIME_UNSET || it < 0) 0L else it }
        _player.value = PlayerUiState(
            nowPlaying = np,
            isPlaying = c.isPlaying,
            durationMs = duration,
            shuffle = c.shuffleModeEnabled,
            repeatMode = c.repeatMode,
            queue = if (rebuildQueue) buildQueue(c) else _player.value.queue,
            currentIndex = if (c.mediaItemCount == 0) -1 else c.currentMediaItemIndex,
        )
        _position.value = c.currentPosition.coerceAtLeast(0)
        maybeLoadLyrics(np)
    }

    private fun buildQueue(c: MediaController): List<QueueEntry> {
        val timeline = c.currentTimeline
        if (timeline.isEmpty) return emptyList()
        val shuffle = c.shuffleModeEnabled
        val order = ArrayList<Int>(timeline.windowCount)
        var i = timeline.getFirstWindowIndex(shuffle)
        while (i != C.INDEX_UNSET && order.size < timeline.windowCount) {
            order += i
            i = timeline.getNextWindowIndex(i, Player.REPEAT_MODE_OFF, shuffle)
        }
        return order.mapNotNull { idx ->
            if (idx >= c.mediaItemCount) return@mapNotNull null
            val m = c.getMediaItemAt(idx)
            QueueEntry(
                index = idx,
                key = m.mediaId,
                title = m.mediaMetadata.title?.toString() ?: "Sin título",
                artist = m.mediaMetadata.artist?.toString() ?: "",
                artUri = m.mediaMetadata.artworkUri,
            )
        }
    }

    // ================= Letras =================

    private fun maybeLoadLyrics(np: NowPlaying?) {
        val key = np?.key
        if (key == lyricsKey) return
        lyricsKey = key
        lyricsJob?.cancel()
        _lyrics.value = Lyrics.None
        if (np == null) {
            _lyricsLoading.value = false
            return
        }
        val song = songsByKey[np.key]
            ?: Song(-1, np.title, np.artist, np.album, 0, 0, Uri.parse(np.key), null, "", null, 0, 0)
        lyricsJob = viewModelScope.launch {
            _lyricsLoading.value = true
            val result = try {
                LyricsLoader.load(appContext, song, _lyricsFolder.value)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Lyrics.None
            }
            _lyrics.value = result
            _lyricsLoading.value = false
        }
    }

    fun setLyricsFolder(uri: Uri?) {
        prefs.edit().apply {
            if (uri == null) remove(KEY_LYRICS_FOLDER) else putString(KEY_LYRICS_FOLDER, uri.toString())
        }.apply()
        _lyricsFolder.value = uri
        LyricsLoader.invalidate()
        lyricsKey = null
        maybeLoadLyrics(_player.value.nowPlaying)
    }

    // ================= Playlists =================

    private fun updatePlaylists(transform: (List<Playlist>) -> List<Playlist>) {
        _playlists.value = transform(_playlists.value)
        viewModelScope.launch(Dispatchers.IO) {
            saveMutex.withLock { playlistStore.save(_playlists.value) }
        }
    }

    fun createPlaylist(name: String): String {
        val p = Playlist(UUID.randomUUID().toString(), name, emptyList(), System.currentTimeMillis())
        updatePlaylists { it + p }
        return p.id
    }

    fun renamePlaylist(id: String, name: String) =
        updatePlaylists { list -> list.map { if (it.id == id) it.copy(name = name) else it } }

    fun deletePlaylist(id: String) = updatePlaylists { list -> list.filterNot { it.id == id } }

    /** Agrega canciones sin repetir. Devuelve cuántas se agregaron. */
    fun addToPlaylist(id: String, keys: List<String>): Int {
        var added = 0
        updatePlaylists { list ->
            list.map { p ->
                if (p.id != id) {
                    p
                } else {
                    val existing = p.songKeys.toHashSet()
                    val fresh = keys.filter { existing.add(it) }
                    added = fresh.size
                    p.copy(songKeys = p.songKeys + fresh)
                }
            }
        }
        return added
    }

    fun removeFromPlaylist(id: String, key: String) = updatePlaylists { list ->
        list.map { if (it.id == id) it.copy(songKeys = it.songKeys - key) else it }
    }

    fun moveInPlaylist(id: String, key: String, delta: Int) = updatePlaylists { list ->
        list.map { p ->
            if (p.id != id) return@map p
            val i = p.songKeys.indexOf(key)
            val j = i + delta
            if (i < 0 || j !in p.songKeys.indices) p
            else p.copy(songKeys = p.songKeys.toMutableList().apply { add(j, removeAt(i)) })
        }
    }

    // ================= Favoritas =================

    fun favoriteSongs(keys: List<String>): List<Song> = keys.mapNotNull { songsByKey[it] }

    fun toggleFavorite(key: String) {
        val list = _favorites.value
        setFavorites(if (key in list) list - key else listOf(key) + list)
    }

    fun addFavorites(keys: List<String>) {
        val list = _favorites.value
        setFavorites(keys.filter { it !in list } + list)
        _messages.tryEmit(if (keys.size == 1) "Agregada a favoritas" else "${keys.size} canciones en favoritas")
    }

    private fun setFavorites(list: List<String>) {
        _favorites.value = list
        favoritesStore.save(list)
    }

    // ================= Carpetas =================

    fun setFolderHidden(path: String, hidden: Boolean) {
        val fp = _folderPrefs.value
        updateFolderPrefs(
            if (hidden) fp.copy(hidden = fp.hidden + path, shown = fp.shown - path)
            else fp.copy(shown = fp.shown + path, hidden = fp.hidden - path)
        )
        _messages.tryEmit(if (hidden) "Carpeta oculta" else "Carpeta visible")
    }

    fun resetFolderVisibility() {
        updateFolderPrefs(_folderPrefs.value.copy(shown = emptySet(), hidden = emptySet()))
        _messages.tryEmit("Carpetas restablecidas")
    }

    private fun updateFolderPrefs(fp: FolderPrefs) {
        _folderPrefs.value = fp
        FolderPrefs.save(appContext, fp)
    }

    /** Crea una carpeta real dentro de Música. */
    @Suppress("DEPRECATION")
    fun createFolder(rawName: String): MusicFolder? {
        val name = rawName.replace(Regex("""[\\/:*?"<>|]"""), "").trim().take(60)
        if (name.isEmpty() || name.startsWith(".")) {
            _messages.tryEmit("Ese nombre no se puede usar")
            return null
        }
        val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        val dir = File(musicDir, name)
        runCatching { dir.mkdirs() }
        val path = dir.absolutePath
        val fp = _folderPrefs.value
        updateFolderPrefs(fp.copy(created = fp.created + path, hidden = fp.hidden - path))
        return library.value.folders.find { it.path == path }
            ?: MusicFolder(
                path = path,
                name = name,
                relativeDir = relativeDirOf(path) ?: "${Environment.DIRECTORY_MUSIC}/$name/",
                songs = emptyList(),
                sizeBytes = 0,
                hidden = false,
                createdInApp = true,
                lastAdded = Long.MAX_VALUE,
            )
    }

    /** Quita una carpeta creada en la app de la lista (solo si está vacía). */
    fun forgetCreatedFolder(path: String) {
        val fp = _folderPrefs.value
        updateFolderPrefs(fp.copy(created = fp.created - path))
        runCatching {
            val dir = File(path)
            if (dir.isDirectory && dir.list().isNullOrEmpty()) dir.delete()
        }
    }

    // ================= Mover archivos =================

    fun requestMove(songs: List<Song>, target: MusicFolder) {
        val toMove = songs.filter { it.folder != target.path }
        if (toMove.isEmpty()) {
            _messages.tryEmit("Ya están en «${target.name}»")
            return
        }
        val intent = if (MediaMover.needsWriteRequest && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                MediaMover.writeRequest(appContext, toMove)
            } catch (e: Exception) {
                _messages.tryEmit("Android no permitió mover estos archivos")
                return
            }
        } else {
            null
        }
        moveDialogLaunched = false
        _pendingMove.value = MoveJob(toMove, target, intent)
    }

    /** Se llama cuando el usuario acepta (o rechaza) el aviso de Android. */
    fun confirmMove(granted: Boolean) {
        val job = _pendingMove.value ?: return
        _pendingMove.value = null
        moveDialogLaunched = false
        if (!granted) {
            _messages.tryEmit("No se movió ningún archivo")
            return
        }
        viewModelScope.launch {
            val n = job.songs.size
            _busy.value = if (n == 1) "Moviendo 1 canción…" else "Moviendo $n canciones…"
            val result = try {
                MediaMover.move(appContext, job.songs, job.target)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                MediaMover.Result(0, n, emptyMap())
            }
            if (result.keyChanges.isNotEmpty()) migrateKeys(result.keyChanges)
            _busy.value = null
            _messages.tryEmit(
                when {
                    result.failed == 0 -> "${result.moved} movidas a «${job.target.name}»"
                    result.moved == 0 -> "No se pudieron mover (puede que esa carpeta no lo permita)"
                    else -> "${result.moved} movidas, ${result.failed} no se pudieron mover"
                }
            )
            loadSongs(force = true)
        }
    }

    /** En Android 8–10 los archivos movidos cambian de identificador: se actualizan playlists y favoritas. */
    private fun migrateKeys(changes: Map<String, String>) {
        updatePlaylists { list ->
            list.map { p -> p.copy(songKeys = p.songKeys.map { changes[it] ?: it }) }
        }
        setFavorites(_favorites.value.map { changes[it] ?: it })
    }

    // ================= Ecualizador y temporizador =================

    fun setEqEnabled(on: Boolean) = EqualizerManager.setEnabled(on)
    fun setEqBand(index: Int, level: Int) = EqualizerManager.setBand(index, level)
    fun useEqPreset(index: Int) = EqualizerManager.usePreset(index)
    fun resetEq() = EqualizerManager.reset()

    fun startSleepTimer(minutes: Int) = SleepTimer.start(minutes)
    fun cancelSleepTimer() = SleepTimer.cancel()

    companion object {
        private const val KEY_LYRICS_FOLDER = "lyrics_folder"
    }
}
