package ec.edu.bibliosec.network

import kotlinx.coroutines.flow.MutableStateFlow

class SessionManager {

    private val token = MutableStateFlow<String?>(null)

    fun guardarToken(valor: String) {

        require(valor.isNotBlank()) {
            "El token no puede estar vacio"
        }

        token.value = valor
    }

    fun obtenerToken(): String? {
        return token.value
    }

    fun tieneSesion(): Boolean {
        return token.value != null
    }

    fun cerrarSesion() {
        token.value = null
    }
}