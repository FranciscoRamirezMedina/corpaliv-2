package cl.corpaliv.app

import cl.corpaliv.app.viewmodel.CuentaValidator
import org.junit.Assert.*
import org.junit.Test

class CuentaValidatorTest {
    @Test fun nombres() {
        assertFalse(CuentaValidator.nombre("  "))
        assertTrue(CuentaValidator.nombre(" Ana "))
        assertFalse(CuentaValidator.nombre("a".repeat(101)))
    }
    @Test fun correos() {
        assertTrue(CuentaValidator.correo(" ana@example.com "))
        assertFalse(CuentaValidator.correo("ana@"))
        assertFalse(CuentaValidator.correo("a".repeat(161) + "@b.cl"))
    }
    @Test fun credenciales() {
        assertFalse(CuentaValidator.usuario("ab"))
        assertTrue(CuentaValidator.usuario("ana"))
        assertFalse(CuentaValidator.usuario("a".repeat(61)))
        assertFalse(CuentaValidator.clave("1234567"))
        assertTrue(CuentaValidator.clave("12345678"))
    }
}
