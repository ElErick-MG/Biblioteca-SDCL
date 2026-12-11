package ec.edu.bibliosec

import ec.edu.bibliosec.data.vulnerable.DatosSesionVulnerable
import ec.edu.bibliosec.data.vulnerable.crearSesionVulnerable
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.ui.Ruta
import ec.edu.bibliosec.ui.vulnerable.AccesoVulnerable
import ec.edu.bibliosec.ui.vulnerable.ComprobanteHtmlVulnerable
import ec.edu.bibliosec.ui.vulnerable.ValidacionVulnerable
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Explotación controlada de las fallas de la app vulnerable (nunca contra terceros).
 * Las SQLi de login y buscador (VULN-01/02) viven ahora en la API vulnerable y se
 * prueban en server/tests/test_vulnerable.py contra PostgreSQL.
 */
class VulnerabilidadTest {

    @Test
    fun `VULN-03 el HTML del comprobante no escapa el payload`() {
        val payload = "<img src=x onerror=\"alert('XSS')\">"
        val html = ComprobanteHtmlVulnerable.construir("Libro", "Lector", 7, payload, "PENDIENTE")

        assertTrue(html.contains(payload))
    }

    @Test
    fun `VULN-04 el formulario vulnerable acepta datos invalidos`() {
        assertTrue(ValidacionVulnerable.aceptar("-5", "", "x".repeat(50_000)))
    }

    @Test
    fun `VULN-05 la sesion vulnerable guarda la contrasena en plano`() {
        val sesion = crearSesionVulnerable(Unit)
        sesion.guardar(DatosSesionVulnerable(1, "BIBLIOTECARIO", "biblio1", "admin123"))

        assertEquals("admin123", sesion.leer()?.password)
    }

    @Test
    fun `VULN-05 tras el login quedan contrasena y token sin cifrar`() = runTest {
        val api = ApiSimulada(segura = false)
        api.estado(this).login("lector1", "lector123").join()

        val datos = api.sesionVulnerable.leer()
        assertEquals("lector123", datos?.password)
        assertEquals("token-1", datos?.token)
    }

    @Test
    fun `VULN-04 y VULN-09 el cliente vulnerable envia datos invalidos y su usuarioId`() = runTest {
        val api = ApiSimulada(segura = false)
        val state = api.estado(this)
        state.login("lector1", "lector123").join()

        state.cambiarDias("-5")
        state.cambiarCodigo("")
        state.enviarPrestamo(1L)!!.join()

        assertEquals(Ruta.Comprobante(3L), state.ruta)
        val cuerpo = api.peticionesA(HttpMethod.Post, "/prestamos").single().cuerpo
        assertTrue(cuerpo.contains("\"dias\":-5"))
        assertTrue(cuerpo.contains("\"usuarioId\":1"))
        assertTrue(api.peticionesA(HttpMethod.Get, "/prestamos").all { it.query["usuarioId"] == "1" })
    }

    @Test
    fun `VULN-09 el lector vulnerable pide las listas del panel`() = runTest {
        val api = ApiSimulada(segura = false)
        api.estado(this).login("lector1", "lector123").join()

        assertTrue(api.peticionesA(HttpMethod.Get, "/prestamos/pendientes").isNotEmpty())
    }

    @Test
    fun `VULN-09 el acceso admin vulnerable ignora el rol`() {
        assertTrue(AccesoVulnerable.puedeVerAdmin(null))
        assertTrue(AccesoVulnerable.puedeVerAdmin(Rol.LECTOR))
    }
}
