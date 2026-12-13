# Keep Hisora Firestore data models (constructors & fields used via Firestore reflection)
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class com.example.data.model.** { *; }
-keepclassmembers class com.example.data.model.** { *; }

# Keep Firebase / Firestore annotated classes
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}
-keep @androidx.annotation.Keep class * { *; }
