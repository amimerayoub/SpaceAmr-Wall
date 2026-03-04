package com.spaceamr.wall.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.spaceamr.wall.R
import com.spaceamr.wall.data.model.WallpaperCategory
import com.spaceamr.wall.ui.components.FireCard
import com.spaceamr.wall.ui.components.GlassCard
import com.spaceamr.wall.ui.components.GlassSurface
import com.spaceamr.wall.ui.components.ParticleBackground
import com.spaceamr.wall.ui.components.ThemePickerDialog
import com.spaceamr.wall.ui.components.WallpaperThumbnail
import com.spaceamr.wall.ui.theme.LocalAccent
import com.spaceamr.wall.ui.theme.LocalIsDarkMode
import com.spaceamr.wall.ui.theme.Poppins
import com.spaceamr.wall.ui.theme.TextPrimary
import com.spaceamr.wall.ui.theme.TextSecondary
import com.spaceamr.wall.ui.theme.TextTertiary
import com.spaceamr.wall.ui.viewmodel.HomeViewModel
import com.spaceamr.wall.ui.viewmodel.ThemeViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onWallpaperClick: (String) -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val accentIndex by themeViewModel.accentIndex.collectAsStateWithLifecycle(initialValue = 0)

    var showThemePicker by remember { mutableStateOf(false) }
    var headerVisible by remember { mutableStateOf(false) }
    var fireCardVisible by remember { mutableStateOf(false) }
    var popularVisible by remember { mutableStateOf(false) }
    var latestVisible by remember { mutableStateOf(false) }

    // Staggered entrance animation
    LaunchedEffect(Unit) {
        headerVisible = true
        delay(200)
        fireCardVisible = true
        delay(150)
        popularVisible = true
        delay(150)
        latestVisible = true
    }

    val scrollState = rememberScrollState()

    // Everything scrolls naturally — no overlay, no zIndex, no fixed spacers
    ParticleBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // ── TOP HEADER ──
            AnimatedVisibility(
                visible = headerVisible,
                enter = fadeIn(tween(600)) + slideInVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessLow)
                ) { -it / 2 }
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(0.94f),
                    cornerRadius = 32.dp,
                    elevation = 8.dp,
                    enableLightSweep = true
                ) {
                    val dateFormat = remember { SimpleDateFormat("EEEE", Locale.getDefault()) }
                    val dayFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }
                    val now = remember { Date() }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = dateFormat.format(now),
                                color = TextPrimary,
                                fontSize = 22.sp,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = dayFormat.format(now),
                                color = TextTertiary,
                                fontSize = 11.sp,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        IconButton(onClick = { showThemePicker = true }) {
                            Icon(
                                Icons.Rounded.Palette,
                                contentDescription = "Accent",
                                tint = accent.accent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── SEARCH BAR ──
            FloatingSearchBar(
                isActive = uiState.isSearchActive,
                query = uiState.searchQuery,
                onQueryChange = { homeViewModel.onSearchQueryChanged(it) },
                onToggle = { homeViewModel.toggleSearch() },
                onClear = { homeViewModel.onSearchQueryChanged("") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── CONTENT ──
            if (uiState.isSearchActive && uiState.searchQuery.isNotBlank()) {
                // Search results
                Text(
                    text = "${uiState.searchResults.size} results",
                    color = TextTertiary,
                    fontSize = 13.sp,
                    fontFamily = Poppins,
                    modifier = Modifier
                        .fillMaxWidth(0.94f)
                        .padding(vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.searchResults,
                        key = { it.id }
                    ) { wallpaper ->
                        WallpaperThumbnail(
                            wallpaper = wallpaper,
                            onClick = { onWallpaperClick(wallpaper.id) },
                            modifier = Modifier.width(140.dp)
                        )
                    }
                }
            } else if (uiState.isLoading) {
                // ── LOADING ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = accent.accent,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading wallpapers...",
                            color = TextTertiary,
                            fontSize = 14.sp,
                            fontFamily = Poppins
                        )
                    }
                }
            } else if (uiState.errorMessage != null) {
                // ── ERROR ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "⚠️",
                            fontSize = 32.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Failed to load wallpapers",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = uiState.errorMessage ?: "",
                            color = TextTertiary,
                            fontSize = 12.sp,
                            fontFamily = Poppins
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        GlassSurface(
                            modifier = Modifier
                                .clickable { homeViewModel.retry() }
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            cornerRadius = 20.dp
                        ) {
                            Text(
                                text = "Retry",
                                color = accent.accent,
                                fontSize = 14.sp,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            } else {
                // ── FEATURED CARD ──
                val featuredWallpaper = remember(uiState.popularWallpapers) {
                    uiState.popularWallpapers.firstOrNull()
                }

                if (featuredWallpaper != null) {
                    AnimatedVisibility(
                        visible = fireCardVisible,
                        enter = fadeIn(tween(800)) + slideInVertically(
                            spring(stiffness = Spring.StiffnessLow)
                        ) { it / 4 }
                    ) {
                        FireCard(
                            modifier = Modifier
                                .fillMaxWidth(0.94f)
                                .height(240.dp),
                            onClick = { onWallpaperClick(featuredWallpaper.id) }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(featuredWallpaper.imageUrl.trim())
                                        .crossfade(true)
                                        .size(800)
                                        .placeholder(R.drawable.placeholder_wallpaper)
                                        .error(R.drawable.error_wallpaper)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED)
                                        .build(),
                                    contentDescription = featuredWallpaper.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    alpha = 0.6f
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(20.dp)
                                ) {
                                    Text(
                                        text = "\u2728 FEATURED",
                                        color = accent.accent,
                                        fontSize = 11.sp,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 3.sp
                                    )
                                    Text(
                                        text = featuredWallpaper.name,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = featuredWallpaper.category,
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 13.sp,
                                        fontFamily = Poppins
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── 🔥 POPULAR ──
                AnimatedVisibility(
                    visible = popularVisible,
                    enter = fadeIn(tween(600)) + slideInVertically(
                        spring(stiffness = Spring.StiffnessLow)
                    ) { it / 3 }
                ) {
                    if (uiState.popularWallpapers.isNotEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.94f)
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "\uD83D\uDD25 POPULAR",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Most downloaded",
                                    color = TextTertiary,
                                    fontSize = 12.sp,
                                    fontFamily = Poppins
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.popularWallpapers,
                                    key = { "pop_${it.id}" }
                                ) { wallpaper ->
                                    WallpaperThumbnail(
                                        wallpaper = wallpaper,
                                        onClick = { onWallpaperClick(wallpaper.id) },
                                        modifier = Modifier.width(140.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── 🆕 LATEST ──
                AnimatedVisibility(
                    visible = latestVisible,
                    enter = fadeIn(tween(600, delayMillis = 50)) + slideInVertically(
                        spring(stiffness = Spring.StiffnessLow)
                    ) { it / 3 }
                ) {
                    if (uiState.latestWallpapers.isNotEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.94f)
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "\uD83C\uDD95 LATEST",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Recently added",
                                    color = TextTertiary,
                                    fontSize = 12.sp,
                                    fontFamily = Poppins
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = uiState.latestWallpapers,
                                    key = { "lat_${it.id}" }
                                ) { wallpaper ->
                                    WallpaperThumbnail(
                                        wallpaper = wallpaper,
                                        onClick = { onWallpaperClick(wallpaper.id) },
                                        modifier = Modifier.width(140.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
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

// ─────────────────────────────────────────────────────
// FloatingSearchBar — Independent glass capsule
// ─────────────────────────────────────────────────────

@Composable
private fun FloatingSearchBar(
    isActive: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onToggle: () -> Unit,
    onClear: () -> Unit
) {
    val accent = LocalAccent.current
    val isDarkMode = LocalIsDarkMode.current

    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.02f else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "fsb_scale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (isDarkMode) {
            if (isActive) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.08f)
        } else {
            if (isActive) Color.Black.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.06f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "fsb_bg"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isActive) {
            accent.accent.copy(alpha = 0.55f)
        } else if (isDarkMode) {
            Color.White.copy(alpha = 0.12f)
        } else {
            Color.Black.copy(alpha = 0.10f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "fsb_border"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isActive) accent.accent else if (isDarkMode) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.4f),
        animationSpec = tween(durationMillis = 200),
        label = "fsb_icon"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth(0.90f)
            .scale(scale)
            .height(50.dp)
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(50)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (!isActive) onToggle() }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            if (isActive) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal
                    ),
                    cursorBrush = SolidColor(accent.accent),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Search wallpapers...",
                                    color = if (isDarkMode) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.35f),
                                    fontSize = 15.sp,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Normal
                                )
                            }
                            inner()
                        }
                    }
                )

                if (query.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = if (isDarkMode) Color.White.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.4f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onClear
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = if (isDarkMode) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.3f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggle
                        )
                )
            } else {
                Text(
                    text = "Search wallpapers...",
                    color = if (isDarkMode) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.35f),
                    fontSize = 15.sp,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

