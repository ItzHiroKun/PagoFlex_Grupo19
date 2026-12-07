package com.example.apppagoflex_grupo36.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.apppagoflex_grupo36.navigation.Screen
import com.example.apppagoflex_grupo36.navigation.homeParaRol
import com.example.apppagoflex_grupo36.ui.components.CampoFormulario
import com.example.apppagoflex_grupo36.ui.components.MensajeErrorAnimado
import com.example.apppagoflex_grupo36.utils.AuthValidator
import com.example.apppagoflex_grupo36.viewmodel.AuthResultado
import com.example.apppagoflex_grupo36.viewmodel.SessionViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    sessionViewModel: SessionViewModel,
    onRegistroExitoso: (Screen) -> Unit,
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var intentoEnvio by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var errorGeneral by remember { mutableStateOf<String?>(null) }

    // El error se muestra una vez que el campo se usó o se intentó enviar.
    fun visible(valor: String, error: String?) = if (intentoEnvio || valor.isNotEmpty()) error else null

    val enviar: () -> Unit = {
        intentoEnvio = true
        errorGeneral = null
        val hayError = AuthValidator.validarRegistro(nombre, rut, correo, password, confirmacion) != null
        if (!cargando && !hayError) {
            scope.launch {
                cargando = true
                when (val r = sessionViewModel.registrarUsuario(nombre, rut, correo, password, confirmacion)) {
                    is AuthResultado.Exito -> {
                        // Cuenta creada: se inicia sesión automáticamente.
                        when (val login = sessionViewModel.login(correo, password)) {
                            is AuthResultado.Exito -> {
                                val idRol = sessionViewModel.sessionState.value.usuarioActual?.idRol
                                if (idRol != null) onRegistroExitoso(homeParaRol(idRol))
                            }
                            is AuthResultado.Error -> errorGeneral = login.mensaje
                        }
                    }
                    is AuthResultado.Error -> errorGeneral = r.mensaje
                }
                cargando = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Las cuentas nuevas se crean como Usuario Final.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CampoFormulario(
                value = nombre, onValueChange = { nombre = it },
                label = "Nombre completo", icono = Icons.Rounded.Person,
                error = visible(nombre, AuthValidator.validarNombre(nombre))
            )
            CampoFormulario(
                value = rut, onValueChange = { rut = it },
                label = "RUT (ej: 12.345.678-5)", icono = Icons.Rounded.Badge,
                error = visible(rut, AuthValidator.validarRut(rut))
            )
            CampoFormulario(
                value = correo, onValueChange = { correo = it },
                label = "Correo electrónico", icono = Icons.Rounded.Email,
                error = visible(correo, AuthValidator.validarCorreo(correo)),
                keyboardType = KeyboardType.Email
            )
            CampoFormulario(
                value = password, onValueChange = { password = it },
                label = "Contraseña", icono = Icons.Rounded.Lock,
                error = visible(password, AuthValidator.validarPassword(password)),
                esPassword = true
            )
            CampoFormulario(
                value = confirmacion, onValueChange = { confirmacion = it },
                label = "Confirmar contraseña", icono = Icons.Rounded.Lock,
                error = visible(confirmacion, AuthValidator.validarConfirmacion(password, confirmacion)),
                esPassword = true, imeAction = ImeAction.Done, onDone = enviar
            )

            MensajeErrorAnimado(mensaje = errorGeneral)

            Button(
                onClick = enviar,
                enabled = !cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Registrarme")
                }
            }
        }
    }
}
