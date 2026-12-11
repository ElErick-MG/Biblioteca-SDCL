package ec.edu.bibliosec

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import ec.edu.bibliosec.data.DatabaseModule
import ec.edu.bibliosec.data.repo.Repositorios
import ec.edu.bibliosec.data.segura.AuthRepositorySegura
import ec.edu.bibliosec.data.segura.LibroRepositorySegura
import ec.edu.bibliosec.data.segura.PrestamoRepositorySegura
import ec.edu.bibliosec.data.segura.ResenaRepositorySegura
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.domain.EstadoPrestamo
import ec.edu.bibliosec.domain.Libro
import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.security.AccesoDenegadoException
import ec.edu.bibliosec.security.AppLogger
import ec.edu.bibliosec.security.DatosSesion
import ec.edu.bibliosec.security.SessionStore
import ec.edu.bibliosec.security.ahoraMilis
import ec.edu.bibliosec.security.crearSesionSegura
import ec.edu.bibliosec.ui.AppState
import ec.edu.bibliosec.ui.Ruta
import ec.edu.bibliosec.ui.UiDataSourceLocal
import ec.edu.bibliosec.ui.segura.ComprobanteHtmlSegura
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Re-test F5: los payloads explotados en F3/F4 fallan en la variante segura. */
class SeguridadTest {

    private class Fixture(
        val database: BibliotecaDatabase,
        val sesion: SessionStore,
        val repos: Repositorios,
    )

    private fun fixture(): Fixture {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        BibliotecaDatabase.Schema.create(driver)
        val database = BibliotecaDatabase(driver)
        // JVM no tiene flavors: sembramos claves hasheadas para simular la app segura.
        DatabaseModule.sembrar(database, hashearClaves = true)
        val sesion = crearSesionSegura(Unit).also { it.limpiar() }
        return Fixture(
            database,
            sesion,
            Repositorios(
                auth = AuthRepositorySegura(database, sesion),
                libro = LibroRepositorySegura(database, sesion),
                prestamo = PrestamoRepositorySegura(database, sesion),
                resena = ResenaRepositorySegura(database),
            ),
        )
    }

    /** Parte 4: `AppState` corre las acciones en [scope]; las pruebas esperan su `Job`. */
    private fun estadoSeguro(f: Fixture, scope: CoroutineScope): AppState =
        AppState(UiDataSourceLocal(f.database, f.repos), esSeguro = true, scope = scope)

    // VULN-01 ---------------------------------------------------------------

    @Test
    fun `segura rechaza el payload OR 1=1 en login`() {
        val f = fixture()

        assertNull(f.repos.auth.login("' OR '1'='1' --", "cualquiera"))
        assertNull(f.sesion.leer())
    }

    @Test
    fun `segura rechaza el payload biblio1 comentario sin contrasena`() {
        val f = fixture()

        assertNull(f.repos.auth.login("biblio1'--", "cualquiera"))
    }

    @Test
    fun `segura autentica credenciales reales guardando solo userId rol y expiracion`() {
        val f = fixture()

        val usuario = f.repos.auth.login("lector1", "lector123")

        assertNotNull(usuario)
        assertEquals(Rol.LECTOR, usuario!!.rol)
        val datos = f.sesion.leer()
        assertNotNull(datos)
        assertEquals(usuario.id, datos!!.userId)
        assertEquals("LECTOR", datos.rol)
        assertTrue(datos.expiraEn > ahoraMilis())
        // No existe campo de contraseña en DatosSesion (VULN-05).
        assertFalse(datos.toString().contains("lector123"))
    }

    @Test
    fun `segura rechaza contrasena incorrecta`() {
        val f = fixture()
        assertNull(f.repos.auth.login("biblio1", "admin124"))
    }

    // VULN-02 ---------------------------------------------------------------

    @Test
    fun `segura no filtra libros restringidos con el payload del buscador`() {
        val f = fixture()

        val libros = f.repos.libro.buscar("%' OR restringido=1 --", Rol.LECTOR)

        // El payload se trata como texto literal: no filtra nada ni filtra credenciales.
        assertTrue(libros.none { it.restringido })
        assertTrue(f.repos.libro.buscar("a", Rol.LECTOR).isNotEmpty())
        assertTrue(f.repos.libro.buscar("a", Rol.LECTOR).none { it.restringido })
    }

    @Test
    fun `segura muestra restringidos solo al bibliotecario autenticado`() {
        val f = fixture()
        f.repos.auth.login("biblio1", "admin123")

        val libros = f.repos.libro.buscar("", Rol.BIBLIOTECARIO)

        assertEquals(3, libros.count { it.restringido })
    }

    // VULN-04 ---------------------------------------------------------------

    @Test
    fun `segura rechaza dias codigo y observacion invalidos`() {
        val f = fixture()
        val id = f.database.bibliotecaQueries.loginSeguro("lector1").executeAsOne().id

        assertThrows(IllegalArgumentException::class.java) {
            f.repos.prestamo.solicitar(1L, id, "E2024001", -5L, "obs")
        }
        assertThrows(IllegalArgumentException::class.java) {
            f.repos.prestamo.solicitar(1L, id, "E2024001", 9999L, "obs")
        }
        assertThrows(IllegalArgumentException::class.java) {
            f.repos.prestamo.solicitar(1L, id, "'; DROP--", 7L, "obs")
        }
        assertThrows(IllegalArgumentException::class.java) {
            f.repos.prestamo.solicitar(1L, id, "E2024001", 7L, "x".repeat(50_000))
        }
    }

    @Test
    fun `segura acepta una solicitud valida`() {
        val f = fixture()
        val id = f.database.bibliotecaQueries.loginSeguro("lector1").executeAsOne().id

        val prestamoId = f.repos.prestamo.solicitar(1L, id, "E2024001", 7L, "Observación válida")

        assertTrue(prestamoId > 0L)
    }

    // VULN-09 ---------------------------------------------------------------

    @Test
    fun `segura impide que un lector ejecute acciones de bibliotecario`() {
        val f = fixture()
        f.repos.auth.login("lector1", "lector123")

        assertThrows(AccesoDenegadoException::class.java) {
            f.repos.prestamo.actualizarEstado(1L, EstadoPrestamo.APROBADO)
        }
        assertThrows(AccesoDenegadoException::class.java) {
            f.repos.libro.registrar(
                ec.edu.bibliosec.domain.Libro(0, "978-84-01-9999-9", "Nuevo", "Autor", "Cat", 1, false),
            )
        }
    }

    @Test
    fun `segura permite acciones admin al bibliotecario`() {
        val f = fixture()
        f.repos.auth.login("biblio1", "admin123")

        f.repos.prestamo.actualizarEstado(1L, EstadoPrestamo.APROBADO)
        val libroId = f.repos.libro.registrar(
            ec.edu.bibliosec.domain.Libro(0, "978-84-01-9999-9", "Nuevo", "Autor", "Cat", 1, false),
        )

        assertTrue(libroId > 0L)
        assertEquals(
            EstadoPrestamo.APROBADO.name,
            f.database.bibliotecaQueries.prestamoPorId(1L).executeAsOne().estado,
        )
    }

    @Test
    fun `AppState segura bloquea login admin de lector y valida el formulario`() = runTest {
        val state = estadoSeguro(fixture(), this)

        state.loginAdmin("lector1", "lector123").join()
        assertEquals(Ruta.Login, state.ruta)
        assertTrue(state.mensaje.contains("Acceso denegado"))

        state.login("lector1", "lector123").join()
        assertEquals(Ruta.Catalogo, state.ruta)

        state.cambiarDias("-5")
        // La validación local corta antes de llamar a la fuente: no hay Job que esperar.
        assertNull(state.enviarPrestamo(1L))
        assertEquals(Ruta.Catalogo, state.ruta)
        assertTrue(state.mensaje.contains("entre 1 y 15"))
    }

    // VULN-03 y VULN-05 -----------------------------------------------------

    @Test
    fun `segura escapa el payload XSS en el comprobante`() {
        val payload = "<img src=x onerror=\"alert('XSS')\">"
        val html = ComprobanteHtmlSegura.construir("Libro", "Lector", 7L, payload, "PENDIENTE")

        assertFalse(html.contains(payload))
        assertTrue(html.contains("&lt;img"))
        assertTrue(html.contains("default-src 'none'"))
    }

    @Test
    fun `la sesion expirada no es vigente`() {
        val vencida = DatosSesion(1L, "LECTOR", ahoraMilis() - 1L)
        val vigente = DatosSesion(1L, "LECTOR", ahoraMilis() + 60_000L)

        assertFalse(vencida.vigente())
        assertTrue(vigente.vigente())
    }

    @Test
    fun `cerrar sesion limpia la sesion cifrada`() = runTest {
        val f = fixture()
        val state = estadoSeguro(f, this)
        state.login("lector1", "lector123").join()
        assertNotNull(f.sesion.leer())

        state.cerrarSesion()

        assertNull(f.sesion.leer())
        assertEquals(Ruta.Login, state.ruta)
    }

    @Test
    fun `AppLogger acepta mensajes fijos sin filtrar secretos`() {
        AppLogger.debug("TEST", "mensaje de prueba")
        AppLogger.error("TEST", "mensaje de prueba")
    }

    @Test
    fun `registrar libro como bibliotecario seguro persiste el libro`() = runTest {
        val f = fixture()
        val state = estadoSeguro(f, this)
        state.login("biblio1", "admin123").join()
        val antes = f.database.bibliotecaQueries.contarLibros().executeAsOne()

        val registro = state.registrarLibro("I-004", "Nuevo libro", "Autor", "Cat", 2, false)
        assertNotNull(registro)
        registro!!.join()

        val despues = f.database.bibliotecaQueries.contarLibros().executeAsOne()
        assertEquals(antes + 1, despues)
        assertTrue(state.mensaje.contains("registrado"))
    }

    @Test
    fun `segura rechaza registrar libro con campos invalidos`() {
        val f = fixture()
        f.repos.auth.login("biblio1", "admin123")

        assertThrows(IllegalArgumentException::class.java) {
            f.repos.libro.registrar(Libro(0, "' OR 1=1 --", "Libro", "Autor", "Cat", 1, false))
        }
        assertThrows(IllegalArgumentException::class.java) {
            f.repos.libro.registrar(Libro(0, "978-84-01-9999-9", "  ", "Autor", "Cat", 1, false))
        }
    }

    @Test
    fun `segura rechaza una resena demasiado larga`() {
        val f = fixture()
        val id = f.database.bibliotecaQueries.loginSeguro("lector1").executeAsOne().id

        assertThrows(IllegalArgumentException::class.java) {
            f.repos.resena.agregar(1L, id, "x".repeat(201), "2026-12-01T12:00:00Z")
        }
    }
}
