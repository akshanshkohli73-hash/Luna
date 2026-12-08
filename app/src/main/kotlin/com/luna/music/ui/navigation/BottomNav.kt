/*
 * Luna - Unified Music Application (GPL-3.0)
 * Bottom navigation + persistent mini-player overlay.
 */
package com.luna.music.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.luna.music.model.Song
import com.luna.music.playback.RepeatMode
import com.luna.music.ui.components.Artwork
import com.luna.music.ui.components.PlayingPulse
import com.luna.music.ui.viewmodel.PlayerViewModel

sealed class Screen(
    val route: String,
    val label: String,
) {
    data object Home : Screen("home", "Home")

    data object Search : Screen("search", "Search")

    data object Library : Screen("library", "Library")

    data object Settings : Screen("settings", "Settings")
}

val bottomScreens = listOf(Screen.Home, Screen.Search, Screen.Library, Screen.Settings)

@Composable
fun BottomNavBar(navController: NavHostController) {
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    NavigationBar {
        bottomScreens.forEach { screen ->
            val selected = current == screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) navController.navigate(screen.route) },
                icon = {
                    Icon(
                        imageVector =
                            when (screen) {
                                Screen.Home -> Icons.Filled.Home
                                Screen.Search -> Icons.Filled.Search
                                Screen.Library -> Icons.Filled.LibraryMusic
                                Screen.Settings -> Icons.Filled.Favorite
                            },
                        contentDescription = screen.label,
                    )
                },
                label = { Text(screen.label) },
            )
        }
    }
}

@Composable
fun MiniPlayer(
    navController: NavHostController,
    playerVm: PlayerViewModel,
) {
    val engine by playerVm.engine.collectAsStateWithLifecycle()
    val currentSong by engine?.currentSong?.collectAsStateWithLifecycle() ?: return
    val isPlaying by engine?.isPlaying?.collectAsStateWithLifecycle() ?: return

    if (currentSong == null) return
    currentSong?.let { song ->
        Column(
            modifier =
                androidx.compose.ui.Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("player") }
                    .padding(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = androidx.compose.ui.Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Artwork(url = song.thumbnailUrl, size = 48.dp, corner = 10.dp)
                Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                    Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(song.artistNames, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                }
                if (isPlaying) PlayingPulse()
                androidx.compose.material3.IconButton(onClick = { playerVm.togglePlayPause() }) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                    )
                }
            }
        }
    }
}

// Helper used by screens to start playback of a Song list.
fun PlayerViewModel.playSongs(
    songs: List<Song>,
    startIndex: Int,
) {
    playQueue(songs, startIndex)
}
