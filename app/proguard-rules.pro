# General Android rules
-keep public class * extends android.app.Application
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.app.Service
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}
-dontwarn android.arch.**
-dontwarn androidx.**

# Keep attributes for Parcelable classes
-keepattributes InnerClasses
-keepattributes Signature
-keepattributes *Annotation*
-keepclasseswithmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Timber (logging library)
-assumenosideeffects class timber.log.Timber {
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
    public static *** wtf(...);
}

# Retrofit and Moshi
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.squareup.moshi.** { *; }
-dontwarn okhttp3.**

# Room Database
-keep class androidx.room.** { *; }
-keep @androidx.room.* class * { *; }
-keepattributes *Annotation*

# Firebase (Auth, Firestore, Crashlytics, Analytics, Performance)
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keepattributes *Annotation*
-keep public class * extends com.google.firebase.components.ComponentRegistrar { *; }

# Compose
-keep class androidx.compose.** { *; }
-keepclassmembers class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Paging
-keep class androidx.paging.** { *; }

# Hilt (Dependency Injection)
-keep class dagger.hilt.** { *; }
-keep class androidx.hilt.** { *; }
-keep class dagger.internal.** { *; }
-dontwarn javax.annotation.**

# Lottie (Animation)
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# Gson
-keep class com.google.gson.** { *; }
-keepattributes *Annotation*

# Coil (Image Loading)
-keep class coil.** { *; }
-dontwarn coil.**

# OkHttp (Networking)
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**

# WorkManager
-keep class androidx.work.** { *; }

# Exclude test dependencies from release builds
-dontwarn androidx.test.**
-dontwarn junit.framework.**

# Accompanist (Navigation Animation)
-keep class com.google.accompanist.** { *; }

# Prevent warnings for generated code
-dontwarn androidx.lifecycle.GeneratedAdapter
-dontwarn kotlinx.coroutines.**

# Preserve your app's main package
-keep class com.vikasbhardwaj.medicalcalculator.** { *; }

# Optimize settings
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*
-dontpreverify
-ignorewarnings
-verbose