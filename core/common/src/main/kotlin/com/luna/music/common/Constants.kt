/*
 * Luna - Unified Music Application (GPL-3.0)
 * Shared constants.
 */
package com.luna.music.common

object LunaConstants {
    const val APP_NAME = "Luna"
    const val DATABASE_NAME = "luna.db"
    const val ROOM_SCHEMA_EXPORT_DIR = "schemas"

    // Playback
    const val PLAYER_NOTIFICATION_ID = 1001
    const val SLEEP_TIMER_FADE_MS = 3000L
    const val CROSSFADE_DEFAULT_MS = 4000
    const val PROVIDER_TIMEOUT_MS = 4000L

    // Cache / storage
    const val DOWNLOAD_CACHE_MAX_BYTES = 1024L * 1024 * 1024 * 2 // 2 GB
    const val STREAM_URL_TTL_MS = 1000L * 60 * 60 * 6 // 6 hours

    // Lyrics
    const val LYRICS_CACHE_SIZE = 50
}
