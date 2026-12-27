# Kotlinx Serialization keeps generated serializers reachable via the companion
# object. These rules make that explicit for release builds using R8 full mode.
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class com.supplerhino.whichwatch.data.**$$serializer { *; }
-keepclassmembers class com.supplerhino.whichwatch.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.supplerhino.whichwatch.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
