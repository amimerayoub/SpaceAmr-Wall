package com.spaceamr.wall.ui.screens


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spaceamr.wall.ui.components.ParticleBackground
import com.spaceamr.wall.ui.components.WallpaperThumbnail
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.theme.TextPrimary
import com.spaceamr.wall.ui.theme.TextSecondary
import com.spaceamr.wall.ui.theme.TextTertiary
import com.spaceamr.wall.ui.viewmodel.FavoritesViewModel

@Composable
fun FavoritesScreen(
    onWallpaperClick: (String) -> Unit,
    favoritesViewModel: FavoritesViewModel = hiltViewModel()
) {
    val accent = LocalAccent.current
    val favorites by favoritesViewModel.favorites.collectAsStateWithLifecycle()

    ParticleBackground(particleCount = 20) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Favorites",
                color = TextPrimary,
                fontSize = 28.sp,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${favorites.size} saved wallpapers",
                color = TextTertiary,
                fontSize = 13.sp,
                fontFamily = Poppins
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (favorites.isEmpty()) {
                // Empty state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = TextTertiary.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No favorites yet",
                            color = TextSecondary,
                            fontSize = 18.sp,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the heart icon on any\nwallpaper to save it here",
                            color = TextTertiary,
                            fontSize = 13.sp,
                            fontFamily = Poppins,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(favorites) { wallpaper ->
                        WallpaperThumbnail(
                            wallpaper = wallpaper,
                            onClick = { onWallpaperClick(wallpaper.id) }
                        )
                    }
                }
            }
        }
    }
}
