package ec.edu.bibliosec.data.remoto

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

/** La API respondió con un código de error; `message` es el texto que envió. */
class ApiException(val codigo: Int, mensaje: String) : Exception(mensaje)

/** No hubo respuesta: sin red, servidor apagado, DNS o tiempo agotado. */
class SinConexionException(causa: Throwable) : Exception("No se pudo conectar con el servidor", causa)

/**
 * Cliente HTTP de la API BiblioSec (parte 4), común a los dos flavors.
 *
 * Es neutral: no decide qué token usar ni si se envía el `usuarioId`; eso lo
 * deciden `ClienteSeguro` y `ClienteVulnerable`. El motor se inyecta: `Android`
 * (HttpURLConnection) en la app y `MockEngine` en las pruebas. No instala el plugin de logging, así
 * que ni el token ni las contraseñas pasan por logcat desde aquí.
 */
class ApiClient(
    baseUrl: String,
    engine: HttpClientEngine,
    private val token: () -> String?,
) {
    private val base = baseUrl.trimEnd('/')

    private val http = HttpClient(engine) {
        expectSuccess = false
        install(ContentNegotiation) { json(JSON_API) }
        install(HttpTimeout) {
            connectTimeoutMillis = TIEMPO_CONEXION_MS
            // Render (plan gratuito) tarda en despertar: se da margen a la primera respuesta.
            requestTimeoutMillis = TIEMPO_PETICION_MS
        }
    }

    suspend fun login(username: String, password: String): LoginRespuesta = llamar {
        http.post("$base/auth/login") { json(LoginPeticion(username, password)) }
    }

    suspend fun libros(q: String): List<LibroDto> = llamar {
        // `parameter` codifica la consulta: un payload como %' OR ... viaja intacto.
        http.get("$base/libros") { autorizar(); parameter("q", q) }
    }

    suspend fun libro(id: Long): LibroDto = llamar { http.get("$base/libros/$id") { autorizar() } }

    suspend fun registrarLibro(libro: NuevoLibro): LibroDto = llamar {
        http.post("$base/libros") { autorizar(); json(libro) }
    }

    suspend fun prestamos(usuarioId: Long?): List<PrestamoDto> = llamar {
        http.get("$base/prestamos") {
            autorizar()
            if (usuarioId != null) parameter("usuarioId", usuarioId)
        }
    }

    suspend fun prestamo(id: Long): PrestamoDto = llamar { http.get("$base/prestamos/$id") { autorizar() } }

    suspend fun solicitar(solicitud: SolicitudPrestamo): PrestamoDto = llamar {
        http.post("$base/prestamos") { autorizar(); json(solicitud) }
    }

    suspend fun pendientes(): List<PrestamoDto> = llamar { http.get("$base/prestamos/pendientes") { autorizar() } }

    suspend fun aprobados(): List<PrestamoDto> = llamar { http.get("$base/prestamos/aprobados") { autorizar() } }

    suspend fun cambiarEstado(id: Long, estado: String): PrestamoDto = llamar {
        http.patch("$base/prestamos/$id/estado") { autorizar(); json(CambioEstado(estado)) }
    }

    suspend fun resenas(libroId: Long): List<ResenaDto> = llamar {
        http.get("$base/libros/$libroId/resenas") { autorizar() }
    }

    suspend fun agregarResena(libroId: Long, resena: NuevaResena): ResenaDto = llamar {
        http.post("$base/libros/$libroId/resenas") { autorizar(); json(resena) }
    }

    fun cerrar() = http.close()

    private fun HttpRequestBuilder.autorizar() {
        token()?.takeIf { it.isNotBlank() }?.let { bearerAuth(it) }
    }

    private inline fun <reified T> HttpRequestBuilder.json(cuerpo: T) {
        contentType(ContentType.Application.Json)
        setBody(cuerpo)
    }

    /** Convierte la respuesta en `T` o en una excepción con el mensaje de la API. */
    @Suppress("TooGenericExceptionCaught") // cualquier fallo de red se informa igual a la UI
    private suspend inline fun <reified T> llamar(peticion: () -> HttpResponse): T {
        val respuesta = try {
            peticion()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw SinConexionException(e)
        }
        if (respuesta.status.isSuccess()) return respuesta.body()
        val mensaje = runCatching { respuesta.body<ErrorDto>().error }.getOrNull()
        throw ApiException(respuesta.status.value, mensaje ?: respuesta.status.description)
    }

    companion object {
        const val TIEMPO_CONEXION_MS = 15_000L
        const val TIEMPO_PETICION_MS = 60_000L

        val JSON_API = Json {
            ignoreUnknownKeys = true
            // Un usuarioId null no se envía: la app segura nunca manda el campo.
            explicitNulls = false
            encodeDefaults = true
        }
    }
}
