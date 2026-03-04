# 🚀 SpaceAmr Wall

> A premium Android wallpaper application built with Kotlin & Jetpack Compose, featuring a stunning glassmorphism UI, Firebase cloud integration, and enterprise-grade security hardening.

---

## 📱 Overview

SpaceAmr Wall lets users browse, search, preview, and apply high-quality wallpapers with a fluid, modern experience. The app fetches wallpapers from a remote CDN, caches them locally with Room, and supports offline fallback via bundled assets.

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Kotlin |
| **UI** | Jetpack Compose + Material 3 |
| **Architecture** | MVVM + Hilt DI |
| **Navigation** | Jetpack Navigation Compose |
| **Database** | Room (Favorites) |
| **Preferences** | DataStore |
| **Images** | Coil |
| **Notifications** | Firebase Cloud Messaging |
| **Analytics** | Firebase Analytics |
| **JSON** | Gson |
| **Build** | Gradle KTS + R8/ProGuard |
| **Security** | Custom AES encryption + Integrity checks |

---

## ✨ Features

### Core
- 🖼️ Browse wallpapers by category (Nature, Abstract, AMOLED, Anime, etc.)
- 🔥 Popular & Latest wallpaper sections
- 🔍 Real-time search across names and categories
- 👁️ Full-screen preview with 3D parallax tilt
- 📥 Apply wallpaper to Home, Lock Screen, or Both
- 💾 Save wallpapers to gallery
- ❤️ Favorites system with Room persistence

### Design
- 🪟 **Glassmorphism UI** — Frosted glass cards, blur effects, gradient borders
- 🎨 **Dynamic theming** — Multiple accent colors via theme picker
- 🌙 **Dark / Light mode** — Fully adaptive
- ✨ **Particle background** — Animated ambient particles
- 🔥 **Fire card** — Glowing featured wallpaper card
- 💫 **Smooth animations** — Spring-based press effects, staggered entrances

### Notifications
- 📬 Firebase Cloud Messaging with topic-based targeting
- 🖼️ BigPictureStyle image notifications
- 🔗 Deep-link to specific wallpapers from notifications
- ⏱️ Rate limiting (max 1/day) & category toggles
- 📊 Analytics tracking for notification engagement

### Legal & Info
- 📜 Privacy Policy & Terms of Use screens
- 📧 Contact Us with email intent
- 🔗 Social Links (GitHub, LinkedIn)

---

## 📂 Project Structure

```
com.spaceamr.wall/
├── SpaceAmrWallApp.kt          # Application entry (Hilt + Security)
├── MainActivity.kt             # Activity entry (Security + Deep links)
│
├── security/                   # 🔒 Security module
│   ├── SecurityManager.kt      # Central integrity checker
│   └── SecureStrings.kt        # AES-128 string encryption
│
├── data/
│   ├── model/                  # Wallpaper, Category, TimeOfDay
│   ├── local/                  # Room DB, FavoriteDao, FavoriteEntity
│   └── repository/             # WallpaperRepository (CDN + cache + fallback)
│
├── di/
│   └── AppModule.kt            # Hilt dependency injection
│
├── notification/
│   ├── SpaceAmrMessagingService.kt   # FCM service
│   ├── NotificationHelper.kt        # Channel, builder, image download
│   └── NotificationPreferences.kt   # Topic subscription management
│
└── ui/
    ├── theme/                  # Colors, Typography, Shapes, Theme
    ├── components/             # GlassCard, GlassBottomBar, ActionButton, etc.
    ├── navigation/             # Screen routes, NavGraph
    ├── screens/                # All screens (Home, Categories, Preview, Settings, etc.)
    └── viewmodel/              # HomeViewModel, ThemeViewModel, PreviewViewModel
```

---

## 🔒 Security Architecture

SpaceAmr Wall implements **7 layers of protection** to defend against reverse engineering, APK tampering, and unauthorized code analysis.

### Layer 1 — R8 Code Obfuscation & Shrinking

**File:** `app/proguard-rules.pro`

```
-optimizationpasses 5
-repackageclasses ''
-allowaccessmodification
```

- **5-pass bytecode optimization** maximizes code shrinking
- **Class repackaging** moves all classes into a flat namespace, breaking package-based analysis
- **Log stripping** via `-assumenosideeffects` removes ALL `Log.*` calls from the release binary — zero runtime overhead, zero information leakage

```proguard
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
}
```

**Build config:**
```kotlin
release {
    isMinifyEnabled = true       // R8 enabled
    isShrinkResources = true     // Remove unused resources
    isDebuggable = false         // Strip debug info
}
```

### Layer 2 — Debug Log Guards

**Files:** `MainActivity.kt`, `WallpaperRepository.kt`, `SpaceAmrMessagingService.kt`, `NotificationPreferences.kt`

Even before ProGuard processes the code, every `Log.*` call is wrapped:

```kotlin
if (BuildConfig.DEBUG) {
    android.util.Log.d("TAG", "message")
}
```

This provides **double protection**: the `if` guard prevents log execution in release builds, and R8 then strips the entire dead code block.

### Layer 3 — AES-128/CBC String Encryption

**File:** `security/SecureStrings.kt`

Sensitive strings (API endpoints, CDN URLs) are **never stored as plain text** in the APK. Instead:

1. Strings are encrypted offline with AES-128/CBC/PKCS5Padding
2. The encrypted Base64 payload is stored as a constant
3. Decryption happens only at runtime

```kotlin
// What an attacker sees in the decompiled APK:
private const val ENCRYPTED_DATA_URL =
    "GIWuGCBq2XZoF4fFP3nd1yVttnL1pTa63g5yKmJZQdZi..."

// What the app uses at runtime:
val url = SecureStrings.getDataUrl()
// → "https://wallpaper-data-space.pages.dev/data.json"
```

**Key obfuscation:** The AES key is constructed byte-by-byte in a lazy initializer, avoiding string literal extraction:

```kotlin
private val keyBytes: ByteArray by lazy {
    val k = ByteArray(16)
    k[0] = 0x53; k[1] = 0x70; k[2] = 0x41; k[3] = 0x6D
    // ... 12 more bytes
    k
}
```

### Layer 4 — APK Signature Verification

**File:** `security/SecurityManager.kt`

On every cold start, the app computes the SHA-256 hash of its signing certificate and compares it against the expected release hash:

```kotlin
val digest = MessageDigest.getInstance("SHA-256")
val hash = digest.digest(signature.toByteArray())
val hexHash = hash.joinToString("") { "%02x".format(it) }
// Compare with EXPECTED_SIGNATURE
```

If an attacker re-signs the APK with a different key → **mismatch detected → process killed immediately**.

Supports both legacy (pre-API 28) and modern `SigningInfo` APIs.

### Layer 5 — Package Name Validation

**File:** `security/SecurityManager.kt`

Verifies that the running package name matches `com.spaceamr.wall`:

```kotlin
private fun verifyPackageName(context: Context): Boolean {
    return context.packageName == EXPECTED_PACKAGE
}
```

If an attacker repackages the app under a different package name → **killed**.

### Layer 6 — Debugger Detection

**File:** `security/SecurityManager.kt`

Detects if a debugger (JDWP/ADB) is attached:

```kotlin
private fun isDebuggerConnected(): Boolean {
    return Debug.isDebuggerConnected() || Debug.waitingForDebugger()
}
```

If detected in a release build → **process killed**. This prevents dynamic analysis via Android Studio or Frida.

### Layer 7 — Root Detection

**File:** `security/SecurityManager.kt`

Checks for common superuser binary paths:

```kotlin
val suPaths = arrayOf(
    "/system/bin/su",
    "/system/xbin/su",
    "/sbin/su",
    "/system/app/Superuser.apk",
    "/system/app/SuperSU.apk"
)
```

Root detection triggers a **warning only** (not a kill) to avoid blocking legitimate rooted users. Can be escalated to disable sensitive features if needed.

### Distributed Integrity Checks

Security checks are **not centralized in one location**. They are called from **3 independent entry points**, making single-point bypass significantly harder:

```
SpaceAmrWallApp.onCreate()     ← Application level (1st)
    ↓
MainActivity.onCreate()        ← Activity level (2nd)
    ↓
HomeViewModel.init {}          ← ViewModel level (3rd)
```

Each calls `SecurityManager.checkIntegrity(context)`, which runs all checks. An attacker must patch **all three** to bypass protection.

### Debug-Safe Design

All security checks **automatically skip in debug builds** (checked via `ApplicationInfo.FLAG_DEBUGGABLE`), so developers can run, debug, and test the app normally on emulators and devices without triggering kills.

```kotlin
fun checkIntegrity(context: Context) {
    if (isDebugBuild(context)) return  // Skip in development
    // ... run all checks
}
```

---

## 🔧 Setup & Build

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17
- Android SDK 34

### Build Debug
```bash
./gradlew assembleDebug
```

### Build Release
```bash
./gradlew bundleRelease
```

> **Important:** Before your first release, replace `EXPECTED_SIGNATURE` in `SecurityManager.kt` with your release keystore's SHA-256 hash:
> ```bash
> keytool -list -v -keystore your-release-key.jks
> ```
> Copy the SHA-256 fingerprint, remove colons, and lowercase it.

---

## 📦 Distribution

The app is configured for **Android App Bundle (.aab)** distribution via Google Play Store, which provides:

- Dynamic delivery (smaller downloads)
- Play App Signing (Google manages the signing key)
- Play Integrity API compatibility
- Automatic architecture/density splits

---

## 🧪 Security Testing Checklist

| Test | Expected Result |
|------|----------------|
| Decompile APK with jadx | Class names obfuscated, no readable package structure |
| Search strings for URLs | CDN URL not found in plain text |
| Grep for `Log.d` in release | Zero log calls in bytecode |
| Re-sign APK with test key | App terminates immediately |
| Rename package | App terminates immediately |
| Attach JDWP debugger | App terminates immediately |
| Run on rooted device | App works, security warning logged |
| Run debug build | All security checks skipped, normal dev experience |

---

## 👤 Developer

**Amimer Ayoub**
- 📧 amimerayoub06@gmail.com
- 🐙 [GitHub](https://github.com/Amimerayoub)
- 💼 [LinkedIn](https://www.linkedin.com/in/ayoub-amimer-ba530135b)

---

## 📄 License

This project is proprietary. All wallpaper images are served from an external CDN and are for personal use only. See the in-app **Terms of Use** for details.
