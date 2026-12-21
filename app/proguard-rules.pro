# ProGuard / R8 rules for Dhikr (ذَكِّر) Production Release

# Keep Room Database entities, DAOs, and FTS4 tables
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep @androidx.room.Fts4 class * { *; }
-keep class com.example.data.db.** { *; }

# Keep domain models & seed data structures
-keep class com.example.domain.model.** { *; }
-keep class com.example.domain.seed.** { *; }
-keep class com.example.engine.** { *; }

# Keep Batoul Apps Adhan2 astronomical prayer time library & kotlinx.datetime
-keep class com.batoulapps.adhan2.** { *; }
-dontwarn com.batoulapps.adhan2.**
-keep class kotlinx.datetime.** { *; }
-dontwarn kotlinx.datetime.**

# Keep Jetpack Glance AppWidgets & Receivers
-keep class com.example.widget.** { *; }
-keep class androidx.glance.** { *; }
-dontwarn androidx.glance.**

# Keep Services, BroadcastReceivers, and Activities referenced in AndroidManifest
-keep class com.example.service.** { *; }
-keep class com.example.worker.** { *; }

# Keep Kotlin coroutines & serialization metadata
-keepattributes *Annotation*,InnerClasses,EnclosingMethod,Signature,SourceFile,LineNumberTable
-dontwarn kotlinx.coroutines.**
