/*
 * Luna - Unified Music Application (GPL-3.0)
 * Lyrics translation contract. Adapted from VIVI/Echo DeepL translation support
 * (see docs/SOURCE_CODE_INTEGRATION.md INT-007). The API key is ALWAYS supplied
 * by the user at runtime (DataStore) — never hardcoded.
 */
package com.luna.music.lyrics.translate

import com.luna.music.common.result.LunaResult

interface Translator {
    val id: String

    /** Translate [text] (plain or LRC) into [targetLanguage], preserving LRC tags. */
    suspend fun translate(
        text: String,
        targetLanguage: String,
        sourceLanguage: String? = null,
    ): LunaResult<String>
}
