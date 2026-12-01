package ec.edu.bibliosec

import ec.edu.bibliosec.validation.ValidationResult
import ec.edu.bibliosec.validation.Validators
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tabla de casos válidos e inválidos de la sección 9 de la especificación. */
class ValidatorsTest {

    private fun ok(resultado: ValidationResult) = resultado is ValidationResult.Ok
    private fun error(resultado: ValidationResult) = resultado is ValidationResult.Error

    @Test
    fun `dias acepta solo el rango 1 a 15`() {
        assertTrue(ok(Validators.dias("1")))
        assertTrue(ok(Validators.dias("15")))
        listOf("-5", "0", "16", "9999", "abc", "").forEach {
            assertTrue(error(Validators.dias(it)))
        }
    }

    @Test
    fun `codigo de estudiante exige formato E mas 7 digitos`() {
        assertTrue(ok(Validators.codigoEstudiante("E2024001")))
        listOf("", "2024001", "E123", "'; DROP--").forEach {
            assertTrue(error(Validators.codigoEstudiante(it)))
        }
    }

    @Test
    fun `observacion limita longitud y caracteres de control`() {
        assertTrue(ok(Validators.observacion("")))
        assertTrue(ok(Validators.observacion("x".repeat(200))))
        assertTrue(error(Validators.observacion("x".repeat(201))))
        assertTrue(error(Validators.observacion("abc\u0000def")))
    }

    @Test
    fun `busqueda limita longitud pero permite texto con comillas`() {
        assertTrue(ok(Validators.busqueda("%' OR restringido=1 --")))
        assertTrue(error(Validators.busqueda("x".repeat(61))))
        assertTrue(error(Validators.busqueda("abc\u0000")))
    }

    @Test
    fun `username e isbn usan allowlist`() {
        assertTrue(ok(Validators.username("lector1")))
        assertTrue(error(Validators.username("biblio1'--")))
        assertTrue(ok(Validators.isbn("978-84-01-0001-1")))
        assertTrue(error(Validators.isbn("' OR 1=1 --")))
        assertFalse(ok(Validators.copias(0L)))
        assertTrue(ok(Validators.copias(3L)))
    }
}
