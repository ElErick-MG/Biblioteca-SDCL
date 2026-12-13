package ec.edu.bibliosec.server.services

import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.db.Libro
import ec.edu.bibliosec.server.dto.LibroDto

class LibroService(database: BibliotecaDatabase) {

    private val queries = database.bibliotecaQueries

    fun listarPublicos(busqueda: String): List<LibroDto> {

        return queries.buscarLibrosSeguro(busqueda)
            .executeAsList()
            .map { convertirDto(it) }
    }

    fun obtenerPorId(id: Long): LibroDto? {

        return queries.libroPublicoPorId(id)
            .executeAsOneOrNull()
            ?.let { convertirDto(it) }
    }

    fun listarTodos(): List<LibroDto> {

        return queries.todosLosLibros()
            .executeAsList()
            .map { convertirDto(it) }
    }

    private fun convertirDto(libro: Libro): LibroDto {

        return LibroDto(
            id = libro.id,
            isbn = libro.isbn,
            titulo = libro.titulo,
            autor = libro.autor,
            categoria = libro.categoria,
            copiasDisponibles = libro.copiasDisponibles,
            restringido = libro.restringido == 1L
        )
    }
}