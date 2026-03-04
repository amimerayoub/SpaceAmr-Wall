package com.spaceamr.wall.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

// =============================================
// SPACEAMR WALL — ULTRA PREMIUM 3D GLASS SYSTEM
// Black & White base + Dynamic Accent
// =============================================

// ── Dark mode base colors ──
val DeepSpaceBlack = Color(0xFF0D0D0D)
val PureWhite = Color(0xFFFFFFFF)
val GlassWhite = Color(0x18FFFFFF)
val GlassWhiteBorder = Color(0x25FFFFFF)
val SurfaceDark = Color(0xFF141414)
val SurfaceVariantDark = Color(0xFF1A1A1A)
val SubtleGray = Color(0xFF2A2A2A)
val TextPrimaryDark = Color(0xFFF5F5F5)
val TextSecondaryDark = Color(0xFFB0B0B0)
val TextTertiaryDark = Color(0xFF6B6B6B)

// ── Light mode base colors ──
val LightBackground = Color(0xFFF5F5F7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF0F0F2)
val LightSubtleGray = Color(0xFFE0E0E2)
val TextPrimaryLight = Color(0xFF1A1A1A)
val TextSecondaryLight = Color(0xFF5A5A5A)
val TextTertiaryLight = Color(0xFF9A9A9A)
val GlassLightTint = Color(0x60FFFFFF)
val GlassLightBorder = Color(0x40FFFFFF)

// ── Mode-resolved aliases (set via Theme.kt) ──
val TextPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onBackground

val TextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurface

val TextTertiary: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurfaceVariant

data class AccentPreset(
    val name: String,
    val accent: Color,
    val accentLight: Color,
    val accentDark: Color,
    val glowColor: Color,
    val glowAlpha: Float = 0.35f,
    val innerHighlight: Color,
    val shadowTint: Color,
    val glassTint: Color,
    val glassBorder: Color
)

object AppAccents {
    val presets = listOf(
        // 0: Neon Purple
        AccentPreset(
            name = "Neon Purple",
            accent = Color(0xFFBB86FC),
            accentLight = Color(0xFFD0A9FF),
            accentDark = Color(0xFF7C3AED),
            glowColor = Color(0xFFBB86FC),
            glowAlpha = 0.4f,
            innerHighlight = Color(0x20BB86FC),
            shadowTint = Color(0x40BB86FC),
            glassTint = Color(0x15BB86FC),
            glassBorder = Color(0x30BB86FC)
        ),
        // 1: Electric Blue
        AccentPreset(
            name = "Electric Blue",
            accent = Color(0xFF448AFF),
            accentLight = Color(0xFF82B1FF),
            accentDark = Color(0xFF2962FF),
            glowColor = Color(0xFF448AFF),
            glowAlpha = 0.35f,
            innerHighlight = Color(0x20448AFF),
            shadowTint = Color(0x40448AFF),
            glassTint = Color(0x15448AFF),
            glassBorder = Color(0x30448AFF)
        ),
        // 2: Flame Red
        AccentPreset(
            name = "Flame Red",
            accent = Color(0xFFFF5252),
            accentLight = Color(0xFFFF8A80),
            accentDark = Color(0xFFD32F2F),
            glowColor = Color(0xFFFF5252),
            glowAlpha = 0.35f,
            innerHighlight = Color(0x20FF5252),
            shadowTint = Color(0x40FF5252),
            glassTint = Color(0x15FF5252),
            glassBorder = Color(0x30FF5252)
        ),
        // 3: Emerald
        AccentPreset(
            name = "Emerald",
            accent = Color(0xFF69F0AE),
            accentLight = Color(0xFFB9F6CA),
            accentDark = Color(0xFF00C853),
            glowColor = Color(0xFF69F0AE),
            glowAlpha = 0.35f,
            innerHighlight = Color(0x2069F0AE),
            shadowTint = Color(0x4069F0AE),
            glassTint = Color(0x1569F0AE),
            glassBorder = Color(0x3069F0AE)
        ),
        // 4: Ice Cyan
        AccentPreset(
            name = "Ice Cyan",
            accent = Color(0xFF18FFFF),
            accentLight = Color(0xFF84FFFF),
            accentDark = Color(0xFF00E5FF),
            glowColor = Color(0xFF18FFFF),
            glowAlpha = 0.35f,
            innerHighlight = Color(0x2018FFFF),
            shadowTint = Color(0x4018FFFF),
            glassTint = Color(0x1518FFFF),
            glassBorder = Color(0x3018FFFF)
        ),
        // 5: Sunset Orange
        AccentPreset(
            name = "Sunset Orange",
            accent = Color(0xFFFFAB40),
            accentLight = Color(0xFFFFD180),
            accentDark = Color(0xFFFF6D00),
            glowColor = Color(0xFFFFAB40),
            glowAlpha = 0.35f,
            innerHighlight = Color(0x20FFAB40),
            shadowTint = Color(0x40FFAB40),
            glassTint = Color(0x15FFAB40),
            glassBorder = Color(0x30FFAB40)
        )
    )
}
