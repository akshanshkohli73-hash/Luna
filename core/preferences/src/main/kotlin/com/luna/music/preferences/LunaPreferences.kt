/*
 * Luna - Unified Music Application (GPL-3.0)
 * User settings backed by DataStore (no telemetry, private storage). Keys are
 * user-controlled; provider API keys (e.g. DeepL) live here and are never
 * hardcoded in code.
 */
package com.luna.music.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore by preferencesDataStore(name = "luna_prefs")

object PrefKeys {
    val THEME_MODE = stringPreferencesKey("theme_mode") // system | light | dark
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val ACCENT_COLOR = stringPreferencesKey("accent_color")
    val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
    val REPEAT_MODE = intPreferencesKey("repeat_mode")
    val SHUFFLE = booleanPreferencesKey("shuffle")
    val CROSSFADE_MS = intPreferencesKey("crossfade_ms")
    val LYRICS_PROVIDER_ORDER = stringSetPreferencesKey("lyrics_provider_order")
    val EQ_PROFILE_ID = stringPreferencesKey("eq_profile_id")
    val DEEPL_API_KEY = stringPreferencesKey("deepl_api_key") // user-supplied, never hardcoded
    val DEEPL_USE_PRO = booleanPreferencesKey("deepl_use_pro")
    val LAST_PROVIDER = stringPreferencesKey("last_provider")
}
