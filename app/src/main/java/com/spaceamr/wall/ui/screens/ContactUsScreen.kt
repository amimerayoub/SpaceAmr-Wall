package com.spaceamr.wall.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spaceamr.wall.ui.components.GlassCard
import com.spaceamr.wall.ui.components.ParticleBackground
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalIsDarkMode
import com.spaceamr.wall.ui.theme.Poppins

@Composable
fun ContactUsScreen(onBack: () -> Unit) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current
    val context = LocalContext.current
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
                        text = "Contact Us",
                        color = textPrimary,
                        fontSize = 24.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "We'd love to hear from you",
                        color = textTertiary,
                        fontSize = 12.sp,
                        fontFamily = Poppins
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Developer info card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevation = 8.dp,
                enableLightSweep = true
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        tint = accent.accent,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Get in Touch",
                        color = textPrimary,
                        fontSize = 20.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Have a question, suggestion, or found a bug?\nFeel free to reach out!",
                        color = textTertiary,
                        fontSize = 12.sp,
                        fontFamily = Poppins,
                        lineHeight = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Name card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Person,
                        contentDescription = null,
                        tint = accent.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(14.dp))
                    Column {
                        Text(
                            text = "Name",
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
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Email card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Email,
                        contentDescription = null,
                        tint = accent.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(14.dp))
                    Column {
                        Text(
                            text = "Email",
                            color = textTertiary,
                            fontSize = 11.sp,
                            fontFamily = Poppins
                        )
                        Text(
                            text = "amimerayoub06@gmail.com",
                            color = textPrimary,
                            fontSize = 15.sp,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Send Email button
            val shape = RoundedCornerShape(50)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accent.accent,
                                accent.accentLight
                            )
                        )
                    )
                    .border(
                        width = 0.5.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        shape = shape
                    )
                    .clickable {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:amimerayoub06@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "SpaceAmr App Support")
                        }
                        context.startActivity(intent)
                    }
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(10.dp))
                Text(
                    text = "Send Email",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Developer credit
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                elevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Code,
                        contentDescription = null,
                        tint = accent.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.size(14.dp))
                    Column {
                        Text(
                            text = "Developed with ❤️ by",
                            color = textTertiary,
                            fontSize = 11.sp,
                            fontFamily = Poppins
                        )
                        Text(
                            text = "spaceamr",
                            color = accent.accent,
                            fontSize = 15.sp,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
