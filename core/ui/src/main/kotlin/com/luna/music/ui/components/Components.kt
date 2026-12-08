/*
 * Luna - Unified Music Application (GPL-3.0)
 * Small, reusable Compose components shared across features. Kept minimal and
 * consistent with the design language (generous spacing, soft corners, no
 * gratuitous borders).
 */
package com.luna.music.ui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun Artwork(
    url: String?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    corner: Dp = 8.dp,
) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier.size(size).clip(androidx.compose.foundation.shape.RoundedCornerShape(corner)),
        placeholder = placeholder,
        error = placeholder,
        contentScale = ContentScale.Crop,
    )
}

/** Subtle pulsing dot used for "now playing" indicators. */
@Composable
fun PlayingPulse(
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
) {
    val transition = rememberInfiniteTransition()
    val alpha =
        transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(800)),
        )
    Box(
        modifier =
            modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = alpha.value)),
    )
}
