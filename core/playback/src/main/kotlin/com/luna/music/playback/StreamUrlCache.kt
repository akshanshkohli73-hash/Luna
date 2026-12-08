/*
 * Luna - Unified Music Application (GPL-3.0)
 * Adapted from VIVI's StreamUrlCache (vivizzz007/vivi-music, GPL-3.0):
 *   playback/StreamUrlCache.kt
 * See NOTICE and docs/SOURCE_CODE_INTEGRATION.md (INT-009).
 *
 * Streaming endpoints return short-lived, signed URLs. Resolving them on every
 * seek/background-restore is wasteful and can fail; this cache stores the URL
 * with a TTL so playback survives transient network gaps and restarts.
 */
package com.luna.music.playback

import com.luna.music.common.LunaConstants
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.LinkedHashMap
import java.util.concurrent.TimeUnit

object StreamUrlCache {
    private data class Entry(
        val url: String,
        val expiresAt: Long,
    )

    private val cache =
        object : LinkedHashMap<String, Entry>(100, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>): Boolean = size > 200
        }
    private val mutex = Mutex()

    private fun ttl() = System.currentTimeMillis() + LunaConstants.STREAM_URL_TTL_MS

    suspend fun put(
        songId: String,
        url: String,
    ) = mutex.withLock { cache[songId] = Entry(url, ttl()) }

    suspend fun get(songId: String): String? =
        mutex.withLock {
            val e = cache[songId] ?: return@withLock null
            if (System.currentTimeMillis() > e.expiresAt) {
                cache.remove(songId)
                null
            } else {
                e.url
            }
        }

    suspend fun invalidate(songId: String) {
        mutex.withLock {
            cache.remove(songId)
        }
    }

    suspend fun clear() = mutex.withLock { cache.clear() }

    fun ttlSeconds(): Long = TimeUnit.MILLISECONDS.toSeconds(LunaConstants.STREAM_URL_TTL_MS)
}
