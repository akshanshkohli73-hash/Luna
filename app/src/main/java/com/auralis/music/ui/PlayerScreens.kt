package com.auralis.music.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auralis.music.playback.PlaybackModes
import com.auralis.music.ui.theme.AuralisRadius
import com.auralis.music.ui.theme.AuralisSpace
import java.util.Locale

@Composable
internal fun MiniPlayer(state: PlayerViewState, onOpen: () -> Unit, onToggle: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 9.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            ArtworkToken(Modifier.size(40.dp))
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(state.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(state.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            IconButton(onClick = onToggle) {
                Icon(if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = if (state.isPlaying) "Pause" else "Play")
            }
        }
    }
}

@Composable
internal fun FullPlayer(
    state: PlayerViewState,
    onBack: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onSpeed: (Float) -> Unit,
) {
    var sliderPosition by remember { mutableFloatStateOf(state.positionMs.toFloat()) }
    var isDragging by remember { mutableStateOf(false) }
    LaunchedEffect(state.positionMs, isDragging) {
        if (!isDragging) sliderPosition = state.positionMs.toFloat()
    }
    Column(Modifier.fillMaxSize().padding(horizontal = AuralisSpace.xLarge)) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
            Spacer(Modifier.weight(1f))
            Text("NOW PLAYING", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }
        Spacer(Modifier.weight(0.8f))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val artworkHeight = minOf(maxWidth, maxHeight * 0.42f, 300.dp)
            ArtworkToken(Modifier.fillMaxWidth().height(artworkHeight), large = true)
        }
        Spacer(Modifier.height(34.dp))
        Text(state.title.ifBlank { "Nothing playing" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(6.dp))
        Text(state.artist.ifBlank { "Choose a track from your library" }, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onShuffle, enabled = state.hasItem) {
                Text(if (state.shuffleEnabled) "Shuffle on" else "Shuffle")
            }
            TextButton(onClick = onRepeat, enabled = state.hasItem) {
                Text(PlaybackModes.repeatLabel(state.repeatMode))
            }
            PlaybackSpeedMenu(speed = state.playbackSpeed, enabled = state.hasItem, onSelect = onSpeed)
        }
        Slider(
            value = sliderPosition.coerceIn(0f, state.durationMs.coerceAtLeast(1L).toFloat()),
            onValueChange = {
                sliderPosition = it
                isDragging = true
            },
            onValueChangeFinished = {
                onSeek(sliderPosition.toLong())
                isDragging = false
            },
            valueRange = 0f..state.durationMs.coerceAtLeast(1L).toFloat(),
            enabled = state.hasItem && state.durationMs > 0L,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTime(sliderPosition.toLong()), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatTime(state.durationMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious, enabled = state.hasItem) { Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous track", modifier = Modifier.size(34.dp)) }
            Spacer(Modifier.width(28.dp))
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(68.dp).clickable(enabled = state.hasItem, onClick = onToggle)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = if (state.isPlaying) "Pause" else "Play", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(34.dp))
                }
            }
            Spacer(Modifier.width(28.dp))
            IconButton(onClick = onNext, enabled = state.hasItem) { Icon(Icons.Filled.SkipNext, contentDescription = "Next track", modifier = Modifier.size(34.dp)) }
        }
        Spacer(Modifier.weight(0.6f))
    }
}

@Composable
private fun PlaybackSpeedMenu(speed: Float, enabled: Boolean, onSelect: (Float) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val speeds = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
    Box {
        TextButton(onClick = { expanded = true }, enabled = enabled) {
            Text(String.format(Locale.getDefault(), "%.2g×", speed))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            speeds.forEach { candidate ->
                DropdownMenuItem(
                    text = { Text(String.format(Locale.getDefault(), "%.2g×", candidate)) },
                    onClick = {
                        onSelect(candidate)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ArtworkToken(modifier: Modifier = Modifier, large: Boolean = false) {
    Box(
        modifier.clip(RoundedCornerShape(if (large) AuralisRadius.artwork else AuralisRadius.control)).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        AuralisSymbol(
            modifier = Modifier.size(if (large) 72.dp else 22.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
            description = if (large) "Artwork unavailable" else null,
        )
    }
}

internal fun formatTime(milliseconds: Long): String {
    val seconds = (milliseconds.coerceAtLeast(0L) / 1000L)
    return String.format(Locale.getDefault(), "%d:%02d", seconds / 60L, seconds % 60L)
}
