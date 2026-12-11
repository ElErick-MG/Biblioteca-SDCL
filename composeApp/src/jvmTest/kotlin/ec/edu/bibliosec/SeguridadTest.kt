package ec.edu.bibliosec

import ec.edu.bibliosec.data.remoto.ApiException
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.security.AppLogger
import ec.edu.bibliosec.security.DatosSesion
import ec.edu.bibliosec.security.ahoraMilis
import ec.edu.bibliosec.ui.Ruta
import ec.edu.bibliosec.ui.segura.ComprobanteHtmlSegura
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Re-test de la app segura (F5, parte 4): controles del lado del cliente.
 * Los payloads de SQLi, BOLA/BFLA y XSS almacenado contra la API se re-prueban
 * en server/tests (test_segura.py, test_prestamos_segura.py, ...).
 */
class SeguridadTest {

    // VULN-05 ---------------------------------------------------------------

    @Test
    fun `segura guarda solo userId rol expiracion y token nunca la contrasena`() = runTest {
        val api = ApiSimulada(segura = true)
        api.estado(this).login("lector1", "lector123").join()

        val datos = api.sesionSegura.leer()
        assertNotNull(datos)
        assertEquals(1L, datos!!.userId)
        assertEquals("LECTOR", datos.rol)
        assertTrue(datos.expiraEn > ahoraMilis())
        assertEquals("token-1", datos.token)
        // DatosSesion no tiene campo de contraseña y oculta el token al imprimirse.
        assertFalse(datos.toString().contains("lector123"))
        assertFalse(datos.toString().contains("token-1"))
    }

    @Test
    fun `cerrar sesion limpia la sesion cifrada`() = runTest {
        val api = ApiSimulada(segura = true)
        val state = api.estado(this)
        state.login("lector1", "lector123").join()
        assertNotNull(api.sesionSegura.leer())

        state.cerrarSesion()

        assertNull(api.sesionSegura.leer())
        assertEquals(Ruta.Login, state.ruta)
        assertTrue(state.libros.isEmpty())
    }

    @Test
    fun `la sesion expirada no es vigente`() {
        val vencida = DatosSesion(1L, "LECTOR", ahoraMilis() - 1L)
        val vigente = DatosSesion(1L, "LECTOR", ahoraMilis() + 60_000L)

        assertFalse(vencida.vigente())
        assertTrue(vigente.vigente())
    }

    @Test
    fun `segura no envia un token vencido y lo borra`() = runTest {
        val api = ApiSimulada(segura = true)
        api.sesionSegura.guardar(DatosSesion(1L, "LECTOR", ahoraMilis() - 1L, "token-1"))

        val error = runCatching { api.fuente().libros("", Rol.LECTOR) }.exceptionOrNull()

        // Sin token la API segura responde 401: la app vuelve al login (AppState.manejarError).
        assertEquals(401, (error as? ApiException)?.codigo)
        assertNull(api.peticiones.single().autorizacion)
        assertNull(api.sesionSegura.leer())
    }

    // VULN-09 ---------------------------------------------------------------

    @Test
    fun `segura no envia usuarioId y se autentica con Bearer`() = runTest {
        val api = ApiSimulada(segura = true)
        val state = api.estado(this)
        state.login("lector1", "lector123").join()

        state.abrirPrestamo(1L).join()
        state.cambiarObservacion("Para la tesis")
        state.enviarPrestamo(1L)!!.join()

        assertEquals(Ruta.Comprobante(3L), state.ruta)
        val solicitud = api.peticionesA(HttpMethod.Post, "/prestamos").single()
        assertFalse(solicitud.cuerpo.contains("usuarioId"))
        assertEquals("Bearer token-1", solicitud.autorizacion)
        assertTrue(api.peticionesA(HttpMethod.Get, "/prestamos").none { "usuarioId" in it.query })
    }

    @Test
    fun `segura no pide las listas del panel para un lector`() = runTest {
        val api = ApiSimulada(segura = true)
        api.estado(this).login("lector1", "lector123").join()

        assertTrue(api.peticionesA(HttpMethod.Get, "/prestamos/pendientes").isEmpty())
        assertTrue(api.peticionesA(HttpMethod.Get, "/prestamos/aprobados").isEmpty())
    }

    @Test
    fun `AppState segura bloquea login admin de lector y valida el formulario`() = runTest {
        val api = ApiSimulada(segura = true)
        val state = api.estado(this)

        state.loginAdmin("lector1", "lector123").join()
        assertEquals(Ruta.Login, state.ruta)
        assertTrue(state.mensaje.contains("Acceso denegado"))

        state.login("lector1", "lector123").join()
        assertEquals(Ruta.Catalogo, state.ruta)

        // VULN-04: la validación local corta antes de llamar a la API.
        state.cambiarDias("-5")
        assertNull(state.enviarPrestamo(1L))
        assertEquals(Ruta.Catalogo, state.ruta)
        assertTrue(state.mensaje.contains("entre 1 y 15"))
        assertTrue(api.peticionesA(HttpMethod.Post, "/prestamos").isEmpty())
    }

    @Test
    fun `segura impide acciones de bibliotecario a un lector sin llamar a la API`() = runTest {
        val api = ApiSimulada(segura = true)
        val state = api.estado(this)
        state.login("lector1", "lector123").join()

        assertNull(state.aprobar(1L))
        assertNull(state.registrarLibro("978-84-01-9999-9", "Nuevo", "Autor", "Cat", 1, false))
        assertTrue(state.mensaje.contains("Acceso denegado"))
        assertTrue(api.peticionesA(HttpMethod.Post, "/libros").isEmpty())
    }

    @Test
    fun `registrar libro como bibliotecario seguro lo envia a la API`() = runTest {
        val api = ApiSimulada(segura = true)
        val state = api.estado(this)
        state.login("biblio1", "admin123").join()

        val registro = state.registrarLibro("I-004", "Nuevo libro", "Autor", "Cat", 2, false)
        assertNotNull(registro)
        registro!!.join()

        assertEquals(1, api.peticionesA(HttpMethod.Post, "/libros").size)
        assertTrue(state.mensaje.contains("registrado"))
    }

    @Test
    fun `segura rechaza registrar un libro con campos invalidos antes de enviarlo`() = runTest {
        val api = ApiSimulada(segura = true)
        val state = api.estado(this)
        state.login("biblio1", "admin123").join()

        assertNull(state.registrarLibro("' OR 1=1 --", "Libro", "Autor", "Cat", 1, false))
        assertNull(state.registrarLibro("978-84-01-9999-9", "  ", "Autor", "Cat", 1, false))
        assertTrue(api.peticionesA(HttpMethod.Post, "/libros").isEmpty())
    }

    // VULN-03 y VULN-07 -----------------------------------------------------

    @Test
    fun `segura escapa el payload XSS en el comprobante`() {
        val payload = "<img src=x onerror=\"alert('XSS')\">"
        val html = ComprobanteHtmlSegura.construir("Libro", "Lector", 7L, payload, "PENDIENTE")

        assertFalse(html.contains(payload))
        assertTrue(html.contains("&lt;img"))
        assertTrue(html.contains("default-src 'none'"))
    }

    @Test
    fun `AppLogger acepta mensajes fijos sin filtrar secretos`() {
        AppLogger.debug("TEST", "mensaje de prueba")
        AppLogger.error("TEST", "mensaje de prueba")
    }
}
