package com.spaceamr.wall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Application
import com.spaceamr.wall.data.model.Wallpaper
import com.spaceamr.wall.data.model.WallpaperCategory
import com.spaceamr.wall.data.repository.WallpaperRepository
import com.spaceamr.wall.security.SecurityManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val popularWallpapers: List<Wallpaper> = emptyList(),
    val latestWallpapers: List<Wallpaper> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<Wallpaper> = emptyList(),
    val isSearchActive: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: WallpaperRepository,
    private val application: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Third security checkpoint — ViewModel level
        SecurityManager.checkIntegrity(application)
        loadWallpapers()
    }

    fun loadWallpapers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = repository.fetchWallpapers()
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = null,
                    popularWallpapers = repository.getPopularWallpapers(),
                    latestWallpapers = repository.getLatestWallpapers()
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Failed to load wallpapers"
                )
            }
        }
    }

    fun retry() {
        repository.clearCache()
        loadWallpapers()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            searchResults = if (query.isNotBlank()) repository.searchWallpapers(query) else emptyList()
        )
    }

    fun toggleSearch() {
        val isActive = !_uiState.value.isSearchActive
        _uiState.value = _uiState.value.copy(
            isSearchActive = isActive,
            searchQuery = if (!isActive) "" else _uiState.value.searchQuery,
            searchResults = if (!isActive) emptyList() else _uiState.value.searchResults
        )
    }

    fun getAllCategories(): List<WallpaperCategory> {
        return repository.getAllCategories()
    }

    fun getWallpapersByCategory(category: String): List<Wallpaper> {
        return repository.getWallpapersByCategory(category)
    }
}
