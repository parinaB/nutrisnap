# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-keep class org.tensorflow.lite.** { *; }
-keep class com.nutrisnap.data.remote.dto.** { *; }
