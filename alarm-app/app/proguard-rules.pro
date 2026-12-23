# The project is public, so nothing is renamed: a crash report stays readable.
-dontobfuscate
-keepattributes SourceFile,LineNumberTable

# The barcode scanner. Its parts are looked up by name, and its fields are read
# and filled from C++, which the shrinker cannot see.
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode_bundled.** { *; }
-keep class com.google.android.libraries.barhopper.** { *; }
-keep class com.google.photos.vision.barhopper.** { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }

# The runtime for the two small networks. Its C++ side reads fields and makes
# objects of these classes by name.
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.**
