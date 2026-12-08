/*
 * Luna - Unified Music Application (GPL-3.0)
 * Bridges the long-lived playback Service to the Compose UI. Adapted from VIVI's
 * PlayerConnection pattern (vivizzz007/vivi-music) — see INT-008.
 *
 * Binds to LunaMusicService (starting it if needed) and exposes the live
 * PlaybackEngine instance via a StateFlow. The UI collects engine state
 * (currentSong, isPlaying, position, queue, ...) and calls transport methods.
 */
package com.luna.music.playback

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PlayerConnection(
    private val context: Context,
    private val streamResolver: StreamResolver? = null,
) {
    private val _engine = MutableStateFlow<PlaybackEngine?>(null)
    val engine: StateFlow<PlaybackEngine?> = _engine.asStateFlow()

    private var bound = false

    private val connection =
        object : ServiceConnection {
            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?,
            ) {
                // The service registers itself in PlaybackEngineHolder on onCreate.
                val engine = PlaybackEngineHolder.instance
                if (engine is LunaMusicService) engine.streamResolver = streamResolver
                _engine.value = engine
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                _engine.value = null
            }
        }

    /** Start (if needed) and bind the playback service. */
    fun connect() {
        if (bound) return
        val intent = Intent(context, LunaMusicService::class.java)
        context.startForegroundService(intent)
        bound =
            context.bindService(
                intent,
                connection,
                Context.BIND_AUTO_CREATE,
            )
        // Best-effort immediate grab in case the service is already running.
        _engine.value = PlaybackEngineHolder.instance
    }

    fun disconnect() {
        if (bound) {
            context.unbindService(connection)
            bound = false
        }
        _engine.value = null
    }
}
