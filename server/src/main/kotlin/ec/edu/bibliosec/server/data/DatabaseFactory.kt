package ec.edu.bibliosec.server.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import ec.edu.bibliosec.db.BibliotecaDatabase
import java.io.File
import java.util.Properties

object DatabaseFactory {

    fun crear(): BibliotecaDatabase {

        val ruta = System.getenv("DB_PATH")
            ?: "data/bibliosec.db"

        val archivo = File(ruta)

        archivo.parentFile?.mkdirs()

        val nuevaBase = !archivo.exists()

        val properties = Properties().apply {
            setProperty("foreign_keys", "true")
        }

        val driver = JdbcSqliteDriver(
            "jdbc:sqlite:${archivo.absolutePath}",
            properties
        )

        if (nuevaBase) {
            BibliotecaDatabase.Schema.create(driver)
        }

        val database = BibliotecaDatabase(driver)

        DatabaseSeeder.sembrar(database)

        return database
    }
}