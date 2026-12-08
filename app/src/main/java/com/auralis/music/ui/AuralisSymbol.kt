package com.auralis.music.ui

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** Auralis's own compact sound-wave glyph, drawn in vector space at any size. */
@Composable
fun AuralisSymbol(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    description: String? = null,
) {
    val accessibleModifier = if (description == null) modifier else modifier.semantics {
        contentDescription = description
    }
    Canvas(accessibleModifier) {
        val unit = minOf(size.width, size.height)
        val centers = listOf(0.22f, 0.40f, 0.59f, 0.77f)
        val heights = listOf(0.34f, 0.68f, 0.94f, 0.52f)
        centers.zip(heights).forEach { (center, height) ->
            val x = size.width * center
            val halfHeight = unit * height * 0.5f
            drawLine(
                color = tint,
                start = Offset(x, size.height * 0.5f - halfHeight),
                end = Offset(x, size.height * 0.5f + halfHeight),
                strokeWidth = unit * 0.09f,
                cap = StrokeCap.Round,
            )
        }
    }
}
