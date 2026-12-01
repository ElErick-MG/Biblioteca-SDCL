# Reglas de R8 para la variante segura (VULN-08).
# El objetivo es ofuscar y eliminar código muerto sin romper SQLDelight/Compose.
-dontwarn kotlinx.**
-dontwarn androidx.compose.**

# Anotaciones de compilación usadas por Tink (transitiva de security-crypto).
# No están en el APK en tiempo de ejecución: solo se ignoran sus avisos de R8.
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.CheckReturnValue
-dontwarn com.google.errorprone.annotations.Immutable
-dontwarn com.google.errorprone.annotations.RestrictedApi
-dontwarn javax.annotation.Nullable
-dontwarn javax.annotation.concurrent.GuardedBy

# SQLDelight genera implementaciones referenciadas por nombre desde el esquema.
-keep class ec.edu.bibliosec.db.** { *; }

# Conservar anotaciones y clases internas usadas por Compose y por el runtime de Kotlin.
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions

# Las excepciones se conservan para no perder trazabilidad de AccessDenegado.
-keep class ec.edu.bibliosec.security.AccessDenegadoException { *; }
