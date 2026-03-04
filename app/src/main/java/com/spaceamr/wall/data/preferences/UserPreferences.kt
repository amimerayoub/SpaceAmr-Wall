package com.spaceamr.wall.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Theme mode constants:
 *   0 = System Default (follow device)
 *   1 = Dark Mode
 *   2 = Light Mode
 */
@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val ACCENT_INDEX = intPreferencesKey("accent_index")
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val THEME_MODE = intPreferencesKey("theme_mode")
    }

    val accentIndex: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[ACCENT_INDEX] ?: 0
    }

    val blurIntensity: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[BLUR_INTENSITY] ?: 0.6f
    }

    val animationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ANIMATIONS_ENABLED] ?: true
    }

    /** 0 = System, 1 = Dark, 2 = Light */
    val themeMode: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[THEME_MODE] ?: 0
    }

    suspend fun setAccentIndex(index: Int) {
        context.dataStore.edit { prefs ->
            prefs[ACCENT_INDEX] = index
        }
    }

    suspend fun setBlurIntensity(intensity: Float) {
        context.dataStore.edit { prefs ->
            prefs[BLUR_INTENSITY] = intensity
        }
    }

    suspend fun setAnimationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ANIMATIONS_ENABLED] = enabled
        }
    }

    suspend fun setThemeMode(mode: Int) {
        context.dataStore.edit { prefs ->
            prefs[THEME_MODE] = mode
        }
    }
}
