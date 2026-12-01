package ec.edu.bibliosec.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

/** Estado de la navegación y de los formularios (F2/F3, sin coroutines añadidas). */
class AppState(
    private val source: UiDataSource,
    private val esSeguro: Boolean = false,
) {

    var ruta by mutableStateOf<Ruta>(Ruta.Login)
        private set
    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var mensaje by mutableStateOf("")
        private set

    var busqueda by mutableStateOf("")
        private set
    var libros by mutableStateOf<List<Libro>>(emptyList())
        private set
    var titulos by mutableStateOf<Map<Long, String>>(emptyMap())
        private set

    var dias by mutableStateOf("7")
        private set
    var codigo by mutableStateOf("")
        private set
    var observacion by mutableStateOf("")
        private set
    var comprobanteId by mutableStateOf(0L)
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

    fun iniciar() {
        titulos = source.titulosLibros()
        libros = source.libros("", Rol.LECTOR)
    }

    fun login(nombre: String, clave: String) {
        val encontrado = source.autenticar(nombre, clave)
        if (encontrado == null) {
            mensaje = "Credenciales inválidas"
            return
        }
        usuario = encontrado
        mensaje = ""
        recargar()
        ruta = if (encontrado.rol == Rol.BIBLIOTECARIO) Ruta.Admin else Ruta.Catalogo
    }

    /**
     * Acceso directo al panel desde el login.
     * VULN-01/VULN-09: en vulnerable se acepta cualquier credencial que pase el SQLi
     * y se navega a Admin sin verificar el rol. En segura se exige BIBLIOTECARIO.
     */
    fun loginAdmin(nombre: String, clave: String) {
        val encontrado = source.autenticar(nombre, clave)
        if (encontrado == null) {
            mensaje = "Credenciales inválidas"
            return
        }
        // VULN-09: en segura RBAC con AccessPolicy; en vulnerable se ignora el rol.
        if (esSeguro && !AccessPolicy.puede(encontrado.rol, Accion.VER_ADMIN)) {
            mensaje = "Acceso denegado: se requiere rol BIBLIOTECARIO"
            return
        }
        usuario = encontrado
        mensaje = ""
        recargar()
        ruta = Ruta.Admin
    }

    fun cerrarSesion() {
        source.cerrarSesion()
        usuario = null
        mensaje = ""
        ruta = Ruta.Login
    }

    private fun recargar() {
        val rol = usuario?.rol ?: Rol.LECTOR
        titulos = source.titulosLibros()
        libros = source.libros(busqueda, rol)
        pendientes = source.prestamosPendientes()
        aprobados = source.prestamosAprobados()
        usuario?.let { misPrestamos = source.prestamosDelUsuario(it.id) }
    }

    fun buscar(texto: String) {
        busqueda = texto
        libros = source.libros(texto, usuario?.rol ?: Rol.LECTOR)
    }

    fun abrirCatalogo() {
        recargar()
        ruta = Ruta.Catalogo
    }

    fun abrirPrestamo(libroId: Long) {
        dias = "7"
        codigo = usuario?.codigoEstudiante.orEmpty()
        observacion = ""
        ruta = Ruta.Prestamo(libroId)
    }

    fun cambiarDias(valor: String) { dias = valor }
    fun cambiarCodigo(valor: String) { codigo = valor }
    fun cambiarObservacion(valor: String) { observacion = valor }

    @Suppress("ReturnCount") // validación: cada error detiene el envío
    fun enviarPrestamo(libroId: Long) {
        val id = usuario?.id ?: return
        // VULN-04: en el flavor vulnerable se acepta cualquier valor (incluso "abc" → 0).
        if (!esSeguro) {
            if (!ValidacionVulnerable.aceptar(dias, codigo, observacion)) return
            comprobanteId = source.solicitar(libroId, id, codigo, dias.toLongOrNull() ?: 0L, observacion)
            recargar()
            ruta = Ruta.Comprobante(comprobanteId)
            return
        }

        // F5: validación en la capa de casos de uso, antes de persistir.
        val errores = listOf(
            Validators.dias(dias),
            Validators.codigoEstudiante(codigo),
            Validators.observacion(observacion),
        ).filterIsInstance<ValidationResult.Error>()
        if (errores.isNotEmpty()) {
            mensaje = errores.joinToString(" ") { it.message }
            return
        }
        val diasNum = dias.trim().toLongOrNull() ?: return
        mensaje = ""
        comprobanteId = source.solicitar(libroId, id, codigo.trim(), diasNum, observacion.trim())
        recargar()
        ruta = Ruta.Comprobante(comprobanteId)
    }

    fun abrirResenas(libroId: Long) {
        resenas = source.resenas(libroId)
        comentario = ""
        ruta = Ruta.Resenas(libroId)
    }

    fun cambiarComentario(valor: String) { comentario = valor }

    @Suppress("ReturnCount") // comentario vacío o inválido no se publica
    fun agregarResena(libroId: Long) {
        val id = usuario?.id ?: return
        if (comentario.isBlank()) return
        if (esSeguro) {
            val resultado = Validators.comentario(comentario)
            if (resultado is ValidationResult.Error) {
                mensaje = resultado.message
                return
            }
        }
        source.agregarResena(libroId, id, comentario.trim())
        resenas = source.resenas(libroId)
        comentario = ""
    }

    fun abrirMisPrestamos() {
        usuario?.let { misPrestamos = source.prestamosDelUsuario(it.id) }
        ruta = Ruta.MisPrestamos
    }

    fun abrirAdmin() {
        if (denegarSiCorresponde(Accion.VER_ADMIN)) return
        pendientes = source.prestamosPendientes()
        aprobados = source.prestamosAprobados()
        ruta = Ruta.Admin
    }

    fun aprobar(id: Long) {
        if (denegarSiCorresponde(Accion.APROBAR_PRESTAMO)) return
        source.actualizarEstado(id, EstadoPrestamo.APROBADO)
        recargar()
    }

    fun rechazar(id: Long) {
        if (denegarSiCorresponde(Accion.APROBAR_PRESTAMO)) return
        source.actualizarEstado(id, EstadoPrestamo.RECHAZADO)
        recargar()
    }

    fun devolver(id: Long) {
        if (denegarSiCorresponde(Accion.MARCAR_DEVOLUCION)) return
        source.actualizarEstado(id, EstadoPrestamo.DEVUELTO)
        recargar()
    }

    @Suppress("ReturnCount") // validación: cada error detiene el registro
    fun registrarLibro(
        isbn: String,
        titulo: String,
        autor: String,
        categoria: String,
        copias: Long,
        restringido: Boolean,
    ) {
        if (denegarSiCorresponde(Accion.REGISTRAR_LIBRO)) return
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
                return
            }
        }
        val id = try {
            source.registrarLibro(isbn, titulo, autor, categoria, copias, restringido)
        } catch (e: AccesoDenegadoException) {
            mensaje = e.message ?: "Acceso denegado"
            return
        } catch (e: IllegalArgumentException) {
            mensaje = e.message ?: "No se pudo registrar el libro"
            return
        }
        if (esSeguro && id <= 0L) {
            mensaje = "No se pudo registrar el libro (ISBN duplicado)"
            return
        }
        mensaje = if (esSeguro) "Libro registrado correctamente" else ""
        recargar()
    }

    /** RBAC en la capa de casos de uso; el vulnerable conserva su comportamiento didáctico. */
    @Suppress("ReturnCount") // solo se deniega en el flavor seguro
    private fun denegarSiCorresponde(accion: Accion): Boolean {
        if (!esSeguro) return false
        if (AccessPolicy.puede(usuario?.rol, accion)) return false
        mensaje = "Acceso denegado: $accion"
        return true
    }
}
