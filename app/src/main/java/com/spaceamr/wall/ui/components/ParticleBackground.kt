package com.spaceamr.wall.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.spaceamr.wall.ui.theme.LocalIsDarkMode

@Composable
fun ParticleBackground(
    modifier: Modifier = Modifier,
    particleCount: Int = 40, // Kept for compatibility with existing calls
    content: @Composable BoxScope.() -> Unit
) {
    val isDarkMode = LocalIsDarkMode.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDarkMode)
                    Color(0xFF0D0D0D)
                else
                    Color(0xFFF5F5F5)
            )
    ) {
        content()
    }
}
