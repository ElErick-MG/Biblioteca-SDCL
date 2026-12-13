package ec.edu.bibliosec.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ec.edu.bibliosec.data.remote.AuthRepositoryRemoto
import ec.edu.bibliosec.data.remote.LibroRepositoryRemoto
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.domain.Usuario
import ec.edu.bibliosec.network.ApiException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Estado de la variante segura conectada al backend.
 *
 * Gestiona autenticacion, sesion y catalogo remoto.
 */
class AppStateRemoto(
    private val authRepository: AuthRepositoryRemoto,
    private val scope: CoroutineScope,
    private val libroRepository: LibroRepositoryRemoto
) {

    // ==========================================
    // AUTENTICACION Y NAVEGACION
    // ==========================================

    var ruta by mutableStateOf<Ruta>(Ruta.Login)
        private set

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var mensaje by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    private var loginJob: Job? = null

    private var generacionSesion = 0L

    // ==========================================
    // ESTADO DEL CATALOGO
    // ==========================================

    var libros by mutableStateOf<List<Libro>>(emptyList())
        private set

    var busqueda by mutableStateOf("")
        private set

    var cargandoLibros by mutableStateOf(false)
        private set

    var errorCatalogo by mutableStateOf("")
        private set

    private var catalogoJob: Job? = null

    private var generacionCatalogo = 0L

    // ==========================================
    // INICIO DE SESION
    // ==========================================

    fun login(nombre: String, clave: String) {

        autenticar(
            nombre = nombre,
            clave = clave,
            soloAdministrador = false
        )
    }

    fun loginAdmin(nombre: String, clave: String) {

        autenticar(
            nombre = nombre,
            clave = clave,
            soloAdministrador = true
        )
    }

    private fun autenticar(
        nombre: String,
        clave: String,
        soloAdministrador: Boolean
    ) {

        if (cargando || loginJob?.isCompleted == false) {
            return
        }

        if (usuario != null) {
            return
        }

        if (nombre.isBlank() || clave.isBlank()) {
            mensaje = "Completa el usuario y la contrasena"
            return
        }

        if (nombre.trim().length > 100 || clave.length > 128) {
            mensaje = "Credenciales demasiado largas"
            return
        }

        mensaje = ""
        cargando = true

        limpiarCatalogo()

        authRepository.cerrarSesion()

        val generacion = ++generacionSesion

        loginJob = scope.launch {

            try {

                val autenticado = authRepository.login(
                    username = nombre,
                    password = clave,
                    soloAdministrador = soloAdministrador
                )

                if (generacion != generacionSesion) {
                    authRepository.cerrarSesion()
                    return@launch
                }

                usuario = autenticado

                ruta = when (autenticado.rol) {

                    Rol.LECTOR -> Ruta.Catalogo

                    Rol.BIBLIOTECARIO -> Ruta.Admin
                }

                mensaje = ""

                cargarCatalogo()

            } catch (e: CancellationException) {

                authRepository.cerrarSesion()
                throw e

            } catch (e: ApiException) {

                authRepository.cerrarSesion()

                if (generacion == generacionSesion) {

                    usuario = null
                    ruta = Ruta.Login

                    mensaje = when (e.statusCode) {

                        400 -> "Datos de acceso invalidos"

                        401 -> "Credenciales invalidas"

                        403 -> "Acceso denegado: se requiere rol BIBLIOTECARIO"

                        429 -> "Demasiados intentos. Intenta mas tarde"

                        in 500..599 -> "El servidor no esta disponible"

                        else -> "No se pudo iniciar sesion"
                    }
                }

            } catch (e: Exception) {

                authRepository.cerrarSesion()

                if (generacion == generacionSesion) {

                    usuario = null
                    ruta = Ruta.Login

                    mensaje = "No se pudo conectar con el servidor"
                }

            } finally {

                if (generacion == generacionSesion) {
                    cargando = false
                }
            }
        }
    }

    // ==========================================
    // CATALOGO REMOTO
    // ==========================================

    fun cargarCatalogo() {

        consultarCatalogo(
            aplicarEspera = false
        )
    }

    fun buscar(texto: String) {

        if (usuario == null) {
            return
        }

        if (texto.length > 100) {
            return
        }

        busqueda = texto

        consultarCatalogo(
            aplicarEspera = true
        )
    }

    private fun consultarCatalogo(
        aplicarEspera: Boolean
    ) {

        val usuarioActual = usuario ?: return

        val consulta = busqueda.trim()

        val sesionActual = generacionSesion

        val solicitudActual = ++generacionCatalogo

        catalogoJob?.cancel()

        cargandoLibros = true
        errorCatalogo = ""
        libros = emptyList()

        catalogoJob = scope.launch {

            try {

                if (aplicarEspera) {
                    delay(350)
                }

                val resultado = when (usuarioActual.rol) {

                    Rol.LECTOR -> {

                        libroRepository.buscar(consulta)
                    }

                    Rol.BIBLIOTECARIO -> {

                        val todos =
                            libroRepository.obtenerLibrosAdmin()

                        if (consulta.isBlank()) {

                            todos

                        } else {

                            todos.filter { libro ->

                                libro.titulo.contains(
                                    consulta,
                                    ignoreCase = true
                                ) ||

                                libro.autor.contains(
                                    consulta,
                                    ignoreCase = true
                                ) ||

                                libro.isbn.contains(
                                    consulta,
                                    ignoreCase = true
                                )
                            }
                        }
                    }
                }

                if (
                    sesionActual == generacionSesion &&
                    solicitudActual == generacionCatalogo
                ) {

                    libros = resultado
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: ApiException) {

                if (
                    sesionActual == generacionSesion &&
                    solicitudActual == generacionCatalogo
                ) {

                    libros = emptyList()

                    if (e.statusCode == 401) {

                        sesionExpirada()

                    } else {

                        errorCatalogo = when (e.statusCode) {

                            400 -> "Busqueda invalida"

                            403 -> "No tienes permisos para consultar estos libros"

                            429 -> "Demasiadas solicitudes. Intenta mas tarde"

                            in 500..599 -> "El servidor no esta disponible"

                            else -> "No se pudo cargar el catalogo"
                        }
                    }
                }

            } catch (e: Exception) {

                if (
                    sesionActual == generacionSesion &&
                    solicitudActual == generacionCatalogo
                ) {

                    libros = emptyList()

                    errorCatalogo =
                        "No se pudo conectar con el servidor"
                }

            } finally {

                if (
                    sesionActual == generacionSesion &&
                    solicitudActual == generacionCatalogo
                ) {

                    cargandoLibros = false
                }
            }
        }
    }

    fun reintentarCatalogo() {

        cargarCatalogo()
    }

    private fun limpiarCatalogo() {

        generacionCatalogo++

        catalogoJob?.cancel()
        catalogoJob = null

        libros = emptyList()
        busqueda = ""
        cargandoLibros = false
        errorCatalogo = ""
    }

    // ==========================================
    // CIERRE DE SESION
    // ==========================================

    fun cerrarSesion() {

        generacionSesion++

        loginJob?.cancel()

        limpiarCatalogo()

        authRepository.cerrarSesion()

        usuario = null
        mensaje = ""
        cargando = false
        ruta = Ruta.Login
    }

    fun sesionExpirada() {

        cerrarSesion()

        mensaje =
            "Tu sesion ha expirado. Inicia sesion nuevamente"
    }
}