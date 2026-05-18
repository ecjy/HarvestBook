# Keep source-line info for crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ============ Room ============
-keep class androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-keep class androidx.sqlite.** { *; }

# Booklog entities + DAOs (defensive — Room generates code referring to these)
-keep class com.example.harvestbook.core.database.entity.** { *; }
-keep class com.example.harvestbook.core.database.dao.** { *; }

# ============ Coroutines ============
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ============ Compose ============
# Compose retains its own descriptors via @Composable annotations; the compiler
# plugin keeps what's needed. No extra rules required in most cases.

# ============ WorkManager ============
-keep class androidx.work.impl.** { *; }
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Our worker classes (used by reflection-style WorkerFactory lookup)
-keep class com.example.harvestbook.core.tracking.worker.** { *; }
-keep class com.example.harvestbook.sync.** { *; }

# ============ Coil ============
-dontwarn coil.**
-keep class coil.** { *; }
-keep interface coil.** { *; }

# ============ DataStore ============
-keep class androidx.datastore.*.* { *; }

# ============ JSON parsing (org.json — used by Google/OpenLibrary clients) ============
# org.json is part of Android, no rules needed.

# ============ Reflection-touched data classes (book search results, etc.) ============
-keep class com.example.harvestbook.core.domain.search.BookSearchResult { *; }
