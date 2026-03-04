package com.spaceamr.wall.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spaceamr.wall.ui.components.GlassCard
import com.spaceamr.wall.ui.components.ParticleBackground
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalIsDarkMode
import com.spaceamr.wall.ui.theme.Poppins

@Composable
fun TermsOfUseScreen(onBack: () -> Unit) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurface
    val textTertiary = MaterialTheme.colorScheme.onSurfaceVariant

    ParticleBackground(particleCount = 20) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = textPrimary,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onBack() }
                )
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text(
                        text = "Terms of Use",
                        color = textPrimary,
                        fontSize = 24.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Please read before using",
                        color = textTertiary,
                        fontSize = 12.sp,
                        fontFamily = Poppins
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Header card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevation = 8.dp,
                enableLightSweep = true
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = accent.accent,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.size(14.dp))
                    Column {
                        Text(
                            text = "Terms & Conditions",
                            color = textPrimary,
                            fontSize = 18.sp,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "By using SpaceAmr Wall, you agree to the following",
                            color = textTertiary,
                            fontSize = 11.sp,
                            fontFamily = Poppins
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Terms sections
            TermSection(
                icon = Icons.Rounded.CheckCircle,
                title = "Personal Use Only",
                body = "All wallpapers provided through SpaceAmr Wall are intended for personal use only. " +
                        "You may download and set wallpapers on your personal devices for non-commercial purposes.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            TermSection(
                icon = Icons.Rounded.Block,
                title = "No Commercial Redistribution",
                body = "You may not redistribute, resell, or use any wallpaper images from this app " +
                        "for commercial purposes. This includes using images in products, marketing " +
                        "materials, or any form of commercial distribution.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            TermSection(
                icon = Icons.Rounded.Warning,
                title = "No Abuse of Service",
                body = "Users must not abuse the service in any way, including but not limited to: " +
                        "excessive automated downloads, attempting to bypass content delivery systems, " +
                        "or any activity that disrupts the service for other users.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            TermSection(
                icon = Icons.Rounded.Update,
                title = "Content Updates",
                body = "The developer reserves the right to update, modify, add, or remove wallpapers " +
                        "at any time without prior notice. The availability of specific wallpapers " +
                        "is not guaranteed.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Disclaimer card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Description,
                            contentDescription = null,
                            tint = accent.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = "Disclaimer",
                            color = textPrimary,
                            fontSize = 16.sp,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "All wallpapers are provided \"as is\" without warranty of any kind, " +
                                "express or implied. The developer makes no representations or warranties " +
                                "regarding the accuracy, completeness, or suitability of the wallpapers " +
                                "for any particular purpose. Use of the wallpapers is at your own risk.",
                        color = textSecondary.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        fontFamily = Poppins,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TermSection(
    icon: ImageVector,
    title: String,
    body: String,
    textPrimary: Color,
    textSecondary: Color,
    textTertiary: Color
) {
    val accent = LocalAccent.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        elevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = accent.accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = title,
                    color = textPrimary,
                    fontSize = 16.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = body,
                color = textSecondary.copy(alpha = 0.75f),
                fontSize = 13.sp,
                fontFamily = Poppins,
                lineHeight = 20.sp
            )
        }
    }
}
