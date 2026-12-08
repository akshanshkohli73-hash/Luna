/*
 * Luna - Unified Music Application (GPL-3.0)
 * Search ViewModel: query state, suggestions, and provider-backed results.
 */
package com.luna.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.music.data.LibraryRepository
import com.luna.music.data.SearchRepository
import com.luna.music.model.Song
import com.luna.music.providers.api.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel
    @Inject
    constructor(
        private val searchRepository: SearchRepository,
        private val library: LibraryRepository,
    ) : ViewModel() {
        private val _query = MutableStateFlow("")
        val query: StateFlow<String> = _query.asStateFlow()

        private val _results = MutableStateFlow<SearchResult?>(null)
        val results: StateFlow<SearchResult?> = _results.asStateFlow()

        private val _isSearching = MutableStateFlow(false)
        val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

        val recentSearches = library.recentSearches()

        fun setQuery(q: String) {
            _query.value = q
        }

        fun search(q: String = _query.value) {
            if (q.isBlank()) return
            viewModelScope.launch {
                _isSearching.value = true
                _results.value = searchRepository.search(q)
                _isSearching.value = false
            }
        }

        fun songToModel(s: com.luna.music.db.entities.SongEntity): Song =
            Song(
                id = s.songId,
                title = s.title,
                artists = listOf(com.luna.music.model.Artist(s.artistId ?: s.songId, s.artistName)),
                album = s.albumTitle?.let { com.luna.music.model.Album(s.albumId ?: s.songId, it) },
                durationSeconds = s.durationSeconds,
                thumbnailUrl = s.thumbnailUrl,
                streamToken = s.streamToken,
                providerId = s.providerId,
                bitrateKbps = s.bitrateKbps,
            )
    }
