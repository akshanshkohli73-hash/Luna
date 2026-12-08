/*
 * Luna - Unified Music Application (GPL-3.0)
 * Search repository: delegates to the active catalog provider (Innertube by
 * default), keeping the UI backend-agnostic. Results are cached into the local
 * library so they remain available offline.
 */
package com.luna.music.data

import com.luna.music.db.entities.SongEntity
import com.luna.music.model.Song
import com.luna.music.providers.api.SearchResult
import com.luna.music.providers.innertube.InnertubeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository
    @Inject
    constructor(
        private val innertube: InnertubeProvider,
        private val library: LibraryRepository,
    ) {
        private val _suggestions = MutableStateFlow<List<String>>(emptyList())
        val suggestions: Flow<List<String>> = _suggestions.asStateFlow()

        suspend fun search(query: String): SearchResult {
            library.recordSearch(query)
            val result = innertube.search(query)
            // Cache song metadata locally for offline access.
            library.upsertSongs(
                result.songs.map { s ->
                    SongEntity(
                        songId = s.id,
                        title = s.title,
                        artistName = s.artistNames,
                        albumTitle = s.album?.title,
                        durationSeconds = s.durationSeconds,
                        thumbnailUrl = s.thumbnailUrl,
                        streamToken = s.streamToken,
                        providerId = s.providerId,
                        bitrateKbps = s.bitrateKbps,
                    )
                },
            )
            return result
        }

        fun toSongEntity(song: Song): SongEntity =
            SongEntity(
                songId = song.id,
                title = song.title,
                artistName = song.artistNames,
                albumTitle = song.album?.title,
                durationSeconds = song.durationSeconds,
                thumbnailUrl = song.thumbnailUrl,
                streamToken = song.streamToken,
                providerId = song.providerId,
                bitrateKbps = song.bitrateKbps,
            )
    }
