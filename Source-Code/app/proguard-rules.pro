# Needora ProGuard / R8 Rules
-keepattributes *Annotation*, Signature
-keepclassmembers class com.needora.app.data.model.** { *; }
-keep class com.needora.app.data.local.** { *; }
-keepclassmembers enum com.needora.app.data.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.needora.app.data.repository.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
