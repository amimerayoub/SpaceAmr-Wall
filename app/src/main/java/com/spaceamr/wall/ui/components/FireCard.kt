package com.spaceamr.wall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.spaceamr.wall.ui.theme.LocalAccent

/**
 * Featured "Fire Card" — Hero wallpaper card with static performant glow.
 */
@Composable
fun FireCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(36.dp)

    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = accent.glowColor.copy(alpha = 0.3f),
                spotColor = accent.glowColor.copy(alpha = 0.2f)
            )
            .clip(shape)
            // Multi-layer glass background
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF141414).copy(alpha = 0.92f),
                        Color(0xFF0D0D0D).copy(alpha = 0.88f),
                        Color(0xFF111111).copy(alpha = 0.90f)
                    )
                )
            )
            // Static Accent glow border
            .border(
                width = 1.5.dp,
                brush = Brush.sweepGradient(
                    colors = listOf(
                        accent.glowColor.copy(alpha = 0.5f),
                        accent.glowColor.copy(alpha = 0.2f),
                        Color.Transparent,
                        accent.glowColor.copy(alpha = 0.3f),
                        accent.glowColor.copy(alpha = 0.6f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        content()

        // Inner highlight (top-left)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent,
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(400f, 400f)
                    )
                )
        )
    }
}
