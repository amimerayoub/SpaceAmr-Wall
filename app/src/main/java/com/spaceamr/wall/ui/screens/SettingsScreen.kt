package com.spaceamr.wall.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.NewReleases

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spaceamr.wall.notification.NotificationPreferences
import com.spaceamr.wall.ui.components.GlassCard
import com.spaceamr.wall.ui.components.ParticleBackground
import com.spaceamr.wall.ui.components.ThemePickerDialog
import com.spaceamr.wall.ui.theme.AppAccents
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalIsDarkMode
import com.spaceamr.wall.ui.theme.LocalThemeMode
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.viewmodel.ThemeViewModel

@Composable
fun SettingsScreen(
    themeViewModel: ThemeViewModel = hiltViewModel(),
    onNavigateToPrivacyPolicy: () -> Unit = {},
    onNavigateToTermsOfUse: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    onNavigateToSocialLinks: () -> Unit = {}
) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current
    val themeMode by themeViewModel.themeMode.collectAsStateWithLifecycle(initialValue = 0)
    val accentIndex by themeViewModel.accentIndex.collectAsStateWithLifecycle(initialValue = 0)
    val blurIntensity by themeViewModel.blurIntensity.collectAsStateWithLifecycle(initialValue = 0.6f)
    val animationsEnabled by themeViewModel.animationsEnabled.collectAsStateWithLifecycle(initialValue = true)

    // Mode-aware colors
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurface
    val textTertiary = MaterialTheme.colorScheme.onSurfaceVariant
    val inactiveTrack = if (isDarkMode) Color(0xFF2A2A2A) else Color(0xFFD0D0D0)

    var showThemePicker by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    ParticleBackground(particleCount = 20) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Settings",
                color = textPrimary,
                fontSize = 28.sp,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Customize your experience",
                color = textTertiary,
                fontSize = 13.sp,
                fontFamily = Poppins
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Appearance
            SectionHeader(icon = Icons.Rounded.ColorLens, title = "APPEARANCE")
            Spacer(modifier = Modifier.height(12.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                elevation = 8.dp,
                enableLightSweep = true
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Accent color
                    SettingsRow(
                        icon = Icons.Rounded.ColorLens,
                        title = "Accent Color",
                        subtitle = AppAccents.presets.getOrElse(accentIndex) { AppAccents.presets[0] }.name,
                        textPrimary = textPrimary,
                        textTertiary = textTertiary,
                        onClick = { showThemePicker = true }
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .drawBehind {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                accent.glowColor.copy(alpha = 0.4f),
                                                Color.Transparent
                                            )
                                        ),
                                        radius = 30f * density
                                    )
                                }
                                .clip(CircleShape)
                                .drawBehind {
                                    drawCircle(color = accent.accent)
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Dark / Light / System mode selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            when (themeMode) {
                                1 -> Icons.Rounded.DarkMode
                                2 -> Icons.Rounded.LightMode
                                else -> Icons.Rounded.Star
                            },
                            contentDescription = null,
                            tint = accent.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Theme Mode",
                                color = textPrimary,
                                fontSize = 15.sp,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = when (themeMode) {
                                    1 -> "Dark Mode"
                                    2 -> "Light Mode"
                                    else -> "System Default"
                                },
                                color = textTertiary,
                                fontSize = 12.sp,
                                fontFamily = Poppins
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3-way segmented capsule selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf(
                            Triple(0, "System", Icons.Rounded.Star),
                            Triple(1, "Dark", Icons.Rounded.DarkMode),
                            Triple(2, "Light", Icons.Rounded.LightMode)
                        )
                        modes.forEach { (mode, label, icon) ->
                            val isActive = themeMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isActive) accent.accent.copy(alpha = 0.15f)
                                        else if (isDarkMode) Color(0xFF1A1A1A).copy(alpha = 0.6f)
                                        else Color(0xFFF0F0F2).copy(alpha = 0.8f)
                                    )
                                    .border(
                                        width = if (isActive) 1.dp else 0.5.dp,
                                        color = if (isActive) accent.accent.copy(alpha = 0.6f)
                                                else Color.White.copy(alpha = if (isDarkMode) 0.06f else 0.3f),
                                        shape = RoundedCornerShape(50)
                                    )
                                    .clickable { themeViewModel.setThemeMode(mode) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        icon,
                                        contentDescription = label,
                                        tint = if (isActive) accent.accent else textTertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = label,
                                        color = if (isActive) accent.accent else textTertiary,
                                        fontSize = 11.sp,
                                        fontFamily = Poppins,
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Blur
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = accent.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Glass Intensity",
                                color = textPrimary,
                                fontSize = 15.sp,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(blurIntensity * 100).toInt()}%",
                                color = textTertiary,
                                fontSize = 12.sp,
                                fontFamily = Poppins
                            )
                        }
                    }
                    Slider(
                        value = blurIntensity,
                        onValueChange = { themeViewModel.setBlurIntensity(it) },
                        valueRange = 0.1f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = accent.accent,
                            activeTrackColor = accent.accent,
                            inactiveTrackColor = inactiveTrack
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Animations
                    SettingsRow(
                        icon = Icons.Rounded.Star,
                        title = "Animations",
                        subtitle = if (animationsEnabled) "Enabled" else "Disabled",
                        textPrimary = textPrimary,
                        textTertiary = textTertiary
                    ) {
                        Switch(
                            checked = animationsEnabled,
                            onCheckedChange = { themeViewModel.setAnimationsEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = accent.accent,
                                checkedTrackColor = accent.accent.copy(alpha = 0.3f),
                                uncheckedThumbColor = textTertiary,
                                uncheckedTrackColor = inactiveTrack
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Notifications
            SectionHeader(icon = Icons.Rounded.Notifications, title = "NOTIFICATIONS")
            Spacer(modifier = Modifier.height(12.dp))

            run {
                val notifContext = LocalContext.current
                val notifScope = rememberCoroutineScope()
                val notifyNew by NotificationPreferences.getNewWallpapers(notifContext)
                    .collectAsStateWithLifecycle(initialValue = true)
                val notifyTrending by NotificationPreferences.getTrending(notifContext)
                    .collectAsStateWithLifecycle(initialValue = true)
                val notifyAnnouncements by NotificationPreferences.getAnnouncements(notifContext)
                    .collectAsStateWithLifecycle(initialValue = true)

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    elevation = 8.dp,
                    enableLightSweep = true
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        SettingsRow(
                            icon = Icons.Rounded.NewReleases,
                            title = "New Wallpapers",
                            subtitle = if (notifyNew) "You'll be notified" else "Disabled",
                            textPrimary = textPrimary,
                            textTertiary = textTertiary
                        ) {
                            Switch(
                                checked = notifyNew,
                                onCheckedChange = { enabled ->
                                    notifScope.launch {
                                        NotificationPreferences.setNewWallpapers(notifContext, enabled)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = accent.accent,
                                    checkedTrackColor = accent.accent.copy(alpha = 0.3f),
                                    uncheckedThumbColor = textTertiary,
                                    uncheckedTrackColor = inactiveTrack
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        SettingsRow(
                            icon = Icons.Rounded.TrendingUp,
                            title = "Trending",
                            subtitle = if (notifyTrending) "Get trending picks" else "Disabled",
                            textPrimary = textPrimary,
                            textTertiary = textTertiary
                        ) {
                            Switch(
                                checked = notifyTrending,
                                onCheckedChange = { enabled ->
                                    notifScope.launch {
                                        NotificationPreferences.setTrending(notifContext, enabled)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = accent.accent,
                                    checkedTrackColor = accent.accent.copy(alpha = 0.3f),
                                    uncheckedThumbColor = textTertiary,
                                    uncheckedTrackColor = inactiveTrack
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        SettingsRow(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Announcements",
                            subtitle = if (notifyAnnouncements) "Stay updated" else "Disabled",
                            textPrimary = textPrimary,
                            textTertiary = textTertiary
                        ) {
                            Switch(
                                checked = notifyAnnouncements,
                                onCheckedChange = { enabled ->
                                    notifScope.launch {
                                        NotificationPreferences.setAnnouncements(notifContext, enabled)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = accent.accent,
                                    checkedTrackColor = accent.accent.copy(alpha = 0.3f),
                                    uncheckedThumbColor = textTertiary,
                                    uncheckedTrackColor = inactiveTrack
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // About
            SectionHeader(icon = Icons.Rounded.Info, title = "ABOUT")
            Spacer(modifier = Modifier.height(12.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SpaceAmr Wall",
                        color = textPrimary,
                        fontSize = 22.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Version 1.0",
                        color = textTertiary,
                        fontSize = 12.sp,
                        fontFamily = Poppins
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ultra premium 3D glassmorphism\nwallpaper experience",
                        color = textSecondary.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        fontFamily = Poppins,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        elevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Code,
                                contentDescription = null,
                                tint = accent.accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.size(12.dp))
                            Column {
                                Text(
                                    text = "Developed by",
                                    color = textTertiary,
                                    fontSize = 11.sp,
                                    fontFamily = Poppins
                                )
                                Text(
                                    text = "Amimer Ayoub",
                                    color = textPrimary,
                                    fontSize = 16.sp,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "spaceamr",
                                    color = accent.accent,
                                    fontSize = 12.sp,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Legal & Info
            SectionHeader(icon = Icons.Rounded.Gavel, title = "LEGAL & INFO")
            Spacer(modifier = Modifier.height(12.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                elevation = 8.dp,
                enableLightSweep = true
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.Security,
                        title = "Privacy Policy",
                        subtitle = "How we handle your data",
                        textPrimary = textPrimary,
                        textTertiary = textTertiary,
                        onClick = onNavigateToPrivacyPolicy
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = textTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingsRow(
                        icon = Icons.Rounded.Description,
                        title = "Terms of Use",
                        subtitle = "Usage terms & conditions",
                        textPrimary = textPrimary,
                        textTertiary = textTertiary,
                        onClick = onNavigateToTermsOfUse
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = textTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingsRow(
                        icon = Icons.Rounded.Email,
                        title = "Contact Us",
                        subtitle = "Get in touch with us",
                        textPrimary = textPrimary,
                        textTertiary = textTertiary,
                        onClick = onNavigateToContactUs
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = textTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingsRow(
                        icon = Icons.Rounded.Share,
                        title = "Social Links",
                        subtitle = "Follow us on social media",
                        textPrimary = textPrimary,
                        textTertiary = textTertiary,
                        onClick = onNavigateToSocialLinks
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = textTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }

    if (showThemePicker) {
        ThemePickerDialog(
            currentAccentIndex = accentIndex,
            onAccentSelected = { themeViewModel.setAccentIndex(it) },
            onDismiss = { showThemePicker = false }
        )
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    val accent = LocalAccent.current
    val textTertiary = MaterialTheme.colorScheme.onSurfaceVariant
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = accent.accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = title,
            color = textTertiary,
            fontSize = 12.sp,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    textPrimary: Color = MaterialTheme.colorScheme.onBackground,
    textTertiary: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    val accent = LocalAccent.current
    var isPressed by remember { mutableStateOf(false) }

    val rowScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = 800f
        ),
        label = "settingsRowScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(rowScale)
            .then(
                if (onClick != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isPressed = true
                                tryAwaitRelease()
                                isPressed = false
                            },
                            onTap = { onClick() }
                        )
                    }
                } else Modifier
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = accent.accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = textPrimary,
                fontSize = 15.sp,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = textTertiary,
                fontSize = 12.sp,
                fontFamily = Poppins
            )
        }
        trailing()
    }
}
