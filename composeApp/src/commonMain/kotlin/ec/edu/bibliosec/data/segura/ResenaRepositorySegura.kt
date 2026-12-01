package ec.edu.bibliosec.data.segura

import ec.edu.bibliosec.data.repo.ResenaRepository
import ec.edu.bibliosec.data.toDomain
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.domain.Resena
import ec.edu.bibliosec.security.Accion
import ec.edu.bibliosec.security.AccessPolicy
import ec.edu.bibliosec.validation.ValidationResult
import ec.edu.bibliosec.validation.Validators

/** Reseñas seguras: longitud validada y rol verificado antes de escribir. */
class ResenaRepositorySegura(private val database: BibliotecaDatabase) : ResenaRepository {

    override fun delLibro(libroId: Long): List<Resena> =
        database.bibliotecaQueries.resenasDelLibro(libroId).executeAsList().map { it.toDomain() }

    override fun agregar(libroId: Long, usuarioId: Long, comentario: String, fecha: String): Long {
        AccessPolicy.require(rolDeBD(database, usuarioId), Accion.AGREGAR_RESENA)
        when (val resultado = Validators.comentario(comentario)) {
            is ValidationResult.Error -> throw IllegalArgumentException(resultado.message)
            ValidationResult.Ok -> Unit
        }

        // Se guarda el texto original: el escape ocurre al renderizar HTML (VULN-03).
        database.bibliotecaQueries.insertarResena(libroId, usuarioId, comentario.trim(), fecha)
        return database.bibliotecaQueries.resenasDelLibro(libroId)
            .executeAsList().maxByOrNull { it.id }?.id ?: 0L
    }
}
