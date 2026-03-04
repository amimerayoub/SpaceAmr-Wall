package com.spaceamr.wall.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalAnimationsEnabled
import com.spaceamr.wall.ui.theme.LocalBlurIntensity
import com.spaceamr.wall.ui.theme.LocalIsDarkMode

/**
 * Ultra Premium 3D Glass Card
 *
 * Multi-layer translucent surface with:
 * - Semi-transparent base (85–92% opacity)
 * - Frosted gradient glass effect
 * - Inner highlight (top-left)
 * - Inner shadow (bottom-right)
 * - Accent glow border
 * - Animated light sweep across surface
 * - Floating elevation with accent-tinted shadow
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 36.dp,
    elevation: Dp = 8.dp,
    enableLightSweep: Boolean = false,
    glowIntensity: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = LocalAccent.current
    val blurIntensity by animateFloatAsState(
        targetValue = LocalBlurIntensity.current,
        animationSpec = tween(300),
        label = "blur"
    )
    val animationsEnabled = LocalAnimationsEnabled.current
    val isDarkMode = LocalIsDarkMode.current
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            // Outer accent glow (drawn behind)
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.shadowTint.copy(alpha = 0.08f * glowIntensity),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxOf(size.width, size.height) * 0.7f
                    ),
                    size = size
                )
            }
            // Floating shadow
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = accent.shadowTint.copy(alpha = 0.15f),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
            .clip(shape)
            // Layer 1: Base surface
            .background(
                Brush.verticalGradient(
                    colors = if (isDarkMode) listOf(
                        Color(0xFF151515).copy(alpha = 0.92f),
                        Color(0xFF0F0F0F).copy(alpha = 0.88f),
                        Color(0xFF121212).copy(alpha = 0.90f)
                    ) else listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color(0xFFF8F8FA).copy(alpha = 0.80f),
                        Color.White.copy(alpha = 0.82f)
                    )
                )
            )
            // Accent glow border
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accent.glassBorder.copy(alpha = 0.6f * glowIntensity),
                        accent.glassBorder.copy(alpha = 0.15f * glowIntensity),
                        accent.glassBorder.copy(alpha = 0.3f * glowIntensity)
                    )
                ),
                shape = shape
            )
    ) {
        // Layer 2: Combined frosted glass and inner highlights
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.glassTint.copy(alpha = blurIntensity * 0.4f),
                            Color.Transparent,
                            accent.glassTint.copy(alpha = blurIntensity * 0.15f)
                        )
                    )
                )
                .background(
                    Brush.linearGradient(
                        colors = if (isDarkMode) listOf(
                            Color.White.copy(alpha = 0.07f),
                            Color.Transparent
                        ) else listOf(
                            Color.White.copy(alpha = 0.4f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(400f, 400f)
                    )
                )
        )

        // Content
        content()
    }
}

/**
 * Lighter glass surface for section headers and search bars.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = LocalAccent.current
    val blurIntensity = LocalBlurIntensity.current
    val isDarkMode = LocalIsDarkMode.current
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (isDarkMode) listOf(
                        Color(0xFF181818).copy(alpha = 0.85f),
                        Color(0xFF111111).copy(alpha = 0.80f)
                    ) else listOf(
                        Color.White.copy(alpha = 0.80f),
                        Color(0xFFF5F5F7).copy(alpha = 0.75f)
                    )
                )
            )
            .border(
                width = 0.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        accent.glassBorder.copy(alpha = 0.15f)
                    )
                ),
                shape = shape
            )
    ) {
        // Inner highlight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(300f, 300f)
                    )
                )
        )
        content()
    }
}
