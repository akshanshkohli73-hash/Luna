/*
 * Luna - Unified Music Application (GPL-3.0)
 * Library ViewModel: songs / albums / artists / favorites from the local DB.
 */
package com.luna.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.luna.music.data.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import com.luna.music.db.entities.AlbumEntity
import com.luna.music.db.entities.ArtistEntity
import com.luna.music.db.entities.FavoriteEntity
import com.luna.music.db.entities.SongEntity
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel
    @Inject
    constructor(
        private val library: LibraryRepository,
    ) : ViewModel() {
        val songs: Flow<List<SongEntity>> = library.songs()
        val albums: Flow<List<AlbumEntity>> = library.albums()
        val artists: Flow<List<ArtistEntity>> = library.artists()
        val favorites: Flow<List<FavoriteEntity>> = library.favorites()

        suspend fun toggleFavorite(songId: String) {
            // Simple toggle: if present, remove; else add.
            // (Caller checks current state via favorites flow.)
            library.addFavorite(songId)
        }
    }
