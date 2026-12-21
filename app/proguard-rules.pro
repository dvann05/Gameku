# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# --- Gameku: keep app models for Firestore reflection (toObjects) & enums ---
# Matikan obfuscation (rename a.b.c) agar mengurangi false-positive Play Protect
# pada APK sideload, sambil tetap mempertahankan shrinking ukuran APK.
-dontobfuscate

-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod
-keep class com.example.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-dontwarn org.jetbrains.annotations.**
