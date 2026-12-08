package com.auralis.music.library

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

/** A device-owned audio item, identified by its MediaStore row. */
data class LocalTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: Uri,
) {
    fun asMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId("local:$id")
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .build(),
        )
        .build()
}

/** Pure local-search policy so it can be tested without Android framework dependencies. */
object TrackSearch {
    fun filter(tracks: List<LocalTrack>, query: String): List<LocalTrack> =
        tracks.filter { matches(it.title, it.artist, it.album, query) }

    fun matches(title: String, artist: String, album: String, query: String): Boolean {
        val terms = query.trim().lowercase().split(Regex("\\s+")).filter(String::isNotBlank)
        if (terms.isEmpty()) return true
        val searchable = "$title $artist $album".lowercase()
        return terms.all { term -> searchable.contains(term) }
    }
}
