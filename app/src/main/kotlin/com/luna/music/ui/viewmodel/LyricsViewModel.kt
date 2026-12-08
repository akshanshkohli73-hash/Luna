/*
 * Luna - Unified Music Application (GPL-3.0)
 * Lyrics ViewModel: orchestrates multi-provider lyrics for the current track and
 * parses them into timed units. Adapted from Echo's LyricsHelper orchestration
 * (EchoMusicApp/Echo-Music) — see docs/SOURCE_CODE_INTEGRATION.md INT-005.
 */
package com.luna.music.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.music.lyrics.LyricsOrchestrator
import com.luna.music.lyrics.parser.LrcParser
import com.luna.music.lyrics.LyricsOrchestrator.Companion.parseToLyrics
import com.luna.music.model.Lyrics
import com.luna.music.model.Song
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LyricsViewModel
    @Inject
    constructor(
        private val orchestrator: LyricsOrchestrator,
    ) : ViewModel() {
        private val _lyrics = MutableStateFlow<Lyrics?>(null)
        val lyrics: StateFlow<Lyrics?> = _lyrics.asStateFlow()

        private val _loading = MutableStateFlow(false)
        val loading: StateFlow<Boolean> = _loading.asStateFlow()

        private var currentSongId: String? = null

        fun loadFor(song: Song) {
            if (song.id == currentSongId && _lyrics.value != null) return
            currentSongId = song.id
            viewModelScope.launch {
                _loading.value = true
                val raw = orchestrator.getLyrics(song.id, song.title, song.artistNames, song.durationSeconds, song.album?.title)
                _lyrics.value =
                    if (raw != null && raw.text.isNotBlank()) {
                        parseToLyrics(raw.text, raw.providerName)
                    } else {
                        null
                    }
                _loading.value = false
            }
        }

        /** Active line index for a playback position (ms). */
        fun activeIndex(positionMs: Long): Int {
            val l = _lyrics.value ?: return -1
            return LrcParser.activeIndex(l, positionMs)
        }
    }
