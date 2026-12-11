package ec.edu.bibliosec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ec.edu.bibliosec.di.ServiceLocator
import io.ktor.client.engine.android.Android

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Parte 4: los datos vienen de la API; la URL depende del flavor y del tipo
        // de build (BuildConfig.API_URL, validada en composeApp/build.gradle.kts).
        val source = ServiceLocator.fuenteApi(applicationContext, BuildConfig.API_URL) { Android.create() }
        val resumen = "API: ${BuildConfig.API_URL}"

        setContent {
            App(
                source = source,
                resumen = resumen,
                esSeguro = ServiceLocator.esSeguro,
            )
        }
    }
}
