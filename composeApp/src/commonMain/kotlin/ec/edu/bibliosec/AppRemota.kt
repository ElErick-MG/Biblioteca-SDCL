package ec.edu.bibliosec

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ec.edu.bibliosec.data.remote.LibroRepositoryRemoto
import ec.edu.bibliosec.di.ServiceLocator
import ec.edu.bibliosec.ui.AppStateRemoto
import ec.edu.bibliosec.ui.Ruta
import ec.edu.bibliosec.ui.login.LoginScreen

@Composable
fun AppRemota() {

    val scope = rememberCoroutineScope()

    val authRepository = remember {
        ServiceLocator.obtenerAuthRemoto()
    }

    val libroRepository = remember {

        LibroRepositoryRemoto(
            apiClient = ServiceLocator.obtenerApiClient()
        )
    }

    val state = remember(
        authRepository,
        libroRepository,
        scope
    ) {

        AppStateRemoto(
            authRepository = authRepository,
            scope = scope,
            libroRepository = libroRepository
        )
    }

    DisposableEffect(state) {

        onDispose {
            state.cerrarSesion()
        }
    }

    MaterialTheme {

        Surface(
            modifier = Modifier.fillMaxSize()
        ) {

            when (state.ruta) {

                Ruta.Login -> {

                    LoginScreen(
                        esSeguro = true,
                        mensaje = state.mensaje,
                        cargando = state.cargando,
                        onLogin = { usuario, clave ->
                            state.login(usuario, clave)
                        },
                        onLoginAdmin = { usuario, clave ->
                            state.loginAdmin(usuario, clave)
                        }
                    )
                }

                Ruta.Catalogo,
                Ruta.Admin -> {

                    val usuario = state.usuario

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(
                                12.dp,
                                Alignment.CenterVertically
                            )
                    ) {

                        Text(
                            text = "BiblioSec",
                            style = MaterialTheme
                                .typography.headlineLarge
                        )

                        Text("Variante: SEGURA")

                        Text(
                            text = "Autenticación remota exitosa",
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            "Bienvenido: " +
                                usuario?.nombreCompleto.orEmpty()
                        )

                        Text(
                            "Usuario: " +
                                usuario?.username.orEmpty()
                        )

                        Text(
                            "Rol: " +
                                usuario?.rol?.name.orEmpty()
                        )

                        Text(
                            if (state.ruta == Ruta.Admin) {
                                "Destino: Panel administrativo"
                            } else {
                                "Destino: Catálogo de libros"
                            }
                        )

                        Text("Backend: BiblioSec API")

                        Text("Sesión JWT iniciada")

                        when {

                            state.cargandoLibros -> {

                                Text("Cargando catálogo remoto...")
                            }

                            state.errorCatalogo.isNotBlank() -> {

                                Text(
                                    text = state.errorCatalogo,
                                    color = MaterialTheme.colorScheme.error
                                )

                                Button(
                                    onClick = {
                                        state.reintentarCatalogo()
                                    }
                                ) {
                                    Text("Reintentar")
                                }
                            }

                            else -> {

                                Text(
                                    text = "Libros recibidos: " +
                                        state.libros.size,
                                    style = MaterialTheme
                                        .typography.titleMedium,
                                    color = MaterialTheme
                                        .colorScheme.primary
                                )

                                Text(
                                    "Libros restringidos: " +
                                        state.libros.count {
                                            it.restringido
                                        }
                                )

                                Button(
                                    onClick = {
                                        state.cargarCatalogo()
                                    }
                                ) {
                                    Text("Actualizar catálogo")
                                }
                            }
                        }

                        Text(
                            text = "Módulos remotos en integración",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Button(
                            onClick = {
                                state.cerrarSesion()
                            }
                        ) {
                            Text("Cerrar sesión")
                        }
                    }
                }

                else -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding(),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Text("Módulo pendiente de integración")

                        Button(
                            onClick = {
                                state.cerrarSesion()
                            }
                        ) {
                            Text("Volver al inicio")
                        }
                    }
                }
            }
        }
    }
}