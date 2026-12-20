# Mathra Keyboard Release ProGuard / R8 Rules

# Keep readable line numbers in crash reports while obfuscating source file names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Android IME service and launcher activity entry points
-keep public class com.mathra.keyboard.KeyboardService { *; }
-keep public class com.example.MainActivity { *; }

# Keep org.json classes referenced by local DataStore persistence
-keep class org.json.** { *; }

# Suppress benign warnings from optional/platform references
-dontwarn kotlin.reflect.**
