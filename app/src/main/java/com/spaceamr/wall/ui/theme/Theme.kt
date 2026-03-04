package com.spaceamr.wall.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.spaceamr.wall.ui.viewmodel.ThemeViewModel

val LocalAccent = compositionLocalOf { AppAccents.presets[0] }
val LocalBlurIntensity = compositionLocalOf { 0.6f }
val LocalAnimationsEnabled = compositionLocalOf { true }
val LocalIsDarkMode = compositionLocalOf { true }
/** 0 = System, 1 = Dark, 2 = Light */
val LocalThemeMode = compositionLocalOf { 0 }

@Composable
fun SpaceAmrWallTheme(
    themeViewModel: ThemeViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val accentIndex by themeViewModel.accentIndex.collectAsStateWithLifecycle(initialValue = 0)
    val blurIntensity by themeViewModel.blurIntensity.collectAsStateWithLifecycle(initialValue = 0.6f)
    val animationsEnabled by themeViewModel.animationsEnabled.collectAsStateWithLifecycle(initialValue = true)
    val themeMode by themeViewModel.themeMode.collectAsStateWithLifecycle(initialValue = 0)

    // Resolve actual dark/light from mode
    val systemDark = isSystemInDarkTheme()
    val isDarkMode = when (themeMode) {
        1 -> true       // Force Dark
        2 -> false      // Force Light
        else -> systemDark // System Default
    }

    val accent = AppAccents.presets.getOrElse(accentIndex) { AppAccents.presets[0] }
    val animDuration = if (animationsEnabled) 500 else 0

    val animatedAccent by animateColorAsState(accent.accent, tween(animDuration), label = "accent")
    val animatedGlow by animateColorAsState(accent.glowColor, tween(animDuration), label = "glow")

    val colorScheme = if (isDarkMode) {
        darkColorScheme(
            primary = animatedAccent,
            secondary = accent.accentLight,
            tertiary = accent.accentDark,
            background = DeepSpaceBlack,
            surface = SurfaceDark,
            onPrimary = DeepSpaceBlack,
            onBackground = TextPrimaryDark,
            onSurface = TextSecondaryDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = TextTertiaryDark,
            outline = accent.glassBorder
        )
    } else {
        lightColorScheme(
            primary = animatedAccent,
            secondary = accent.accentDark,
            tertiary = accent.accentLight,
            background = LightBackground,
            surface = LightSurface,
            onPrimary = PureWhite,
            onBackground = TextPrimaryLight,
            onSurface = TextSecondaryLight,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = TextTertiaryLight,
            outline = accent.glassBorder
        )
    }

    val animatedPreset = accent.copy(
        accent = animatedAccent,
        glowColor = animatedGlow
    )

    CompositionLocalProvider(
        LocalAccent provides animatedPreset,
        LocalBlurIntensity provides blurIntensity,
        LocalAnimationsEnabled provides animationsEnabled,
        LocalIsDarkMode provides isDarkMode,
        LocalThemeMode provides themeMode
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SpaceAmrTypography,
            shapes = SpaceAmrShapes,
            content = content
        )
    }
}
