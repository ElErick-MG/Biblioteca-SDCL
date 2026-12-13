package ec.edu.bibliosec.network

import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

class ApiClientIntegrationTest {

    private val sessionManager = SessionManager()

    private val api = ApiClient(
        baseUrl = ApiConfig.LOCAL_BASE_URL,
        sessionManager = sessionManager
    )

    @Before
    fun configurar() {
        assumeTrue(
            "Pruebas de integracion desactivadas",
            System.getenv("BIBLIOSEC_INTEGRATION_TESTS") == "true"
        )
    }

    @After
    fun liberarRecursos() {
        api.close()
    }

    private suspend fun verificarError(
        codigoEsperado: Int,
        operacion: suspend () -> Unit
    ) {
        try {
            operacion()
            fail("Se esperaba un error HTTP $codigoEsperado")
        } catch (e: ApiException) {
            assertEquals(codigoEsperado, e.statusCode)
        }
    }

    @Test
    fun servidorDisponible() = runBlocking {

        val health = api.health()

        assertEquals("UP", health.status)
        assertEquals("BiblioSec API", health.service)
        assertEquals("1.0.0", health.version)
    }

    @Test
    fun loginCorrecto() = runBlocking {

        val respuesta = api.login(
            username = "lector1",
            password = "lector123"
        )

        assertEquals("lector1", respuesta.usuario.username)
        assertEquals("LECTOR", respuesta.usuario.rol)
        assertEquals(900L, respuesta.expiresIn)

        assertTrue(respuesta.token.isNotBlank())
        assertTrue(sessionManager.tieneSesion())
    }

    @Test
    fun loginIncorrecto() = runBlocking {

        verificarError(401) {
            api.login(
                username = "lector1",
                password = "incorrecta"
            )
        }

        assertFalse(sessionManager.tieneSesion())
    }

    @Test
    fun consultarUsuarioAutenticado() = runBlocking {

        api.login("lector1", "lector123")

        val usuario = api.obtenerUsuarioActual()

        assertEquals(1L, usuario.id)
        assertEquals("lector1", usuario.username)
        assertEquals("LECTOR", usuario.rol)
        assertEquals("E2024001", usuario.codigoEstudiante)
    }

    @Test
    fun consultarUsuarioSinSesion() = runBlocking {

        verificarError(401) {
            api.obtenerUsuarioActual()
        }
    }

    @Test
    fun consultarCatalogoPublico() = runBlocking {

        val libros = api.buscarLibros()

        assertEquals(10, libros.size)

        assertTrue(
            libros.none { it.restringido }
        )
    }

    @Test
    fun buscarLibroPorTitulo() = runBlocking {

        val libros = api.buscarLibros("Clean")

        assertTrue(libros.isNotEmpty())

        assertTrue(
            libros.any { it.titulo == "Clean Code" }
        )
    }

    @Test
    fun consultarLibroRestringido() = runBlocking {

        verificarError(404) {
            api.obtenerLibro(11L)
        }
    }

    @Test
    fun lectorSinPermisosAdministrativos() = runBlocking {

        api.login("lector1", "lector123")

        verificarError(403) {
            api.obtenerLibrosAdmin()
        }
    }

    @Test
    fun bibliotecarioConPermisosAdministrativos() = runBlocking {

        api.login("biblio1", "admin123")

        val libros = api.obtenerLibrosAdmin()

        assertEquals(13, libros.size)

        assertEquals(
            3,
            libros.count { it.restringido }
        )
    }

    @Test
    fun consultarPrestamosPropios() = runBlocking {

        api.login("lector1", "lector123")

        val prestamos = api.obtenerMisPrestamos()

        assertEquals(2, prestamos.size)

        assertTrue(
            prestamos.all { it.usuarioId == 1L }
        )
    }

    @Test
    fun consultarPrestamosDeOtroLector() = runBlocking {

        api.login("lector2", "lector456")

        val prestamos = api.obtenerMisPrestamos()

        assertTrue(prestamos.isEmpty())
    }

    @Test
    fun consultarResenas() = runBlocking {

        val resenas = api.obtenerResenas(1L)

        assertEquals(2, resenas.size)

        assertTrue(
            resenas.all { it.libroId == 1L }
        )
    }

    @Test
    fun cerrarSesionLocal() = runBlocking {

        api.login("lector1", "lector123")

        assertTrue(sessionManager.tieneSesion())

        api.cerrarSesion()

        assertFalse(sessionManager.tieneSesion())

        verificarError(401) {
            api.obtenerUsuarioActual()
        }
    }
}