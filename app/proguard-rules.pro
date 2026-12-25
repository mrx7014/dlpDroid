# Keep youtubedl-android, FFmpeg, Aria2c, and Jackson mappers
-keep class com.yausername.** { *; }
-dontwarn com.yausername.**
-dontwarn com.fasterxml.jackson.**
-dontwarn org.apache.commons.**

# Keep kotlinx.serialization models and generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.dlpdroid.app.**$$serializer { *; }
-keepclassmembers class com.dlpdroid.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.dlpdroid.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room entities and WorkManager workers
-keep class * extends androidx.work.CoroutineWorker { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
