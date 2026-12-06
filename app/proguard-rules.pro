# ProGuard / R8 rules for Bank Soalan
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Lindungi model data daripada dipotong oleh R8
-keep class com.muz.banksoalan.model.** { *; }
-keep class com.muz.banksoalan.data.** { *; }

# Pastikan Kotlin metadata selamat jika perlu
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}
