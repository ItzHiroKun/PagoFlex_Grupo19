package com.example.apppagoflex_grupo36.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.apppagoflex_grupo36.data.local.DatabaseSeeder
import com.example.apppagoflex_grupo36.data.local.dao.PagoFlexDao
import com.example.apppagoflex_grupo36.data.local.entity.EmpresaClienteEntity
import com.example.apppagoflex_grupo36.data.local.entity.RolEntity
import com.example.apppagoflex_grupo36.data.local.entity.UsuarioEntity
import com.example.apppagoflex_grupo36.utils.AuthValidator
import com.example.apppagoflex_grupo36.utils.PasswordUtils
import com.example.apppagoflex_grupo36.utils.RUTUtils
import com.example.apppagoflex_grupo36.utils.Roles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Resultado de una operación de autenticación o de perfil. */
sealed interface AuthResultado {
    data object Exito : AuthResultado
    data class Error(val mensaje: String) : AuthResultado
}

data class SessionState(
    val usuarioActual: UsuarioEntity? = null,
    val rolActual: RolEntity? = null,
    val empresaActual: EmpresaClienteEntity? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val isLoggedIn: Boolean
        get() = usuarioActual != null && rolActual != null
}

class SessionViewModel(
    private val dao: PagoFlexDao
) : ViewModel() {

    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    val usuarios: StateFlow<List<UsuarioEntity>> = dao.getAllUsuarios()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DatabaseSeeder.usuariosInitial
        )

    val roles: StateFlow<List<RolEntity>> = dao.getAllRoles()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DatabaseSeeder.rolesInitial
        )

    val empresas: StateFlow<List<EmpresaClienteEntity>> = dao.getAllEmpresas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DatabaseSeeder.empresasInitial
        )

    /** Abre sesión sin pedir credenciales. Solo para uso interno y pruebas: la UI usa [login]. */
    internal fun selectUser(usuario: UsuarioEntity) {
        viewModelScope.launch { abrirSesion(usuario) }
    }

    private suspend fun abrirSesion(usuario: UsuarioEntity) {
        _sessionState.value = _sessionState.value.copy(isLoading = true, error = null)

        val rol = dao.getRolById(usuario.idRol)
            ?: DatabaseSeeder.rolesInitial.find { it.idRol == usuario.idRol }

        val empresa = usuario.idEmpresa?.let { id ->
            dao.getEmpresaById(id)
                ?: DatabaseSeeder.empresasInitial.find { it.idEmpresa == id }
        }

        _sessionState.value = SessionState(
            usuarioActual = usuario,
            rolActual = rol,
            empresaActual = empresa,
            isLoading = false,
            error = null
        )
    }

    // ---------------------------------------------------------------- Login

    suspend fun login(identificador: String, password: String): AuthResultado {
        val id = identificador.trim()
        AuthValidator.validarIdentificador(id)?.let { return AuthResultado.Error(it) }
        if (password.isEmpty()) return AuthResultado.Error("Ingresa tu contraseña")

        _sessionState.value = _sessionState.value.copy(isLoading = true, error = null)

        val usuario = buscarPorIdentificador(id)
        if (usuario == null || !PasswordUtils.verificar(password, usuario.salt, usuario.passwordHash)) {
            _sessionState.value = _sessionState.value.copy(isLoading = false)
            // Mismo mensaje para "no existe" y "clave incorrecta": no revela qué cuentas existen.
            return AuthResultado.Error("Usuario o contraseña incorrectos")
        }

        abrirSesion(usuario)
        return AuthResultado.Exito
    }

    private suspend fun buscarPorIdentificador(id: String): UsuarioEntity? =
        if (id.contains("@")) dao.getUsuarioByCorreo(id)
        else dao.getUsuarioByRut(RUTUtils.formatRut(id))

    // ------------------------------------------------------------- Registro

    /** El auto-registro siempre crea un Usuario Final; los roles con privilegios los asigna un Administrador. */
    suspend fun registrarUsuario(
        nombre: String,
        rut: String,
        correo: String,
        password: String,
        confirmacion: String
    ): AuthResultado {
        AuthValidator.validarRegistro(nombre, rut, correo, password, confirmacion)
            ?.let { return AuthResultado.Error(it) }

        val rutFormateado = RUTUtils.formatRut(rut)
        val correoNormalizado = correo.trim().lowercase()

        if (dao.getUsuarioByRut(rutFormateado) != null) {
            return AuthResultado.Error("Ya existe una cuenta registrada con ese RUT")
        }
        if (dao.getUsuarioByCorreo(correoNormalizado) != null) {
            return AuthResultado.Error("Ya existe una cuenta registrada con ese correo")
        }

        val salt = PasswordUtils.generarSalt()
        dao.insertUsuario(
            UsuarioEntity(
                rutUsuario = rutFormateado,
                nombreUsuario = nombre.trim(),
                idRol = Roles.USUARIO_FINAL,
                idEmpresa = null,
                correo = correoNormalizado,
                passwordHash = PasswordUtils.hashear(password, salt),
                salt = salt
            )
        )
        return AuthResultado.Exito
    }

    // ----------------------------------------------------------- Recuperar

    /**
     * Recuperación offline (sin servidor de correo): se exige que RUT y correo
     * coincidan con la misma cuenta antes de permitir definir una nueva contraseña.
     */
    suspend fun recuperarPassword(
        rut: String,
        correo: String,
        nuevaPassword: String,
        confirmacion: String
    ): AuthResultado {
        (AuthValidator.validarRut(rut)
            ?: AuthValidator.validarCorreo(correo)
            ?: AuthValidator.validarPassword(nuevaPassword)
            ?: AuthValidator.validarConfirmacion(nuevaPassword, confirmacion))
            ?.let { return AuthResultado.Error(it) }

        val usuario = dao.getUsuarioByRut(RUTUtils.formatRut(rut))
        if (usuario == null || !usuario.correo.equals(correo.trim(), ignoreCase = true)) {
            return AuthResultado.Error("Los datos no coinciden con ninguna cuenta registrada")
        }

        dao.updateUsuario(conNuevaPassword(usuario, nuevaPassword))
        return AuthResultado.Exito
    }

    // -------------------------------------------------------------- Perfil

    suspend fun actualizarPerfil(nombre: String, correo: String): AuthResultado {
        val actual = _sessionState.value.usuarioActual
            ?: return AuthResultado.Error("No hay una sesión activa")

        (AuthValidator.validarNombre(nombre) ?: AuthValidator.validarCorreo(correo))
            ?.let { return AuthResultado.Error(it) }

        val correoNormalizado = correo.trim().lowercase()
        val otro = dao.getUsuarioByCorreo(correoNormalizado)
        if (otro != null && otro.idUsuario != actual.idUsuario) {
            return AuthResultado.Error("Ese correo ya está en uso por otra cuenta")
        }

        val actualizado = actual.copy(nombreUsuario = nombre.trim(), correo = correoNormalizado)
        dao.updateUsuario(actualizado)
        _sessionState.value = _sessionState.value.copy(usuarioActual = actualizado)
        return AuthResultado.Exito
    }

    suspend fun cambiarPassword(
        passwordActual: String,
        nuevaPassword: String,
        confirmacion: String
    ): AuthResultado {
        val actual = _sessionState.value.usuarioActual
            ?: return AuthResultado.Error("No hay una sesión activa")

        if (!PasswordUtils.verificar(passwordActual, actual.salt, actual.passwordHash)) {
            return AuthResultado.Error("La contraseña actual es incorrecta")
        }
        (AuthValidator.validarPassword(nuevaPassword)
            ?: AuthValidator.validarConfirmacion(nuevaPassword, confirmacion))
            ?.let { return AuthResultado.Error(it) }

        val actualizado = conNuevaPassword(actual, nuevaPassword)
        dao.updateUsuario(actualizado)
        _sessionState.value = _sessionState.value.copy(usuarioActual = actualizado)
        return AuthResultado.Exito
    }

    private fun conNuevaPassword(usuario: UsuarioEntity, password: String): UsuarioEntity {
        val salt = PasswordUtils.generarSalt()
        return usuario.copy(passwordHash = PasswordUtils.hashear(password, salt), salt = salt)
    }

    fun logout() {
        _sessionState.value = SessionState()
    }

    fun clearError() {
        _sessionState.value = _sessionState.value.copy(error = null)
    }
}

class SessionViewModelFactory(private val dao: PagoFlexDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SessionViewModel::class.java)) {
            return SessionViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
