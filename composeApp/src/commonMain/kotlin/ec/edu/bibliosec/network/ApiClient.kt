package ec.edu.bibliosec.network

import ec.edu.bibliosec.network.dto.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

class ApiClient(
    baseUrl: String,
    private val sessionManager: SessionManager
) {

    private val servidor = baseUrl.trimEnd('/')

    private val client = HttpClient {

        expectSuccess = false

        // Evitar redirecciones inesperadas
        followRedirects = false

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = false
                }
            )
        }

        install(HttpTimeout) {
            requestTimeoutMillis = ApiConfig.REQUEST_TIMEOUT
            connectTimeoutMillis = ApiConfig.CONNECT_TIMEOUT
            socketTimeoutMillis = ApiConfig.SOCKET_TIMEOUT
        }
    }

    // ==========================================
    // MANEJO DE RESPUESTAS
    // ==========================================

    private suspend inline fun <reified T> procesarRespuesta(
        response: HttpResponse
    ): T {

        if (response.status.value in 200..299) {
            return response.body<T>()
        }

        val mensaje = try {
            response.body<ErrorDto>().error
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            "Error de comunicacion con el servidor"
        }

        throw ApiException(
            statusCode = response.status.value,
            message = mensaje
        )
    }

    private fun tokenRequerido(): String {

        return sessionManager.obtenerToken()
            ?: throw ApiException(
                statusCode = 401,
                message = "Debes iniciar sesion"
            )
    }

    // ==========================================
    // ESTADO DEL SERVIDOR
    // ==========================================

    suspend fun health(): HealthDto {

        val response = client.get(
            "$servidor/api/health"
        )

        return procesarRespuesta(response)
    }

    // ==========================================
    // AUTENTICACION
    // ==========================================

    suspend fun login(
        username: String,
        password: String
    ): LoginResponse {

        sessionManager.cerrarSesion()

        val response = client.post(
            "$servidor/api/auth/login"
        ) {
            contentType(ContentType.Application.Json)

            setBody(
                LoginRequest(
                    username = username,
                    password = password
                )
            )
        }

        val resultado =
            procesarRespuesta<LoginResponse>(response)

        sessionManager.guardarToken(resultado.token)

        return resultado
    }

    suspend fun obtenerUsuarioActual(): UsuarioDto {

        val response = client.get(
            "$servidor/api/auth/me"
        ) {
            bearerAuth(tokenRequerido())
        }

        return procesarRespuesta(response)
    }

    fun cerrarSesion() {
        sessionManager.cerrarSesion()
    }

    // ==========================================
    // CATALOGO DE LIBROS
    // ==========================================

    suspend fun buscarLibros(
        consulta: String = ""
    ): List<LibroDto> {

        val response = client.get(
            "$servidor/api/libros"
        ) {
            parameter("q", consulta)
        }

        return procesarRespuesta(response)
    }

    suspend fun obtenerLibro(
        libroId: Long
    ): LibroDto {

        val response = client.get(
            "$servidor/api/libros/$libroId"
        )

        return procesarRespuesta(response)
    }

    // ==========================================
    // PRESTAMOS DEL LECTOR
    // ==========================================

    suspend fun crearPrestamo(
        libroId: Long,
        dias: Long,
        observacion: String? = null
    ): PrestamoDto {

        val response = client.post(
            "$servidor/api/prestamos"
        ) {
            bearerAuth(tokenRequerido())

            contentType(ContentType.Application.Json)

            setBody(
                CrearPrestamoRequest(
                    libroId = libroId,
                    dias = dias,
                    observacion = observacion
                )
            )
        }

        return procesarRespuesta(response)
    }

    suspend fun obtenerMisPrestamos(): List<PrestamoDto> {

        val response = client.get(
            "$servidor/api/prestamos/mis-prestamos"
        ) {
            bearerAuth(tokenRequerido())
        }

        return procesarRespuesta(response)
    }

    // ==========================================
    // RESENAS
    // ==========================================

    suspend fun obtenerResenas(
        libroId: Long
    ): List<ResenaDto> {

        val response = client.get(
            "$servidor/api/libros/$libroId/resenas"
        )

        return procesarRespuesta(response)
    }

    suspend fun crearResena(
        libroId: Long,
        comentario: String
    ): ResenaDto {

        val response = client.post(
            "$servidor/api/libros/$libroId/resenas"
        ) {
            bearerAuth(tokenRequerido())

            contentType(ContentType.Application.Json)

            setBody(
                CrearResenaRequest(
                    comentario = comentario
                )
            )
        }

        return procesarRespuesta(response)
    }

    // ==========================================
    // ADMINISTRACION
    // ==========================================

    suspend fun obtenerLibrosAdmin(): List<LibroDto> {

        val response = client.get(
            "$servidor/api/admin/libros"
        ) {
            bearerAuth(tokenRequerido())
        }

        return procesarRespuesta(response)
    }

    suspend fun obtenerPrestamosPendientes():
        List<PrestamoDto> {

        val response = client.get(
            "$servidor/api/admin/prestamos/pendientes"
        ) {
            bearerAuth(tokenRequerido())
        }

        return procesarRespuesta(response)
    }

    suspend fun obtenerPrestamosAprobados():
        List<PrestamoDto> {

        val response = client.get(
            "$servidor/api/admin/prestamos/aprobados"
        ) {
            bearerAuth(tokenRequerido())
        }

        return procesarRespuesta(response)
    }

    suspend fun actualizarEstadoPrestamo(
        prestamoId: Long,
        estado: String
    ): PrestamoDto {

        val response = client.patch(
            "$servidor/api/admin/prestamos/$prestamoId/estado"
        ) {
            bearerAuth(tokenRequerido())

            contentType(ContentType.Application.Json)

            setBody(
                ActualizarEstadoPrestamoRequest(
                    estado = estado
                )
            )
        }

        return procesarRespuesta(response)
    }

    // ==========================================
    // LIBERAR RECURSOS
    // ==========================================

    fun close() {
        sessionManager.cerrarSesion()
        client.close()
    }
}