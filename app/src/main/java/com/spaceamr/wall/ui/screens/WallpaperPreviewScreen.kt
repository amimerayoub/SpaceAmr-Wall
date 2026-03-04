package com.spaceamr.wall.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.spaceamr.wall.R
import com.spaceamr.wall.data.model.Wallpaper
import com.spaceamr.wall.ui.components.ActionButton
import com.spaceamr.wall.ui.components.GlassCard
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.theme.TextPrimary
import com.spaceamr.wall.ui.theme.TextSecondary
import com.spaceamr.wall.ui.viewmodel.ApplyStatus
import com.spaceamr.wall.ui.viewmodel.PreviewViewModel
import com.spaceamr.wall.ui.viewmodel.WallpaperTarget
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun WallpaperPreviewScreen(
    wallpaper: Wallpaper,
    onBack: () -> Unit,
    previewViewModel: PreviewViewModel = hiltViewModel()
) {
    val accent = LocalAccent.current
    val context = LocalContext.current
    val applyStatus by previewViewModel.applyStatus.collectAsStateWithLifecycle()
    val saveStatus by previewViewModel.saveStatus.collectAsStateWithLifecycle()
    val isFavorite by previewViewModel.isFavorite(wallpaper.id).collectAsStateWithLifecycle(initialValue = false)

    var showSuccess by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    // 3D tilt state
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(applyStatus) {
        if (applyStatus == ApplyStatus.SUCCESS) {
            successMessage = "Wallpaper Applied! ✨"
            showSuccess = true
            delay(2000)
            showSuccess = false
            previewViewModel.resetApplyStatus()
        }
    }

    LaunchedEffect(saveStatus) {
        if (saveStatus == ApplyStatus.SUCCESS) {
            successMessage = "Saved to Gallery! 📁"
            showSuccess = true
            delay(2000)
            showSuccess = false
            previewViewModel.resetSaveStatus()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Fullscreen wallpaper with 3D tilt
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(wallpaper.imageUrl.trim())
                .crossfade(true)
                .placeholder(R.drawable.placeholder_wallpaper)
                .error(R.drawable.error_wallpaper)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build(),
            contentDescription = wallpaper.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .graphicsLayer {
                    rotationX = tiltX * 0.5f
                    rotationY = tiltY * 0.5f
                    cameraDistance = 12f * density
                    scaleX = 1.05f
                    scaleY = 1.05f
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            tiltX = 0f
                            tiltY = 0f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    ) { _, dragAmount ->
                        offsetX = (offsetX + dragAmount.x * 0.3f).coerceIn(-60f, 60f)
                        offsetY = (offsetY + dragAmount.y * 0.3f).coerceIn(-60f, 60f)
                        tiltY = (tiltY + dragAmount.x * 0.02f).coerceIn(-5f, 5f)
                        tiltX = (tiltX - dragAmount.y * 0.02f).coerceIn(-5f, 5f)
                    }
                }
        )

        // Soft dark gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.5f)
                        )
                    )
                )
        )

        // Back button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(16.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.4f))
                .size(44.dp)
        ) {
            Icon(
                Icons.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        // Favorite button
        IconButton(
            onClick = { previewViewModel.toggleFavorite(wallpaper.id, isFavorite) },
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(16.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .then(
                    if (isFavorite) {
                        Modifier
                            .drawBehind {
                                drawCircle(
                                    color = accent.glowColor.copy(alpha = 0.3f),
                                    radius = 35f * density
                                )
                            }
                            .background(accent.accent.copy(alpha = 0.3f))
                    } else {
                        Modifier.background(Color.Black.copy(alpha = 0.4f))
                    }
                )
                .size(44.dp)
        ) {
            Icon(
                if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (isFavorite) accent.accent else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        // Bottom action panel (floating)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = wallpaper.name,
                color = Color.White,
                fontSize = 20.sp,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${wallpaper.category} • ${wallpaper.resolution}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontFamily = Poppins
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                    ActionButton(
                        icon = Icons.Rounded.Home,
                        label = "Home",
                        onClick = { previewViewModel.setWallpaper(wallpaper, WallpaperTarget.HOME) }
                    )
                    ActionButton(
                        icon = Icons.Rounded.Lock,
                        label = "Lock",
                        onClick = { previewViewModel.setWallpaper(wallpaper, WallpaperTarget.LOCK) }
                    )
                    ActionButton(
                        icon = Icons.Rounded.Smartphone,
                        label = "Both",
                        onClick = { previewViewModel.setWallpaper(wallpaper, WallpaperTarget.BOTH) }
                    )
                    ActionButton(
                        icon = Icons.Rounded.Download,
                        label = "Save",
                        onClick = { previewViewModel.saveToGallery(wallpaper) }
                    )
                }
            }
        // Success overlay
        AnimatedVisibility(
            visible = showSuccess,
            enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.8f, animationSpec = tween(300)),
            exit = fadeOut(tween(300)) + scaleOut(targetScale = 0.8f, animationSpec = tween(300)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val isDark = com.spaceamr.wall.ui.theme.LocalIsDarkMode.current
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(28.dp))
                    .background(
                        if (isDark) Color.Black.copy(alpha = 0.7f)
                        else Color.White.copy(alpha = 0.9f)
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.15f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
                    )
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = "Success",
                        tint = accent.accent,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = successMessage,
                        color = com.spaceamr.wall.ui.theme.TextPrimary,
                        fontSize = 16.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
