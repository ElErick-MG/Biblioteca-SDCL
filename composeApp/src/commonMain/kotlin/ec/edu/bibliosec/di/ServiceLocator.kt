package ec.edu.bibliosec.di

import ec.edu.bibliosec.data.DatabaseModule
import ec.edu.bibliosec.data.DriverFactory
import ec.edu.bibliosec.data.repo.Repositorios
import ec.edu.bibliosec.data.remote.AuthRepositoryRemoto
import ec.edu.bibliosec.data.vulnerable.AuthRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.LibroRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.PrestamoRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.ResenaRepositoryVulnerable
import ec.edu.bibliosec.data.vulnerable.crearSesionVulnerable
import ec.edu.bibliosec.db.BibliotecaDatabase
import ec.edu.bibliosec.network.ApiClient
import ec.edu.bibliosec.network.SessionManager

/**
 * Punto de composicion de BiblioSec.
 *
 * Vulnerable: repositorios locales originales.
 * Segura: cliente remoto conectado al backend.
 */
object ServiceLocator {

    val esSeguro: Boolean
        get() = secureMode

    private var repositorios: Repositorios? = null

    private var sessionManager: SessionManager? = null

    private var apiClient: ApiClient? = null

    private var authRemoto: AuthRepositoryRemoto? = null

    fun crearDatabase(
        driverFactory: DriverFactory
    ): BibliotecaDatabase =
        DatabaseModule.crear(driverFactory)

    fun inicializar(
        context: Any,
        database: BibliotecaDatabase,
        baseUrl: String? = null
    ) {

        if (esSeguro) {

            val url = requireNotNull(baseUrl) {
                "Se requiere una URL para el backend seguro"
            }

            if (apiClient == null) {

                val sesion = SessionManager()

                val cliente = ApiClient(
                    baseUrl = url,
                    sessionManager = sesion
                )

                sessionManager = sesion
                apiClient = cliente

                authRemoto = AuthRepositoryRemoto(
                    apiClient = cliente
                )
            }

            repositorios = null

        } else {

            liberarRecursosRemotos()

            repositorios = Repositorios(
                auth = AuthRepositoryVulnerable(
                    crearSesionVulnerable(context)
                ),
                libro = LibroRepositoryVulnerable(database),
                prestamo = PrestamoRepositoryVulnerable(database),
                resena = ResenaRepositoryVulnerable(database)
            )
        }
    }

    fun repositoriosActuales(): Repositorios? =
        repositorios

    fun obtenerApiClient(): ApiClient =
        checkNotNull(apiClient) {
            "El cliente remoto no esta inicializado"
        }

    fun obtenerAuthRemoto(): AuthRepositoryRemoto =
        checkNotNull(authRemoto) {
            "El repositorio remoto no esta inicializado"
        }

    fun tieneSesionRemota(): Boolean =
        sessionManager?.tieneSesion() == true

    fun cerrarSesionRemota() {
        sessionManager?.cerrarSesion()
    }

    fun liberarRecursosRemotos() {

        apiClient?.close()

        apiClient = null
        authRemoto = null
        sessionManager = null
    }
}