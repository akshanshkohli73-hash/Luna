/*
 * Luna - Unified Music Application (GPL-3.0)
 * Library repository: offline-first access to the local Room library.
 */
package com.luna.music.data

import com.luna.music.db.daos.AlbumDao
import com.luna.music.db.daos.ArtistDao
import com.luna.music.db.daos.FavoriteDao
import com.luna.music.db.daos.HistoryDao
import com.luna.music.db.daos.PlaylistDao
import com.luna.music.db.daos.SearchHistoryDao
import com.luna.music.db.daos.SongDao
import com.luna.music.db.entities.AlbumEntity
import com.luna.music.db.entities.ArtistEntity
import com.luna.music.db.entities.FavoriteEntity
import com.luna.music.db.entities.HistoryEntity
import com.luna.music.db.entities.SearchHistoryEntity
import com.luna.music.db.entities.SongEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepository
    @Inject
    constructor(
        private val songDao: SongDao,
        private val albumDao: AlbumDao,
        private val artistDao: ArtistDao,
        private val favoriteDao: FavoriteDao,
        private val playlistDao: PlaylistDao,
        private val historyDao: HistoryDao,
        private val searchHistoryDao: SearchHistoryDao,
    ) {
        fun songs(): Flow<List<SongEntity>> = songDao.observeAll()

        fun albums(): Flow<List<AlbumEntity>> = albumDao.observeAll()

        fun artists(): Flow<List<ArtistEntity>> = artistDao.observeAll()

        fun favorites(): Flow<List<FavoriteEntity>> = favoriteDao.observeAll()

        fun recentHistory(limit: Int = 50): Flow<List<HistoryEntity>> = historyDao.observeRecent(limit)

        fun recentSearches(): Flow<List<SearchHistoryEntity>> = searchHistoryDao.observeRecent()

        suspend fun upsertSong(song: SongEntity) = songDao.upsert(song)

        suspend fun upsertSongs(songs: List<SongEntity>) = songDao.upsertAll(songs)

        suspend fun addFavorite(songId: String) = favoriteDao.add(FavoriteEntity(songId))

        suspend fun removeFavorite(songId: String) = favoriteDao.remove(songId)

        suspend fun recordPlay(songId: String) {
            songDao.incrementPlayCount(songId)
            historyDao.record(HistoryEntity(songId = songId))
        }

        suspend fun recordSearch(query: String) = searchHistoryDao.record(SearchHistoryEntity(query))
    }
