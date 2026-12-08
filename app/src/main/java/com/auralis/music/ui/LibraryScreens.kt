package com.auralis.music.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auralis.music.library.LocalTrack
import com.auralis.music.ui.theme.AuralisRadius
import com.auralis.music.ui.theme.AuralisSpace

@Composable
internal fun LibraryScreen(
    tracks: List<LocalTrack>,
    likedOnly: Boolean,
    likedIds: Set<Long>,
    hasPermission: Boolean,
    scanError: Boolean,
    isScanning: Boolean,
    onRequestPermission: () -> Unit,
    onToggleFilter: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onRefresh: () -> Unit,
    onPlay: (Int) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = AuralisSpace.xLarge)) {
        BrandHeader(eyebrow = "YOUR COLLECTION", title = "Library")
        when {
            !hasPermission -> EmptyState(
                title = "Your music stays yours",
                body = "Allow audio access to browse and play music already on this device. Auralis does not upload your files.",
                action = "Allow audio access",
                onAction = onRequestPermission,
            )
            isScanning -> Column(
                Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(18.dp))
                Text("Reading your library", style = MaterialTheme.typography.titleLarge)
            }
            scanError -> EmptyState(
                title = "Library could not be read",
                body = "Android did not return your audio collection. Check the permission and try again.",
                action = "Try again",
                onAction = onRefresh,
            )
            tracks.isEmpty() && likedOnly -> EmptyState(
                title = "No liked tracks yet",
                body = "Tap the heart beside a track to keep it in your liked collection.",
                action = "Show all tracks",
                onAction = onToggleFilter,
            )
            tracks.isEmpty() -> EmptyState(
                title = "A little quiet here",
                body = "No music files are visible yet. Add audio to this device, then refresh your library.",
                action = "Refresh library",
                onAction = onRefresh,
            )
            else -> {
                Row(
                    Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${tracks.size} ${if (likedOnly) "liked" else "tracks"}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (likedOnly) "All tracks" else "Liked",
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onToggleFilter).padding(horizontal = 10.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text("Refresh", modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onRefresh).padding(horizontal = 10.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                        TrackRow(
                            track = track,
                            liked = track.id in likedIds,
                            onClick = { onPlay(index) },
                            onToggleFavorite = { onToggleFavorite(track.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    tracks: List<LocalTrack>,
    hasPermission: Boolean,
    likedIds: Set<Long>,
    onOpenLibrary: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onPlay: (Int) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = AuralisSpace.xLarge)) {
        BrandHeader(eyebrow = "FIND IT HERE", title = "Search")
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            placeholder = { Text("Track, artist or album") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search local music") },
            singleLine = true,
            shape = RoundedCornerShape(AuralisRadius.surface),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
        )
        Spacer(Modifier.height(14.dp))
        when {
            !hasPermission -> Column {
                Text("Allow audio access from Library to search your device music.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Text("Open Library", modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onOpenLibrary).padding(horizontal = 12.dp, vertical = 10.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            }
            query.isBlank() -> Text("Search is performed on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            tracks.isEmpty() -> Text("No matching tracks in your local library.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                itemsIndexed(tracks, key = { _, track -> track.id }) { index, track ->
                    TrackRow(
                        track = track,
                        liked = track.id in likedIds,
                        onClick = { onPlay(index) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun AboutScreen() {
    Column(Modifier.fillMaxSize().padding(horizontal = AuralisSpace.xLarge)) {
        BrandHeader(eyebrow = "MADE FOR LISTENING", title = "Auralis")
        Spacer(Modifier.height(34.dp))
        Text("Quietly yours.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "A local-first music player. Your library and searches stay on this device. Network discovery and account integrations are not enabled in this build.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(26.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        Spacer(Modifier.height(16.dp))
        Text("Auralis · preview 0.1.0", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BrandHeader(eyebrow: String, title: String) {
    Column(Modifier.padding(top = 28.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                AuralisSymbol(Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(Modifier.width(9.dp))
            Text("AURALIS", style = MaterialTheme.typography.labelLarge, letterSpacing = 2.4.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(22.dp))
        Text(eyebrow, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.8.sp, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(5.dp))
        Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp)
    }
}

@Composable
private fun EmptyState(title: String, body: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        Text("♫", color = MaterialTheme.colorScheme.primary, fontSize = 32.sp)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(22.dp))
        Button(onClick = onAction) { Text(action) }
    }
}

@Composable
private fun TrackRow(
    track: LocalTrack,
    liked: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(AuralisRadius.control)).clickable(onClick = onClick).padding(vertical = 10.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            AuralisSymbol(Modifier.size(24.dp))
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${track.artist} · ${track.album}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Text(formatTime(track.durationMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.semantics {
                contentDescription = if (liked) "Remove ${track.title} from liked songs" else "Add ${track.title} to liked songs"
            },
        ) {
            Text(
                if (liked) "♥" else "♡",
                color = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 20.sp,
            )
        }
    }
}
