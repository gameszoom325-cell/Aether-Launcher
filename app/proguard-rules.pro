# Aether Launcher R8 / ProGuard Rules
# R8 full mode is enabled in gradle.properties.

# Keep kotlinx.serialization serializers used for type-safe navigation & backup JSON
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class app.aether.**$$serializer { *; }
-keepclassmembers class app.aether.** {
    *** Companion;
}
-keepclasseswithmembers class app.aether.** {
    kotlinx.serialization.KSerializer serializer(...);
}
