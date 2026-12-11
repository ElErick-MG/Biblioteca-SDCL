package ec.edu.bibliosec.data.remoto

import ec.edu.bibliosec.domain.EstadoPrestamo
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Prestamo
import ec.edu.bibliosec.domain.Resena
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.domain.Usuario
import ec.edu.bibliosec.ui.UiDataSource

/**
 * Fuente de datos de la UI contra la API BiblioSec (parte 4).
 *
 * La misma clase sirve a los dos flavors: la diferencia (dónde vive el token,
 * si se manda el `usuarioId`, cómo se muestran las reseñas) está en [cliente].
 * Los controles reales están en el servidor; la app segura además no envía
 * nunca un `usuarioId` y valida los formularios antes de llamar (AppState).
 */
class UiDataSourceApi(
    private val api: ApiClient,
    private val cliente: ClienteFlavor,
) : UiDataSource {

    override suspend fun autenticar(username: String, password: String): Usuario? {
        val respuesta = try {
            api.login(username, password)
        } catch (e: ApiException) {
            if (e.codigo == HTTP_NO_AUTORIZADO) return null
            throw e
        }
        val usuario = respuesta.usuario.toDomain()
        cliente.guardarSesion(usuario, respuesta.token, expiracionEnMilis(respuesta.expiraEn))
        return usuario
    }

    override fun cerrarSesion() = cliente.cerrarSesion()

    /** El rol no se envía: la API lo decide con el token (rol leído de la BD en la segura). */
    override suspend fun libros(texto: String, rol: Rol): List<Libro> =
        api.libros(texto).map { it.toDomain() }

    override suspend fun libro(id: Long): Libro? = nuloSiNoExiste { api.libro(id).toDomain() }

    override suspend fun titulosLibros(): Map<Long, String> =
        api.libros("").associate { it.id to it.titulo.orEmpty() }

    override suspend fun prestamosDelUsuario(usuarioId: Long): List<Prestamo> =
        api.prestamos(cliente.usuarioIdEnPeticion(usuarioId)).map { it.toDomain() }

    override suspend fun prestamosPendientes(): List<Prestamo> = api.pendientes().map { it.toDomain() }

    override suspend fun prestamosAprobados(): List<Prestamo> = api.aprobados().map { it.toDomain() }

    override suspend fun prestamo(id: Long): Prestamo? = nuloSiNoExiste { api.prestamo(id).toDomain() }

    override suspend fun resenas(libroId: Long): List<Resena> =
        api.resenas(libroId).map { it.toDomain(cliente.comentarioParaMostrar(it.comentario.orEmpty())) }

    override suspend fun solicitar(
        libroId: Long,
        usuarioId: Long,
        codigoEstudiante: String,
        dias: Long,
        observacion: String,
    ): Long = api.solicitar(
        SolicitudPrestamo(
            libroId = libroId,
            codigoEstudiante = codigoEstudiante,
            dias = dias,
            observacion = observacion,
            usuarioId = cliente.usuarioIdEnPeticion(usuarioId),
        ),
    ).id

    override suspend fun actualizarEstado(id: Long, estado: EstadoPrestamo) {
        api.cambiarEstado(id, estado.name)
    }

    override suspend fun registrarLibro(
        isbn: String,
        titulo: String,
        autor: String,
        categoria: String,
        copias: Long,
        restringido: Boolean,
    ): Long = api.registrarLibro(NuevoLibro(isbn, titulo, autor, categoria, copias, restringido)).id

    override suspend fun agregarResena(libroId: Long, usuarioId: Long, comentario: String) {
        api.agregarResena(libroId, NuevaResena(comentario, cliente.usuarioIdEnPeticion(usuarioId)))
    }

    private inline fun <T> nuloSiNoExiste(bloque: () -> T): T? = try {
        bloque()
    } catch (e: ApiException) {
        if (e.codigo == HTTP_NO_ENCONTRADO) null else throw e
    }

    private companion object {
        const val HTTP_NO_AUTORIZADO = 401
        const val HTTP_NO_ENCONTRADO = 404
    }
}
