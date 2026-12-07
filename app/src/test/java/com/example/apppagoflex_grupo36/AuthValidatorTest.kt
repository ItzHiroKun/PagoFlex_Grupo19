package com.example.apppagoflex_grupo36

import com.example.apppagoflex_grupo36.utils.AuthValidator
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun validarNombre_casos() {
        assertNotNull(AuthValidator.validarNombre(""))
        assertNotNull(AuthValidator.validarNombre("Al"))
        assertNotNull(AuthValidator.validarNombre("Juan123"))
        assertNull(AuthValidator.validarNombre("María José"))
    }

    @Test
    fun validarRut_casos() {
        assertNotNull(AuthValidator.validarRut(""))
        assertNotNull(AuthValidator.validarRut("12.345.678-9"))
        assertNull(AuthValidator.validarRut("12.345.678-5"))
    }

    @Test
    fun validarCorreo_casos() {
        assertNotNull(AuthValidator.validarCorreo(""))
        assertNotNull(AuthValidator.validarCorreo("sin-arroba"))
        assertNotNull(AuthValidator.validarCorreo("a@b"))
        assertNull(AuthValidator.validarCorreo("juan.perez@email.com"))
    }

    @Test
    fun validarIdentificador_aceptaCorreoORut() {
        assertNotNull(AuthValidator.validarIdentificador(""))
        assertNull(AuthValidator.validarIdentificador("12.345.678-5"))
        assertNull(AuthValidator.validarIdentificador("admin@pagoflex.cl"))
        assertNotNull(AuthValidator.validarIdentificador("admin@"))
        assertNotNull(AuthValidator.validarIdentificador("123"))
    }

    @Test
    fun validarPassword_casos() {
        assertNotNull(AuthValidator.validarPassword(""))
        assertNotNull(AuthValidator.validarPassword("Ab1"))
        assertNotNull(AuthValidator.validarPassword("12345678"))
        assertNotNull(AuthValidator.validarPassword("abcdefgh"))
        assertNull(AuthValidator.validarPassword("Clave1234"))
    }

    @Test
    fun validarConfirmacion_casos() {
        assertNotNull(AuthValidator.validarConfirmacion("Clave1234", ""))
        assertNotNull(AuthValidator.validarConfirmacion("Clave1234", "Clave12345"))
        assertNull(AuthValidator.validarConfirmacion("Clave1234", "Clave1234"))
    }

    @Test
    fun validarRegistro_devuelveElPrimerErrorOnull() {
        assertNotNull(AuthValidator.validarRegistro("", "12.345.678-5", "a@b.cl", "Clave1234", "Clave1234"))
        assertNull(AuthValidator.validarRegistro("Pedro Soto", "12.345.678-5", "pedro@mail.cl", "Clave1234", "Clave1234"))
    }
}
