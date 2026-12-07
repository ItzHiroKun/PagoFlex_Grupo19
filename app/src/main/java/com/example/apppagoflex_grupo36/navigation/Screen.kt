package com.example.apppagoflex_grupo36.navigation

import androidx.navigation3.runtime.NavKey
import com.example.apppagoflex_grupo36.utils.Roles
import kotlinx.serialization.Serializable

sealed interface Screen : NavKey {

    @Serializable
    data object Login : Screen

    @Serializable
    data object Registro : Screen

    @Serializable
    data object RecuperarPassword : Screen

    @Serializable
    data object HomeUsuario : Screen

    @Serializable
    data object HomeAgente : Screen

    @Serializable
    data object HomeEjecutivo : Screen

    @Serializable
    data object HomeAdmin : Screen

    @Serializable
    data object Perfil : Screen

    @Serializable
    data object EditarPerfil : Screen
}

/** Pantalla de inicio según el rol. Un rol desconocido vuelve al login (acceso denegado). */
fun homeParaRol(idRol: Int): Screen = when (idRol) {
    Roles.USUARIO_FINAL -> Screen.HomeUsuario
    Roles.AGENTE -> Screen.HomeAgente
    Roles.EJECUTIVO -> Screen.HomeEjecutivo
    Roles.ADMINISTRADOR -> Screen.HomeAdmin
    else -> Screen.Login
}
