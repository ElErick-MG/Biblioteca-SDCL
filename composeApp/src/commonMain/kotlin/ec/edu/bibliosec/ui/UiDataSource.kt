package ec.edu.bibliosec.ui

import ec.edu.bibliosec.domain.EstadoPrestamo
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Prestamo
import ec.edu.bibliosec.domain.Resena
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.domain.Usuario

/**
 * Datos que necesita la UI (parte 4: con coroutines).
 *
 * Implementaciones:
 *  - `data.remoto.UiDataSourceApi`: la que usa la app, contra la API BiblioSec.
 *  - [UiDataSourceLocal]: SQLite/SQLDelight de F1–F8; queda para las pruebas
 *    JVM de los repositorios locales y como material del laboratorio original.
 *
 * Los errores llegan como excepciones (`ApiException`, `SinConexionException`,
 * `AccesoDenegadoException`, `IllegalArgumentException`); AppState los traduce
 * a mensajes para la pantalla.
 */
interface UiDataSource {
    suspend fun autenticar(username: String, password: String): Usuario?
    fun cerrarSesion()
    suspend fun libros(texto: String, rol: Rol): List<Libro>
    suspend fun libro(id: Long): Libro?
    suspend fun titulosLibros(): Map<Long, String>
    suspend fun prestamosDelUsuario(usuarioId: Long): List<Prestamo>
    suspend fun prestamosPendientes(): List<Prestamo>
    suspend fun prestamosAprobados(): List<Prestamo>
    suspend fun prestamo(id: Long): Prestamo?
    suspend fun resenas(libroId: Long): List<Resena>
    suspend fun solicitar(
        libroId: Long,
        usuarioId: Long,
        codigoEstudiante: String,
        dias: Long,
        observacion: String,
    ): Long
    suspend fun actualizarEstado(id: Long, estado: EstadoPrestamo)
    suspend fun registrarLibro(
        isbn: String,
        titulo: String,
        autor: String,
        categoria: String,
        copias: Long,
        restringido: Boolean,
    ): Long
    suspend fun agregarResena(libroId: Long, usuarioId: Long, comentario: String)
}
