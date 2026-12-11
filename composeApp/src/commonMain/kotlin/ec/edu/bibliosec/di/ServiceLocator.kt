package ec.edu.bibliosec.di

import ec.edu.bibliosec.data.DatabaseModule
import ec.edu.bibliosec.data.DriverFactory
import ec.edu.bibliosec.data.repo.Repositorios
import ec.edu.bibliosec.data.segura.AuthRepositorySegura
import ec.edu.bibliosec.data.segura.LibroRepositorySegura
import ec.edu.bibliosec.data.segura.PrestamoRepositorySegura
import ec.edu.bibliosec.data.segura.ResenaRepositorySegura
import ec.edu.bibliosec.data.vulnerable.AuthRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.LibroRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.PrestamoRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.ResenaRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.crearSesionVulnerable
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.security.crearSesionSegura
import ec.edu.bibliosec.data.remoto.ApiClient
import ec.edu.bibliosec.data.remoto.ClienteFlavor
import ec.edu.bibliosec.data.remoto.UiDataSourceApi
import ec.edu.bibliosec.data.segura.ClienteSeguro
import ec.edu.bibliosec.data.vulnerable.ClienteVulnerable
import ec.edu.bibliosec.ui.UiDataSource
import io.ktor.client.engine.HttpClientEngine

/**
 * Punto de composición de la aplicación.
 *
 * F3: en el flavor vulnerable inyecta los repositorios inseguros.
 * F5: en el flavor segura inyectará los repositorios con controles.
 */
object ServiceLocator {

    val esSeguro: Boolean get() = secureMode

    private var repositorios: Repositorios? = null

    fun crearDatabase(driverFactory: DriverFactory): BibliotecaDatabase =
        DatabaseModule.crear(driverFactory)

    /** Debe llamarse al arrancar, antes de crear la UI. */
    fun inicializar(context: Any, database: BibliotecaDatabase) {
        repositorios = if (secureMode) {
            val sesion = crearSesionSegura(context)
            Repositorios(
                auth = AuthRepositorySegura(database, sesion),
                libro = LibroRepositorySegura(database, sesion),
                prestamo = PrestamoRepositorySegura(database, sesion),
                resena = ResenaRepositorySegura(database),
            )
        } else {
            Repositorios(
                auth = AuthRepositoryVulnerable(crearSesionVulnerable(context)),
                libro = LibroRepositoryVulnerable(database),
                prestamo = PrestamoRepositoryVulnerable(database),
                resena = ResenaRepositoryVulnerable(database),
            )
        }
    }

    fun repositoriosActuales(): Repositorios? = repositorios

    private var fuenteApi: UiDataSource? = null

    /**
     * Parte 4: la app usa la API. Una sola instancia (y un solo HttpClient) por
     * proceso, aunque la Activity se recree. `context` debe ser el de la aplicación.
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
