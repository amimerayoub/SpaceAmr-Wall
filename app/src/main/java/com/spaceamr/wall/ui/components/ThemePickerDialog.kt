package com.spaceamr.wall.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.spaceamr.wall.ui.theme.AppAccents
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalIsDarkMode
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.theme.TextPrimary
import com.spaceamr.wall.ui.theme.TextSecondary

@Composable
fun ThemePickerDialog(
    currentAccentIndex: Int,
    onAccentSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(36.dp))
                .background(
                    Brush.verticalGradient(
                        colors = if (isDarkMode) listOf(
                            Color(0xFF181818).copy(alpha = 0.97f),
                            Color(0xFF111111).copy(alpha = 0.95f)
                        ) else listOf(
                            Color.White.copy(alpha = 0.97f),
                            Color(0xFFF5F5F7).copy(alpha = 0.95f)
                        )
                    )
                )
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDarkMode) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.8f),
                            accent.glassBorder.copy(alpha = 0.2f)
                        )
                    ),
                    shape = RoundedCornerShape(36.dp)
                )
                .padding(32.dp)
        ) {
            // Inner highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.04f),
                                Color.Transparent
                            ),
                            start = Offset.Zero,
                            end = Offset(400f, 400f)
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Choose Accent",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Select your accent energy",
                    color = TextSecondary.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    fontFamily = Poppins
                )

                Spacer(modifier = Modifier.height(28.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.height(200.dp)
                ) {
                    items(AppAccents.presets.size) { index ->
                        val preset = AppAccents.presets[index]
                        val isSelected = index == currentAccentIndex
                        AccentColorCircle(
                            color = preset.accent,
                            glowColor = preset.glowColor,
                            name = preset.name,
                            isSelected = isSelected,
                            isDarkMode = isDarkMode,
                            onClick = {
                                onAccentSelected(index)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccentColorCircle(
    color: Color,
    glowColor: Color,
    name: String,
    isSelected: Boolean,
    isDarkMode: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.15f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "accentScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .scale(scale)
                // Glow behind selected
                .then(
                    if (isSelected) {
                        Modifier.drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        glowColor.copy(alpha = 0.4f),
                                        glowColor.copy(alpha = 0.1f),
                                        Color.Transparent
                                    )
                                ),
                                radius = 45f * density
                            )
                        }
                    } else Modifier
                )
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) {
                        if (isDarkMode) Color.White else Color.Black.copy(alpha = 0.8f)
                    } else {
                        if (isDarkMode) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f)
                    },
                    shape = CircleShape
                )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            fontSize = 10.sp,
            fontFamily = Poppins,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) color else TextSecondary.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
