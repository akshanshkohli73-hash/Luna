/*
 * Luna - Unified Music Application (GPL-3.0)
 * Search screen: query input, recent searches, and provider-backed results
 * (Innertube). Results are cached into the local library for offline replay.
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.luna.music.model.Song
import com.luna.music.ui.components.Artwork
import com.luna.music.ui.viewmodel.PlayerViewModel
import com.luna.music.ui.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    navController: NavHostController,
    playerVm: PlayerViewModel,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val searching by viewModel.isSearching.collectAsStateWithLifecycle()
    val recents by viewModel.recentSearches.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::setQuery,
            modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
            placeholder = { Text("Search songs, artists, albums") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setQuery("") }) { Icon(Icons.Filled.Clear, contentDescription = "Clear") }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
            singleLine = true,
        )

        if (searching) {
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        }

        if (results == null && recents.isNotEmpty()) {
            Text("Recent searches", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, modifier = androidx.compose.ui.Modifier.padding(top = 16.dp))
            recents.forEach { recent ->
                TextButton(onClick = { viewModel.setQuery(recent.query); viewModel.search(recent.query) }) {
                    Text(recent.query)
                }
            }
        }

        val songs = results?.songs.orEmpty()
        if (songs.isNotEmpty()) {
            LazyColumn(modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(top = 8.dp)) {
                items(songs) { song ->
                    SearchResultRow(song) { playerVm.play(song) }
                }
            }
        } else if (!searching && query.isNotBlank()) {
            Text("No results.", modifier = androidx.compose.ui.Modifier.padding(16.dp))
        }
    }
}

@Composable
private fun SearchResultRow(
    song: Song,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            androidx.compose.ui.Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Artwork(url = song.thumbnailUrl, size = 48.dp, corner = 8.dp)
        Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
            Text(song.title, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(song.artistNames, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
        // Honest quality display: only show bitrate when actually known.
        song.bitrateKbps?.let {
            Text("$it kbps", style = androidx.compose.material3.MaterialTheme.typography.labelMedium)
        }
    }
}
