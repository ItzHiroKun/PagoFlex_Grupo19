package com.example.apppagoflex_grupo36.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.apppagoflex_grupo36.data.local.dao.PagoFlexDao
import com.example.apppagoflex_grupo36.data.local.entity.RolEntity
import com.example.apppagoflex_grupo36.data.local.entity.UsuarioEntity
import com.example.apppagoflex_grupo36.utils.Roles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminUiState(
    val usuarios: List<UsuarioEntity> = emptyList(),
    val roles: List<RolEntity> = emptyList(),
    val mensaje: String? = null
)

/** Lógica del rol Administrador: gestión de usuarios y asignación de roles. */
class AdminViewModel(private val dao: PagoFlexDao) : ViewModel() {

    private val _mensaje = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AdminUiState> = combine(
        dao.getAllUsuarios(),
        dao.getAllRoles(),
        _mensaje
    ) { usuarios, roles, mensaje ->
        AdminUiState(usuarios = usuarios, roles = roles, mensaje = mensaje)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AdminUiState()
    )

    fun cambiarRol(usuario: UsuarioEntity, nuevoIdRol: Int, idAdminActual: Long?) {
        viewModelScope.launch {
            if (usuario.idUsuario == idAdminActual) {
                _mensaje.value = "No puedes cambiar tu propio rol"
                return@launch
            }
            if (usuario.idRol == nuevoIdRol) return@launch

            // Un Ejecutivo debe pertenecer a una empresa cliente.
            val idEmpresa = if (nuevoIdRol == Roles.EJECUTIVO) {
                usuario.idEmpresa ?: dao.getAllEmpresasList().firstOrNull()?.idEmpresa
            } else null

            dao.updateUsuario(usuario.copy(idRol = nuevoIdRol, idEmpresa = idEmpresa))
            _mensaje.value = "Rol de ${usuario.nombreUsuario} actualizado"
        }
    }

    fun eliminarUsuario(usuario: UsuarioEntity, idAdminActual: Long?) {
        viewModelScope.launch {
            if (usuario.idUsuario == idAdminActual) {
                _mensaje.value = "No puedes eliminar tu propia cuenta"
                return@launch
            }
            if (usuario.idRol == Roles.ADMINISTRADOR) {
                val admins = dao.getAllUsuariosList().count { it.idRol == Roles.ADMINISTRADOR }
                if (admins <= 1) {
                    _mensaje.value = "Debe existir al menos un administrador"
                    return@launch
                }
            }
            try {
                dao.deleteUsuario(usuario)
                _mensaje.value = "Usuario ${usuario.nombreUsuario} eliminado"
            } catch (e: Exception) {
                _mensaje.value = "No se pudo eliminar el usuario"
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}

class AdminViewModelFactory(private val dao: PagoFlexDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            return AdminViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
