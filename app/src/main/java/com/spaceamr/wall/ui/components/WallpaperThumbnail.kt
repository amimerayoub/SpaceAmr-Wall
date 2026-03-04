package com.spaceamr.wall.ui.components

import com.spaceamr.wall.R
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.CachePolicy
import coil.size.Size
import com.spaceamr.wall.data.model.Wallpaper
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.theme.TextPrimary

@Composable
fun WallpaperThumbnail(
    wallpaper: Wallpaper,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(28.dp)
    var isPressed by remember { mutableStateOf(false) }

    // Scale down to 0.96 on press with spring bounce
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "thumbScale"
    )

    // Glow pulse on press
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.4f else 0f,
        animationSpec = tween(200),
        label = "thumbGlow"
    )

    val context = LocalContext.current

    Box(
        modifier = modifier
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            }
            // Glow shadow behind card
            .shadow(
                elevation = if (isPressed) 8.dp else 4.dp,
                shape = shape,
                ambientColor = accent.glowColor.copy(alpha = glowAlpha),
                spotColor = Color.Black.copy(alpha = 0.3f)
            )
            .clip(shape)
            .aspectRatio(0.65f)
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.1f + glowAlpha * 0.3f),
                        accent.glassBorder.copy(alpha = 0.15f + glowAlpha * 0.4f)
                    )
                ),
                shape = shape
            )
    ) {
        // Wallpaper image
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(wallpaper.imageUrl.trim())
                .crossfade(true)
                .size(400)
                .placeholder(R.drawable.placeholder_wallpaper)
                .error(R.drawable.error_wallpaper)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build(),
            contentDescription = wallpaper.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Shimmer overlay on press
        if (isPressed) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
            }
        }

        // Bottom glass overlay with name
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f),
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = wallpaper.name,
                color = Color.White,
                fontSize = 11.sp,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
