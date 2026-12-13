package ec.edu.bibliosec.ui.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    esSeguro: Boolean,
    mensaje: String,
    onLogin: (String, String) -> Unit,
    onLoginAdmin: (String, String) -> Unit,
    cargando: Boolean = false
) {

    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var mostrarClave by remember { mutableStateOf(false) }

    if (!esSeguro) {

        LoginVulnerable(
            mensaje = mensaje,
            onLogin = onLogin,
            onLoginAdmin = onLoginAdmin
        )

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(32.dp))

        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = "BS",
                modifier = Modifier.padding(20.dp),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "BiblioSec",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Sistema de gestión bibliotecaria",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = "Variante SEGURA",
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Iniciar sesión",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Ingresa tus credenciales para continuar.",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = usuario,
                    onValueChange = {
                        if (it.length <= 100) {
                            usuario = it
                        }
                    },
                    label = { Text("Usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !cargando,
                    keyboardOptions = KeyboardOptions(
                        autoCorrectEnabled = false
                    )
                )

                OutlinedTextField(
                    value = clave,
                    onValueChange = {
                        if (it.length <= 128) {
                            clave = it
                        }
                    },
                    label = { Text("Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !cargando,
                    visualTransformation =
                        if (mostrarClave) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    trailingIcon = {
                        TextButton(
                            enabled = !cargando,
                            onClick = {
                                mostrarClave = !mostrarClave
                            }
                        ) {
                            Text(
                                if (mostrarClave) {
                                    "Ocultar"
                                } else {
                                    "Mostrar"
                                }
                            )
                        }
                    }
                )

                if (mensaje.isNotBlank()) {

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = mensaje,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = !cargando,
                    onClick = {
                        val password = clave
                        clave = ""
                        mostrarClave = false
                        onLogin(usuario.trim(), password)
                    }
                ) {
                    Text("Iniciar sesión")
                }

                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = !cargando,
                    onClick = {
                        val password = clave
                        clave = ""
                        mostrarClave = false
                        onLoginAdmin(usuario.trim(), password)
                    }
                ) {
                    Text("Acceso bibliotecario")
                }

                if (cargando) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Verificando credenciales...",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "BiblioSec · Autenticación centralizada",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Conserva el formulario original para la variante vulnerable.
 */
@Composable
private fun LoginVulnerable(
    mensaje: String,
    onLogin: (String, String) -> Unit,
    onLoginAdmin: (String, String) -> Unit
) {

    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "BiblioSec",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Variante: VULNERABLE")

        Text(
            "Demo: lector1/lector123 · biblio1/admin123",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        if (mensaje.isNotBlank()) {
            Text(
                mensaje,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { onLogin(usuario, clave) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Inicio de sesion usuario")
        }

        Button(
            onClick = { onLoginAdmin(usuario, clave) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Inicio de sesion admin")
        }
    }
}

@Preview
@Composable
private fun LoginPreview() {

    MaterialTheme {

        LoginScreen(
            esSeguro = true,
            mensaje = "",
            onLogin = { _, _ -> },
            onLoginAdmin = { _, _ -> }
        )
    }
}