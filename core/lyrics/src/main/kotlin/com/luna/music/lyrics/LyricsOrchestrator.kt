/*
 * Luna - Unified Music Application (GPL-3.0)
 * Multi-provider lyrics orchestration. Adapted from Echo Music's LyricsHelper
 * (EchoMusicApp/Echo-Music, GPL-3.0) — see docs/SOURCE_CODE_INTEGRATION.md INT-005.
 *
 * Key behaviors ported:
 *  - Race all enabled providers concurrently (with a per-provider timeout).
 *  - De-duplicate in-flight requests so a song switch cancelling one collector
 *    can't fail others awaiting the same fetch.
 *  - LRU cache of results.
 *  - Prefer SYNCHRONED lyrics over unsynced when both arrive.
 */
package com.luna.music.lyrics

import com.luna.music.common.LunaConstants
import com.luna.music.common.result.LunaError
import com.luna.music.common.result.LunaResult
import com.luna.music.model.Lyrics
import com.luna.music.model.LyricUnit
import java.util.LinkedHashMap
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

class LyricsOrchestrator(
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) {
    /** Providers in user-defined priority order. */
    private var providers: List<LyricsProvider> = emptyList()

    fun setProviders(list: List<LyricsProvider>) {
        providers = list
    }

    private val cache =
        object : LinkedHashMap<String, LyricsWithProvider>(LunaConstants.LYRICS_CACHE_SIZE, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LyricsWithProvider>): Boolean =
                size > LunaConstants.LYRICS_CACHE_SIZE
        }
    private val cacheMutex = Mutex()

    private val inFlight = ConcurrentHashMap<String, Deferred<LyricsWithProvider?>>()

    suspend fun getLyrics(
        songId: String,
        title: String,
        artists: String,
        durationSeconds: Int,
        album: String? = null,
    ): LyricsWithProvider? {
        cacheMutex.withLock { cache[songId]?.let { return it } }
        if (providers.isEmpty()) return null

        val created =
            scope.async {
                fetchFirstSynced(songId, title, artists, durationSeconds, album)
            }
        val existing = inFlight.putIfAbsent(songId, created)
        val shared = existing ?: created.also { it.invokeOnCompletion { inFlight.remove(songId, created) } }
        if (existing != null) created.cancel()

        val result = shared.await() ?: return null
        cacheMutex.withLock { cache[songId] = result }
        return result
    }

    private suspend fun fetchFirstSynced(
        songId: String,
        title: String,
        artists: String,
        durationSeconds: Int,
        album: String?,
    ): LyricsWithProvider? =
        coroutineScope {
            val outcomes = ConcurrentHashMap<String, ProviderOutcome>()
            val byProvider = ConcurrentHashMap<String, String>()
            val channel = Channel<Unit>(providers.size)

            // Seed every provider as PENDING so the selector can tell "still waiting"
            // apart from "all resolved".
            providers.forEach { outcomes[it.id] = ProviderOutcome.PENDING }

            providers.forEach { provider ->
                launch {
                    val text =
                        withTimeoutOrNull(LunaConstants.PROVIDER_TIMEOUT_MS) {
                            when (val r = provider.getLyrics(songId, title, artists, durationSeconds, album)) {
                                is LunaResult.Success -> r.data
                                is LunaResult.Failure -> null
                                is LunaResult.Loading -> null
                            }
                        }
                    val usable = text?.takeIf { it.isNotBlank() }
                    if (usable == null) {
                        outcomes[provider.id] = ProviderOutcome.FAILED
                    } else {
                        byProvider[provider.id] = usable
                        outcomes[provider.id] =
                            if (hasSyncedLyrics(usable)) ProviderOutcome.SYNCED else ProviderOutcome.UNSYNCED
                    }
                    channel.send(Unit)
                }
            }

            repeat(providers.size) {
                channel.receive()
                when (val choice = chooseProvider(outcomes)) {
                    is ProviderChoice.Selected -> {
                        val text = byProvider[choice.name] ?: return@repeat
                        coroutineContext.cancelChildren()
                        return@coroutineScope LyricsWithProvider(text, choice.name)
                    }
                    ProviderChoice.None -> return@coroutineScope null
                    ProviderChoice.Pending -> Unit
                }
            }
            null
        }

    fun clearCache() {
        cache.clear()
        inFlight.clear()
    }

    companion object {
        const val LYRICS_NOT_FOUND = ""

        fun hasSyncedLyrics(text: String): Boolean {
            // Synced LRC lines start with a bracketed timestamp.
            return text.lineSequence().any { line ->
                val t = line.trim()
                t.startsWith("[") && t.drop(1).takeWhile { it != ']' }.any { it.isDigit() }
            }
        }

        fun parseToLyrics(
            raw: String,
            providerName: String,
        ): Lyrics {
            val units = mutableListOf<LyricUnit>()
            val synced = hasSyncedLyrics(raw)
            if (synced) {
                raw.lines().forEach { line ->
                    val m = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]").find(line)
                    if (m != null) {
                        val min = m.groupValues[1].toLongOrNull() ?: 0
                        val sec = m.groupValues[2].toLongOrNull() ?: 0
                        val frac = m.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0
                        val start = min * 60000 + sec * 1000 + frac
                        val text = line.substring(m.range.last + 1).trim()
                        if (text.isNotEmpty()) units.add(LyricUnit(startTimeMs = start, text = text))
                    }
                }
                units.sortBy { it.startTimeMs }
                val finalized =
                    units.mapIndexed { i, u ->
                        val end = if (i + 1 < units.size) units[i + 1].startTimeMs else u.startTimeMs + 1500
                        u.copy(endTimeMs = end)
                    }
                return Lyrics(providerName, isSynced = true, units = finalized)
            }
            return Lyrics(providerName, isSynced = false, units = raw.lines().filter { it.isNotBlank() }.map { LyricUnit(0, text = it) })
        }
    }
}

private enum class ProviderOutcome { SYNCED, UNSYNCED, FAILED, PENDING }

private sealed interface ProviderChoice {
    data class Selected(
        val name: String,
    ) : ProviderChoice

    data object None : ProviderChoice

    data object Pending : ProviderChoice
}

/**
 * Provider selection policy (adapted from Echo's registry):
 *  - a synced result from the highest-priority provider wins immediately;
 *  - while any provider is still PENDING we keep waiting (a synced result may arrive);
 *  - once all providers have resolved and none is synced, accept the first unsynced;
 *  - if every provider failed, return None.
 */
private fun chooseProvider(outcomes: Map<String, ProviderOutcome>): ProviderChoice {
    val synced = outcomes.filterValues { it == ProviderOutcome.SYNCED }
    if (synced.isNotEmpty()) return ProviderChoice.Selected(synced.keys.first())
    if (outcomes.values.any { it == ProviderOutcome.PENDING }) return ProviderChoice.Pending
    val unsynced = outcomes.filterValues { it == ProviderOutcome.UNSYNCED }
    if (unsynced.isNotEmpty()) return ProviderChoice.Selected(unsynced.keys.first())
    return ProviderChoice.None
}

// Re-export for convenience.
typealias LyricsFetchResult = LunaResult<String>
typealias LyricsError = LunaError

@Suppress("unused")
private suspend fun delayNoop() = delay(0)
