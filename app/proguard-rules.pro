# Keep AndroidManifest components and JSON serialization classes intact if needed.
-keepattributes *Annotation*

# OkHttp (updater): optional TLS providers it probes for at runtime
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
