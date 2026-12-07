package com.example.apppagoflex_grupo36.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.apppagoflex_grupo36.data.local.dao.PagoFlexDao
import com.example.apppagoflex_grupo36.ui.screen.EditarPerfilScreen
import com.example.apppagoflex_grupo36.ui.screen.HomeAdminScreen
import com.example.apppagoflex_grupo36.ui.screen.HomeAgenteScreen
import com.example.apppagoflex_grupo36.ui.screen.HomeEjecutivoScreen
import com.example.apppagoflex_grupo36.ui.screen.HomeUsuarioScreen
import com.example.apppagoflex_grupo36.ui.screen.LoginScreen
import com.example.apppagoflex_grupo36.ui.screen.PerfilScreen
import com.example.apppagoflex_grupo36.ui.screen.RecuperarPasswordScreen
import com.example.apppagoflex_grupo36.ui.screen.RegistroScreen
import com.example.apppagoflex_grupo36.viewmodel.SessionViewModel
import com.example.apppagoflex_grupo36.viewmodel.SessionViewModelFactory

@Composable
fun AppNavigation(
    dao: PagoFlexDao,
    sessionViewModel: SessionViewModel = viewModel(factory = SessionViewModelFactory(dao))
) {
    val backStack = rememberNavBackStack(Screen.Login)

    val volver: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }
    // Tras autenticarse se reemplaza toda la pila: "atrás" no devuelve al login.
    val irAInicio: (Screen) -> Unit = { destino ->
        backStack.clear()
        backStack.add(destino)
    }
    val cerrarSesion: () -> Unit = {
        sessionViewModel.logout()
        backStack.clear()
        backStack.add(Screen.Login)
    }

    NavDisplay(
        backStack = backStack,
        onBack = volver
    ) { key ->
        when (key) {
            is Screen.Login -> NavEntry(key) {
                LoginScreen(
                    sessionViewModel = sessionViewModel,
                    onLoginExitoso = irAInicio,
                    onRegistrar = { backStack.add(Screen.Registro) },
                    onRecuperar = { backStack.add(Screen.RecuperarPassword) }
                )
            }
            is Screen.Registro -> NavEntry(key) {
                RegistroScreen(
                    sessionViewModel = sessionViewModel,
                    onRegistroExitoso = irAInicio,
                    onVolver = volver
                )
            }
            is Screen.RecuperarPassword -> NavEntry(key) {
                RecuperarPasswordScreen(
                    sessionViewModel = sessionViewModel,
                    onVolver = volver
                )
            }
            is Screen.HomeUsuario -> NavEntry(key) {
                HomeUsuarioScreen(
                    dao = dao,
                    sessionViewModel = sessionViewModel,
                    onLogout = cerrarSesion,
                    onNavigateToPerfil = { backStack.add(Screen.Perfil) }
                )
            }
            is Screen.HomeAgente -> NavEntry(key) {
                HomeAgenteScreen(
                    dao = dao,
                    sessionViewModel = sessionViewModel,
                    onLogout = cerrarSesion
                )
            }
            is Screen.HomeEjecutivo -> NavEntry(key) {
                HomeEjecutivoScreen(
                    dao = dao,
                    sessionViewModel = sessionViewModel,
                    onLogout = cerrarSesion
                )
            }
            is Screen.HomeAdmin -> NavEntry(key) {
                HomeAdminScreen(
                    dao = dao,
                    sessionViewModel = sessionViewModel,
                    onLogout = cerrarSesion,
                    onNavigateToPerfil = { backStack.add(Screen.Perfil) }
                )
            }
            is Screen.Perfil -> NavEntry(key) {
                PerfilScreen(
                    sessionViewModel = sessionViewModel,
                    onVolver = volver,
                    onEditarDatos = { backStack.add(Screen.EditarPerfil) }
                )
            }
            is Screen.EditarPerfil -> NavEntry(key) {
                EditarPerfilScreen(
                    sessionViewModel = sessionViewModel,
                    onVolver = volver
                )
            }
            else -> error("Unknown screen key: $key")
        }
    }
}
