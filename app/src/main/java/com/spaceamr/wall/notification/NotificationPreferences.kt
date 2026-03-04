package com.spaceamr.wall.notification

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import com.spaceamr.wall.BuildConfig

private val Context.notificationDataStore: DataStore<Preferences> by preferencesDataStore("notification_prefs")

object NotificationPreferences {

    private val KEY_NEW_WALLPAPERS = booleanPreferencesKey("notify_new_wallpapers")
    private val KEY_TRENDING = booleanPreferencesKey("notify_trending")
    private val KEY_ANNOUNCEMENTS = booleanPreferencesKey("notify_announcements")

    // Topics
    const val TOPIC_NEW_WALLPAPERS = "new_wallpapers"
    const val TOPIC_TRENDING = "trending"
    const val TOPIC_ANNOUNCEMENTS = "announcements"

    fun getNewWallpapers(context: Context): Flow<Boolean> {
        return context.notificationDataStore.data.map { prefs ->
            prefs[KEY_NEW_WALLPAPERS] ?: true // default enabled
        }
    }

    fun getTrending(context: Context): Flow<Boolean> {
        return context.notificationDataStore.data.map { prefs ->
            prefs[KEY_TRENDING] ?: true
        }
    }

    fun getAnnouncements(context: Context): Flow<Boolean> {
        return context.notificationDataStore.data.map { prefs ->
            prefs[KEY_ANNOUNCEMENTS] ?: true
        }
    }

    suspend fun setNewWallpapers(context: Context, enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[KEY_NEW_WALLPAPERS] = enabled
        }
        updateTopicSubscription(TOPIC_NEW_WALLPAPERS, enabled)
    }

    suspend fun setTrending(context: Context, enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[KEY_TRENDING] = enabled
        }
        updateTopicSubscription(TOPIC_TRENDING, enabled)
    }

    suspend fun setAnnouncements(context: Context, enabled: Boolean) {
        context.notificationDataStore.edit { prefs ->
            prefs[KEY_ANNOUNCEMENTS] = enabled
        }
        updateTopicSubscription(TOPIC_ANNOUNCEMENTS, enabled)
    }

    private suspend fun updateTopicSubscription(topic: String, subscribe: Boolean) {
        try {
            if (subscribe) {
                FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            } else {
                FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                android.util.Log.e("NotifPrefs", "Topic update failed: ${e.message}")
            }
        }
    }

    /**
     * Subscribe to all enabled topics on first launch
     */
    suspend fun initializeTopics(context: Context) {
        try {
            // Subscribe to all by default on first run
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_NEW_WALLPAPERS).await()
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_TRENDING).await()
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_ANNOUNCEMENTS).await()
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                android.util.Log.e("NotifPrefs", "Initial topic subscription failed: ${e.message}")
            }
        }
    }
}
