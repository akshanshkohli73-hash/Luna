/*
 * Luna - Unified Music Application (GPL-3.0)
 * Hilt dependency graph: database, playback connection, providers, lyrics
 * orchestration, and repositories.
 */
package com.luna.music.di

import android.content.Context
import androidx.room.Room
import com.luna.music.db.AppDatabase
import com.luna.music.db.daos.AlbumDao
import com.luna.music.db.daos.ArtistDao
import com.luna.music.db.daos.FavoriteDao
import com.luna.music.db.daos.HistoryDao
import com.luna.music.db.daos.PlaylistDao
import com.luna.music.db.daos.SearchHistoryDao
import com.luna.music.db.daos.SongDao
import com.luna.music.model.Song
import com.luna.music.playback.LunaMusicService
import com.luna.music.playback.PlayerConnection
import com.luna.music.playback.StreamResolver
import com.luna.music.providers.api.ProviderHost
import com.luna.music.providers.innertube.InnertubeProvider
import com.luna.music.providers.lrclib.LRCLibProvider
import com.luna.music.lyrics.LyricsOrchestrator
import com.luna.music.lyrics.LyricsProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Minimal sandboxed host: in-memory storage + passthrough HTTP via the provider's own client. */
private class SimpleProviderHost : ProviderHost {
    private val store = mutableMapOf<String, String>()

    override suspend fun http(request: com.luna.music.providers.api.HttpRequest): com.luna.music.providers.api.HttpResponse =
        throw UnsupportedOperationException("InnertubeProvider uses its own OkHttp client")

    override fun log(message: String) {
        android.util.Log.d("Luna/Provider", message)
    }

    override fun get(key: String): String? = store[key]

    override fun set(
        key: String,
        value: String?,
    ) {
        if (value == null) store.remove(key) else store[key] = value
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideProviderHost(): ProviderHost = SimpleProviderHost()

    @Provides
    @Singleton
    fun provideInnertube(host: ProviderHost): InnertubeProvider = InnertubeProvider(host)

    @Provides
    @Singleton
    fun provideLrclib(): LRCLibProvider = LRCLibProvider()

    @Provides
    @Singleton
    fun provideStreamResolver(innertube: InnertubeProvider): StreamResolver =
        StreamResolver { song -> innertube.resolveStream(song) }

    @Provides
    @Singleton
    fun provideLyricsOrchestrator(lrclib: LRCLibProvider): LyricsOrchestrator {
        val orchestrator = LyricsOrchestrator()
        orchestrator.setProviders(listOf<LyricsProvider>(lrclib))
        return orchestrator
    }

    @Provides
    @Singleton
    fun providePlayerConnection(
        @ApplicationContext context: Context,
        streamResolver: StreamResolver,
    ): PlayerConnection = PlayerConnection(context.applicationContext, streamResolver)

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase =
        Room
            .databaseBuilder(context, AppDatabase::class.java, AppDatabase.DB_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideSongDao(db: AppDatabase): SongDao = db.songDao()

    @Provides fun provideAlbumDao(db: AppDatabase): AlbumDao = db.albumDao()

    @Provides fun provideArtistDao(db: AppDatabase): ArtistDao = db.artistDao()

    @Provides fun provideFavoriteDao(db: AppDatabase): FavoriteDao = db.favoriteDao()

    @Provides fun providePlaylistDao(db: AppDatabase): PlaylistDao = db.playlistDao()

    @Provides fun provideHistoryDao(db: AppDatabase): HistoryDao = db.historyDao()

    @Provides fun provideSearchHistoryDao(db: AppDatabase): SearchHistoryDao = db.searchHistoryDao()

    @Provides
    @Singleton
    fun provideLunaServiceClass(): Class<*> = LunaMusicService::class.java
}
