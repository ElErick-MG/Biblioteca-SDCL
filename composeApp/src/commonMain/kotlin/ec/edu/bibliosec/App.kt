package ec.edu.bibliosec

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import ec.edu.bibliosec.security.Accion
import ec.edu.bibliosec.security.AccessPolicy
import ec.edu.bibliosec.ui.AccesoDenegadoScreen
import ec.edu.bibliosec.ui.AppState
import ec.edu.bibliosec.ui.Ruta
import ec.edu.bibliosec.ui.UiDataSource
import ec.edu.bibliosec.ui.admin.AdminScreen
import ec.edu.bibliosec.ui.catalogo.CatalogoScreen
import ec.edu.bibliosec.ui.comprobante.ComprobanteScreen
import ec.edu.bibliosec.ui.login.LoginScreen
import ec.edu.bibliosec.ui.prestamo.PrestamoScreen
import ec.edu.bibliosec.ui.prestamos.MisPrestamosScreen
import ec.edu.bibliosec.ui.resenas.ResenasScreen
import ec.edu.bibliosec.ui.segura.ComprobanteHtmlSegura
import ec.edu.bibliosec.ui.vulnerable.AccesoVulnerable
import ec.edu.bibliosec.ui.vulnerable.ComprobanteHtmlVulnerable

/**
 * Punto de entrada compartido de la UI (F2; parte 4: datos desde la API).
 *
 * La navegación es funcional por rol: un LECTOR no puede abrir `Admin`.
 * En F5 la barrera se reforzó con `AccessPolicy` también en casos de uso
 * y repositorios (VULN-09); desde la parte 4 la API aplica el mismo control.
 */
@Composable
fun App(source: UiDataSource, resumen: String, esSeguro: Boolean) {
    val scope = rememberCoroutineScope()
    val state = remember(source) { AppState(source, esSeguro, scope) }

    Surface {
        Column {
            if (state.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            if (state.ruta != Ruta.Login) {
                Text(if (esSeguro) "Variante: SEGURA" else "Variante: VULNERABLE")
                Text(resumen, style = MaterialTheme.typography.bodySmall)
            }
            // Las pantallas de Login, Préstamo y Admin ya muestran el mensaje; el resto no
            // lo tenía, y ahora los errores de red o de la API también deben verse.
            if (state.mensaje.isNotBlank() && state.ruta.sinMensajePropio()) {
                Text(state.mensaje, color = MaterialTheme.colorScheme.error)
            }

            when (val ruta = state.ruta) {
                Ruta.Login -> LoginScreen(
                    esSeguro = esSeguro,
                    mensaje = state.mensaje,
                    onLogin = { u, p -> state.login(u, p) },
                    onLoginAdmin = { u, p -> state.loginAdmin(u, p) },
                )

                Ruta.Catalogo -> CatalogoScreen(
                    libros = state.libros,
                    busqueda = state.busqueda,
                    onBuscar = { state.buscar(it) },
                    onSolicitar = { state.abrirPrestamo(it) },
                    onResenas = { state.abrirResenas(it) },
                    onMisPrestamos = { state.abrirMisPrestamos() },
                    onCerrarSesion = { state.cerrarSesion() },
                )

                is Ruta.Prestamo -> PrestamoScreen(
                    libro = state.libroActual,
                    dias = state.dias,
                    codigo = state.codigo,
                    observacion = state.observacion,
                    onDias = { state.cambiarDias(it) },
                    onCodigo = { state.cambiarCodigo(it) },
                    onObservacion = { state.cambiarObservacion(it) },
                    onEnviar = { state.enviarPrestamo(ruta.libroId) },
                    onVolver = { state.abrirCatalogo() },
                    permitirObservacionLarga = !esSeguro,
                    error = state.mensaje,
                )

                is Ruta.Comprobante -> {
                    val prestamo = state.comprobante
                    val titulo = prestamo?.let { state.titulos[it.libroId] ?: state.libroActual?.titulo } ?: "—"
                    val lector = state.usuario?.nombreCompleto ?: "—"
                    val observacion = prestamo?.observacion.orEmpty()
                    val estado = prestamo?.estado?.name ?: "—"
                    ComprobanteScreen(
                        libro = titulo,
                        usuario = lector,
                        dias = prestamo?.dias ?: 0,
                        observacion = observacion,
                        estado = estado,
                        onVolver = { state.abrirCatalogo() },
                        htmlVulnerable = if (!esSeguro) {
                            ComprobanteHtmlVulnerable.construir(
                                titulo, lector, prestamo?.dias ?: 0, observacion, estado,
                            )
                        } else null,
                        htmlSeguro = if (esSeguro) {
                            ComprobanteHtmlSegura.construir(titulo, lector, prestamo?.dias ?: 0, observacion, estado)
                        } else null,
                    )
                }

                is Ruta.Resenas -> ResenasScreen(
                    libro = state.libroActual,
                    resenas = state.resenas,
                    comentario = state.comentario,
                    onComentario = { state.cambiarComentario(it) },
                    onAgregar = { state.agregarResena(ruta.libroId) },
                    onVolver = { state.abrirCatalogo() },
                    htmlVulnerable = if (!esSeguro) {
                        ComprobanteHtmlVulnerable.reseñas(state.resenas.map { it.comentario })
                    } else null,
                )

                Ruta.MisPrestamos -> MisPrestamosScreen(
                    prestamos = state.misPrestamos,
                    titulos = state.titulos,
                    onVolver = { state.abrirCatalogo() },
                )

                Ruta.Admin -> if (
                    if (esSeguro) {
                        AccessPolicy.puede(state.usuario?.rol, Accion.VER_ADMIN)
                    } else {
                        // VULN-09: se ignora el rol en el flavor vulnerable.
                        AccesoVulnerable.puedeVerAdmin(state.usuario?.rol)
                    }
                ) {
                    AdminScreen(
                        pendientes = state.pendientes,
                        aprobados = state.aprobados,
                        libros = state.libros,
                        titulos = state.titulos,
                        onAprobar = { state.aprobar(it) },
                        onRechazar = { state.rechazar(it) },
                        onDevolver = { state.devolver(it) },
                        onRegistrar = { isbn, titulo, autor, cat, copias, restringido ->
                            state.registrarLibro(isbn, titulo, autor, cat, copias, restringido)
                        },
                        onVolver = { state.abrirCatalogo() },
                        error = state.mensaje,
                    )
                } else {
                    AccesoDenegadoScreen(onVolver = { state.abrirCatalogo() })
                }
            }
        }
    }
}

private fun Ruta.sinMensajePropio(): Boolean =
    this is Ruta.Catalogo || this is Ruta.Resenas || this is Ruta.MisPrestamos || this is Ruta.Comprobante
