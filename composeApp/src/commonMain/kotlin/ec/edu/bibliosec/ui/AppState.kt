package ec.edu.bibliosec.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ec.edu.bibliosec.data.remoto.ApiException
import ec.edu.bibliosec.data.remoto.SinConexionException
import ec.edu.bibliosec.domain.EstadoPrestamo
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Prestamo
import ec.edu.bibliosec.domain.Resena
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.domain.Usuario
import ec.edu.bibliosec.security.Accion
import ec.edu.bibliosec.security.AccesoDenegadoException
import ec.edu.bibliosec.security.AccessPolicy
import ec.edu.bibliosec.ui.vulnerable.ValidacionVulnerable
import ec.edu.bibliosec.validation.ValidationResult
import ec.edu.bibliosec.validation.Validators
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * Estado de la navegación y de los formularios.
 *
 * Parte 4: los datos llegan de la API, así que cada acción corre en una
 * coroutine de [scope] (en la app, `rememberCoroutineScope()`). Las acciones
 * devuelven su `Job` (o null si no llegaron a llamar a la API) para que las
 * pruebas puedan esperar el resultado; las pantallas lo ignoran.
 */
class AppState(
    private val source: UiDataSource,
    private val esSeguro: Boolean = false,
    private val scope: CoroutineScope,
) {

    var ruta by mutableStateOf<Ruta>(Ruta.Login)
        private set
    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var mensaje by mutableStateOf("")
        private set

    private var operaciones by mutableIntStateOf(0)

    /** Hay al menos una petición en curso. */
    val cargando: Boolean get() = operaciones > 0

    var busqueda by mutableStateOf("")
        private set
    var libros by mutableStateOf<List<Libro>>(emptyList())
        private set
    var titulos by mutableStateOf<Map<Long, String>>(emptyMap())
        private set

    /** Libro de las pantallas de préstamo y reseñas. */
    var libroActual by mutableStateOf<Libro?>(null)
        private set

    var dias by mutableStateOf("7")
        private set
    var codigo by mutableStateOf("")
        private set
    var observacion by mutableStateOf("")
        private set
    var comprobanteId by mutableStateOf(0L)
        private set
    var comprobante by mutableStateOf<Prestamo?>(null)
        private set

    var resenas by mutableStateOf<List<Resena>>(emptyList())
        private set
    var comentario by mutableStateOf("")
        private set

    var misPrestamos by mutableStateOf<List<Prestamo>>(emptyList())
        private set
    var pendientes by mutableStateOf<List<Prestamo>>(emptyList())
        private set
    var aprobados by mutableStateOf<List<Prestamo>>(emptyList())
        private set

    private var busquedaJob: Job? = null

    fun login(nombre: String, clave: String): Job = lanzar {
        val encontrado = source.autenticar(nombre, clave)
        if (encontrado == null) {
            mensaje = "Credenciales inválidas"
            return@lanzar
        }
        usuario = encontrado
        mensaje = ""
        ruta = if (encontrado.rol == Rol.BIBLIOTECARIO) Ruta.Admin else Ruta.Catalogo
        recargar()
    }

    /**
     * Acceso directo al panel desde el login.
     * VULN-01/VULN-09: en vulnerable se acepta cualquier credencial que pase el SQLi
     * y se navega a Admin sin verificar el rol. En segura se exige BIBLIOTECARIO.
     */
    fun loginAdmin(nombre: String, clave: String): Job = lanzar {
        val encontrado = source.autenticar(nombre, clave)
        if (encontrado == null) {
            mensaje = "Credenciales inválidas"
            return@lanzar
        }
        // VULN-09: en segura RBAC con AccessPolicy; en vulnerable se ignora el rol.
        if (esSeguro && !AccessPolicy.puede(encontrado.rol, Accion.VER_ADMIN)) {
            // No queda guardado el token de un lector que intentó entrar como admin.
            source.cerrarSesion()
            mensaje = "Acceso denegado: se requiere rol BIBLIOTECARIO"
            return@lanzar
        }
        usuario = encontrado
        mensaje = ""
        ruta = Ruta.Admin
        recargar()
    }

    fun cerrarSesion() {
        busquedaJob?.cancel()
        source.cerrarSesion()
        usuario = null
        mensaje = ""
        olvidarDatos()
        ruta = Ruta.Login
    }

    /** Al salir no quedan en memoria los datos del usuario anterior. */
    private fun olvidarDatos() {
        busqueda = ""
        libros = emptyList()
        titulos = emptyMap()
        libroActual = null
        comprobante = null
        comprobanteId = 0L
        resenas = emptyList()
        misPrestamos = emptyList()
        pendientes = emptyList()
        aprobados = emptyList()
    }

    /** Carga en paralelo lo que muestran el catálogo, Mis préstamos y el panel. */
    private suspend fun recargar() = coroutineScope {
        val actual = usuario ?: return@coroutineScope
        val nuevosTitulos = async { source.titulosLibros() }
        val nuevosLibros = async { source.libros(busqueda, actual.rol) }
        val mios = async { source.prestamosDelUsuario(actual.id) }
        // Segura: un lector no pide las listas del panel (la API respondería 403).
        // VULN-09: en vulnerable se piden siempre y la API las entrega sin token.
        if (!esSeguro || AccessPolicy.puede(actual.rol, Accion.VER_ADMIN)) {
            val nuevosPendientes = async { source.prestamosPendientes() }
            val nuevosAprobados = async { source.prestamosAprobados() }
            pendientes = nuevosPendientes.await()
            aprobados = nuevosAprobados.await()
        }
        titulos = nuevosTitulos.await()
        libros = nuevosLibros.await()
        misPrestamos = mios.await()
    }

    fun buscar(texto: String): Job? {
        busqueda = texto
        busquedaJob?.cancel()
        if (esSeguro) {
            // VULN-02: misma regla que el servidor; no se envía una búsqueda inválida.
            val resultado = Validators.busqueda(texto)
            if (resultado is ValidationResult.Error) {
                mensaje = resultado.message
                libros = emptyList()
                return null
            }
        }
        return lanzar {
            // Espera a que se deje de escribir: una petición por búsqueda, no por tecla.
            delay(ESPERA_BUSQUEDA_MS)
            libros = try {
                source.libros(texto, usuario?.rol ?: Rol.LECTOR)
            } catch (e: ApiException) {
                libros = emptyList()
                throw e
            }
            mensaje = ""
        }.also { busquedaJob = it }
    }

    fun abrirCatalogo(): Job {
        mensaje = ""
        ruta = Ruta.Catalogo
        return lanzar { recargar() }
    }

    fun abrirPrestamo(libroId: Long): Job {
        dias = "7"
        codigo = usuario?.codigoEstudiante.orEmpty()
        observacion = ""
        mensaje = ""
        libroActual = libros.firstOrNull { it.id == libroId }
        ruta = Ruta.Prestamo(libroId)
        return lanzar { if (libroActual?.id != libroId) libroActual = source.libro(libroId) }
    }

    fun cambiarDias(valor: String) { dias = valor }
    fun cambiarCodigo(valor: String) { codigo = valor }
    fun cambiarObservacion(valor: String) { observacion = valor }

    fun enviarPrestamo(libroId: Long): Job? {
        val id = usuario?.id ?: return null
        val diasNum: Long
        val codigoEnviado: String
        val observacionEnviada: String
        if (!esSeguro) {
            // VULN-04: en el flavor vulnerable se acepta cualquier valor (incluso "abc" → 0).
            if (!ValidacionVulnerable.aceptar(dias, codigo, observacion)) return null
            diasNum = dias.toLongOrNull() ?: 0L
            codigoEnviado = codigo
            observacionEnviada = observacion
        } else {
            // F5: validación en la capa de casos de uso, antes de llamar a la API.
            val errores = listOf(
                Validators.dias(dias),
                Validators.codigoEstudiante(codigo),
                Validators.observacion(observacion),
            ).filterIsInstance<ValidationResult.Error>()
            if (errores.isNotEmpty()) {
                mensaje = errores.joinToString(" ") { it.message }
                return null
            }
            diasNum = dias.trim().toLongOrNull() ?: return null
            codigoEnviado = codigo.trim()
            observacionEnviada = observacion.trim()
            mensaje = ""
        }
        return lanzar {
            val prestamoId = source.solicitar(libroId, id, codigoEnviado, diasNum, observacionEnviada)
            comprobanteId = prestamoId
            comprobante = source.prestamo(prestamoId)
            ruta = Ruta.Comprobante(prestamoId)
            recargar()
        }
    }

    fun abrirResenas(libroId: Long): Job {
        resenas = emptyList()
        comentario = ""
        mensaje = ""
        libroActual = libros.firstOrNull { it.id == libroId }
        ruta = Ruta.Resenas(libroId)
        return lanzar {
            if (libroActual?.id != libroId) libroActual = source.libro(libroId)
            resenas = source.resenas(libroId)
        }
    }

    fun cambiarComentario(valor: String) { comentario = valor }

    fun agregarResena(libroId: Long): Job? {
        val id = usuario?.id ?: return null
        if (comentario.isBlank()) return null
        if (esSeguro) {
            val resultado = Validators.comentario(comentario)
            if (resultado is ValidationResult.Error) {
                mensaje = resultado.message
                return null
            }
        }
        val texto = comentario.trim()
        return lanzar {
            source.agregarResena(libroId, id, texto)
            comentario = ""
            resenas = source.resenas(libroId)
        }
    }

    fun abrirMisPrestamos(): Job {
        mensaje = ""
        ruta = Ruta.MisPrestamos
        return lanzar { usuario?.let { misPrestamos = source.prestamosDelUsuario(it.id) } }
    }

    fun abrirAdmin(): Job? {
        if (denegarSiCorresponde(Accion.VER_ADMIN)) return null
        ruta = Ruta.Admin
        return lanzar {
            pendientes = source.prestamosPendientes()
            aprobados = source.prestamosAprobados()
        }
    }

    fun aprobar(id: Long): Job? = cambiarEstado(id, EstadoPrestamo.APROBADO, Accion.APROBAR_PRESTAMO)

    fun rechazar(id: Long): Job? = cambiarEstado(id, EstadoPrestamo.RECHAZADO, Accion.APROBAR_PRESTAMO)

    fun devolver(id: Long): Job? = cambiarEstado(id, EstadoPrestamo.DEVUELTO, Accion.MARCAR_DEVOLUCION)

    private fun cambiarEstado(id: Long, estado: EstadoPrestamo, accion: Accion): Job? {
        if (denegarSiCorresponde(accion)) return null
        return lanzar {
            source.actualizarEstado(id, estado)
            recargar()
        }
    }

    fun registrarLibro(
        isbn: String,
        titulo: String,
        autor: String,
        categoria: String,
        copias: Long,
        restringido: Boolean,
    ): Job? {
        if (denegarSiCorresponde(Accion.REGISTRAR_LIBRO)) return null
        if (esSeguro) {
            val errores = listOf(
                Validators.isbn(isbn),
                Validators.texto(titulo, "Título"),
                Validators.texto(autor, "Autor"),
                Validators.texto(categoria, "Categoría"),
                Validators.copias(copias),
            ).filterIsInstance<ValidationResult.Error>()
            if (errores.isNotEmpty()) {
                mensaje = errores.joinToString(" ") { it.message }
                return null
            }
        }
        return lanzar {
            val id = source.registrarLibro(isbn, titulo, autor, categoria, copias, restringido)
            if (esSeguro && id <= 0L) {
                mensaje = "No se pudo registrar el libro (ISBN duplicado)"
                return@lanzar
            }
            mensaje = if (esSeguro) "Libro registrado correctamente" else ""
            recargar()
        }
    }

    /** RBAC en la capa de casos de uso; el vulnerable conserva su comportamiento didáctico. */
    private fun denegarSiCorresponde(accion: Accion): Boolean {
        if (!esSeguro) return false
        if (AccessPolicy.puede(usuario?.rol, accion)) return false
        mensaje = "Acceso denegado: $accion"
        return true
    }

    /** Corre [bloque] en [scope]; un error se convierte en [mensaje], nunca cierra la app. */
    @Suppress("TooGenericExceptionCaught") // la UI informa cualquier fallo en lugar de cerrarse
    private fun lanzar(bloque: suspend CoroutineScope.() -> Unit): Job = scope.launch {
        operaciones++
        try {
            bloque()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            manejarError(e)
        } finally {
            operaciones--
        }
    }

    private fun manejarError(e: Exception) {
        if (e is ApiException && e.codigo == HTTP_NO_AUTORIZADO && usuario != null) {
            // El token venció o fue rechazado: se vuelve al login sin datos del usuario.
            cerrarSesion()
            mensaje = "Sesión expirada: vuelva a iniciar sesión"
            return
        }
        mensaje = when (e) {
            is ApiException -> when (e.codigo) {
                HTTP_DEMASIADAS -> "Demasiados intentos: espere un minuto"
                else -> e.message ?: "Error del servidor (${e.codigo})"
            }
            is SinConexionException -> e.message ?: "No se pudo conectar con el servidor"
            is AccesoDenegadoException -> e.message ?: "Acceso denegado"
            is IllegalArgumentException -> e.message ?: "Datos inválidos"
            else -> "Error inesperado"
        }
    }

    private companion object {
        const val ESPERA_BUSQUEDA_MS = 300L
        const val HTTP_NO_AUTORIZADO = 401
        const val HTTP_DEMASIADAS = 429
    }
}
