package ec.edu.bibliosec.security

/**
 * Escape HTML básico usado por el comprobante y las reseñas.
 *
 * F2: se aplica al construir el HTML del comprobante para no introducir XSS
 * en la propia andamiaje de UI. F3 conservará una variante vulnerable que
 * omite este escape y F5 lo convertirá en el control oficial (VULN-03).
 */
object HtmlSanitizer {
    fun escape(input: String): String = buildString(input.length) {
        for (c in input) {
            append(
                when (c) {
                    '&' -> "&amp;"
                    '<' -> "&lt;"
                    '>' -> "&gt;"
                    '\"' -> "&quot;"
                    '\'' -> "&#39;"
                    else -> c
                },
            )
        }
    }

    /**
     * Inverso exacto de [escape] (parte 4). La API segura devuelve las reseñas
     * escapadas para cualquier cliente HTML; la app las muestra con `Text`, que
     * nunca interpreta HTML, así que las decodifica para no mostrar `&lt;`.
     * `&amp;` va al final para que `&amp;lt;` quede como el texto literal `&lt;`.
     * Prohibido pasar el resultado a un WebView o a HTML sin volver a escapar.
     */
    fun unescape(input: String): String = input
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&amp;", "&")
}
