# VULN-03 — Mitigación (F5)

**Implementación segura:** `security/HtmlSanitizer.kt` + `ui/segura/ComprobanteHtmlSegura.kt` + `ui/segura/WebViewSegura.kt`.

- `HtmlSanitizer.escape()` aplicado a libro, usuario, estado, observación y reseñas.
- CSP `default-src 'none'; style-src 'unsafe-inline'` en el comprobante.
- WebView segura con `javaScriptEnabled=false`, `allowFileAccess=false`, `allowContentAccess=false`.
- En reseñas, la UI segura usa `Text` de Compose (sin HTML crudo).

**Re-test automático (JVM):**
- `HtmlSanitizerTest.escape los cinco caracteres sensibles` ✅
- `HtmlSanitizerTest.escape entidades dobles y unicode sin alterarlos` ✅
- `HtmlSanitizerTest.el payload de reseñas queda como texto en el HTML seguro` ✅
- `SeguridadTest.segura escapa el payload XSS en el comprobante` ✅
