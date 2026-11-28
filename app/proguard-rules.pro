# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}

# Retain Firestore entity models
-keepclassmembers class com.cse226.hostelfix.data.model.** { *; }

# Coil image loader rules
-dontwarn okio.**
