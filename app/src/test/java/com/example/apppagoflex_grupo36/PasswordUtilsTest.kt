package com.example.apppagoflex_grupo36

import com.example.apppagoflex_grupo36.utils.PasswordUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordUtilsTest {

    @Test
    fun hashear_mismaSalYClave_generaMismoHash() {
        assertEquals(
            PasswordUtils.hashear("Clave1234", "sal"),
            PasswordUtils.hashear("Clave1234", "sal")
        )
    }

    @Test
    fun hashear_distintaSal_generaDistintoHash() {
        assertNotEquals(
            PasswordUtils.hashear("Clave1234", "sal-a"),
            PasswordUtils.hashear("Clave1234", "sal-b")
        )
    }

    @Test
    fun hashear_noGuardaLaClaveEnTextoPlano() {
        val hash = PasswordUtils.hashear("Clave1234", "sal")
        assertFalse(hash.contains("Clave1234"))
        assertEquals(64, hash.length) // SHA-256 en hexadecimal
    }

    @Test
    fun verificar_claveCorrecta_true() {
        val hash = PasswordUtils.hashear("Clave1234", "sal")
        assertTrue(PasswordUtils.verificar("Clave1234", "sal", hash))
    }

    @Test
    fun verificar_claveIncorrecta_false() {
        val hash = PasswordUtils.hashear("Clave1234", "sal")
        assertFalse(PasswordUtils.verificar("clave1234", "sal", hash))
    }

    @Test
    fun verificar_hashOSalVacios_false() {
        assertFalse(PasswordUtils.verificar("Clave1234", "", "abc"))
        assertFalse(PasswordUtils.verificar("Clave1234", "sal", ""))
    }

    @Test
    fun generarSalt_generaValoresDistintosYNoVacios() {
        val a = PasswordUtils.generarSalt()
        val b = PasswordUtils.generarSalt()
        assertTrue(a.isNotBlank())
        assertNotEquals(a, b)
    }
}
