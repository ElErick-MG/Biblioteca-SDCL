package ec.edu.bibliosec

import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.ui.Ruta
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Navegación funcional por rol (F2), con los datos desde la API (parte 4).
 * `AppState` corre cada acción en una coroutine: las pruebas esperan su `Job`.
 */
class NavegacionTest {

    @Test
    fun `el lector entra al catalogo`() = runTest {
        val state = ApiSimulada(segura = false).estado(this)
        state.login("lector1", "lector123").join()

        assertEquals(Rol.LECTOR, state.usuario?.rol)
        assertEquals(Ruta.Catalogo, state.ruta)
    }

    @Test
    fun `el bibliotecario entra al panel admin`() = runTest {
        val state = ApiSimulada(segura = false).estado(this)
        state.login("biblio1", "admin123").join()

        assertEquals(Rol.BIBLIOTECARIO, state.usuario?.rol)
        assertEquals(Ruta.Admin, state.ruta)
    }

    @Test
    fun `loginAdmin vulnerable entra al panel sin verificar rol`() = runTest {
        val state = ApiSimulada(segura = false).estado(this)

        state.loginAdmin("lector1", "lector123").join()

        assertEquals(Ruta.Admin, state.ruta)
    }

    @Test
    fun `loginAdmin segura deniega a un lector y no conserva su token`() = runTest {
        val api = ApiSimulada(segura = true)
        val state = api.estado(this)

        state.loginAdmin("lector1", "lector123").join()

        assertEquals(Ruta.Login, state.ruta)
        assertTrue(state.mensaje.contains("Acceso denegado"))
        assertNull(api.sesionSegura.leer())
    }

    @Test
    fun `credenciales invalidas no navegan`() = runTest {
        val state = ApiSimulada(segura = true).estado(this)
        state.login("lector1", "clave-incorrecta").join()

        assertEquals(Ruta.Login, state.ruta)
        assertEquals("Credenciales inválidas", state.mensaje)
    }

    @Test
    fun `el catalogo del lector oculta libros restringidos`() = runTest {
        val state = ApiSimulada(segura = true).estado(this)
        state.login("lector1", "lector123").join()

        assertTrue(state.libros.isNotEmpty())
        assertTrue(state.libros.none { it.restringido })
    }

    @Test
    fun `el bibliotecario ve los restringidos y el panel`() = runTest {
        val state = ApiSimulada(segura = true).estado(this)
        state.login("biblio1", "admin123").join()

        assertTrue(state.libros.any { it.restringido })
        assertTrue(state.pendientes.isNotEmpty())
        assertTrue(state.aprobados.isNotEmpty())
    }
}
