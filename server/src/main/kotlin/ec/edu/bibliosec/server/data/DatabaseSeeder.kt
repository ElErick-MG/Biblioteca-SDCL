package ec.edu.bibliosec.server.data

import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.server.security.PasswordHasher

object DatabaseSeeder {

    fun sembrar(database: BibliotecaDatabase) {

        val queries = database.bibliotecaQueries
        val hasher = PasswordHasher()

        queries.transaction {

            // Usuarios iniciales
            if (queries.contarUsuarios().executeAsOne() == 0L) {

                queries.insertarUsuario(
                    "lector1",
                    hasher.hash("lector123"),
                    "LECTOR",
                    "E2024001",
                    "Ana Lector"
                )

                queries.insertarUsuario(
                    "lector2",
                    hasher.hash("lector456"),
                    "LECTOR",
                    "E2024002",
                    "Bruno Lector"
                )

                queries.insertarUsuario(
                    "biblio1",
                    hasher.hash("admin123"),
                    "BIBLIOTECARIO",
                    null,
                    "Carla Bibliotecaria"
                )
            }

            // Catalogo inicial
            if (queries.contarLibros().executeAsOne() == 0L) {

                queries.insertarLibro(
                    "978-84-01-0001-1", "Clean Code",
                    "Robert C. Martin", "Software", 3, 0
                )

                queries.insertarLibro(
                    "978-84-01-0002-8", "The Pragmatic Programmer",
                    "Andrew Hunt", "Software", 2, 0
                )

                queries.insertarLibro(
                    "978-84-01-0003-5", "Design Patterns",
                    "Gamma et al.", "Software", 4, 0
                )

                queries.insertarLibro(
                    "978-84-01-0004-2", "Introduccion a la BD",
                    "Elmasri", "Datos", 2, 0
                )

                queries.insertarLibro(
                    "978-84-01-0005-9", "Sistemas Operativos",
                    "Tanenbaum", "Sistemas", 1, 0
                )

                queries.insertarLibro(
                    "978-84-01-0006-6", "Redes de Computadoras",
                    "Kurose", "Redes", 2, 0
                )

                queries.insertarLibro(
                    "978-84-01-0007-3", "Algoritmos",
                    "Cormen", "Algoritmia", 3, 0
                )

                queries.insertarLibro(
                    "978-84-01-0008-0", "Bases de Datos Seguras",
                    "Sandhu", "Seguridad", 2, 0
                )

                queries.insertarLibro(
                    "978-84-01-0009-7", "Historia de la Biblioteca",
                    "Perez", "Historia", 1, 0
                )

                queries.insertarLibro(
                    "978-84-01-0010-3", "Estructuras de Datos",
                    "Knuth", "Algoritmia", 2, 0
                )

                // Libros restringidos
                queries.insertarLibro(
                    "I-001", "Manual interno de adquisiciones",
                    "Direccion", "Uso interno", 1, 1
                )

                queries.insertarLibro(
                    "I-002", "Archivo historico reservado",
                    "Archivo", "Uso interno", 1, 1
                )

                queries.insertarLibro(
                    "I-003", "Tesis embargada",
                    "Autor anonimo", "Uso interno", 1, 1
                )
            }
        }
    }
}