package ec.edu.bibliosec.data.remote

import ec.edu.bibliosec.domain.EstadoPrestamo
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Prestamo
import ec.edu.bibliosec.domain.Resena
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.domain.Usuario
import ec.edu.bibliosec.network.dto.LibroDto
import ec.edu.bibliosec.network.dto.PrestamoDto
import ec.edu.bibliosec.network.dto.ResenaDto
import ec.edu.bibliosec.network.dto.UsuarioDto

fun UsuarioDto.toDomain(): Usuario {
    return Usuario(
        id = id,
        username = username,
        password = "",
        rol = Rol.valueOf(rol),
        codigoEstudiante = codigoEstudiante,
        nombreCompleto = nombreCompleto
    )
}

fun LibroDto.toDomain(): Libro {
    return Libro(
        id = id,
        isbn = isbn,
        titulo = titulo,
        autor = autor,
        categoria = categoria,
        copiasDisponibles = copiasDisponibles,
        restringido = restringido
    )
}

fun PrestamoDto.toDomain(): Prestamo {
    return Prestamo(
        id = id,
        libroId = libroId,
        usuarioId = usuarioId,
        codigoEstudiante = codigoEstudiante,
        dias = dias,
        observacion = observacion,
        estado = EstadoPrestamo.valueOf(estado),
        fechaSolicitud = fechaSolicitud,
        fechaDevolucion = fechaDevolucion
    )
}

fun ResenaDto.toDomain(): Resena {
    return Resena(
        id = id,
        libroId = libroId,
        usuarioId = usuarioId,
        comentario = comentario,
        fecha = fecha
    )
}