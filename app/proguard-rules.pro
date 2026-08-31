# ProGuard rules for EchoProof
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
