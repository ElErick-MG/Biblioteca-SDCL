package ec.edu.bibliosec.server.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PasswordHasher {

    private val random = SecureRandom()

    fun hash(password: String): String {

        val salt = ByteArray(16).also {
            random.nextBytes(it)
        }

        val hash = pbkdf2(password, salt, ITERACIONES)

        return "$ITERACIONES:${b64(salt)}:${b64(hash)}"
    }

    fun verify(password: String, stored: String): Boolean {

        return try {

            val partes = stored.split(":")

            if (partes.size != 3) return false

            val iteraciones =
                partes[0].toIntOrNull() ?: return false

            if (iteraciones !in 120_000..1_000_000) {
                return false
            }

            val salt = Base64.getDecoder().decode(partes[1])
            val esperado = Base64.getDecoder().decode(partes[2])

            if (salt.size != 16 || esperado.size != 32) {
                return false
            }

            val calculado = pbkdf2(
                password,
                salt,
                iteraciones
            )

            MessageDigest.isEqual(calculado, esperado)

        } catch (e: IllegalArgumentException) {
            false
        }
    }

    private fun pbkdf2(
        password: String,
        salt: ByteArray,
        iteraciones: Int
    ): ByteArray {

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            iteraciones,
            256
        )

        return try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun b64(bytes: ByteArray): String =
        Base64.getEncoder().encodeToString(bytes)

    private companion object {
        const val ITERACIONES = 600_000
    }
}