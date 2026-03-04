package com.spaceamr.wall.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalIsDarkMode
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.theme.TextSecondary

@Composable
fun CircularFlipSwitch(
    option1Label: String,
    option1Icon: ImageVector,
    option2Label: String,
    option2Icon: ImageVector,
    selectedOption: Int, // 1 or 2
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current

    val outerWidth = 180.dp
    val outerHeight = 90.dp
    val thumbSize = 90.dp

    val trackBgColor = if (isDarkMode) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.65f)
    val trackBorderColor = if (isDarkMode) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f)
    val thumbBgColor = if (isDarkMode) Color.Black.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.95f)

    var isPressed by remember { mutableStateOf(false) }

    val trackScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "pressScale"
    )

    // Option 1 -> rotation 0, offset 0
    // Option 2 -> rotation 180, offset 90
    val targetRotation = if (selectedOption == 2) 180f else 0f
    val animatedRotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "flipRotation"
    )

    val targetOffsetX = if (selectedOption == 2) 90.dp else 0.dp
    val animatedOffsetX by animateFloatAsState(
        targetValue = targetOffsetX.value,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "thumbOffset"
    )

    Box(
        modifier = modifier
            .width(outerWidth)
            .height(outerHeight)
            .scale(trackScale)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(50),
                ambientColor = accent.accent.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(50))
            .blur(25.dp)
            .background(trackBgColor)
            .border(
                width = 1.dp,
                color = trackBorderColor,
                shape = RoundedCornerShape(50)
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = {
                        onOptionSelected(if (selectedOption == 1) 2 else 1)
                    }
                )
            }
    ) {
        // Unselected Underlays
        Row(modifier = Modifier.fillMaxSize()) {
            // Option 1 Background Static
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = option1Icon,
                        contentDescription = option1Label,
                        tint = TextSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = option1Label,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = TextSecondary.copy(alpha = 0.6f)
                    )
                }
            }
            // Option 2 Background Static
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = option2Icon,
                        contentDescription = option2Label,
                        tint = TextSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = option2Label,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = TextSecondary.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Animated thumb
        Box(
            modifier = Modifier
                .offset(x = animatedOffsetX.dp, y = 0.dp)
                .size(thumbSize)
                .graphicsLayer {
                    rotationY = animatedRotation
                    cameraDistance = 12f * density
                }
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = accent.shadowTint.copy(alpha = 0.2f),
                    spotColor = Color.Black.copy(alpha = 0.2f)
                )
                .clip(CircleShape)
                .background(thumbBgColor)
                .border(
                    width = 1.dp,
                    color = accent.glassBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Front Face
            if (animatedRotation < 90f) {
                Box(
                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - (animatedRotation / 90f) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = option1Icon,
                            contentDescription = option1Label,
                            tint = accent.accent,
                            modifier = Modifier
                                .size(28.dp)
                                .shadow(8.dp, spotColor = accent.accent.copy(alpha = 0.6f), ambientColor = accent.accent.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = option1Label,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = accent.accent
                        )
                    }
                }
            } 
            // Back Face
            else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Rotate counter to fix inverted back-face and apply transparency fade
                            rotationY = 180f 
                            alpha = (animatedRotation - 90f) / 90f
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = option2Icon,
                            contentDescription = option2Label,
                            tint = accent.accent,
                            modifier = Modifier
                                .size(28.dp)
                                .shadow(8.dp, spotColor = accent.accent.copy(alpha = 0.6f), ambientColor = accent.accent.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = option2Label,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = accent.accent
                        )
                    }
                }
            }
        }
    }
}
