package com.spaceamr.wall.notification

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.spaceamr.wall.BuildConfig
import com.spaceamr.wall.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SpaceAmrMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Token refresh — no server sync needed for topic-based approach
        if (BuildConfig.DEBUG) {
            android.util.Log.d("FCM", "New token: $token")
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        // Rate limit: max 1 notification per day
        if (!shouldShowNotification()) return

        val data = message.data
        val title = data["title"] ?: message.notification?.title ?: "SpaceAmr Wall"
        val body = data["body"] ?: message.notification?.body ?: "Check out new wallpapers!"
        val imageUrl = data["imageUrl"] ?: message.notification?.imageUrl?.toString()
        val wallpaperId = data["wallpaperId"]
        val type = data["type"] ?: "announcement"

        // Track analytics event
        trackNotificationReceived(type)

        // Build and show notification on IO thread (for image download)
        serviceScope.launch {
            showNotification(title, body, imageUrl, wallpaperId, type)
        }
    }

    private fun showNotification(
        title: String,
        body: String,
        imageUrl: String?,
        wallpaperId: String?,
        type: String
    ) {
        // Create channel
        NotificationHelper.createNotificationChannel(this)

        // Build tap intent
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            wallpaperId?.let { putExtra("wallpaperId", it) }
            putExtra("notification_type", type)
            putExtra("from_notification", true)
        }

        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(
            this, System.currentTimeMillis().toInt(), intent, pendingIntentFlags
        )

        // Build notification
        val builder = NotificationHelper.getDefaultBuilder(this)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)

        // Download and attach image if available
        if (!imageUrl.isNullOrBlank()) {
            val bitmap = NotificationHelper.downloadBitmap(imageUrl)
            if (bitmap != null) {
                builder.setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .bigLargeIcon(null as android.graphics.Bitmap?)
                )
                builder.setLargeIcon(bitmap)
            } else {
                builder.setStyle(
                    NotificationCompat.BigTextStyle().bigText(body)
                )
            }
        } else {
            builder.setStyle(
                NotificationCompat.BigTextStyle().bigText(body)
            )
        }

        // Show notification
        try {
            NotificationManagerCompat.from(this)
                .notify(System.currentTimeMillis().toInt(), builder.build())
            markNotificationShown()
        } catch (e: SecurityException) {
            // Missing POST_NOTIFICATIONS permission on Android 13+
            if (BuildConfig.DEBUG) {
                android.util.Log.w("FCM", "No notification permission", e)
            }
        }
    }

    private fun shouldShowNotification(): Boolean {
        val prefs = getSharedPreferences("notification_rate_limit", MODE_PRIVATE)
        val lastShown = prefs.getLong("last_notification_time", 0)
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        return (now - lastShown) >= oneDayMs
    }

    private fun markNotificationShown() {
        getSharedPreferences("notification_rate_limit", MODE_PRIVATE)
            .edit()
            .putLong("last_notification_time", System.currentTimeMillis())
            .apply()
    }

    private fun trackNotificationReceived(type: String) {
        try {
            FirebaseAnalytics.getInstance(this).logEvent("notification_received") {
                param("notification_type", type)
            }
        } catch (_: Exception) {
            // Analytics not critical
        }
    }
}
