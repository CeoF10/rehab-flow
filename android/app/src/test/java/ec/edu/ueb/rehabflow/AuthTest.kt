package ec.edu.ueb.rehabflow

import org.junit.Assert.*
import org.junit.Test

class AuthTest {
    @Test fun registersAccountAndHashesPasswordAndCedula() {
        val result = Auth.register(
            name = "Rosa García",
            cedula = "0201458932",
            email = "Rosa@Ejemplo.com",
            password = "clave segura",
            confirmPassword = "clave segura",
            existingAccounts = emptyList()
        )
        assertNull(result.error)
        val account = requireNotNull(result.account)
        assertEquals("rosa@ejemplo.com", account.email)
        assertFalse(account.passwordHash.contains("clave segura"))
        assertFalse(account.cedulaHash.contains("0201458932"))
    }

    @Test fun preventsDuplicateEmailOrCedula() {
        val first = requireNotNull(
            Auth.register("Rosa García", "0201458932", "rosa@ejemplo.com", "123456", "123456", emptyList()).account
        )
        val dupEmail = Auth.register("Otra Persona", "0209998887", "ROSA@ejemplo.com", "123456", "123456", listOf(first))
        assertNotNull(dupEmail.error)
        val dupCedula = Auth.register("Otra Persona", "0201458932", "otra@ejemplo.com", "123456", "123456", listOf(first))
        assertNotNull(dupCedula.error)
    }

    @Test fun authenticatesByEmailOrCedulaAndRejectsWrongPassword() {
        val acc = requireNotNull(
            Auth.register("Carlos Mendoza", "0201122334", "carlos@ejemplo.com", "rehab2026", "rehab2026", emptyList()).account
        )
        assertEquals(acc.id, Auth.authenticate("CARLOS@ejemplo.com", "rehab2026", listOf(acc)).account?.id)
        assertEquals(acc.id, Auth.authenticate("0201122334", "rehab2026", listOf(acc)).account?.id)
        assertNull(Auth.authenticate("carlos@ejemplo.com", "incorrecta", listOf(acc)).account)
    }

    @Test fun resetsPasswordWhenEmailAndCedulaMatch() {
        val acc = requireNotNull(
            Auth.register("Ana Chimbo", "0205544332", "ana@ejemplo.com", "inicial1", "inicial1", emptyList()).account
        )
        val wrong = Auth.resetPassword("ana@ejemplo.com", "0200000000", "nueva123", "nueva123", listOf(acc))
        assertNotNull(wrong.error)

        val updated = requireNotNull(
            Auth.resetPassword("ana@ejemplo.com", "0205544332", "nueva123", "nueva123", listOf(acc)).account
        )
        assertNull(Auth.authenticate("ana@ejemplo.com", "inicial1", listOf(updated)).account)
        assertEquals(acc.id, Auth.authenticate("ana@ejemplo.com", "nueva123", listOf(updated)).account?.id)
    }
}
