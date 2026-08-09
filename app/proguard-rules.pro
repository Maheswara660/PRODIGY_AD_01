# Numerix ProGuard / R8 Rules

# Preserve Jetpack Compose runtime & preview annotations
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
-keep class androidx.compose.ui.tooling.** { *; }

# Preserve Architecture Components (ViewModel, StateFlow)
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }
-keepclassmembers class * extends androidx.lifecycle.ViewModel { *; }

# Kotlin Coroutines
-keepclassmembers class * extends kotlinx.coroutines.AbstractCoroutine { *; }
-dontwarn kotlinx.coroutines.**

# Retain stack trace line numbers and source file attributes for easy crash debugging
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable,InnerClasses,EnclosingMethod,Signature,Annotation,*Annotation*

# Keep Material3 components and Compose Icons
-keep class androidx.compose.material3.** { *; }
-keep class androidx.compose.material.icons.** { *; }
