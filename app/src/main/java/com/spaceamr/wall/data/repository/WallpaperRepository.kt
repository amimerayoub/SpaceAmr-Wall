package com.spaceamr.wall.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.spaceamr.wall.data.local.FavoriteDao
import com.spaceamr.wall.data.local.FavoriteEntity
import com.spaceamr.wall.data.model.TimeOfDay
import com.spaceamr.wall.data.model.Wallpaper
import com.spaceamr.wall.data.model.WallpaperCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue
import com.spaceamr.wall.BuildConfig
import com.spaceamr.wall.security.SecureStrings

@Singleton
class WallpaperRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val favoriteDao: FavoriteDao
) {
    private var cachedWallpapers: List<Wallpaper>? = null

    companion object {
        private val DATA_URL: String get() = SecureStrings.getDataUrl()
    }

    suspend fun fetchWallpapers(): Result<List<Wallpaper>> {
        cachedWallpapers?.let { return Result.success(it) }

        val networkResult = fetchFromNetwork()
        if (networkResult.isSuccess) {
            cachedWallpapers = networkResult.getOrNull()
            return networkResult
        }

        // Fallback to local assets
        val localWallpapers = loadWallpapersFromAssets()
        return if (localWallpapers.isNotEmpty()) {
            cachedWallpapers = localWallpapers
            Result.success(localWallpapers)
        } else {
            Result.failure(networkResult.exceptionOrNull() ?: Exception("No wallpapers available"))
        }
    }

    fun getAllWallpapersCached(): List<Wallpaper> {
        return cachedWallpapers ?: loadWallpapersFromAssets().also { cachedWallpapers = it }
    }

    fun getPopularWallpapers(): List<Wallpaper> {
        return getAllWallpapersCached()
            .sortedByDescending { it.downloads }
            .take(10)
    }

    fun getLatestWallpapers(): List<Wallpaper> {
        return getAllWallpapersCached()
            .sortedByDescending { it.createdAt }
            .take(10)
    }

    fun getWallpapersByCategory(category: String): List<Wallpaper> {
        return getAllWallpapersCached().filter { it.category == category }
    }

    fun getWallpaperById(id: String): Wallpaper? {
        return getAllWallpapersCached().find { it.id == id }
    }

    fun searchWallpapers(query: String): List<Wallpaper> {
        val lowerQuery = query.lowercase()
        return getAllWallpapersCached().filter {
            it.name.lowercase().contains(lowerQuery) ||
            it.category.lowercase().contains(lowerQuery)
        }
    }

    fun getAllCategories(): List<WallpaperCategory> {
        val wallpapers = getAllWallpapersCached()
        return wallpapers.groupBy { it.category }.map { (category, items) ->
            WallpaperCategory(
                name = category,
                timeOfDay = items.first().timeOfDay,
                icon = getCategoryIcon(category),
                wallpapers = items
            )
        }
    }

    // Favorites
    fun getFavorites(): Flow<List<Wallpaper>> {
        return favoriteDao.getAllFavorites().map { favorites ->
            val allWallpapers = getAllWallpapersCached()
            favorites.mapNotNull { fav ->
                allWallpapers.find { it.id == fav.wallpaperId }
            }
        }
    }

    fun isFavorite(wallpaperId: String): Flow<Boolean> {
        return favoriteDao.isFavorite(wallpaperId)
    }

    suspend fun toggleFavorite(wallpaperId: String, isFavorite: Boolean) {
        if (isFavorite) {
            favoriteDao.removeFavorite(wallpaperId)
        } else {
            favoriteDao.addFavorite(FavoriteEntity(wallpaperId = wallpaperId))
        }
    }

    suspend fun removeFavorite(wallpaperId: String) {
        favoriteDao.removeFavorite(wallpaperId)
    }

    fun clearCache() {
        cachedWallpapers = null
    }

    private suspend fun fetchFromNetwork(): Result<List<Wallpaper>> {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(DATA_URL)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val json = connection.inputStream.bufferedReader().use { it.readText() }
                    connection.disconnect()

                    val type = object : TypeToken<List<NetworkWallpaperData>>() {}.type
                    val data: List<NetworkWallpaperData> = Gson().fromJson(json, type)
                    val wallpapers = data.map { it.toWallpaper() }
                    if (BuildConfig.DEBUG) {
                        android.util.Log.d("WallpaperRepo", "Loaded ${wallpapers.size} wallpapers from network")
                    }
                    Result.success(wallpapers)
                } else {
                    connection.disconnect()
                    Result.failure(Exception("HTTP ${connection.responseCode}"))
                }
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    android.util.Log.e("WallpaperRepo", "Network fetch failed: ${e.message}")
                }
                Result.failure(e)
            }
        }
    }

    private fun loadWallpapersFromAssets(): List<Wallpaper> {
        return try {
            val json = context.assets.open("wallpaper_catalog.json")
                .bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<LocalWallpaperData>>() {}.type
            val data: List<LocalWallpaperData> = Gson().fromJson(json, type)
            data.mapIndexed { index, item -> item.toWallpaper(index) }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                android.util.Log.e("WallpaperRepo", "Local assets load failed: ${e.message}")
            }
            emptyList()
        }
    }

    private fun getCategoryIcon(category: String): String {
        return when (category.lowercase()) {
            "soft light" -> "☀️"
            "nature" -> "🌿"
            "minimal" -> "◻️"
            "abstract" -> "🎨"
            "cars" -> "🏎️"
            "anime" -> "🎌"
            "space" -> "🚀"
            "amoled" -> "🖤"
            "dark" -> "🌙"
            "cyber" -> "💻"
            "quotes" -> "💬"
            else -> "🖼️"
        }
    }
}

/**
 * Network JSON structure — matches remote data.json exactly
 * The JSON already provides full imageUrl, createdAt, downloads
 */
private data class NetworkWallpaperData(
    val id: String,
    val name: String,
    val category: String,
    val timeOfDay: String,
    val imageUrl: String,
    val createdAt: Long,
    val downloads: Int,
    val resolution: String
) {
    fun toWallpaper() = Wallpaper(
        id = id,
        name = name,
        category = category,
        timeOfDay = parseTimeOfDay(timeOfDay),
        imageUrl = imageUrl.trim(),
        assetPath = "",
        resolution = resolution,
        createdAt = createdAt,
        downloads = downloads
    )
}

/**
 * Local JSON structure — fallback from wallpaper_catalog.json
 * Local JSON may not have imageUrl/createdAt/downloads, so we synthesize
 */
private data class LocalWallpaperData(
    val id: String,
    val name: String,
    val category: String,
    val timeOfDay: String,
    val filename: String,
    val resolution: String
) {
    fun toWallpaper(index: Int) = Wallpaper(
        id = id,
        name = name,
        category = category,
        timeOfDay = parseTimeOfDay(timeOfDay),
        imageUrl = "",
        assetPath = "wallpapers/$category/$filename",
        resolution = resolution,
        createdAt = 1700000000000L + (index * 86400000L),
        downloads = (id.hashCode().absoluteValue % 5000) + 100
    )
}

private fun parseTimeOfDay(value: String): TimeOfDay {
    return when (value.lowercase()) {
        "morning" -> TimeOfDay.MORNING
        "afternoon" -> TimeOfDay.AFTERNOON
        "evening" -> TimeOfDay.EVENING
        "night" -> TimeOfDay.EVENING
        else -> TimeOfDay.MORNING
    }
}
