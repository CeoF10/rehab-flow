package ec.edu.ueb.rehabflow

import java.security.MessageDigest
import java.util.Locale
import java.util.UUID

data class PatientAccount(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val cedulaHash: String,
    val passwordHash: String,
    val salt: String
)

data class AuthResult(
    val account: PatientAccount? = null,
    val error: String? = null
)

object Auth {
    fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.ROOT)

    fun identifierError(identifier: String): String? {
        val clean = identifier.trim()
        if (clean.isEmpty()) return "Escribe tu correo electrónico o tu cédula ecuatoriana de 10 dígitos."
        return if (clean.all { it.isDigit() }) {
            Booking.idError(clean)
        } else {
            Booking.emailError(clean)
        }
    }

    fun passwordError(password: String): String? = when {
        password.length < 8 -> "La contraseña debe tener al menos 8 caracteres."
        password.trim() != password -> "La contraseña no debe empezar ni terminar con espacios."
        password.none { it.isLetter() } -> "Incluye al menos una letra en tu contraseña."
        password.none { it.isDigit() } -> "Incluye al menos un número en tu contraseña."
        else -> null
    }

    fun confirmPasswordError(password: String, confirm: String): String? =
        if (confirm != password) "Las contraseñas no coinciden. Vuelve a escribirla." else null

    fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPassword(password: String, salt: String): String = sha256("$salt:$password")

    fun hashCedula(cedula: String): String = sha256("iess-guaranda:$cedula")

    fun register(
        name: String,
        cedula: String,
        email: String,
        password: String,
        confirmPassword: String,
        existingAccounts: List<PatientAccount>
    ): AuthResult {
        Booking.nameError(name)?.let { return AuthResult(error = it) }
        Booking.idError(cedula)?.let { return AuthResult(error = it) }
        Booking.emailError(email)?.let { return AuthResult(error = it) }
        passwordError(password)?.let { return AuthResult(error = it) }
        confirmPasswordError(password, confirmPassword)?.let { return AuthResult(error = it) }

        val cleanEmail = normalizeEmail(email)
        val cedulaHash = hashCedula(cedula)

        if (existingAccounts.any { normalizeEmail(it.email) == cleanEmail }) {
            return AuthResult(error = "Ya existe una cuenta registrada con ese correo. Inicia sesión o usa otro correo.")
        }
        if (existingAccounts.any { it.cedulaHash == cedulaHash }) {
            return AuthResult(error = "Ya existe una cuenta registrada con esa cédula. Inicia sesión o recupera tu contraseña.")
        }

        val salt = UUID.randomUUID().toString().take(16)
        val account = PatientAccount(
            name = name.trim().replace(Regex("\\s+"), " "),
            email = cleanEmail,
            cedulaHash = cedulaHash,
            passwordHash = hashPassword(password, salt),
            salt = salt
        )
        return AuthResult(account = account)
    }

    fun authenticate(
        identifier: String,
        password: String,
        accounts: List<PatientAccount>
    ): AuthResult {
        identifierError(identifier)?.let { return AuthResult(error = it) }
        if (password.isEmpty()) return AuthResult(error = "Escribe tu contraseña para iniciar sesión.")

        val clean = identifier.trim()
        val found = if (clean.all { it.isDigit() }) {
            val cedulaHash = hashCedula(clean)
            accounts.firstOrNull { it.cedulaHash == cedulaHash }
        } else {
            val cleanEmail = normalizeEmail(clean)
            accounts.firstOrNull { normalizeEmail(it.email) == cleanEmail }
        } ?: return AuthResult(error = "No encontramos una cuenta con esos datos. Verifica tu correo o cédula, o crea una cuenta nueva.")

        val candidate = hashPassword(password, found.salt)
        return if (candidate == found.passwordHash) {
            AuthResult(account = found)
        } else {
            AuthResult(error = "La contraseña no es correcta. Puedes mostrarla para revisarla o usar «¿Olvidaste tu contraseña?».")
        }
    }

    fun resetPassword(
        email: String,
        cedula: String,
        newPassword: String,
        confirmPassword: String,
        accounts: List<PatientAccount>
    ): AuthResult {
        Booking.emailError(email)?.let { return AuthResult(error = it) }
        Booking.idError(cedula)?.let { return AuthResult(error = it) }
        passwordError(newPassword)?.let { return AuthResult(error = it) }
        confirmPasswordError(newPassword, confirmPassword)?.let { return AuthResult(error = it) }

        val cleanEmail = normalizeEmail(email)
        val cedulaHash = hashCedula(cedula)
        val found = accounts.firstOrNull {
            normalizeEmail(it.email) == cleanEmail && it.cedulaHash == cedulaHash
        } ?: return AuthResult(error = "El correo y la cédula no coinciden con una cuenta registrada en este dispositivo.")

        val newSalt = UUID.randomUUID().toString().take(16)
        val updated = found.copy(
            salt = newSalt,
            passwordHash = hashPassword(newPassword, newSalt)
        )
        return AuthResult(account = updated)
    }
}
