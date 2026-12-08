/*
 * Luna - Unified Music Application (GPL-3.0)
 * Provider abstraction. Adapted from Mochy's modules/api
 * (realidkroo/Mochy-Music, GPL-3.0): CatalogModule / ServiceIntegrationModule /
 * ModuleHost / ModuleArt / ModuleIdentity / ModuleFields.
 *
 * Why this boundary: it lets any music backend (Innertube, Spotify, Navidrome,
 * JioSaavn, Apple Music) plug in behind a stable interface without touching the
 * UI, playback, or library layers. See docs/INTEGRATION_STRATEGY.md.
 */
package com.luna.music.providers.api

import com.luna.music.model.Album
import com.luna.music.model.Artist
import com.luna.music.model.Playlist
import com.luna.music.model.Song

// ---------- Sandboxed host capabilities (a provider never touches the system directly) ----------

data class HttpRequest(
    val url: String,
    val method: String = "GET",
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray? = null,
)

data class HttpResponse(
    val code: Int,
    val body: ByteArray,
    val headers: Map<String, String> = emptyMap(),
) {
    fun header(name: String): String? = headers[name.lowercase()]
}

interface ProviderHost {
    suspend fun http(request: HttpRequest): HttpResponse

    fun log(message: String)

    fun get(key: String): String?

    fun set(
        key: String,
        value: String?,
    )
}

// ---------- Metadata / configuration ----------

interface ProviderArt {
    val iconUrl: String?
    val accentColor: Long?
}

interface ProviderIdentity {
    val id: String // e.g. "innertube"
    val name: String // e.g. "YouTube Music"
    val description: String
}

enum class FieldKind { TEXT, SELECT, TOGGLE }

data class ProviderField(
    val key: String,
    val label: String,
    val kind: FieldKind,
    val options: List<String> = emptyList(),
    val current: String = "",
)

interface ProviderFields {
    fun fields(): List<ProviderField> = emptyList()

    fun onFields(values: Map<String, String>) {}
}

// ---------- Catalog: search / browse / stream ----------

data class SearchSuggestions(
    val queries: List<String> = emptyList(),
)

data class SearchResult(
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val continuation: String? = null,
)

data class HomePage(
    val shelves: List<Shelf> = emptyList(),
)

data class Shelf(
    val title: String,
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
)

data class StreamOption(
    val id: String,
    val label: String,
    val description: String,
    val bitrateKbps: Int? = null,
)

interface CatalogProvider : ProviderIdentity {
    suspend fun searchSuggestions(query: String): SearchSuggestions = SearchSuggestions()

    suspend fun search(query: String): SearchResult

    suspend fun home(): HomePage

    suspend fun artist(artistId: String): Artist?

    suspend fun album(albumId: String): Album?

    suspend fun albumSongs(albumId: String): List<Song> = emptyList()

    suspend fun playlist(playlistId: String): Playlist?

    suspend fun playlistSongs(playlistId: String): List<Song> = emptyList()

    /** Resolve a playable URL for a song. */
    suspend fun resolveStream(song: Song): String?

    suspend fun streamOptions(song: Song): List<StreamOption> = emptyList()
}

// ---------- Library integration: playlists / history / favorites ----------

data class IntegrationProfile(
    val displayName: String,
    val isSignedIn: Boolean,
)

interface LibraryProvider : ProviderIdentity {
    suspend fun profile(): IntegrationProfile? = null

    suspend fun playlists(limit: Int = 100): List<Playlist> = emptyList()

    suspend fun playlistTracks(playlistId: String): List<Song> = emptyList()

    suspend fun savedAlbums(limit: Int = 100): List<Album> = emptyList()

    suspend fun listeningHistory(limit: Int = 50): List<Song> = emptyList()

    suspend fun personalizedShelves(): List<Shelf> = emptyList()
}

/** Convenience: a backend that provides both catalog and library access. */
interface FullProvider :
    CatalogProvider,
    LibraryProvider,
    ProviderArt,
    ProviderFields
