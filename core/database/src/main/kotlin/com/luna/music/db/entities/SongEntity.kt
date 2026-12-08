/*
 * Luna - Unified Music Application (GPL-3.0)
 * Room entities for the offline-first local library. Schema inspired by the
 * convergent Room models in VIVI / Echo (with original Luna typing).
 */
package com.luna.music.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "songs",
    indices = [
        Index("title"),
        Index(value = ["albumId"], name = "index_songs_album_id"),
        Index(value = ["artistId"], name = "index_songs_artist_id"),
    ],
)
data class SongEntity(
    @PrimaryKey val songId: String,
    val title: String,
    val artistId: String? = null,
    val artistName: String = "",
    val albumId: String? = null,
    val albumTitle: String? = null,
    val durationSeconds: Int = 0,
    val thumbnailUrl: String? = null,
    val streamToken: String? = null,
    val providerId: String = "innertube",
    val bitrateKbps: Int? = null,
    val isExplicit: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0")
    val playCount: Int = 0,
)

@Entity(tableName = "albums", indices = [Index("title")])
data class AlbumEntity(
    @PrimaryKey val albumId: String,
    val title: String,
    val artistName: String = "",
    val year: Int? = null,
    val thumbnailUrl: String? = null,
    val songCount: Int = 0,
)

@Entity(tableName = "artists", indices = [Index("name")])
data class ArtistEntity(
    @PrimaryKey val artistId: String,
    val name: String,
    val thumbnailUrl: String? = null,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val playlistId: String,
    val name: String,
    val description: String? = null,
    val thumbnailUrl: String? = null,
    val isEditable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    indices = [Index("songId")],
)
data class PlaylistSongMap(
    val playlistId: String,
    val songId: String,
    val position: Int,
)

@Entity(tableName = "favorites", primaryKeys = ["songId"])
data class FavoriteEntity(
    val songId: String,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "history",
    indices = [Index("playedAt")],
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: String,
    val playedAt: Long = System.currentTimeMillis(),
    val durationListenedSeconds: Int = 0,
)

@Entity(tableName = "search_history", primaryKeys = ["query"])
data class SearchHistoryEntity(
    val query: String,
    val lastSearched: Long = System.currentTimeMillis(),
)
