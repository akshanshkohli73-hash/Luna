/*
 * Luna - Unified Music Application (GPL-3.0)
 * Reused from Echo Music (EchoMusicApp/Echo-Music): dsp-core models/FilterType.kt
 * See NOTICE and docs/SOURCE_CODE_INTEGRATION.md (INT-001).
 */
package com.luna.music.dsp.models

import kotlinx.serialization.Serializable

@Serializable
enum class FilterType {
    PK, // Peaking
    LSC, // Low shelf
    HSC, // High shelf
    LPQ, // Low pass
    HPQ, // High pass
}
