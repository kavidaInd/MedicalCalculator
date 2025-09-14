########################################
# General
########################################
-dontnote
-dontwarn sun.misc.**
-dontwarn java.lang.invoke.*
-keep class kotlin.Metadata { *; }

# Retain annotations (needed for Hilt, Room, Moshi, Retrofit)
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

########################################
# AndroidX / Compose
########################################
-keep class androidx.compose.** { *; }
-keep class androidx.activity.** { *; }
-keep class androidx.navigation.** { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-dontwarn androidx.compose.**

########################################
# Hilt / Dagger
########################################
-keep class dagger.hilt.** { *; }
-keep class * implements dagger.hilt.internal.GeneratedComponent { *; }
-keep class * extends dagger.hilt.EntryPoint { *; }
-keep class * extends dagger.hilt.InstallIn { *; }
-keep class * extends dagger.hilt.components.SingletonComponent { *; }
-keep class * extends androidx.hilt.work.HiltWorker { *; }
-dontwarn dagger.hilt.internal.**

########################################
# Room
########################################
-keep class androidx.room.** { *; }
-keep @androidx.room.Dao public interface * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-dontwarn androidx.room.paging.**

########################################
# Retrofit / Moshi
########################################
-keepattributes Signature
-keep class retrofit2.** { *; }
-dontwarn retrofit2.Platform
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.* <fields>;
}

########################################
# Firebase
########################################
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

########################################
# Google Play Billing
########################################
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

########################################
# Google Play Services Auth
########################################
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

########################################
# WorkManager
########################################
-keep class androidx.work.** { *; }
-dontwarn androidx.work.impl.**

########################################
# Timber (strip debug)
########################################
-assumenosideeffects class timber.log.Timber {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}
