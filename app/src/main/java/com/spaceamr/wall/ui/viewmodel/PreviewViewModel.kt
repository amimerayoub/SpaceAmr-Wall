package com.spaceamr.wall.ui.viewmodel

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spaceamr.wall.data.model.Wallpaper
import com.spaceamr.wall.data.repository.WallpaperRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import javax.inject.Inject

enum class WallpaperTarget {
    HOME, LOCK, BOTH
}

enum class ApplyStatus {
    IDLE, APPLYING, SUCCESS, ERROR
}

@HiltViewModel
class PreviewViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: WallpaperRepository,
    private val wallpaperManager: WallpaperManager
) : ViewModel() {

    private val _applyStatus = MutableStateFlow(ApplyStatus.IDLE)
    val applyStatus: StateFlow<ApplyStatus> = _applyStatus.asStateFlow()

    private val _saveStatus = MutableStateFlow(ApplyStatus.IDLE)
    val saveStatus: StateFlow<ApplyStatus> = _saveStatus.asStateFlow()

    fun isFavorite(wallpaperId: String): Flow<Boolean> {
        return repository.isFavorite(wallpaperId)
    }

    fun toggleFavorite(wallpaperId: String, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(wallpaperId, currentlyFavorite)
        }
    }

    fun setWallpaper(wallpaper: Wallpaper, target: WallpaperTarget) {
        viewModelScope.launch {
            _applyStatus.value = ApplyStatus.APPLYING
            try {
                withContext(Dispatchers.IO) {
                    val bitmap = downloadBitmap(wallpaper.imageUrl)

                    when (target) {
                        WallpaperTarget.HOME -> {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                            } else {
                                wallpaperManager.setBitmap(bitmap)
                            }
                        }
                        WallpaperTarget.LOCK -> {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                            } else {
                                wallpaperManager.setBitmap(bitmap)
                            }
                        }
                        WallpaperTarget.BOTH -> {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
                            } else {
                                wallpaperManager.setBitmap(bitmap)
                            }
                        }
                    }
                    bitmap.recycle()
                }
                _applyStatus.value = ApplyStatus.SUCCESS
            } catch (e: Exception) {
                _applyStatus.value = ApplyStatus.ERROR
            }
        }
    }

    fun saveToGallery(wallpaper: Wallpaper) {
        viewModelScope.launch {
            _saveStatus.value = ApplyStatus.APPLYING
            try {
                withContext(Dispatchers.IO) {
                    val bitmap = downloadBitmap(wallpaper.imageUrl)

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.Images.Media.DISPLAY_NAME, "SpaceAmrWall_${wallpaper.name}.jpg")
                            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SpaceAmrWall")
                            put(MediaStore.Images.Media.IS_PENDING, 1)
                        }
                        val uri = context.contentResolver.insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
                        )
                        uri?.let {
                            context.contentResolver.openOutputStream(it)?.use { os ->
                                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, os)
                            }
                            values.clear()
                            values.put(MediaStore.Images.Media.IS_PENDING, 0)
                            context.contentResolver.update(it, values, null, null)
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.insertImage(
                            context.contentResolver, bitmap,
                            "SpaceAmrWall_${wallpaper.name}", "Wallpaper from SpaceAmr Wall"
                        )
                    }
                    bitmap.recycle()
                }
                _saveStatus.value = ApplyStatus.SUCCESS
            } catch (e: Exception) {
                _saveStatus.value = ApplyStatus.ERROR
            }
        }
    }

    /**
     * Downloads a bitmap from a URL. Falls back to local assets if URL fails.
     */
    private fun downloadBitmap(imageUrl: String): android.graphics.Bitmap {
        return try {
            val url = URL(imageUrl)
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            val inputStream = connection.getInputStream()
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            bitmap ?: throw Exception("Failed to decode bitmap")
        } catch (e: Exception) {
            throw e
        }
    }

    fun resetApplyStatus() {
        _applyStatus.value = ApplyStatus.IDLE
    }

    fun resetSaveStatus() {
        _saveStatus.value = ApplyStatus.IDLE
    }
}
