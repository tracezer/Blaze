# Consumer proguard rules for :core module
-keep class kotlin.coroutines.jvm.internal.SpillingKt { *; }
-keep class com.dokar.quickjs.** { *; }
-keep class com.blaze.core.sync.supabase.** { *; }
-keepclassmembers class com.blaze.core.sync.supabase.** { *; }
-keep class com.blaze.core.gifts.** { *; }
-keepclassmembers class com.blaze.core.gifts.** { *; }
