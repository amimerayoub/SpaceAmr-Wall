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
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun PrivacyPolicyScreen(onBack: () -> Unit) {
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
                        text = "Privacy Policy",
                        color = textPrimary,
                        fontSize = 24.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "How we handle your data",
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
                        Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = accent.accent,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.size(14.dp))
                    Column {
                        Text(
                            text = "Your Privacy Matters",
                            color = textPrimary,
                            fontSize = 18.sp,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "SpaceAmr Wall • Last updated March 2026",
                            color = textTertiary,
                            fontSize = 11.sp,
                            fontFamily = Poppins
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Policy sections
            PolicySection(
                icon = Icons.Rounded.Analytics,
                title = "Anonymous Analytics",
                body = "SpaceAmr Wall collects anonymous usage analytics through Firebase Analytics. " +
                        "This helps us understand how the app is used so we can improve your experience. " +
                        "No personally identifiable information is collected through analytics.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            PolicySection(
                icon = Icons.Rounded.NotificationsOff,
                title = "Push Notifications",
                body = "We may send notifications via Firebase Cloud Messaging (FCM) to inform you about " +
                        "new wallpapers, trending content, and app updates. You may disable notifications " +
                        "at any time through the app settings or your device's notification settings.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            PolicySection(
                icon = Icons.Rounded.VerifiedUser,
                title = "No Data Selling or Sharing",
                body = "We do not sell, trade, or share any personal data with third parties. " +
                        "Your privacy is our top priority, and all data collected remains solely " +
                        "for the purpose of improving the SpaceAmr Wall experience.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            PolicySection(
                icon = Icons.Rounded.CloudQueue,
                title = "External Content Delivery",
                body = "Wallpaper images are served from an external Content Delivery Network (CDN) " +
                        "to ensure fast and reliable delivery. The CDN may collect basic request " +
                        "metadata such as IP addresses for operational purposes.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )

            Spacer(modifier = Modifier.height(12.dp))

            PolicySection(
                icon = Icons.Rounded.Security,
                title = "Your Control",
                body = "You are in full control of your experience. You may disable notifications at " +
                        "any time from the Settings screen. No account creation is required to use the app, " +
                        "and no personal information is collected during usage.",
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                textTertiary = textTertiary
            )
        }
    }
}

@Composable
private fun PolicySection(
    icon: ImageVector,
    title: String,
    body: String,
    textPrimary: androidx.compose.ui.graphics.Color,
    textSecondary: androidx.compose.ui.graphics.Color,
    textTertiary: androidx.compose.ui.graphics.Color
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
