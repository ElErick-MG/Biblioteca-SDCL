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
}
