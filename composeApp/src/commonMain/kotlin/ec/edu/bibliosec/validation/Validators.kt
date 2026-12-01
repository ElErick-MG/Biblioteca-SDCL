package ec.edu.bibliosec.validation

/**
 * Validación de entrada centralizada (VULN-04). Se aplica en la capa de estado
 * (UI) y en los repositorios seguros (lógica), antes de tocar la base de datos.
 */
sealed interface ValidationResult {
    data object Ok : ValidationResult
    data class Error(val message: String) : ValidationResult
}

object Validators {

    private val codigoEstudiantePattern = Regex("^E\\d{7}$")
    private val usernamePattern = Regex("^[a-zA-Z0-9_.]{3,30}$")
    // Acepta ISBN-10/13 con guiones o espacios y códigos internos cortos (I-004, LIB-01).
    private val isbnPattern = Regex("^[A-Za-z0-9][A-Za-z0-9\\- ]{3,23}$")

    fun dias(raw: String): ValidationResult {
        val n = raw.trim().toLongOrNull()
            ?: return ValidationResult.Error("Días debe ser un número entero")
        return if (n in 1..15) ValidationResult.Ok
        else ValidationResult.Error("Días debe estar entre 1 y 15")
    }

    fun codigoEstudiante(raw: String): ValidationResult =
        if (codigoEstudiantePattern.matches(raw.trim())) ValidationResult.Ok
        else ValidationResult.Error("Código inválido (formato E1234567)")

    fun observacion(raw: String): ValidationResult = when {
        raw.length > 200 -> ValidationResult.Error("Máximo 200 caracteres")
        raw.any { it.isISOControl() && it != '\n' } ->
            ValidationResult.Error("Caracteres de control no permitidos")
        else -> ValidationResult.Ok
    }

    /** Comentarios de reseñas: mismo límite que la observación, sin HTML activo. */
    fun comentario(raw: String): ValidationResult = observacion(raw)

    fun username(raw: String): ValidationResult =
        if (usernamePattern.matches(raw)) ValidationResult.Ok
        else ValidationResult.Error("Usuario inválido")

    /**
     * La búsqueda solo limita longitud y caracteres de control. Las comillas y
     * los operadores SQL se permiten como texto: la consulta es parametrizada
     * (VULN-02), no se concatenan en SQL.
     */
    fun busqueda(raw: String): ValidationResult = when {
        raw.length > 60 -> ValidationResult.Error("Búsqueda demasiado larga")
        raw.any { it.isISOControl() } -> ValidationResult.Error("Búsqueda inválida")
        else -> ValidationResult.Ok
    }

    /** ISBN/código de catálogo con allowlist; se rechazan comillas y operadores SQL. */
    fun isbn(raw: String): ValidationResult {
        val valor = raw.trim()
        return when {
            valor.length !in 4..24 -> ValidationResult.Error("ISBN inválido (4 a 24 caracteres)")
            !isbnPattern.matches(valor) -> ValidationResult.Error("ISBN inválido (solo dígitos, guiones y X)")
            valor.count { it.isDigit() } < 2 -> ValidationResult.Error("ISBN inválido (debe tener dígitos)")
            else -> ValidationResult.Ok
        }
    }

    /** Campo de texto general: no vacío, con tope de longitud. */
    fun texto(raw: String, campo: String, max: Int = 120): ValidationResult = when {
        raw.isBlank() -> ValidationResult.Error("$campo es obligatorio")
        raw.length > max -> ValidationResult.Error("$campo: máximo $max caracteres")
        else -> ValidationResult.Ok
    }

    fun copias(raw: Long): ValidationResult =
        if (raw in 1..10_000) ValidationResult.Ok
        else ValidationResult.Error("Copias debe estar entre 1 y 10000")
}
