package ec.edu.bibliosec.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

actual fun ahoraMilis(): Long = System.currentTimeMillis()

actual fun crearSesionSegura(context: Any): SessionStore =
    SesionEncriptadaAndroid(context as Context)

/** VULN-05: EncryptedSharedPreferences con MasterKey en Android Keystore. */
private class SesionEncriptadaAndroid(context: Context) : SessionStore {

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "bibliosec_sesion_segura",
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    override fun guardar(datos: DatosSesion) {
        prefs.edit()
            .putLong("userId", datos.userId)
            .putString("rol", datos.rol)
            .putLong("expiraEn", datos.expiraEn)
            // Parte 4: el JWT de la API, cifrado con AES-256-GCM como el resto.
            .putString("token", datos.token)
            .apply()
    }

    override fun leer(): DatosSesion? {
        val userId = if (prefs.contains("userId")) prefs.getLong("userId", 0L) else return null
        return DatosSesion(
            userId = userId,
            rol = prefs.getString("rol", "").orEmpty(),
            expiraEn = prefs.getLong("expiraEn", 0L),
            token = prefs.getString("token", "").orEmpty(),
        )
    }

    override fun limpiar() {
        prefs.edit().clear().apply()
    }
}
