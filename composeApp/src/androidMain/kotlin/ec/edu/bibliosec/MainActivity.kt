package ec.edu.bibliosec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ec.edu.bibliosec.data.DatabaseModule
import ec.edu.bibliosec.data.DriverFactory
import ec.edu.bibliosec.di.ServiceLocator
import ec.edu.bibliosec.network.ApiConfig

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = ServiceLocator.crearDatabase(
            DriverFactory(this)
        )

        val baseUrl = if (
            ServiceLocator.esSeguro && BuildConfig.DEBUG
        ) {
            ApiConfig.EMULATOR_BASE_URL
        } else {
            null
        }

        if (ServiceLocator.esSeguro && !BuildConfig.DEBUG) {

            // La variante release requiere un backend HTTPS.
            // Todavia no se ha configurado ese entorno.

            setContent {
                androidx.compose.material3.Text(
                    "Backend HTTPS pendiente de configuracion"
                )
            }

            return
        }

        ServiceLocator.inicializar(
            context = this,
            database = database,
            baseUrl = baseUrl
        )

        val resumen = DatabaseModule.resumen(database)

        setContent {
            App(
                database = database,
                resumen = resumen,
                esSeguro = ServiceLocator.esSeguro
            )
        }
    }

    override fun onDestroy() {

        if (isFinishing) {
            ServiceLocator.liberarRecursosRemotos()
        }

        super.onDestroy()
    }
}