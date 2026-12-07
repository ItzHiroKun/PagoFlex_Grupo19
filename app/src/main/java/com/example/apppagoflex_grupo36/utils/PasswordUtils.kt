package com.example.apppagoflex_grupo36.utils

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Hash de contraseñas con sal aleatoria por usuario (SHA-256 iterado).
 * Nunca se almacena la contraseña en texto plano.
 */
object PasswordUtils {

    private const val ITERACIONES = 10_000

    fun generarSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashear(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val saltBytes = salt.toByteArray(Charsets.UTF_8)
        var actual = password.toByteArray(Charsets.UTF_8)
        repeat(ITERACIONES) {
            digest.update(saltBytes)
            actual = digest.digest(actual)
        }
        return actual.toHex()
    }

    fun verificar(password: String, salt: String, hashEsperado: String): Boolean {
        if (salt.isBlank() || hashEsperado.isBlank()) return false
        val calculado = hashear(password, salt).toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(calculado, hashEsperado.toByteArray(Charsets.UTF_8))
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
