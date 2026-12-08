/*
 * Luna - Unified Music Application (GPL-3.0)
 * Core playback service. Adapted from VIVI's MusicService architecture
 * (vivizzz007/vivi-music, GPL-3.0) and Echo's playback module
 * (EchoMusicApp/Echo-Music, GPL-3.0). See docs/SOURCE_CODE_INTEGRATION.md INT-008.
 *
 * Design (single source of truth):
 *  - One ExoPlayer instance lives for the lifetime of the service.
 *  - A MediaLibrarySession exposes it to the system UI (notification, lock screen,
 *    Android Auto) and to MediaController clients (Compose via PlayerConnection).
 *  - The engine state is mirrored into StateFlows that the UI collects.
 *  - Audio focus, headphone-disconnect, and sleep timer are handled here so that
 *    background / interruption behavior is centralized and consistent.
 */
package com.luna.music.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.core.app.NotificationCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Player.STATE_ENDED
import androidx.media3.common.Player.REPEAT_MODE_ALL
import androidx.media3.common.Player.REPEAT_MODE_OFF
import androidx.media3.common.Player.REPEAT_MODE_ONE
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import com.luna.music.common.LunaConstants
import com.luna.music.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Resolves a Song into a playable URL. Supplied by the app (e.g. Innertube). */
fun interface StreamResolver {
    suspend fun resolve(song: Song): String?
}

class LunaMusicService : MediaLibraryService(), PlaybackEngine, VolumeController {
    private lateinit var player: ExoPlayer
    private lateinit var session: MediaLibrarySession

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** Injected (set by the application/DI) before playback starts. */
    var streamResolver: StreamResolver? = null

    // ---- observable state ----
    private val _currentSong = MutableStateFlow<Song?>(null)
    private val _isPlaying = MutableStateFlow(false)
    private val _positionMs = MutableStateFlow(0L)
    private val _durationMs = MutableStateFlow(0L)
    private val _bufferedMs = MutableStateFlow(0L)
    private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
    private val _shuffleOn = MutableStateFlow(false)
    private val _playbackSpeed = MutableStateFlow(1.0f)
    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    private val _currentIndex = MutableStateFlow(-1)

    override val currentSong = _currentSong.asStateFlow()
    override val isPlaying = _isPlaying.asStateFlow()
    override val positionMs = _positionMs.asStateFlow()
    override val durationMs = _durationMs.asStateFlow()
    override val bufferedMs = _bufferedMs.asStateFlow()
    override val repeatMode = _repeatMode.asStateFlow()
    override val shuffleOn = _shuffleOn.asStateFlow()
    override val playbackSpeed = _playbackSpeed.asStateFlow()
    override val queue = _queue.asStateFlow()
    override val currentIndex = _currentIndex.asStateFlow()

    private var internalQueue: List<Song> = emptyList()
    private var internalIndex = -1

    // Sleep timer (Echo/Echo reuse, adapted) — see INT-003.
    private lateinit var sleepTimer: SleepTimer
    override var volume: Float
        get() = if (::player.isInitialized) player.volume else 1f
        set(value) {
            if (::player.isInitialized) player.volume = value
        }

    private var positionJob: Job? = null

    private val noisyReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(
                context: Context?,
                intent: Intent?,
            ) {
                if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                    pause() // headphones unplugged -> pause (best practice)
                }
            }
        }

    override fun onCreate() {
        super.onCreate()
        setupNotificationChannel()
        player =
            ExoPlayer
                .Builder(this)
                .setAudioAttributes(
                    AudioAttributes
                        .Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                        .build(),
                    /* handleAudioFocus = */ true,
                ).setHandleAudioBecomingNoisy(true)
                .build()
        player.addListener(playerListener)

        session =
            MediaLibrarySession
                .Builder(
                    this,
                    player,
                    LunaMediaLibrarySessionCallback(),
                ).setSessionActivity(buildContentIntent())
                .build()
        // Notification: the service must run in the foreground while playing, and
        // DefaultMediaNotificationProvider renders the system media notification
        // (lock-screen + control-center controls). Adapted from VIVI's MusicService
        // setup (vivizzz007/vivi-music, GPL-3.0).
        setMediaNotificationProvider(
            DefaultMediaNotificationProvider(
                this,
                { NOTIFICATION_ID },
                NOTIFICATION_CHANNEL,
                R.string.luna_player_channel_name,
            ).apply {
                setSmallIcon(R.drawable.luna_notification)
            },
        )

        sleepTimer = SleepTimer(scope, this)
        registerReceiver(noisyReceiver, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        startPositionPolling()
        PlaybackEngineHolder.set(this)
    }

    private fun buildContentIntent(): PendingIntent {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        return PendingIntent.getActivity(
            this,
            0,
            launch,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    /** Create the media notification channel and start the service in the foreground. */
    private fun setupNotificationChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        nm?.createNotificationChannel(
            NotificationChannel(
                NOTIFICATION_CHANNEL,
                getString(R.string.luna_player_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
        val base =
            NotificationCompat
                .Builder(this, NOTIFICATION_CHANNEL)
                .setContentTitle(getString(R.string.luna_player_channel_name))
                .setContentText("")
                .setSmallIcon(R.drawable.luna_notification)
                .setContentIntent(buildContentIntent())
                .setOngoing(true)
                .build()
        startForeground(NOTIFICATION_ID, base)
    }

    private fun startPositionPolling() {
        positionJob?.cancel()
        positionJob =
            scope.launch {
                while (true) {
                    if (::player.isInitialized) {
                        _positionMs.value = player.currentPosition.coerceAtLeast(0L)
                        _durationMs.value = if (player.duration > 0) player.duration else 0L
                        _bufferedMs.value = player.bufferedPosition
                    }
                    delay(250)
                }
            }
    }

    // ---- PlaybackEngine transport ----
    override fun play(song: Song) = playQueue(listOf(song), 0)

    override fun playQueue(
        songs: List<Song>,
        startIndex: Int,
    ) {
        internalQueue = songs
        _queue.value = songs
        internalIndex = startIndex.coerceIn(0, (songs.size - 1).coerceAtLeast(0))
        _currentIndex.value = internalIndex
        scope.launch { loadAndPlay(internalQueue[internalIndex]) }
    }

    private suspend fun loadAndPlay(song: Song) {
        val url = streamResolver?.resolve(song) ?: return
        val mediaItem =
            MediaItem
                .Builder()
                .setUri(url)
                .setMediaId(song.id)
                .setMediaMetadata(
                    MediaMetadata
                        .Builder()
                        .setTitle(song.title)
                        .setArtist(song.artistNames)
                        .setAlbumTitle(song.album?.title)
                        .build(),
                ).build()
        // Preserve queue position for seamless next/prev within the playlist.
        val wasPlaying = player.isPlaying
        player.setMediaItem(mediaItem)
        player.prepare()
        if (wasPlaying || _isPlaying.value) player.play()
        _currentSong.value = song
    }

    override fun playPause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    override fun pause() = player.pause()

    override fun resume() = player.play()

    override fun next() {
        if (internalQueue.isEmpty()) return
        internalIndex = (internalIndex + 1) % internalQueue.size
        _currentIndex.value = internalIndex
        scope.launch { loadAndPlay(internalQueue[internalIndex]) }
    }

    override fun previous() {
        if (internalQueue.isEmpty()) return
        // Restart current if >3s in, else go to previous.
        if (player.currentPosition > 3000) {
            player.seekTo(0)
            return
        }
        internalIndex = (internalIndex - 1 + internalQueue.size) % internalQueue.size
        _currentIndex.value = internalIndex
        scope.launch { loadAndPlay(internalQueue[internalIndex]) }
    }

    override fun seekTo(positionMs: Long) = player.seekTo(positionMs)

    override fun setShuffle(on: Boolean) {
        _shuffleOn.value = on
        player.shuffleModeEnabled = on
    }

    override fun setRepeat(mode: RepeatMode) {
        _repeatMode.value = mode
        player.repeatMode =
            when (mode) {
                RepeatMode.OFF -> REPEAT_MODE_OFF
                RepeatMode.ALL -> REPEAT_MODE_ALL
                RepeatMode.ONE -> REPEAT_MODE_ONE
            }
    }

    override fun setSpeed(speed: Float) {
        _playbackSpeed.value = speed
        player.setPlaybackSpeed(speed)
    }

    override fun addToQueue(song: Song) {
        internalQueue = internalQueue + song
        _queue.value = internalQueue
    }

    override fun release() {
        positionJob?.cancel()
        player.release()
        session.release()
    }

    // ---- VolumeController (for SleepTimer) ----
    override fun onDestroy() {
        PlaybackEngineHolder.clear()
        unregisterReceiver(noisyReceiver)
        sleepTimer.clear()
        positionJob?.cancel()
        player.removeListener(playerListener)
        player.release()
        session.release()
        super.onDestroy()
    }

    private val playerListener =
        object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
                if (isPlaying) sleepTimer.notifySongTransition()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    // Auto-advance unless repeat-one (player handles ONE).
                    if (player.repeatMode != REPEAT_MODE_ONE) next()
                }
            }

            override fun onMediaItemTransition(
                mediaItem: MediaItem?,
                reason: Int,
            ) {
                sleepTimer.notifySongTransition()
            }
        }

    /** Minimal MediaLibrarySession callback. Full Auto tree is a follow-up (VIVI pattern). */
    private inner class LunaMediaLibrarySessionCallback : MediaLibrarySession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult = super.onConnect(session, controller)

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?,
        ): com.google.common.util.concurrent.ListenableFuture<LibraryResult<MediaItem>> {
            val root =
                MediaItem
                    .Builder()
                    .setMediaId("root")
                    .setMediaMetadata(MediaMetadata.Builder().setTitle("Luna").build())
                    .build()
            return com.google.common.util.concurrent.Futures.immediateFuture(
                LibraryResult.ofItem(root, params),
            )
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession = session

    companion object {
        const val NOTIFICATION_ID = LunaConstants.PLAYER_NOTIFICATION_ID
        const val NOTIFICATION_CHANNEL = "luna_playback"
    }
}
