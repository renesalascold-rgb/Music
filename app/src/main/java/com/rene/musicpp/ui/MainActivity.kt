package com.rene.musicpp.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rene.musicpp.ui.theme.AccentColor
import com.rene.musicpp.ui.theme.AuroraBackground
import com.rene.musicpp.ui.theme.BgColor
import com.rene.musicpp.ui.theme.Card2Color
import com.rene.musicpp.ui.theme.NowArt
import com.rene.musicpp.ui.theme.GlassFillStrong
import com.rene.musicpp.ui.theme.MusicPPTheme
import com.rene.musicpp.ui.theme.TextDim
import com.rene.musicpp.ui.theme.TextMain
import com.rene.musicpp.ui.theme.glass

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Hora, batería y barra de navegación siempre en claro, aunque el celular esté en modo claro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MusicPPTheme {
                MusicPPApp(vm)
            }
        }
    }
}

private fun audioPermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE

private fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

@Composable
fun MusicPPApp(vm: MainViewModel) {
    val context = LocalContext.current
    val permission = remember { audioPermission() }
    var granted by remember { mutableStateOf(hasPermission(context, permission)) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        granted = result[permission] == true || hasPermission(context, permission)
    }

    LaunchedEffect(Unit) {
        val wanted = buildList {
            if (!granted) add(permission)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (wanted.isNotEmpty()) launcher.launch(wanted.toTypedArray())
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        granted = hasPermission(context, permission)
    }
    LaunchedEffect(granted) {
        if (granted) vm.loadSongs()
    }

    if (granted) {
        MainScaffold(vm)
    } else AuroraBackground(Modifier.fillMaxSize()) {
        PermissionScreen(
            onRequest = { launcher.launch(arrayOf(permission)) },
            onOpenSettings = {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            },
        )
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit, onOpenSettings: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = AccentColor, modifier = Modifier.size(72.dp))
        Spacer(Modifier.height(16.dp))
        Text(
            "Cuicacalli necesita ver tu música",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Solo lee los archivos de audio de tu celular para mostrarlos aquí. No sube nada a internet.",
            color = TextDim,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        GlassButton("Dar permiso", null, onRequest, highlighted = true)
        TextButton(onClick = onOpenSettings) { Text("Abrir ajustes de la app") }
    }
}

/** Le avisa al fondo «Portada» qué canción suena, sin redibujar el resto de la pantalla. */
@Composable
private fun ArtSync(vm: MainViewModel) {
    val state by vm.player.collectAsStateWithLifecycle()
    val art = state.nowPlaying?.artUri
    LaunchedEffect(art) { NowArt.uri = art }
}

private data class Tab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("Canciones", Icons.Rounded.LibraryMusic),
    Tab("Playlists", Icons.AutoMirrored.Rounded.QueueMusic),
    Tab("Carpetas", Icons.Rounded.Folder),
    Tab("Favoritas", Icons.Rounded.FavoriteBorder),
    Tab("Ajustes", Icons.Rounded.Settings),
)
private const val TAB_SONGS = 0
private const val TAB_PLAYLISTS = 1
private const val TAB_FOLDERS = 2
private const val TAB_FAVORITES = 3

@Composable
private fun MainScaffold(vm: MainViewModel) {
    val context = LocalContext.current
    val hasSong by remember { vm.nowPlayingKey }.collectAsStateWithLifecycle()
    val pendingMove by vm.pendingMove.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableIntStateOf(TAB_FOLDERS) }
    var openPlaylist by rememberSaveable { mutableStateOf<String?>(null) }
    var openFolder by rememberSaveable { mutableStateOf<String?>(null) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            vm.setLyricsFolder(uri)
        }
    }

    // ----- Mover archivos: aviso de Android (11+) o permiso de escritura (8–10) -----
    val writeRequest = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        vm.confirmMove(result.resultCode == Activity.RESULT_OK)
    }
    val legacyWrite = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        vm.confirmMove(ok)
    }
    LaunchedEffect(pendingMove) {
        val job = pendingMove ?: return@LaunchedEffect
        if (vm.moveDialogLaunched) return@LaunchedEffect
        vm.moveDialogLaunched = true
        val intent = job.intent
        when {
            intent != null -> writeRequest.launch(IntentSenderRequest.Builder(intent.intentSender).build())
            hasPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) -> vm.confirmMove(true)
            else -> legacyWrite.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    LaunchedEffect(Unit) {
        vm.messages.collect { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    val inDetail = (tab == TAB_PLAYLISTS && openPlaylist != null) || (tab == TAB_FOLDERS && openFolder != null)
    BackHandler(enabled = !showPlayer && tab != TAB_FOLDERS && !inDetail) { tab = TAB_FOLDERS }
    BackHandler(enabled = !showPlayer && inDetail) {
        if (tab == TAB_PLAYLISTS) openPlaylist = null else openFolder = null
    }

    ArtSync(vm)
    AuroraBackground(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = TextMain,
            bottomBar = {
                Column {
                    if (hasSong != null) MiniPlayer(vm, onOpen = { showPlayer = true })
                    NavigationBar(containerColor = BgColor.copy(alpha = 0.94f), tonalElevation = 0.dp) {
                        TABS.forEachIndexed { i, t ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = {
                                    if (tab == i) {
                                        if (i == TAB_PLAYLISTS) openPlaylist = null
                                        if (i == TAB_FOLDERS) openFolder = null
                                    }
                                    tab = i
                                },
                                icon = { Icon(t.icon, contentDescription = null) },
                                label = { Text(t.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextMain,
                                    selectedTextColor = TextMain,
                                    indicatorColor = GlassFillStrong,
                                    unselectedIconColor = TextDim,
                                    unselectedTextColor = TextDim,
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                when (tab) {
                    TAB_SONGS -> SongsScreen(vm)
                    TAB_PLAYLISTS -> {
                        val id = openPlaylist
                        if (id == null) PlaylistsScreen(vm, onOpen = { openPlaylist = it })
                        else PlaylistDetailScreen(vm, id, onBack = { openPlaylist = null })
                    }
                    TAB_FOLDERS -> {
                        val path = openFolder
                        if (path == null) FoldersScreen(vm, onOpen = { openFolder = it })
                        else FolderDetailScreen(vm, path, onBack = { openFolder = null })
                    }
                    TAB_FAVORITES -> FavoritesScreen(vm)
                    else -> SettingsScreen(vm, onPickLyricsFolder = { folderPicker.launch(null) })
                }
            }
        }

        AnimatedVisibility(
            visible = showPlayer,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            PlayerScreen(vm, onClose = { showPlayer = false })
        }

        val busyText = busy
        if (busyText != null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier.glass(RoundedCornerShape(20.dp), fill = Card2Color.copy(alpha = 0.95f)).padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text(busyText)
                }
            }
        }
    }
}
