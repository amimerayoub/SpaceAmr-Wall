package com.spaceamr.wall.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalIsDarkMode

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Rounded.Home, "home"),
    BottomNavItem("Categories", Icons.Rounded.Category, "categories"),
    BottomNavItem("Favorites", Icons.Rounded.Favorite, "favorites"),
    BottomNavItem("Settings", Icons.Rounded.Settings, "settings")
)

@Composable
fun GlassBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkMode = LocalIsDarkMode.current

    val containerBgColor = if (isDarkMode) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.65f)
    val containerBorderColor = if (isDarkMode) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(70.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(35.dp),
                    ambientColor = Color.Black.copy(alpha = 0.15f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                )
        ) {
            // Glass Background Layer (Z-Index 0)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .zIndex(0f)
                    .clip(RoundedCornerShape(35.dp))
                    .blur(28.dp)
                    .background(containerBgColor)
                    .drawBehind {
                        val brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDarkMode) 0.15f else 0.4f),
                                Color.Transparent,
                                Color.Black.copy(alpha = if (isDarkMode) 0.4f else 0.05f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        )
                        drawRect(brush = brush)
                    }
                    .border(
                        width = 1.dp,
                        color = containerBorderColor,
                        shape = RoundedCornerShape(35.dp)
                    )
            )

            // Content Foreground Layer (Z-Index 2)
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth()
                    .zIndex(2f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomNavItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    FloatingNavItem(
                        item = item,
                        isSelected = isSelected,
                        onClick = { onNavigate(item.route) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current
    
    var isPressed by remember { mutableStateOf(false) }

    val scaleTarget = if (isPressed) {
        0.92f
    } else if (isSelected) {
        1.08f
    } else {
        1f
    }

    val scale by animateFloatAsState(
        targetValue = scaleTarget,
        animationSpec = if (isPressed) {
            spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium)
        } else {
            tween(durationMillis = 300)
        },
        label = "pressScale"
    )

    val offsetYTarget = if (isSelected) (-4).dp else 0.dp
    val animatedOffsetY by animateFloatAsState(
        targetValue = offsetYTarget.value,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "offsetY"
    )

    val shadowElevation = if (isSelected) 6.dp else 0.dp
    val shadowColor = if (isSelected) accent.accent.copy(alpha = 0.25f) else Color.Transparent

    val iconColor by animateColorAsState(
        targetValue = if (isSelected) accent.accent else if (isDarkMode) Color.White.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.85f),
        animationSpec = tween(durationMillis = 300),
        label = "iconColor"
    )

    Box(
        modifier = Modifier
            .size(56.dp)
            .offset(y = animatedOffsetY.dp)
            .scale(scale)
            .shadow(
                elevation = shadowElevation,
                shape = CircleShape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .zIndex(2f)
            .clip(CircleShape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitFirstDown()
                        isPressed = true
                        val up = waitForUpOrCancellation()
                        isPressed = false
                        if (up != null) {
                            onClick()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
    }
}
