package ec.edu.bibliosec

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import ec.edu.bibliosec.data.DatabaseModule
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.ui.AppState
import ec.edu.bibliosec.ui.Ruta
import ec.edu.bibliosec.ui.UiDataSourceLocal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica la navegación funcional por rol de F2.
 *
 * Parte 4: `AppState` corre cada acción en una coroutine; las pruebas usan la
 * fuente local (SQLite en memoria) y esperan el `Job` que devuelve cada acción.
 */
class NavegacionTest {

    private fun estado(scope: CoroutineScope, esSeguro: Boolean = false): AppState {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BibliotecaDatabase.Schema.create(driver)
        val database = BibliotecaDatabase(driver)
        DatabaseModule.sembrar(database)
        return AppState(UiDataSourceLocal(database), esSeguro, scope)
    }

    @Test
    fun `el lector entra al catalogo`() = runTest {
        val state = estado(this)
        state.login("lector1", "lector123").join()

        assertEquals(Rol.LECTOR, state.usuario?.rol)
        assertEquals(Ruta.Catalogo, state.ruta)
    }

    @Test
    fun `el bibliotecario entra al panel admin`() = runTest {
        val state = estado(this)
        state.login("biblio1", "admin123").join()

        assertEquals(Rol.BIBLIOTECARIO, state.usuario?.rol)
        assertEquals(Ruta.Admin, state.ruta)
    }

    @Test
    fun `loginAdmin vulnerable entra al panel sin verificar rol`() = runTest {
        val state = estado(this)

        state.loginAdmin("lector1", "lector123").join()

        assertEquals(Ruta.Admin, state.ruta)
    }

    @Test
    fun `loginAdmin segura deniega a un lector`() = runTest {
        val state = estado(this, esSeguro = true)

        state.loginAdmin("lector1", "lector123").join()

        assertEquals(Ruta.Login, state.ruta)
        assertTrue(state.mensaje.contains("Acceso denegado"))
    }

    @Test
    fun `credenciales invalidas no navegan`() = runTest {
        val state = estado(this)
        state.login("lector1", "clave-incorrecta").join()

        assertEquals(Ruta.Login, state.ruta)
        assertTrue(state.mensaje.isNotBlank())
    }

    @Test
    fun `el catalogo del lector oculta libros restringidos`() = runTest {
        val state = estado(this)
        state.login("lector1", "lector123").join()

        assertTrue(state.libros.isNotEmpty())
        assertTrue(state.libros.all { !it.restringido })
    }
}
