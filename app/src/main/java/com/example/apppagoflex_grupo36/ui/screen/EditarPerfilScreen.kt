package com.example.apppagoflex_grupo36.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.apppagoflex_grupo36.ui.components.CampoFormulario
import com.example.apppagoflex_grupo36.ui.components.MensajeErrorAnimado
import com.example.apppagoflex_grupo36.utils.AuthValidator
import com.example.apppagoflex_grupo36.viewmodel.AuthResultado
import com.example.apppagoflex_grupo36.viewmodel.SessionViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPerfilScreen(
    sessionViewModel: SessionViewModel,
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val usuario = sessionViewModel.sessionState.collectAsState().value.usuarioActual

    var nombre by remember { mutableStateOf(usuario?.nombreUsuario ?: "") }
    var correo by remember { mutableStateOf(usuario?.correo ?: "") }
    var errorDatos by remember { mutableStateOf<String?>(null) }

    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var errorPassword by remember { mutableStateOf<String?>(null) }

    val guardarDatos: () -> Unit = {
        scope.launch {
            when (val r = sessionViewModel.actualizarPerfil(nombre, correo)) {
                is AuthResultado.Exito -> {
                    errorDatos = null
                    snackbarHostState.showSnackbar("Datos actualizados")
                }
                is AuthResultado.Error -> errorDatos = r.mensaje
            }
        }
    }

    val guardarPassword: () -> Unit = {
        scope.launch {
            when (val r = sessionViewModel.cambiarPassword(actual, nueva, confirmacion)) {
                is AuthResultado.Exito -> {
                    errorPassword = null
                    actual = ""; nueva = ""; confirmacion = ""
                    snackbarHostState.showSnackbar("Contraseña actualizada")
                }
                is AuthResultado.Error -> errorPassword = r.mensaje
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Editar mi perfil") },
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
            Text("Datos personales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            CampoFormulario(
                value = nombre, onValueChange = { nombre = it; errorDatos = null },
                label = "Nombre completo", icono = Icons.Rounded.Person,
                error = AuthValidator.validarNombre(nombre)
            )
            CampoFormulario(
                value = correo, onValueChange = { correo = it; errorDatos = null },
                label = "Correo electrónico", icono = Icons.Rounded.Email,
                error = AuthValidator.validarCorreo(correo),
                keyboardType = KeyboardType.Email, imeAction = ImeAction.Done
            )
            MensajeErrorAnimado(mensaje = errorDatos)
            Button(
                onClick = guardarDatos,
                enabled = AuthValidator.validarNombre(nombre) == null && AuthValidator.validarCorreo(correo) == null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar datos") }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Text("Cambiar contraseña", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            CampoFormulario(
                value = actual, onValueChange = { actual = it; errorPassword = null },
                label = "Contraseña actual", icono = Icons.Rounded.Lock,
                error = null, esPassword = true
            )
            CampoFormulario(
                value = nueva, onValueChange = { nueva = it; errorPassword = null },
                label = "Nueva contraseña", icono = Icons.Rounded.Lock,
                error = if (nueva.isNotEmpty()) AuthValidator.validarPassword(nueva) else null,
                esPassword = true
            )
            CampoFormulario(
                value = confirmacion, onValueChange = { confirmacion = it; errorPassword = null },
                label = "Confirmar nueva contraseña", icono = Icons.Rounded.Lock,
                error = if (confirmacion.isNotEmpty()) AuthValidator.validarConfirmacion(nueva, confirmacion) else null,
                esPassword = true, imeAction = ImeAction.Done, onDone = guardarPassword
            )
            MensajeErrorAnimado(mensaje = errorPassword)
            OutlinedButton(
                onClick = guardarPassword,
                enabled = actual.isNotEmpty() && nueva.isNotEmpty() && confirmacion.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cambiar contraseña") }
        }
    }
}
