/*
 * Luna - Unified Music Application (GPL-3.0)
 * In-process holder for the active PlaybackEngine. The service sets this in
 * onCreate so the Compose layer (same process) can obtain the engine after
 * binding to start the service — without overriding MediaSessionService.onBind.
 */
package com.luna.music.playback

object PlaybackEngineHolder {
    @Volatile
    var instance: PlaybackEngine? = null
        private set

    fun set(engine: PlaybackEngine) {
        instance = engine
    }

    fun clear() {
        instance = null
    }
}
