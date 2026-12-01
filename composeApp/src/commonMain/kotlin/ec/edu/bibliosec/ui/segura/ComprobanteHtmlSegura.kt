package ec.edu.bibliosec.ui.segura

import ec.edu.bibliosec.security.HtmlSanitizer

/** HTML del comprobante seguro (VULN-03): escape + CSP + WebView sin JS. */
object ComprobanteHtmlSegura {

    fun construir(
        libro: String,
        usuario: String,
        dias: Long,
        observacion: String,
        estado: String,
    ): String = """
        <html><head><meta charset="utf-8">
        <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'">
        <style>body{font-family:sans-serif;padding:16px}.t{border:1px solid #888;border-radius:8px;padding:12px}</style>
        </head><body><div class="t">
        <h2>Comprobante de préstamo</h2>
        <p><b>Libro:</b> ${HtmlSanitizer.escape(libro)}</p>
        <p><b>Lector:</b> ${HtmlSanitizer.escape(usuario)}</p>
        <p><b>Días:</b> $dias</p>
        <p><b>Estado:</b> ${HtmlSanitizer.escape(estado)}</p>
        <p><b>Observación:</b> ${HtmlSanitizer.escape(observacion)}</p>
        </div></body></html>
    """.trimIndent()

    fun reseñas(comentarios: List<String>): String = """
        <html><head><meta charset="utf-8">
        <meta http-equiv="Content-Security-Policy" content="default-src 'none'">
        </head><body>
        ${comentarios.joinToString("\n") { "<p>${HtmlSanitizer.escape(it)}</p>" }}
        </body></html>
    """.trimIndent()
}
