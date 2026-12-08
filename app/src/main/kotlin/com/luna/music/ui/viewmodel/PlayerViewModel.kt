/*
 * Luna - Unified Music Application (GPL-3.0)
 * Player ViewModel: the UI's gateway to the playback engine. Binds the service
 * and exposes its StateFlows + transport actions. Adapted from VIVI's
 * PlayerConnection/now-playing pattern.
 */
package com.luna.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.music.db.entities.SongEntity
import com.luna.music.model.Album
import com.luna.music.model.Artist
import com.luna.music.model.Song
import com.luna.music.playback.PlaybackEngine
import com.luna.music.playback.PlayerConnection
import com.luna.music.playback.RepeatMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Maps a cached local SongEntity into a playable Song and starts it. */
fun PlayerViewModel.playSongEntity(song: SongEntity) {
    play(
        Song(
            id = song.songId,
            title = song.title,
            artists = listOf(Artist(song.artistId ?: song.songId, song.artistName)),
            album = song.albumTitle?.let { Album(song.albumId ?: song.songId, it) },
            durationSeconds = song.durationSeconds,
            thumbnailUrl = song.thumbnailUrl,
            streamToken = song.streamToken,
            providerId = song.providerId,
            bitrateKbps = song.bitrateKbps,
        ),
    )
}

@HiltViewModel
class PlayerViewModel
    @Inject
    constructor(
        private val connection: PlayerConnection,
    ) : ViewModel() {
        val engine: StateFlow<PlaybackEngine?> = connection.engine

        init {
            connection.connect()
        }

        fun play(song: Song) = engine.value?.play(song)

        fun playQueue(
            songs: List<Song>,
            startIndex: Int = 0,
        ) = engine.value?.playQueue(songs, startIndex)

        fun togglePlayPause() = engine.value?.playPause()

        fun next() = engine.value?.next()

        fun previous() = engine.value?.previous()

        fun seek(positionMs: Long) = engine.value?.seekTo(positionMs)

        fun setShuffle(on: Boolean) = engine.value?.setShuffle(on)

        fun cycleRepeat() {
            val current = engine.value?.repeatMode?.value ?: RepeatMode.OFF
            val next =
                when (current) {
                    RepeatMode.OFF -> RepeatMode.ALL
                    RepeatMode.ALL -> RepeatMode.ONE
                    RepeatMode.ONE -> RepeatMode.OFF
                }
            engine.value?.setRepeat(next)
        }

        fun setSpeed(speed: Float) = engine.value?.setSpeed(speed)

        fun addToQueue(song: Song) = engine.value?.addToQueue(song)

        override fun onCleared() {
            super.onCleared()
            // Keep the service alive (background playback) — do not disconnect here.
        }

        // Helper for Compose extension access
        fun <T> observe(flow: (PlaybackEngine) -> StateFlow<T>): StateFlow<T?>? = engine.value?.let(flow)
    }
