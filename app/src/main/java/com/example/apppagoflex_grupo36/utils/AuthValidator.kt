package com.example.apppagoflex_grupo36.utils

/**
 * Validaciones de formularios de autenticación. Vive fuera de la UI:
 * las pantallas solo muestran el mensaje que devuelven estas funciones.
 * Cada función retorna null si el valor es válido, o el mensaje de error.
 */
object AuthValidator {

    const val MIN_PASSWORD = 8
    private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
        !nombre.trim().all { it.isLetter() || it == ' ' || it == '\'' || it == '-' } ->
            "El nombre solo puede contener letras"
        else -> null
    }

    fun validarRut(rut: String): String? = when {
        rut.isBlank() -> "El RUT es obligatorio"
        !RUTUtils.validateRut(rut) -> "RUT inválido (verifica el dígito verificador)"
        else -> null
    }

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio"
        !REGEX_CORREO.matches(correo.trim()) -> "Ingresa un correo válido (ej: nombre@dominio.cl)"
        else -> null
    }

    fun validarIdentificador(identificador: String): String? = when {
        identificador.isBlank() -> "Ingresa tu RUT o correo"
        identificador.contains("@") -> validarCorreo(identificador)
        else -> validarRut(identificador)
    }

    fun validarPassword(password: String): String? = when {
        password.isEmpty() -> "La contraseña es obligatoria"
        password.length < MIN_PASSWORD -> "Debe tener al menos $MIN_PASSWORD caracteres"
        password.none { it.isLetter() } -> "Debe incluir al menos una letra"
        password.none { it.isDigit() } -> "Debe incluir al menos un número"
        else -> null
    }

    fun validarConfirmacion(password: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Confirma tu contraseña"
        password != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun validarRegistro(
        nombre: String, rut: String, correo: String, password: String, confirmacion: String
    ): String? = validarNombre(nombre)
        ?: validarRut(rut)
        ?: validarCorreo(correo)
        ?: validarPassword(password)
        ?: validarConfirmacion(password, confirmacion)
}
