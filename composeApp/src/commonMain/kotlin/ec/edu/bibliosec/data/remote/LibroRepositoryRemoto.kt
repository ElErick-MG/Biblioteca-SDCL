package ec.edu.bibliosec.data.remote

import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.network.ApiClient

/**
 * Repositorio remoto del catalogo de BiblioSec.
 *
 * Consulta los libros mediante la API REST.
 * No utiliza la base de datos SQLite local.
 */
class LibroRepositoryRemoto(
    private val apiClient: ApiClient
) {

    /**
     * Obtiene los libros publicos.
     *
     * Permite buscar por titulo, autor o ISBN.
     */
    suspend fun buscar(
        texto: String = ""
    ): List<Libro> {

        val consulta = texto.trim()

        require(consulta.length <= 100) {
            "La busqueda no puede superar los 100 caracteres"
        }

        return apiClient
            .buscarLibros(consulta)
            .map { it.toDomain() }
    }

    /**
     * Obtiene un libro publico por su identificador.
     */
    suspend fun porId(
        id: Long
    ): Libro {

        require(id > 0) {
            "Identificador de libro invalido"
        }

        return apiClient
            .obtenerLibro(id)
            .toDomain()
    }

    /**
     * Obtiene el catalogo administrativo.
     *
     * El backend valida el JWT y el rol
     * BIBLIOTECARIO antes de devolver los datos.
     */
    suspend fun obtenerLibrosAdmin(): List<Libro> {

        return apiClient
            .obtenerLibrosAdmin()
            .map { it.toDomain() }
    }
}