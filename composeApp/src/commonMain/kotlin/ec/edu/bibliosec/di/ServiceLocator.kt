package ec.edu.bibliosec.di

import ec.edu.bibliosec.data.remoto.ApiClient
import ec.edu.bibliosec.data.remoto.ClienteFlavor
import ec.edu.bibliosec.data.remoto.UiDataSourceApi
import ec.edu.bibliosec.data.segura.ClienteSeguro
import ec.edu.bibliosec.data.vulnerable.ClienteVulnerable
import ec.edu.bibliosec.data.vulnerable.crearSesionVulnerable
import ec.edu.bibliosec.security.crearSesionSegura
import ec.edu.bibliosec.ui.UiDataSource
import io.ktor.client.engine.HttpClientEngine

/**
 * Punto de composición de la aplicación.
 *
 * Los datos vienen de la API BiblioSec (server/: Python + Flask + PostgreSQL).
 * Según el flavor se inyecta [ClienteVulnerable] (sesión en texto plano, envía
 * su `usuarioId`) o [ClienteSeguro] (token en EncryptedSharedPreferences).
 */
object ServiceLocator {

    val esSeguro: Boolean get() = secureMode

    private var fuenteApi: UiDataSource? = null

    /**
     * Una sola instancia (y un solo HttpClient) por proceso, aunque la Activity
     * se recree. `context` debe ser el de la aplicación.
     */
    fun fuenteApi(context: Any, apiUrl: String, motor: () -> HttpClientEngine): UiDataSource =
        fuenteApi ?: crearFuenteApi(context, apiUrl, motor()).also { fuenteApi = it }

    fun crearFuenteApi(context: Any, apiUrl: String, motor: HttpClientEngine): UiDataSource {
        val cliente: ClienteFlavor = if (secureMode) {
            ClienteSeguro(crearSesionSegura(context))
        } else {
            ClienteVulnerable(crearSesionVulnerable(context))
        }
        return UiDataSourceApi(ApiClient(apiUrl, motor, cliente::token), cliente)
    }
}
