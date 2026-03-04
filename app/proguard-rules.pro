# ─── SpaceAmr Wall — ProGuard / R8 Rules ───

# ── General Optimization ──
-optimizationpasses 5
-repackageclasses ''
-allowaccessmodification
-dontpreverify

# ── Strip all Log calls in release ──
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
}

# ── Keep annotations ──
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses,EnclosingMethod
-keepattributes SourceFile,LineNumberTable

# ── Data models (used by Gson reflection) ──
-keep class com.spaceamr.wall.data.model.** { *; }
-keep class com.spaceamr.wall.data.local.** { *; }

# ── Security module (integrity checks rely on class names) ──
-keep class com.spaceamr.wall.security.** { *; }

# ── Firebase ──
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# ── Hilt / Dagger ──
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-dontwarn dagger.hilt.**

# ── Room ──
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# ── Gson ──
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ── Compose ──
-dontwarn androidx.compose.**

# ── Coil ──
-dontwarn coil.**

# ── Kotlin Coroutines ──
-dontwarn kotlinx.coroutines.**
-keep class kotlinx.coroutines.** { *; }

# ── Keep Parcelable ──
-keep class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# ── Keep Serializable ──
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
