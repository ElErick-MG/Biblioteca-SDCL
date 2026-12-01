package ec.edu.bibliosec

import ec.edu.bibliosec.domain.Rol
import ec.edu.bibliosec.security.Accion
import ec.edu.bibliosec.security.AccesoDenegadoException
import ec.edu.bibliosec.security.AccessPolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Matriz Rol × Acción de la política RBAC (VULN-09). */
class AccessPolicyTest {

    @Test
    fun `el lector solo puede buscar solicitar y opinar`() {
        val permitidas = setOf(
            Accion.BUSCAR,
            Accion.SOLICITAR_PRESTAMO,
            Accion.AGREGAR_RESENA,
        )
        Accion.entries.forEach {
            assertEquals(permitidas.contains(it), AccessPolicy.puede(Rol.LECTOR, it))
        }
    }

    @Test
    fun `el bibliotecario puede todo y una sesion sin rol no puede nada`() {
        Accion.entries.forEach {
            assertTrue(AccessPolicy.puede(Rol.BIBLIOTECARIO, it))
            assertFalse(AccessPolicy.puede(null, it))
        }
    }

    @Test
    fun `require lanza AccesoDenegadoException solo cuando corresponde`() {
        val excepcion = assertFailsWith<AccesoDenegadoException> {
            AccessPolicy.require(Rol.LECTOR, Accion.VER_ADMIN)
        }
        assertEquals(Accion.VER_ADMIN, excepcion.accion)
        AccessPolicy.require(Rol.BIBLIOTECARIO, Accion.VER_ADMIN)
    }
}
