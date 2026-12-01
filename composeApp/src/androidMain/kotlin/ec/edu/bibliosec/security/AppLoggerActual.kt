package ec.edu.bibliosec.security

import android.util.Log
import ec.edu.bibliosec.BuildConfig

/** VULN-07: los mensajes son literales fijos y solo se emiten en builds debug. */
actual fun registrarDebug(tag: String, message: String) {
    if (BuildConfig.DEBUG) Log.d(tag, message)
}

actual fun registrarError(tag: String, message: String) {
    if (BuildConfig.DEBUG) Log.e(tag, message)
}
