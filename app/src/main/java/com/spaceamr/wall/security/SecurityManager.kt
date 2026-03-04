package com.spaceamr.wall.security

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import java.io.File
import java.security.MessageDigest

/**
 * Central security manager performing multi-layered integrity checks.
 *
 * Checks performed:
 * 1. Package name validation
 * 2. APK signature verification
 * 3. Debugger detection
 * 4. Root detection (warning only)
 *
 * If any critical check fails in a release build, the process is terminated.
 */
object SecurityManager {

    private const val EXPECTED_PACKAGE = "com.spaceamr.wall"

    // TODO: Replace with your actual release signing certificate SHA-256 hash.
    // To obtain it, run:
    //   keytool -list -v -keystore your-release-key.jks
    // Then copy the SHA-256 fingerprint (remove colons and lowercase).
    private const val EXPECTED_SIGNATURE = "REPLACE_WITH_YOUR_RELEASE_SHA256_HASH"

    /**
     * Run all integrity checks. Call this from multiple entry points
     * (Application, MainActivity, ViewModels) to make bypassing harder.
     *
     * In debug builds, checks are skipped to allow normal development.
     */
    fun checkIntegrity(context: Context) {
        // Skip checks in debug builds to allow development / emulator usage
        if (isDebugBuild(context)) return

        if (!verifyPackageName(context)) {
            killProcess()
        }

        if (!verifySignature(context)) {
            killProcess()
        }

        if (isDebuggerConnected()) {
            killProcess()
        }

        // Root detection: log warning but don't kill
        // (many legitimate users have rooted devices)
        if (isDeviceRooted()) {
            // Security warning — optionally disable sensitive features
        }
    }

    /**
     * Verify the running package name matches the expected one.
     */
    private fun verifyPackageName(context: Context): Boolean {
        return context.packageName == EXPECTED_PACKAGE
    }

    /**
     * Verify the APK signing certificate matches the expected hash.
     */
    @Suppress("DEPRECATION")
    private fun verifySignature(context: Context): Boolean {
        // Skip if placeholder hasn't been replaced
        if (EXPECTED_SIGNATURE == "REPLACE_WITH_YOUR_RELEASE_SHA256_HASH") return true

        return try {
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNING_CERTIFICATES
                ).signingInfo
                if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
            } else {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.GET_SIGNATURES
                ).signatures
            }

            signatures?.any { signature ->
                val digest = MessageDigest.getInstance("SHA-256")
                val hash = digest.digest(signature.toByteArray())
                val hexHash = hash.joinToString("") { "%02x".format(it) }
                hexHash == EXPECTED_SIGNATURE
            } ?: false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Detect if a debugger is attached.
     */
    private fun isDebuggerConnected(): Boolean {
        return Debug.isDebuggerConnected() || Debug.waitingForDebugger()
    }

    /**
     * Basic root detection — checks for common su binary locations.
     */
    private fun isDeviceRooted(): Boolean {
        val suPaths = arrayOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/app/Superuser.apk",
            "/system/app/SuperSU.apk"
        )
        return suPaths.any { File(it).exists() }
    }

    /**
     * Check if this is a debug build via ApplicationInfo flags.
     */
    private fun isDebugBuild(context: Context): Boolean {
        return (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    /**
     * Terminate the process immediately.
     */
    private fun killProcess() {
        android.os.Process.killProcess(android.os.Process.myPid())
        System.exit(1)
    }
}
