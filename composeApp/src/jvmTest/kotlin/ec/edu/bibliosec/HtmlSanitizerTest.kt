package ec.edu.bibliosec

import ec.edu.bibliosec.security.HtmlSanitizer
import ec.edu.bibliosec.ui.segura.ComprobanteHtmlSegura
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Re-test VULN-03: escape HTML en comprobante y reseñas. */
class HtmlSanitizerTest {

    @Test
    fun `escape los cinco caracteres sensibles`() {
        assertEquals(
            "&amp;&lt;&gt;&quot;&#39;",
            HtmlSanitizer.escape("&<>\"'"),
        )
    }

    @Test
    fun `escape entidades dobles y unicode sin alterarlos`() {
        assertEquals("&amp;amp;", HtmlSanitizer.escape("&amp;"))
        assertEquals("Éxito &lt;3", HtmlSanitizer.escape("Éxito <3"))
        assertEquals("", HtmlSanitizer.escape(""))
    }

    @Test
    fun `el payload de reseñas queda como texto en el HTML seguro`() {
        val payload = "<script>document.title='pwned'</script>"
        val html = ComprobanteHtmlSegura.reseñas(listOf(payload))

        assertFalse(html.contains(payload))
        assertTrue(html.contains("&lt;script&gt;"))
    }
}
