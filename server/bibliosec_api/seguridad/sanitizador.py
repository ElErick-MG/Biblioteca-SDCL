"""Escape HTML de salida (VULN-03), mismo mapeo que HtmlSanitizer.kt.

Se usa al devolver reseñas: aunque un cliente inserte el comentario en un
WebView o en una página, el HTML no se interpreta. Se aplica a la salida y no
a la entrada, así la BD guarda el texto original (ya validado).
"""

_REEMPLAZOS = {
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
}


def escapar(texto):
    return "".join(_REEMPLAZOS.get(c, c) for c in texto)
