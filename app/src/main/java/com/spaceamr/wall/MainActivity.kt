package com.spaceamr.wall

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import com.spaceamr.wall.notification.NotificationHelper
import com.spaceamr.wall.notification.NotificationPreferences
import com.spaceamr.wall.security.SecurityManager
import com.spaceamr.wall.ui.SpaceAmrWallMainScreen
import com.spaceamr.wall.ui.theme.SpaceAmrWallTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Permission result — no action needed, FCM still works
        if (BuildConfig.DEBUG) {
            android.util.Log.d("MainActivity", "Notification permission: $isGranted")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Security integrity check
        SecurityManager.checkIntegrity(this)

        enableEdgeToEdge()

        // Create notification channel
        NotificationHelper.createNotificationChannel(this)

        // Request notification permission on Android 13+
        requestNotificationPermission()

        // Initialize FCM topic subscriptions
        CoroutineScope(Dispatchers.IO).launch {
            NotificationPreferences.initializeTopics(this@MainActivity)
        }

        // Check for deep-link from notification
        val deepLinkWallpaperId = intent?.getStringExtra("wallpaperId")
        val fromNotification = intent?.getBooleanExtra("from_notification", false) ?: false

        // Track notification opened
        if (fromNotification) {
            val notificationType = intent?.getStringExtra("notification_type") ?: "unknown"
            FirebaseAnalytics.getInstance(this).logEvent("notification_opened") {
                param("notification_type", notificationType)
                deepLinkWallpaperId?.let { param("wallpaper_id", it) }
            }
        }

        setContent {
            SpaceAmrWallTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SpaceAmrWallMainScreen(
                        deepLinkWallpaperId = deepLinkWallpaperId
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        // Handle notification tap when app is already open
        // singleTop mode will call this instead of creating new activity
        setIntent(intent)
        val wallpaperId = intent.getStringExtra("wallpaperId")
        if (wallpaperId != null) {
            // Re-set content with new deep link
            setContent {
                SpaceAmrWallTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        SpaceAmrWallMainScreen(
                            deepLinkWallpaperId = wallpaperId
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
