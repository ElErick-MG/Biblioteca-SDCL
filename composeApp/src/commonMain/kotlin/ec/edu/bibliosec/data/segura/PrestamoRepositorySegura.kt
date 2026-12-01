package ec.edu.bibliosec.data.segura

import ec.edu.bibliosec.data.repo.PrestamoRepository
import ec.edu.bibliosec.data.toDomain
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.domain.EstadoPrestamo
import ec.edu.bibliosec.domain.Prestamo
import ec.edu.bibliosec.security.Accion
import ec.edu.bibliosec.security.AccessPolicy
import ec.edu.bibliosec.security.SessionStore
import ec.edu.bibliosec.validation.ValidationResult
import ec.edu.bibliosec.validation.Validators

/** Préstamos seguros (VULN-04/VULN-09): validación en lógica y RBAC en repositorio. */
class PrestamoRepositorySegura(
    private val database: BibliotecaDatabase,
    private val sesion: SessionStore,
) : PrestamoRepository {

    override fun solicitar(
        libroId: Long,
        usuarioId: Long,
        codigoEstudiante: String,
        dias: Long,
        observacion: String?,
    ): Long {
        val rolSolicitante = rolDeBD(database, usuarioId)
        AccessPolicy.require(rolSolicitante, Accion.SOLICITAR_PRESTAMO)

        Validators.dias(dias.toString()).check()
        Validators.codigoEstudiante(codigoEstudiante).check()
        Validators.observacion(observacion.orEmpty()).check()

        val copias = database.bibliotecaQueries.librosPorId(libroId)
            .executeAsOneOrNull()?.copiasDisponibles ?: 0L
        require(copias > 0L) { "Libro sin copias disponibles" }

        val activos = database.bibliotecaQueries.prestamosDelUsuario(usuarioId)
            .executeAsList().count {
                it.estado == EstadoPrestamo.PENDIENTE.name ||
                    it.estado == EstadoPrestamo.APROBADO.name
            }
        require(activos < MAX_PRESTAMOS_ACTIVOS) {
            "Máximo $MAX_PRESTAMOS_ACTIVOS préstamos activos"
        }

        database.bibliotecaQueries.insertarPrestamo(
            libroId, usuarioId, codigoEstudiante.trim(), dias,
            observacion?.trim(), FECHA_DEMO,
        )
        return database.bibliotecaQueries.prestamosDelUsuario(usuarioId)
            .executeAsList().maxByOrNull { it.id }?.id ?: 0L
    }

    override fun pendientes(): List<Prestamo> =
        database.bibliotecaQueries.prestamosPendientes().executeAsList().map { it.toDomain() }

    override fun delUsuario(usuarioId: Long): List<Prestamo> =
        database.bibliotecaQueries.prestamosDelUsuario(usuarioId).executeAsList().map { it.toDomain() }

    override fun actualizarEstado(id: Long, estado: EstadoPrestamo, fechaDevolucion: String?) {
        // VULN-09: el rol se lee de la BD por userId; el de la sesión no es fiable.
        val rol = rolDeBD(database, sesion.leer()?.userId)
        val accion = if (estado == EstadoPrestamo.DEVUELTO) {
            Accion.MARCAR_DEVOLUCION
        } else {
            Accion.APROBAR_PRESTAMO
        }
        AccessPolicy.require(rol, accion)

        database.bibliotecaQueries.actualizarEstadoPrestamo(estado.name, fechaDevolucion, id)
    }

    private fun ValidationResult.check() {
        if (this is ValidationResult.Error) throw IllegalArgumentException(message)
    }

    private companion object {
        const val MAX_PRESTAMOS_ACTIVOS = 3
        const val FECHA_DEMO = "2026-12-01T12:00:00Z"
    }
}
