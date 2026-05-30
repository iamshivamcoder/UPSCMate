# Add @Keep for Data classes
-keep @androidx.annotation.Keep class * { *; }

# For Moshi / GSON
-keep class com.example.upscmate.data.model.** { *; }
-keepclassmembers class com.example.upscmate.data.model.** { *; }

-keep class com.example.upscmate.data.database.entity.** { *; }
-keepclassmembers class com.example.upscmate.data.database.entity.** { *; }

-keep class com.example.upscmate.data.remote.** { *; }
-keepclassmembers class com.example.upscmate.data.remote.** { *; }
