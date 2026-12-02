package ec.edu.ueb.rehabflow

import org.junit.Assert.*
import org.junit.Test

class AuthTest {
    @Test fun registersAccountAndHashesPasswordAndCedula() {
        val result = Auth.register(
            name = "Rosa García",
            cedula = "0201458932",
            email = "Rosa@Ejemplo.com",
            password = "Clave2026",
            confirmPassword = "Clave2026",
            existingAccounts = emptyList()
        )
        assertNull(result.error)
        val account = requireNotNull(result.account)
        assertEquals("rosa@ejemplo.com", account.email)
        assertFalse(account.passwordHash.contains("Clave2026"))
        assertFalse(account.cedulaHash.contains("0201458932"))
    }

    @Test fun enforcesStrongPasswordAndValidCedula() {
        assertNotNull(Auth.passwordError("abc123")) // too short (< 8)
        assertNotNull(Auth.passwordError("sololetras")) // no number
        assertNotNull(Auth.passwordError("12345678")) // no letter
        assertNull(Auth.passwordError("Rehab2026"))

        val badCedula = Auth.register("Rosa García", "1234567890", "rosa@ejemplo.com", "Rehab2026", "Rehab2026", emptyList())
        assertNotNull(badCedula.error)
    }

    @Test fun preventsDuplicateEmailOrCedula() {
        val first = requireNotNull(
            Auth.register("Rosa García", "0201458932", "rosa@ejemplo.com", "Rehab2026", "Rehab2026", emptyList()).account
        )
        val dupEmail = Auth.register("Otra Persona", "0201122330", "ROSA@ejemplo.com", "Rehab2026", "Rehab2026", listOf(first))
        assertNotNull(dupEmail.error)
        val dupCedula = Auth.register("Otra Persona", "0201458932", "otra@ejemplo.com", "Rehab2026", "Rehab2026", listOf(first))
        assertNotNull(dupCedula.error)
    }

    @Test fun authenticatesByEmailOrCedulaAndRejectsWrongPassword() {
        val acc = requireNotNull(
            Auth.register("Carlos Mendoza", "0201122330", "carlos@ejemplo.com", "Rehab2026", "Rehab2026", emptyList()).account
        )
        assertEquals(acc.id, Auth.authenticate("CARLOS@ejemplo.com", "Rehab2026", listOf(acc)).account?.id)
        assertEquals(acc.id, Auth.authenticate("0201122330", "Rehab2026", listOf(acc)).account?.id)
        assertNull(Auth.authenticate("carlos@ejemplo.com", "Incorrecta1", listOf(acc)).account)
    }

    @Test fun resetsPasswordWhenEmailAndCedulaMatch() {
        val acc = requireNotNull(
            Auth.register("Ana Chimbo", "0205544331", "ana@ejemplo.com", "Inicial1", "Inicial1", emptyList()).account
        )
        val wrong = Auth.resetPassword("ana@ejemplo.com", "0201122330", "Nueva2026", "Nueva2026", listOf(acc))
        assertNotNull(wrong.error)

        val updated = requireNotNull(
            Auth.resetPassword("ana@ejemplo.com", "0205544331", "Nueva2026", "Nueva2026", listOf(acc)).account
        )
        assertNull(Auth.authenticate("ana@ejemplo.com", "Inicial1", listOf(updated)).account)
        assertEquals(acc.id, Auth.authenticate("ana@ejemplo.com", "Nueva2026", listOf(updated)).account?.id)
    }
}
