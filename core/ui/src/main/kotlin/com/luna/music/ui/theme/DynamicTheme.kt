/*
 * Luna - Unified Music Application (GPL-3.0)
 * Dynamic theming: derives an accent color from the currently playing artwork
 * (adapted in spirit from VIVI's Motionartwork dynamic-color approach,
 * vivizzz007/vivi-music). The player re-tints its chrome per track without
 * recomposing unrelated screens.
 */
package com.luna.music.ui.theme

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette

/**
 * Asynchronously extracts a vivid accent from [bitmap] (null-safe). Falls back to
 * the brand accent when extraction is unavailable.
 */
@Composable
fun rememberArtworkAccent(bitmap: Bitmap?): State<Color> =
    produceState(initialValue = LunaAccent, bitmap) {
        if (bitmap == null) {
            value = LunaAccent
            return@produceState
        }
        val swatch =
            Palette
                .from(bitmap)
                .maximumColorCount(16)
                .generate()
                .run { vibrantSwatch ?: dominantSwatch }
        value = swatch?.rgb?.let { Color(it) } ?: LunaAccent
    }
