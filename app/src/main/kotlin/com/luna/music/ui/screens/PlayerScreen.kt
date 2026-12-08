/*
 * Luna - Unified Music Application (GPL-3.0)
 * Full-screen player: artwork, transport controls, seek bar, speed, sleep timer,
 * and synced lyrics. Bound to the single playback engine. The "Audio Lab" entry
 * demonstrates Luna's DSP integration.
 */
package com.luna.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.luna.music.lyrics.parser.LrcParser
import com.luna.music.ui.components.Artwork
import com.luna.music.ui.viewmodel.LyricsViewModel
import com.luna.music.ui.viewmodel.PlayerViewModel
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    navController: NavHostController,
    playerVm: PlayerViewModel,
    lyricsVm: LyricsViewModel = hiltViewModel(),
) {
    val engine by playerVm.engine.collectAsStateWithLifecycle()
    val song by engine?.currentSong?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val isPlaying by engine?.isPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val position by engine?.positionMs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(0L) }
    val duration by engine?.durationMs?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(0L) }
    val shuffle by engine?.shuffleOn?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val repeat by engine?.repeatMode?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(com.luna.music.playback.RepeatMode.OFF) }

    var showLyrics by remember { mutableStateOf(false) }

    // Drive lyrics for the current track.
    LaunchedEffect(song?.id) {
        song?.let { lyricsVm.loadFor(it) }
    }
    // Auto-scroll lyrics to the active line.
    val activeLine = if (showLyrics) lyricsVm.activeIndex(position) else -1

    Column(
        modifier =
            androidx.compose.ui.Modifier
                .fillMaxSize()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
            Spacer(modifier = androidx.compose.ui.Modifier.weight(1f))
            IconButton(onClick = { navController.navigate("audiolab") }) { Icon(Icons.Filled.GraphicEq, contentDescription = "Audio Lab") }
            IconButton(onClick = { showLyrics = !showLyrics }) { Text(if (showLyrics) "Art" else "Lyrics") }
        }

        Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
        Artwork(url = song?.thumbnailUrl, size = 280.dp, corner = 24.dp)

        Spacer(modifier = androidx.compose.ui.Modifier.height(24.dp))
        Text(song?.title ?: "Nothing playing", style = MaterialTheme.typography.displaySmall, maxLines = 2)
        Text(song?.artistNames ?: "", style = MaterialTheme.typography.bodyLarge)

        if (showLyrics) {
            LyricsView(lyricsVm, position, activeLine)
        } else {
            Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
            Slider(
                value = if (duration > 0) position.toFloat().coerceAtMost(duration.toFloat()) else 0f,
                onValueChange = { playerVm.seek(it.toLong()) },
                valueRange = 0f..(duration.coerceAtLeast(1).toFloat()),
                modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
            )
            Row(modifier = androidx.compose.ui.Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatMs(position), style = MaterialTheme.typography.labelMedium)
                Text(formatMs(duration), style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
        Row(
            modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            IconButton(onClick = { playerVm.setShuffle(!shuffle) }) {
                Icon(Icons.Filled.Shuffle, contentDescription = "Shuffle", tint = if (shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = { playerVm.previous() }) { Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous") }
            IconButton(onClick = { playerVm.togglePlayPause() }) {
                Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Play/Pause", modifier = androidx.compose.ui.Modifier.size(48.dp))
            }
            IconButton(onClick = { playerVm.next() }) { Icon(Icons.Filled.SkipNext, contentDescription = "Next") }
            IconButton(onClick = { playerVm.cycleRepeat() }) {
                val icon = if (repeat == com.luna.music.playback.RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat
                Icon(icon, contentDescription = "Repeat", tint = if (repeat != com.luna.music.playback.RepeatMode.OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun LyricsView(
    lyricsVm: LyricsViewModel,
    position: Long,
    activeLine: Int,
) {
    val lyrics by lyricsVm.lyrics.collectAsStateWithLifecycle(initialValue = null)
    val listState = rememberLazyListState()
    LaunchedEffect(activeLine) {
        if (activeLine >= 0) listState.animateScrollToItem(activeLine.coerceAtMost((lyrics?.units?.size ?: 1) - 1))
    }
    if (lyrics == null) {
        Box(modifier = androidx.compose.ui.Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No lyrics found.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    val units = lyrics!!.units
    LazyColumn(state = listState, modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(units) { index, unit ->
            val active = index == activeLine
            Text(
                unit.text,
                style = if (active) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            )
        }
    }
}

private fun formatMs(ms: Long): String {
    val total = (ms / 1000).toInt()
    val m = total / 60
    val s = total % 60
    return "%d:%02d".format(m, s)
}
