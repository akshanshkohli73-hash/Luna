/*
 * Luna - Unified Music Application (GPL-3.0)
 * Reused from Echo Music (EchoMusicApp/Echo-Music): dsp-core models/SavedEQProfile.kt
 * See NOTICE and docs/SOURCE_CODE_INTEGRATION.md (INT-001).
 */
package com.luna.music.dsp.models

import kotlinx.serialization.Serializable

@Serializable
data class SavedEQProfile(
    val id: String,
    val name: String,
    val deviceModel: String = "",
    val bands: List<ParametricEQBand> = emptyList(),
    val preamp: Double = 0.0,
    val isCustom: Boolean = false,
    val isActive: Boolean = false,
    val addedTimestamp: Long = System.currentTimeMillis(),
) {
    val parametricEQ: ParametricEQ
        get() = ParametricEQ(preamp = preamp, bands = bands)
}
