/*
 * Luna - Unified Music Application (GPL-3.0)
 * LRCLib lyrics provider (public, key-less API at lrclib.net). Implements the
 * LyricsProvider contract consumed by LyricsOrchestrator. Real, working network
 * integration (no credentials required).
 */
package com.luna.music.providers.lrclib

import com.luna.music.common.result.LunaError
import com.luna.music.common.result.LunaResult
import com.luna.music.lyrics.LyricsProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

class LRCLibProvider(
    private val client: OkHttpClient = OkHttpClient(),
) : LyricsProvider {
    override val id: String = "lrclib"
    override val supportsSynced: Boolean = true

    @Serializable
    private data class LrcRecord(
        val id: Long,
        val trackName: String? = null,
        val artistName: String? = null,
        val albumName: String? = null,
        val duration: Double? = null,
        val plainLyrics: String? = null,
        val syncedLyrics: String? = null,
    )

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    override suspend fun getLyrics(
        songId: String,
        title: String,
        artists: String,
        durationSeconds: Int,
        album: String?,
    ): LunaResult<String> =
        withContext(Dispatchers.IO) {
            try {
                val url =
                    buildString {
                        append("https://lrclib.net/api/search?")
                        append("track=${title.encode()}")
                        append("&artist=${artists.encode()}")
                        if (!album.isNullOrBlank()) append("&album=${album.encode()}")
                    }
                val request =
                    Request
                        .Builder()
                        .url(url)
                        .header("User-Agent", "Luna/1.0 (github.com/akshanshkohli73-hash/Luna)")
                        .build()
                val resp = client.newCall(request).execute()
                if (!resp.isSuccessful) {
                    return@withContext LunaResult.Failure(LunaError.network("LRCLib HTTP ${resp.code}"))
                }
                val body = resp.body?.string().orEmpty()
                val records = runCatching { json.decodeFromString<List<LrcRecord>>(body) }.getOrElse { emptyList() }
                val chosen =
                    records
                        .filter { it.syncedLyrics != null && it.syncedLyrics!!.isNotBlank() }
                        .minByOrNull { durationDistance(it.duration, durationSeconds) }
                        ?: records.firstOrNull { it.plainLyrics != null }
                        ?: return@withContext LunaResult.Failure(LunaError.notFound("No lyrics on LRCLib"))

                val text = chosen.syncedLyrics ?: chosen.plainLyrics!!
                LunaResult.Success(text)
            } catch (e: Exception) {
                LunaResult.Failure(LunaError.network(e.message, e))
            }
        }

    private fun durationDistance(
        dur: Double?,
        targetSeconds: Int,
    ): Double {
        if (dur == null) return Double.MAX_VALUE
        return kotlin.math.abs(dur - targetSeconds)
    }

    private fun String.encode(): String =
        java.net.URLEncoder
            .encode(this, "UTF-8")
}
