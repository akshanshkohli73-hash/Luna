package com.auralis.music.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.auralis.music.library.FavoritePolicy
import com.auralis.music.library.FavoritesStore
import com.auralis.music.library.LocalAudioRepository
import com.auralis.music.library.LocalTrack
import com.auralis.music.library.TrackSearch
import com.auralis.music.playback.PlaybackModes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal enum class Destination { LIBRARY, SEARCH, ABOUT, PLAYER }

internal data class PlayerViewState(
    val title: String = "",
    val artist: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val playbackSpeed: Float = 1f,
    val hasItem: Boolean = false,
)

@Composable
fun AuralisApp(controller: MediaController?, initialAudioPermission: Boolean) {
    val context = LocalContext.current
    val favoritesStore = remember(context) { FavoritesStore(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasAudioPermission by remember { mutableStateOf(initialAudioPermission) }
    var tracks by remember { mutableStateOf(emptyList<LocalTrack>()) }
    var visibleTracks by remember { mutableStateOf(emptyList<LocalTrack>()) }
    var libraryTracks by remember { mutableStateOf(emptyList<LocalTrack>()) }
    var likedIds by remember { mutableStateOf(emptySet<Long>()) }
    var likedOnly by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }
    var scanRevision by remember { mutableStateOf(0) }
    var destination by remember { mutableStateOf(Destination.LIBRARY) }
    var searchText by remember { mutableStateOf("") }
    var playerState by remember { mutableStateOf(PlayerViewState()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val permission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> hasAudioPermission = granted }

    DisposableEffect(lifecycleOwner, context, permission, hasAudioPermission) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasAudioPermission = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(hasAudioPermission, scanRevision) {
        if (hasAudioPermission) {
            isScanning = true
            try {
                tracks = withContext(Dispatchers.IO) {
                    LocalAudioRepository(context.applicationContext).readTracks()
                }
                scanError = false
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: SecurityException) {
                hasAudioPermission = false
                scanError = true
            } catch (_: RuntimeException) {
                scanError = true
            } finally {
                isScanning = false
            }
        }
    }

    LaunchedEffect(favoritesStore) {
        likedIds = withContext(Dispatchers.IO) { favoritesStore.readIds() }
    }

    LaunchedEffect(tracks, likedIds, likedOnly) {
        libraryTracks = withContext(Dispatchers.Default) {
            if (likedOnly) tracks.filter { it.id in likedIds } else tracks
        }
    }

    LaunchedEffect(controller, lifecycleOwner) {
        if (controller == null) {
            playerState = PlayerViewState()
            return@LaunchedEffect
        }
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val mediaItem = controller.currentMediaItem
                val metadata = mediaItem?.mediaMetadata
                val duration = controller.duration.takeIf { it > 0 } ?: 0L
                playerState = PlayerViewState(
                    title = metadata?.title?.toString().orEmpty(),
                    artist = metadata?.artist?.toString().orEmpty(),
                    isPlaying = controller.isPlaying,
                    positionMs = controller.currentPosition.coerceAtLeast(0L),
                    durationMs = duration,
                    shuffleEnabled = controller.shuffleModeEnabled,
                    repeatMode = controller.repeatMode,
                    playbackSpeed = controller.playbackParameters.speed,
                    hasItem = mediaItem != null,
                )
                delay(450)
            }
        }
    }

    LaunchedEffect(tracks, searchText) {
        visibleTracks = withContext(Dispatchers.Default) { TrackSearch.filter(tracks, searchText) }
    }
    val toggleFavorite: (Long) -> Unit = { id ->
        val updated = FavoritePolicy.toggle(likedIds, id)
        likedIds = updated
        favoritesStore.writeIds(updated)
    }
    val playTrack: (List<LocalTrack>, Int) -> Unit = { queue, index ->
        val player = controller
        if (player == null) {
            coroutineScope.launch { snackbarHostState.showSnackbar("Playback session is still connecting. Try again shortly.") }
        } else {
            coroutineScope.launch {
                try {
                    val items = withContext(Dispatchers.Default) { queue.map(LocalTrack::asMediaItem) }
                    player.setMediaItems(items, index, 0L)
                    player.prepare()
                    player.play()
                    destination = Destination.PLAYER
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: RuntimeException) {
                    snackbarHostState.showSnackbar("This audio could not be started.")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Column {
                if (playerState.hasItem && destination != Destination.PLAYER) {
                    MiniPlayer(
                        state = playerState,
                        onOpen = { destination = Destination.PLAYER },
                        onToggle = {
                            if (playerState.isPlaying) controller?.pause() else controller?.play()
                        },
                    )
                }
                if (destination != Destination.PLAYER) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NavigationBarItem(
                            selected = destination == Destination.LIBRARY,
                            onClick = { destination = Destination.LIBRARY },
                            icon = { AuralisSymbol(Modifier.size(22.dp)) },
                            label = { Text("Library") },
                        )
                        NavigationBarItem(
                            selected = destination == Destination.SEARCH,
                            onClick = { destination = Destination.SEARCH },
                            icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            label = { Text("Search") },
                        )
                        NavigationBarItem(
                            selected = destination == Destination.ABOUT,
                            onClick = { destination = Destination.ABOUT },
                            icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                            label = { Text("About") },
                        )
                    }
                }
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = destination,
            label = "Auralis destination",
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { page ->
            when (page) {
                Destination.LIBRARY -> LibraryScreen(
                    tracks = libraryTracks,
                    likedOnly = likedOnly,
                    likedIds = likedIds,
                    hasPermission = hasAudioPermission,
                    scanError = scanError,
                    isScanning = isScanning,
                    onRequestPermission = { permissionLauncher.launch(permission) },
                    onToggleFilter = { likedOnly = !likedOnly },
                    onToggleFavorite = toggleFavorite,
                    onRefresh = {
                        if (hasAudioPermission) {
                            scanError = false
                            scanRevision++
                        }
                    },
                    onPlay = { index -> playTrack(libraryTracks, index) },
                )
                Destination.SEARCH -> SearchScreen(
                    query = searchText,
                    onQueryChange = { searchText = it },
                    tracks = visibleTracks,
                    hasPermission = hasAudioPermission,
                    likedIds = likedIds,
                    onOpenLibrary = { destination = Destination.LIBRARY },
                    onToggleFavorite = toggleFavorite,
                    onPlay = { index -> playTrack(visibleTracks, index) },
                )
                Destination.ABOUT -> AboutScreen()
                Destination.PLAYER -> FullPlayer(
                    state = playerState,
                    onBack = { destination = Destination.LIBRARY },
                    onToggle = {
                        if (playerState.isPlaying) controller?.pause() else controller?.play()
                    },
                    onNext = { controller?.seekToNext() },
                    onPrevious = { controller?.seekToPrevious() },
                    onSeek = { controller?.seekTo(it) },
                    onShuffle = { controller?.setShuffleModeEnabled(!playerState.shuffleEnabled) },
                    onRepeat = {
                        controller?.setRepeatMode(PlaybackModes.nextRepeatMode(playerState.repeatMode))
                    },
                    onSpeed = { speed -> controller?.setPlaybackSpeed(speed) },
                )
            }
        }
    }
}
