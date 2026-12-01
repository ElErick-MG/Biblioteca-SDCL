package ec.edu.bibliosec.data.segura

import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.domain.Rol

/** Lee el rol vigente desde la BD usando el userId de la sesión (VULN-09). */
@Suppress("ReturnCount") // guard clauses: sin sesión o sin fila no hay rol autorizable
internal fun rolDeBD(database: BibliotecaDatabase, userId: Long?): Rol? {
    if (userId == null || userId <= 0L) return null
    val rol = database.bibliotecaQueries.usuarioPorId(userId).executeAsOneOrNull()?.rol
        ?: return null
    return runCatching { Rol.valueOf(rol) }.getOrNull()
}
