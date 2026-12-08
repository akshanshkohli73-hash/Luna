/*
 * Luna - Unified Music Application (GPL-3.0)
 * Room database definition with exported schemas for safe migrations.
 */
package com.luna.music.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.luna.music.common.LunaConstants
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
import com.luna.music.db.entities.PlaylistEntity
import com.luna.music.db.entities.PlaylistSongMap
import com.luna.music.db.entities.SearchHistoryEntity
import com.luna.music.db.entities.SongEntity

@Database(
    entities = [
        SongEntity::class,
        AlbumEntity::class,
        ArtistEntity::class,
        PlaylistEntity::class,
        PlaylistSongMap::class,
        FavoriteEntity::class,
        HistoryEntity::class,
        SearchHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao

    abstract fun albumDao(): AlbumDao

    abstract fun artistDao(): ArtistDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun playlistDao(): PlaylistDao

    abstract fun historyDao(): HistoryDao

    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {
        const val DB_NAME = LunaConstants.DATABASE_NAME
    }
}
