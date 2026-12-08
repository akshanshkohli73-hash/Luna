/*
 * Luna - Unified Music Application (GPL-3.0)
 * Home ViewModel: surfaces the personalized home (recently played, library,
 * recommendations). Offline-first — data comes from the local library.
 */
package com.luna.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.music.data.LibraryRepository
import com.luna.music.db.entities.SongEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val recentlyPlayed: List<SongEntity> = emptyList(),
    val songs: List<SongEntity> = emptyList(),
    val favorites: List<String> = emptyList(),
)

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        library: LibraryRepository,
    ) : ViewModel() {
        val uiState: StateFlow<HomeUiState> =
            combine(
                library.recentHistory(),
                library.songs(),
                library.favorites(),
            ) { history, songs, favs ->
                HomeUiState(
                    recentlyPlayed = history.take(20).mapNotNull { h -> songs.find { it.songId == h.songId } },
                    songs = songs,
                    favorites = favs.map { it.songId },
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
    }
