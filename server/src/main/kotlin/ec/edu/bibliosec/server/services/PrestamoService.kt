package ec.edu.bibliosec.server.services

import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.db.Prestamo
import ec.edu.bibliosec.server.dto.CrearPrestamoRequest
import ec.edu.bibliosec.server.dto.PrestamoDto
import ec.edu.bibliosec.server.dto.UsuarioDto
import java.time.Instant

class PrestamoException(
    val codigo: Int,
    message: String
) : RuntimeException(message)

class PrestamoService(database: BibliotecaDatabase) {

    private val queries = database.bibliotecaQueries

    // ==========================================
    // SOLICITAR PRESTAMO
    // ==========================================

    fun crear(
        usuario: UsuarioDto,
        request: CrearPrestamoRequest
    ): PrestamoDto {

        if (usuario.rol != "LECTOR") {
            throw PrestamoException(
                403,
                "Permisos insuficientes"
            )
        }

        if (request.libroId <= 0) {
            throw PrestamoException(
                400,
                "ID de libro invalido"
            )
        }

        if (request.dias !in 1L..30L) {
            throw PrestamoException(
                400,
                "Los dias deben estar entre 1 y 30"
            )
        }

        val observacion = request.observacion?.trim()

        if (observacion != null && observacion.length > 500) {
            throw PrestamoException(
                400,
                "La observacion supera los 500 caracteres"
            )
        }

        val codigoEstudiante = usuario.codigoEstudiante

        if (codigoEstudiante.isNullOrBlank()) {
            throw PrestamoException(
                403,
                "El usuario no tiene codigo de estudiante"
            )
        }

        return queries.transactionWithResult {

            val libro = queries
                .libroPublicoPorId(request.libroId)
                .executeAsOneOrNull()
                ?: throw PrestamoException(
                    404,
                    "Libro no encontrado"
                )

            if (libro.copiasDisponibles <= 0) {
                throw PrestamoException(
                    409,
                    "No existen ejemplares disponibles"
                )
            }

            val activos = queries
                .prestamoActivoDelUsuario(
                    usuarioId = usuario.id,
                    libroId = request.libroId
                )
                .executeAsOne()

            if (activos > 0) {
                throw PrestamoException(
                    409,
                    "Ya existe un prestamo activo para este libro"
                )
            }

            queries.insertarPrestamo(
                libroId = request.libroId,
                usuarioId = usuario.id,
                codigoEstudiante = codigoEstudiante,
                dias = request.dias,
                observacion = observacion,
                fechaSolicitud = Instant.now().toString()
            )

            val prestamo = queries
                .ultimoPrestamoInsertado()
                .executeAsOne()

            convertirDto(prestamo)
        }
    }

    // ==========================================
    // CONSULTAR PRESTAMOS PROPIOS
    // ==========================================

    fun listarMisPrestamos(
        usuario: UsuarioDto
    ): List<PrestamoDto> {

        if (usuario.rol != "LECTOR") {
            throw PrestamoException(
                403,
                "Permisos insuficientes"
            )
        }

        return queries
            .prestamosDelUsuario(usuario.id)
            .executeAsList()
            .map { convertirDto(it) }
    }

    // ==========================================
    // CONSULTAR PRESTAMOS PENDIENTES
    // ==========================================

    fun listarPendientes(
        usuario: UsuarioDto
    ): List<PrestamoDto> {

        validarBibliotecario(usuario)

        return queries
            .prestamosPendientes()
            .executeAsList()
            .map { convertirDto(it) }
    }

    // ==========================================
    // CONSULTAR PRESTAMOS APROBADOS
    // ==========================================

    fun listarAprobados(
        usuario: UsuarioDto
    ): List<PrestamoDto> {

        validarBibliotecario(usuario)

        return queries
            .prestamosAprobados()
            .executeAsList()
            .map { convertirDto(it) }
    }

    // ==========================================
    // ACTUALIZAR ESTADO DEL PRESTAMO
    // ==========================================

    fun actualizarEstado(
        usuario: UsuarioDto,
        prestamoId: Long,
        nuevoEstado: String
    ): PrestamoDto {

        validarBibliotecario(usuario)

        if (prestamoId <= 0) {
            throw PrestamoException(
                400,
                "ID de prestamo invalido"
            )
        }

        if (
            nuevoEstado !in setOf(
                "APROBADO",
                "RECHAZADO",
                "DEVUELTO"
            )
        ) {
            throw PrestamoException(
                400,
                "Estado invalido"
            )
        }

        return queries.transactionWithResult {

            val prestamo = queries
                .prestamoPorId(prestamoId)
                .executeAsOneOrNull()
                ?: throw PrestamoException(
                    404,
                    "Prestamo no encontrado"
                )

            val estadoActual = prestamo.estado

            val transicionValida = when (estadoActual) {

                "PENDIENTE" ->
                    nuevoEstado == "APROBADO" ||
                    nuevoEstado == "RECHAZADO"

                "APROBADO" ->
                    nuevoEstado == "DEVUELTO"

                else -> false
            }

            if (!transicionValida) {
                throw PrestamoException(
                    409,
                    "Transicion de estado no permitida"
                )
            }

            // Actualizar estado de forma controlada
            queries.cambiarEstadoControlado(
                nuevoEstado = nuevoEstado,
                fechaDevolucion =
                    if (nuevoEstado == "DEVUELTO") {
                        Instant.now().toString()
                    } else {
                        null
                    },
                prestamoId = prestamoId,
                estadoActual = estadoActual
            )

            if (queries.filasModificadas().executeAsOne() != 1L) {
                throw PrestamoException(
                    409,
                    "El estado del prestamo ha cambiado"
                )
            }

            // Actualizar inventario
            when (nuevoEstado) {

                "APROBADO" -> {

                    queries.descontarEjemplar(
                        libroId = prestamo.libroId
                    )

                    if (
                        queries.filasModificadas()
                            .executeAsOne() != 1L
                    ) {
                        throw PrestamoException(
                            409,
                            "Libro restringido o sin ejemplares disponibles"
                        )
                    }
                }

                "DEVUELTO" -> {

                    queries.incrementarEjemplar(
                        libroId = prestamo.libroId
                    )

                    if (
                        queries.filasModificadas()
                            .executeAsOne() != 1L
                    ) {
                        throw PrestamoException(
                            409,
                            "No se pudo actualizar el inventario"
                        )
                    }
                }

                "RECHAZADO" -> {
                    // No modifica el inventario
                }
            }

            val actualizado = queries
                .prestamoPorId(prestamoId)
                .executeAsOne()

            convertirDto(actualizado)
        }
    }

    // ==========================================
    // VALIDAR ROL ADMINISTRATIVO
    // ==========================================

    private fun validarBibliotecario(
        usuario: UsuarioDto
    ) {

        if (usuario.rol != "BIBLIOTECARIO") {
            throw PrestamoException(
                403,
                "Permisos insuficientes"
            )
        }
    }

    // ==========================================
    // CONVERTIR ENTIDAD A DTO
    // ==========================================

    private fun convertirDto(
        prestamo: Prestamo
    ): PrestamoDto {

        return PrestamoDto(
            id = prestamo.id,
            libroId = prestamo.libroId,
            usuarioId = prestamo.usuarioId,
            codigoEstudiante = prestamo.codigoEstudiante,
            dias = prestamo.dias,
            observacion = prestamo.observacion,
            estado = prestamo.estado,
            fechaSolicitud = prestamo.fechaSolicitud,
            fechaDevolucion = prestamo.fechaDevolucion
        )
    }
}