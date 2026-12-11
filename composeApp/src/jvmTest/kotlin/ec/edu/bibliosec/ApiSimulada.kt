package ec.edu.bibliosec

import ec.edu.bibliosec.data.remoto.ApiClient
import ec.edu.bibliosec.data.remoto.ClienteFlavor
import ec.edu.bibliosec.data.remoto.ErrorDto
import ec.edu.bibliosec.data.remoto.LibroDto
import ec.edu.bibliosec.data.remoto.LoginPeticion
import ec.edu.bibliosec.data.remoto.LoginRespuesta
import ec.edu.bibliosec.data.remoto.NuevoLibro
import ec.edu.bibliosec.data.remoto.PrestamoDto
import ec.edu.bibliosec.data.remoto.SolicitudPrestamo
import ec.edu.bibliosec.data.remoto.UiDataSourceApi
import ec.edu.bibliosec.data.remoto.UsuarioDto
import ec.edu.bibliosec.data.segura.ClienteSeguro
import ec.edu.bibliosec.data.vulnerable.ClienteVulnerable
import ec.edu.bibliosec.data.vulnerable.SesionVulnerable
import ec.edu.bibliosec.data.vulnerable.crearSesionVulnerable
import ec.edu.bibliosec.security.SessionStore
import ec.edu.bibliosec.security.crearSesionSegura
import ec.edu.bibliosec.ui.AppState
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * Doble de prueba de la API BiblioSec (server/) sobre `MockEngine`: la app
 * pasa por su cliente Ktor real, sin red ni servidor. Reproduce solo las
 * reglas que verifican las pruebas de la app:
 *  - segura: exige `Bearer`, oculta los restringidos al lector, responde 403
 *    en rutas de bibliotecario y ante un `usuarioId` ajeno (BOLA) y emite
 *    tokens con expiración.
 *  - vulnerable: no pide token, confía en el `usuarioId` del cliente y
 *    devuelve la contraseña en el login (VULN-05).
 * La explotación real de SQLi/XSS se prueba en server/tests con PostgreSQL.
 */
class ApiSimulada(private val segura: Boolean) {

    data class Peticion(
        val metodo: HttpMethod,
        val ruta: String,
        val query: Map<String, String>,
        val autorizacion: String?,
        val cuerpo: String,
    )

    private data class Cuenta(val usuario: UsuarioDto, val clave: String)

    /** Las peticiones que envió la app, en orden, para inspeccionarlas en las pruebas. */
    val peticiones = mutableListOf<Peticion>()

    val sesionSegura: SessionStore = crearSesionSegura(Unit).also { it.limpiar() }
    val sesionVulnerable: SesionVulnerable = crearSesionVulnerable(Unit)

    private val cuentas = listOf(
        Cuenta(UsuarioDto(1, "lector1", "LECTOR", "E2024001", "Ana Lectora"), "lector123"),
        Cuenta(UsuarioDto(2, "lector2", "LECTOR", "E2024002", "Luis Lector"), "lector456"),
        Cuenta(UsuarioDto(3, "biblio1", "BIBLIOTECARIO", null, "Berta Bibliotecaria"), "admin123"),
    )

    private val libros = mutableListOf(
        LibroDto(1, "978-0132350884", "Clean Code", "Robert C. Martin", "Software", 3, false),
        LibroDto(2, "978-0201633610", "Design Patterns", "Gamma et al.", "Software", 2, false),
        LibroDto(3, "I-001", "Manual interno", "Biblioteca", "Interno", 1, true),
    )

    private val prestamos = mutableListOf(
        PrestamoDto(1, 1, 1, "E2024001", 7, "Primer préstamo", "PENDIENTE", "2026-12-01T12:00:00Z"),
        PrestamoDto(2, 2, 2, "E2024002", 5, "Otro lector", "APROBADO", "2026-12-02T12:00:00Z"),
    )

    val motor = MockEngine { solicitud ->
        val peticion = Peticion(
            metodo = solicitud.method,
            ruta = solicitud.url.encodedPath,
            query = solicitud.url.parameters.entries().associate { it.key to it.value.first() },
            autorizacion = solicitud.headers[HttpHeaders.Authorization],
            cuerpo = solicitud.body.toByteArray().decodeToString(),
        )
        peticiones += peticion
        val (estado, json) = atender(peticion)
        respond(json, estado, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    /** La misma composición que `ServiceLocator.crearFuenteApi`, con este motor. */
    fun fuente(): UiDataSourceApi {
        val cliente: ClienteFlavor =
            if (segura) ClienteSeguro(sesionSegura) else ClienteVulnerable(sesionVulnerable)
        return UiDataSourceApi(ApiClient("http://api.test", motor, cliente::token), cliente)
    }

    fun estado(scope: CoroutineScope): AppState = AppState(fuente(), esSeguro = segura, scope = scope)

    fun peticionesA(metodo: HttpMethod, ruta: String): List<Peticion> =
        peticiones.filter { it.metodo == metodo && it.ruta == ruta }

    @Suppress("ReturnCount") // cláusulas de guarda: login, token y BOLA, como en la API real
    private fun atender(p: Peticion): Pair<HttpStatusCode, String> {
        if (p.metodo == HttpMethod.Post && p.ruta == "/auth/login") return login(p.cuerpo)
        val usuario = usuarioDelToken(p.autorizacion)
        if (segura && usuario == null) return fallo(HttpStatusCode.Unauthorized, "Token inválido o vencido")
        val esBibliotecario = usuario?.rol == "BIBLIOTECARIO"
        val idPedido = p.query["usuarioId"]?.toLongOrNull()
            ?: objeto(p.cuerpo)?.get("usuarioId")?.jsonPrimitive?.longOrNull
        // BOLA: la API segura toma el usuario del token y rechaza uno ajeno.
        if (segura && idPedido != null && idPedido != usuario?.id) return fallo(HttpStatusCode.Forbidden, "Prohibido")
        val soloBibliotecario = segura && !esBibliotecario
        return when {
            p.metodo == HttpMethod.Get && p.ruta == "/libros" ->
                ok(libros.filter { esBibliotecario || !it.restringido })
            p.metodo == HttpMethod.Post && p.ruta == "/libros" ->
                if (soloBibliotecario) fallo(HttpStatusCode.Forbidden, "Acceso denegado") else registrar(p.cuerpo)
            p.metodo == HttpMethod.Get && p.ruta.matches(LIBRO) ->
                libros.find { "/libros/${it.id}" == p.ruta }?.let { ok(it) } ?: noExiste()
            p.metodo == HttpMethod.Get && p.ruta == "/prestamos/pendientes" ->
                if (soloBibliotecario) fallo(HttpStatusCode.Forbidden, "Acceso denegado")
                else ok(prestamos.filter { it.estado == "PENDIENTE" })
            p.metodo == HttpMethod.Get && p.ruta == "/prestamos/aprobados" ->
                if (soloBibliotecario) fallo(HttpStatusCode.Forbidden, "Acceso denegado")
                else ok(prestamos.filter { it.estado == "APROBADO" })
            p.metodo == HttpMethod.Get && p.ruta == "/prestamos" -> {
                val de = if (segura) usuario?.id else idPedido
                ok(prestamos.filter { de == null || it.usuarioId == de })
            }
            p.metodo == HttpMethod.Get && p.ruta.matches(PRESTAMO) ->
                prestamos.find { "/prestamos/${it.id}" == p.ruta }?.let { ok(it) } ?: noExiste()
            p.metodo == HttpMethod.Post && p.ruta == "/prestamos" -> solicitar(p.cuerpo, usuario?.id)
            else -> noExiste()
        }
    }

    private fun login(cuerpo: String): Pair<HttpStatusCode, String> {
        val datos = JSON.decodeFromString<LoginPeticion>(cuerpo)
        val cuenta = cuentas.firstOrNull { it.usuario.username == datos.username && it.clave == datos.password }
            ?: return fallo(HttpStatusCode.Unauthorized, "Credenciales inválidas")
        val usuario = if (segura) cuenta.usuario else cuenta.usuario.copy(password = cuenta.clave)
        val expira = if (segura) "2099-01-01T00:00:00Z" else null
        return ok(LoginRespuesta(token = "token-${usuario.id}", usuario = usuario, expiraEn = expira))
    }

    private fun registrar(cuerpo: String): Pair<HttpStatusCode, String> {
        val nuevo = JSON.decodeFromString<NuevoLibro>(cuerpo)
        val libro = LibroDto(
            id = libros.maxOf { it.id } + 1,
            isbn = nuevo.isbn,
            titulo = nuevo.titulo,
            autor = nuevo.autor,
            categoria = nuevo.categoria,
            copiasDisponibles = nuevo.copiasDisponibles,
            restringido = nuevo.restringido,
        )
        libros += libro
        return ok(libro, HttpStatusCode.Created)
    }

    private fun solicitar(cuerpo: String, delToken: Long?): Pair<HttpStatusCode, String> {
        val solicitud = JSON.decodeFromString<SolicitudPrestamo>(cuerpo)
        val prestamo = PrestamoDto(
            id = prestamos.maxOf { it.id } + 1,
            libroId = solicitud.libroId,
            // Segura: el dueño sale del token. Vulnerable: del cuerpo (VULN-09).
            usuarioId = if (segura) delToken else solicitud.usuarioId,
            codigoEstudiante = solicitud.codigoEstudiante,
            dias = solicitud.dias,
            observacion = solicitud.observacion,
            fechaSolicitud = "2026-12-11T12:00:00Z",
        )
        prestamos += prestamo
        return ok(prestamo, HttpStatusCode.Created)
    }

    private fun usuarioDelToken(autorizacion: String?): UsuarioDto? {
        val id = autorizacion?.removePrefix("Bearer ")?.removePrefix("token-")?.toLongOrNull() ?: return null
        return cuentas.firstOrNull { it.usuario.id == id }?.usuario
    }

    private fun objeto(cuerpo: String): JsonObject? =
        cuerpo.takeIf { it.isNotBlank() }?.let { JSON.parseToJsonElement(it).jsonObject }

    private inline fun <reified T> ok(valor: T, estado: HttpStatusCode = HttpStatusCode.OK) =
        estado to JSON.encodeToString(valor)

    private fun fallo(estado: HttpStatusCode, mensaje: String) = estado to JSON.encodeToString(ErrorDto(mensaje))

    private fun noExiste() = fallo(HttpStatusCode.NotFound, "No encontrado")

    private companion object {
        val JSON = ApiClient.JSON_API
        val LIBRO = Regex("/libros/\\d+")
        val PRESTAMO = Regex("/prestamos/\\d+")
    }
}
