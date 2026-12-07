package com.example.apppagoflex_grupo36.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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

@Composable
fun LoginScreen(
    sessionViewModel: SessionViewModel,
    onLoginExitoso: (Screen) -> Unit,
    onRegistrar: () -> Unit,
    onRecuperar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var identificador by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var intentoEnvio by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var errorLogin by remember { mutableStateOf<String?>(null) }

    val errorIdentificador =
        if (intentoEnvio || identificador.isNotEmpty()) AuthValidator.validarIdentificador(identificador) else null
    val errorPassword =
        if (intentoEnvio && password.isEmpty()) "Ingresa tu contraseña" else null

    val enviar: () -> Unit = {
        intentoEnvio = true
        errorLogin = null
        if (!cargando && AuthValidator.validarIdentificador(identificador) == null && password.isNotEmpty()) {
            scope.launch {
                cargando = true
                when (val resultado = sessionViewModel.login(identificador, password)) {
                    is AuthResultado.Exito -> {
                        val idRol = sessionViewModel.sessionState.value.usuarioActual?.idRol
                        if (idRol != null) onLoginExitoso(homeParaRol(idRol))
                    }
                    is AuthResultado.Error -> errorLogin = resultado.mensaje
                }
                cargando = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = Icons.Rounded.AccountBalanceWallet,
            contentDescription = "Logo PagoFlex",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )
        Text(
            text = "PagoFlex",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Inicia sesión para continuar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        CampoFormulario(
            value = identificador,
            onValueChange = { identificador = it; errorLogin = null },
            label = "RUT o correo",
            icono = Icons.Rounded.Person,
            error = errorIdentificador,
            keyboardType = KeyboardType.Email
        )
        CampoFormulario(
            value = password,
            onValueChange = { password = it; errorLogin = null },
            label = "Contraseña",
            icono = Icons.Rounded.Lock,
            error = errorPassword,
            esPassword = true,
            imeAction = ImeAction.Done,
            onDone = enviar
        )

        MensajeErrorAnimado(mensaje = errorLogin)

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
                Text("Iniciar sesión")
            }
        }

        TextButton(onClick = onRecuperar) { Text("¿Olvidaste tu contraseña?") }
        TextButton(onClick = onRegistrar) { Text("¿No tienes cuenta? Regístrate") }
    }
}
