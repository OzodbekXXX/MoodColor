# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/studio/build/shrink-code

# Keep Gemini classes
-keep class com.google.ai.client.generativeai.** { *; }

# Keep Firebase classes
-keep class com.google.firebase.** { *; }
