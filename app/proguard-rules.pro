# Keep line numbers for clearer crash diagnostics
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses

# Keep Firestore data models and @Keep annotated classes for R8/ProGuard safety
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.data.** {
    public <init>();
    *;
}

# Keep Credential Manager & Google Identity classes
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep generated R.string field names for FirebaseBootstrap defensive fallback
-keepclassmembers class com.example.R$string {
    public static <fields>;
}

