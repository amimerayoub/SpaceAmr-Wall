package com.spaceamr.wall

import android.app.Application
import com.spaceamr.wall.security.SecurityManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SpaceAmrWallApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // First security checkpoint — Application level
        SecurityManager.checkIntegrity(this)
    }
}
