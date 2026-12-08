/*
 * Luna - Unified Music Application (GPL-3.0)
 * Library screen: songs, albums, artists, favorites — offline-first from Room.
 */
package com.luna.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.luna.music.model.Song
import com.luna.music.ui.components.Artwork
import com.luna.music.ui.viewmodel.LibraryViewModel
import com.luna.music.ui.viewmodel.PlayerViewModel
import com.luna.music.ui.viewmodel.playSongEntity

@Composable
fun LibraryScreen(
    navController: NavHostController,
    playerVm: PlayerViewModel,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Songs", "Favorites")
    val songs by viewModel.songs.collectAsStateWithLifecycle(initialValue = emptyList())
    val favorites by viewModel.favorites.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { i, label ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(label) })
            }
        }
        LazyColumn(modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(8.dp)) {
            val list = if (tab == 0) songs else songs.filter { it.songId in favorites.map { f -> f.songId } }
            items(list) { song ->
                Row(
                    modifier =
                        androidx.compose.ui.Modifier
                            .fillMaxWidth()
                            .clickable { playerVm.playSongEntity(song) }
                            .padding(12.dp),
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
        }
    }
}
