package ec.edu.bibliosec.server.services

import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.server.dto.ResenaDto
import ec.edu.bibliosec.server.dto.UsuarioDto
import java.time.Instant

sealed interface ResultadoResena {

    data class Creada(
        val resena: ResenaDto
    ) : ResultadoResena

    data class Error(
        val codigo: Int,
        val mensaje: String
    ) : ResultadoResena
}

class ResenaService(database: BibliotecaDatabase) {

    private val queries = database.bibliotecaQueries

    companion object {
        const val MAX_COMENTARIO = 500
    }

    // Consultar resenas de un libro publico
    fun listarPorLibro(libroId: Long): List<ResenaDto>? {

        return queries.transactionWithResult {

            val libro = queries.libroPublicoPorId(libroId)
                .executeAsOneOrNull()

            if (libro == null) {
                return@transactionWithResult null
            }

            queries.resenasPublicasPorLibro(libroId)
                .executeAsList()
                .map { resena ->

                    ResenaDto(
                        id = resena.id,
                        libroId = resena.libroId,
                        usuarioId = resena.usuarioId,
                        nombreUsuario = resena.nombreUsuario,
                        comentario = resena.comentario,
                        fecha = resena.fecha
                    )
                }
        }
    }

    // Registrar una nueva resena
    fun crear(
        libroId: Long,
        usuario: UsuarioDto,
        comentario: String
    ): ResultadoResena {

        // Control de acceso
        if (usuario.rol != "LECTOR") {

            return ResultadoResena.Error(
                403,
                "Permisos insuficientes"
            )
        }

        // Validar identificador
        if (libroId <= 0) {

            return ResultadoResena.Error(
                400,
                "ID de libro invalido"
            )
        }

        val texto = comentario.trim()

        // Validar comentario vacio
        if (texto.isBlank()) {

            return ResultadoResena.Error(
                400,
                "El comentario no puede estar vacio"
            )
        }

        // Validar longitud
        if (texto.length > MAX_COMENTARIO) {

            return ResultadoResena.Error(
                400,
                "El comentario no puede superar los 500 caracteres"
            )
        }

        // No admitir etiquetas HTML
        if (texto.contains('<') || texto.contains('>')) {

            return ResultadoResena.Error(
                400,
                "No se permiten etiquetas HTML"
            )
        }

        // Registrar mediante una transaccion
        return queries.transactionWithResult {

            val libro = queries.libroPublicoPorId(libroId)
                .executeAsOneOrNull()

            if (libro == null) {

                return@transactionWithResult ResultadoResena.Error(
                    404,
                    "Libro no encontrado"
                )
            }

            // Fecha generada por el servidor
            val fecha = Instant.now().toString()

            // Consulta parametrizada
            queries.insertarResena(
                libroId = libroId,
                usuarioId = usuario.id,
                comentario = texto,
                fecha = fecha
            )

            // Recuperar el identificador generado
            val id = queries.ultimoIdResena()
                .executeAsOne()

            val resena = queries.resenaPublicaPorId(id)
                .executeAsOne()

            ResultadoResena.Creada(
                ResenaDto(
                    id = resena.id,
                    libroId = resena.libroId,
                    usuarioId = resena.usuarioId,
                    nombreUsuario = resena.nombreUsuario,
                    comentario = resena.comentario,
                    fecha = resena.fecha
                )
            )
        }
    }
}