package ec.edu.bibliosec.data.remoto

import ec.edu.bibliosec.domain.EstadoPrestamo
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Prestamo
import ec.edu.bibliosec.domain.Resena
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.domain.Usuario
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** DTO de la API → modelos de dominio (`domain/Modelos.kt`). */

/** Un rol desconocido se trata como LECTOR: el de menos privilegios. */
fun rolDe(texto: String): Rol = Rol.entries.firstOrNull { it.name == texto } ?: Rol.LECTOR

fun UsuarioDto.toDomain(): Usuario = Usuario(
    id = id,
    username = username,
    password = password.orEmpty(),
    rol = rolDe(rol),
    codigoEstudiante = codigoEstudiante,
    nombreCompleto = nombreCompleto,
)

fun LibroDto.toDomain(): Libro = Libro(
    id = id,
    isbn = isbn.orEmpty(),
    titulo = titulo.orEmpty(),
    autor = autor.orEmpty(),
    categoria = categoria.orEmpty(),
    copiasDisponibles = copiasDisponibles ?: 0L,
    restringido = restringido,
)

fun PrestamoDto.toDomain(): Prestamo = Prestamo(
    id = id,
    libroId = libroId ?: 0L,
    usuarioId = usuarioId ?: 0L,
    codigoEstudiante = codigoEstudiante.orEmpty(),
    dias = dias ?: 0L,
    observacion = observacion,
    estado = EstadoPrestamo.entries.firstOrNull { it.name == estado } ?: EstadoPrestamo.PENDIENTE,
    fechaSolicitud = fechaSolicitud.orEmpty(),
    fechaDevolucion = fechaDevolucion,
)

fun ResenaDto.toDomain(comentarioVisible: String): Resena = Resena(
    id = id,
    libroId = libroId ?: 0L,
    usuarioId = usuarioId ?: 0L,
    comentario = comentarioVisible,
    fecha = fecha.orEmpty(),
)

/** `expiraEn` de la API segura (ISO-8601) en milisegundos; null si no viene o no se entiende. */
@OptIn(ExperimentalTime::class)
fun expiracionEnMilis(iso: String?): Long? =
    iso?.let { runCatching { Instant.parse(it).toEpochMilliseconds() }.getOrNull() }
