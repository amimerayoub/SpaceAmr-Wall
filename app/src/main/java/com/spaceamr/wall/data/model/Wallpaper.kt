package com.spaceamr.wall.data.model

data class Wallpaper(
    val id: String,
    val name: String,
    val category: String,
    val timeOfDay: TimeOfDay,
    val imageUrl: String,
    val assetPath: String = "",
    val resolution: String = "1080x1920",
    val createdAt: Long = 0L,
    val downloads: Int = 0
)

enum class TimeOfDay(val label: String) {
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening")
}

data class WallpaperCategory(
    val name: String,
    val timeOfDay: TimeOfDay,
    val icon: String,
    val wallpapers: List<Wallpaper> = emptyList()
)
