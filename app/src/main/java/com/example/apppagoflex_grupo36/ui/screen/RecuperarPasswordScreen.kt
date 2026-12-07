package com.example.apppagoflex_grupo36.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun RecuperarPasswordScreen(
    sessionViewModel: SessionViewModel,
    onVolver: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var rut by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }
    var intentoEnvio by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var exito by remember { mutableStateOf(false) }
    var errorGeneral by remember { mutableStateOf<String?>(null) }

    fun visible(valor: String, error: String?) = if (intentoEnvio || valor.isNotEmpty()) error else null

    val enviar: () -> Unit = {
        intentoEnvio = true
        errorGeneral = null
        val hayError = (AuthValidator.validarRut(rut)
            ?: AuthValidator.validarCorreo(correo)
            ?: AuthValidator.validarPassword(nueva)
            ?: AuthValidator.validarConfirmacion(nueva, confirmacion)) != null
        if (!cargando && !hayError) {
            scope.launch {
                cargando = true
                when (val r = sessionViewModel.recuperarPassword(rut, correo, nueva, confirmacion)) {
                    is AuthResultado.Exito -> exito = true
                    is AuthResultado.Error -> errorGeneral = r.mensaje
                }
                cargando = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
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
            if (exito) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "¡Contraseña actualizada!",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Ya puedes iniciar sesión con tu nueva contraseña.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                            Text("Volver a iniciar sesión")
                        }
                    }
                }
            } else {
                Text(
                    text = "Ingresa el RUT y el correo de tu cuenta para definir una nueva contraseña.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CampoFormulario(
                    value = rut, onValueChange = { rut = it },
                    label = "RUT", icono = Icons.Rounded.Badge,
                    error = visible(rut, AuthValidator.validarRut(rut))
                )
                CampoFormulario(
                    value = correo, onValueChange = { correo = it },
                    label = "Correo registrado", icono = Icons.Rounded.Email,
                    error = visible(correo, AuthValidator.validarCorreo(correo)),
                    keyboardType = KeyboardType.Email
                )
                CampoFormulario(
                    value = nueva, onValueChange = { nueva = it },
                    label = "Nueva contraseña", icono = Icons.Rounded.Lock,
                    error = visible(nueva, AuthValidator.validarPassword(nueva)),
                    esPassword = true
                )
                CampoFormulario(
                    value = confirmacion, onValueChange = { confirmacion = it },
                    label = "Confirmar nueva contraseña", icono = Icons.Rounded.Lock,
                    error = visible(confirmacion, AuthValidator.validarConfirmacion(nueva, confirmacion)),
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
                        Text("Actualizar contraseña")
                    }
                }
            }
        }
    }
}
