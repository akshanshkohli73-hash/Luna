/*
 * Luna - Unified Music Application (GPL-3.0)
 * Home screen: personalized, offline-first. Shows recently played + library with
 * quick access to discovery (search) and the Audio Lab.
 */
package com.luna.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.luna.music.db.entities.SongEntity
import com.luna.music.model.Song
import com.luna.music.ui.components.Artwork
import com.luna.music.ui.viewmodel.HomeViewModel
import com.luna.music.ui.viewmodel.PlayerViewModel
import com.luna.music.ui.viewmodel.playSongEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    playerVm: PlayerViewModel,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Luna", style = MaterialTheme.typography.displayMedium) },
                actions = {
                    IconButton(onClick = { navController.navigate("audiolab") }) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = "Audio Lab")
                    }
                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier =
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .padding(padding),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            if (state.recentlyPlayed.isNotEmpty()) {
                item { SectionTitle("Recently played") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.recentlyPlayed) { song ->
                            SongCard(song) { playerVm.playSongEntity(song) }
                        }
                    }
                }
            }
            item { SectionTitle("Your library") }
            items(state.songs) { song ->
                SongRow(song) { playerVm.playSongEntity(song) }
            }
            if (state.songs.isEmpty()) {
                item {
                    Column(
                        modifier =
                            androidx.compose.ui.Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Your library is empty.", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Search for music to start building it — everything you play is cached locally.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun SongCard(
    song: SongEntity,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            androidx.compose.ui.Modifier
                .width(140.dp)
                .clickable(onClick = onClick)
                .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Artwork(url = song.thumbnailUrl, size = 132.dp, corner = 12.dp)
        Text(song.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
        Text(song.artistName, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun SongRow(
    song: SongEntity,
    onClick: () -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier =
            androidx.compose.ui.Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Artwork(url = song.thumbnailUrl, size = 48.dp, corner = 8.dp)
        Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(song.artistName, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
    }
}
