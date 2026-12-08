/*
 * Luna - Unified Music Application (GPL-3.0)
 * Core domain models. These are provider-agnostic: a Song can come from Innertube,
 * a local file, or (in the future) Spotify/Navidrome behind providers:api.
 */
package com.luna.music.model

import kotlinx.serialization.Serializable

@Serializable
data class Artist(
    val id: String,
    val name: String,
    val thumbnailUrl: String? = null,
)

@Serializable
data class Album(
    val id: String,
    val title: String,
    val artists: List<Artist> = emptyList(),
    val year: Int? = null,
    val thumbnailUrl: String? = null,
    val songCount: Int = 0,
)

@Serializable
data class Song(
    val id: String,
    val title: String,
    val artists: List<Artist> = emptyList(),
    val album: Album? = null,
    val durationSeconds: Int = 0,
    val thumbnailUrl: String? = null,
    /** Opaque provider token used to resolve the actual stream URL at play time. */
    val streamToken: String? = null,
    /** Source provider id, e.g. "innertube", "local". */
    val providerId: String = "innertube",
    /** Actual stream bitrate when known (used for honest quality display). */
    val bitrateKbps: Int? = null,
    val isExplicit: Boolean = false,
) {
    val artistNames: String
        get() = artists.joinToString(", ") { it.name }
}

@Serializable
data class Playlist(
    val id: String,
    val name: String,
    val description: String? = null,
    val thumbnailUrl: String? = null,
    val songCount: Int = 0,
    val isEditable: Boolean = true,
)
