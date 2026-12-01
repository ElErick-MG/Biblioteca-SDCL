package ec.edu.bibliosec.data.segura

import ec.edu.bibliosec.data.repo.LibroRepository
import ec.edu.bibliosec.data.toDomain
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.security.Accion
import ec.edu.bibliosec.security.AccessPolicy
import ec.edu.bibliosec.security.SessionStore
import ec.edu.bibliosec.validation.ValidationResult
import ec.edu.bibliosec.validation.Validators

/** Buscador seguro (VULN-02): SQL parametrizado y filtro de restringidos por rol de BD. */
class LibroRepositorySegura(
    private val database: BibliotecaDatabase,
    private val sesion: SessionStore,
) : LibroRepository {

    @Suppress("ReturnCount") // búsqueda vacía y validación fallida terminan antes de consultar
    override fun buscar(texto: String, rol: Rol): List<Libro> {
        if (Validators.busqueda(texto) !is ValidationResult.Ok) return emptyList()
        val rolBD = rolDeBD(database, sesion.leer()?.userId) ?: Rol.LECTOR
        AccessPolicy.require(rolBD, Accion.BUSCAR)

        val q = texto.trim()
        if (q.isEmpty()) {
            return database.bibliotecaQueries.todosLosLibros().executeAsList()
                .map { it.toDomain() }
                .filtrarPorRol(rolBD)
        }

        // Los parámetros viajan como VALUES, nunca concatenados al SQL.
        val publicos = database.bibliotecaQueries.buscarLibrosSeguro(q)
            .executeAsList().map { it.toDomain() }
        val visibles = publicos.filtrarPorRol(rolBD).toMutableList()

        // El bibliotecario también puede ver los restringidos que coincidan.
        if (rolBD == Rol.BIBLIOTECARIO) {
            database.bibliotecaQueries.todosLosLibros().executeAsList()
                .map { it.toDomain() }
                .filter { it.restringido && coincide(it, q) }
                .let { visibles.addAll(it) }
        }
        return visibles.distinctBy { it.id }.sortedBy { it.id }
    }

    override fun registrar(libro: Libro): Long {
        val rol = rolDeBD(database, sesion.leer()?.userId)
        AccessPolicy.require(rol, Accion.REGISTRAR_LIBRO)

        Validators.isbn(libro.isbn).check()
        Validators.texto(libro.titulo, "Título").check()
        Validators.texto(libro.autor, "Autor").check()
        Validators.texto(libro.categoria, "Categoría").check()
        Validators.copias(libro.copiasDisponibles).check()

        database.bibliotecaQueries.insertarLibro(
            libro.isbn, libro.titulo, libro.autor, libro.categoria,
            libro.copiasDisponibles, if (libro.restringido) 1L else 0L,
        )
        return database.bibliotecaQueries.todosLosLibros().executeAsList()
            .maxByOrNull { it.id }?.id ?: 0L
    }

    override fun porId(id: Long): Libro? {
        val libro = database.bibliotecaQueries.librosPorId(id).executeAsOneOrNull()?.toDomain()
            ?: return null
        if (libro.restringido) {
            AccessPolicy.require(rolDeBD(database, sesion.leer()?.userId), Accion.VER_RESTRINGIDOS)
        }
        return libro
    }

    private fun List<Libro>.filtrarPorRol(rol: Rol): List<Libro> =
        if (rol == Rol.BIBLIOTECARIO) this else filter { !it.restringido }

    private fun coincide(libro: Libro, q: String): Boolean =
        listOf(libro.titulo, libro.autor, libro.isbn)
            .any { it.contains(q, ignoreCase = true) }

    private fun ValidationResult.check() {
        if (this is ValidationResult.Error) throw IllegalArgumentException(message)
    }
}
