package com.spaceamr.wall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spaceamr.wall.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    val accentIndex: Flow<Int> = userPreferences.accentIndex
    val blurIntensity: Flow<Float> = userPreferences.blurIntensity
    val animationsEnabled: Flow<Boolean> = userPreferences.animationsEnabled

    /** 0 = System, 1 = Dark, 2 = Light */
    val themeMode: Flow<Int> = userPreferences.themeMode

    fun setAccentIndex(index: Int) {
        viewModelScope.launch {
            userPreferences.setAccentIndex(index)
        }
    }

    fun setBlurIntensity(intensity: Float) {
        viewModelScope.launch {
            userPreferences.setBlurIntensity(intensity)
        }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setAnimationsEnabled(enabled)
        }
    }

    fun setThemeMode(mode: Int) {
        viewModelScope.launch {
            userPreferences.setThemeMode(mode)
        }
    }
}
