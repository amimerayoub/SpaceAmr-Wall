package com.spaceamr.wall.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.spaceamr.wall.ui.components.ParticleBackground
import com.spaceamr.wall.ui.components.WallpaperThumbnail
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.theme.TextPrimary
import com.spaceamr.wall.ui.theme.TextTertiary
import com.spaceamr.wall.ui.viewmodel.HomeViewModel

@Composable
fun CategoryDetailScreen(
    categoryName: String,
    onWallpaperClick: (String) -> Unit,
    onBack: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val accent = LocalAccent.current
    val wallpapers = remember(categoryName) {
        homeViewModel.getWallpapersByCategory(categoryName)
    }

    ParticleBackground(particleCount = 20) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.padding(start = 4.dp)) {
                    Text(
                        text = categoryName,
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${wallpapers.size} wallpapers",
                        color = accent.accent,
                        fontSize = 12.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(wallpapers) { wallpaper ->
                    WallpaperThumbnail(
                        wallpaper = wallpaper,
                        onClick = { onWallpaperClick(wallpaper.id) }
                    )
                }
            }
        }
    }
}
