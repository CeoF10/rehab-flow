package ec.edu.ueb.rehabflow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun AuthScreen(
    accounts: List<PatientAccount>,
    contrast: Boolean,
    initialMode: String = "login",
    reasonMessage: String = "",
    onAuthenticated: (account: PatientAccount, updatedAccounts: List<PatientAccount>?, rememberSession: Boolean, welcomeMessage: String) -> Unit,
    onExploreAsGuest: () -> Unit
) {
    var mode by rememberSaveable(initialMode) { mutableStateOf(initialMode) }
    var rememberSession by rememberSaveable { mutableStateOf(true) }
    var error by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }

    // Login state
    var identifier by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }
    var showLoginPass by rememberSaveable { mutableStateOf(false) }

    // Register state
    var regName by rememberSaveable { mutableStateOf("") }
    var regCedula by rememberSaveable { mutableStateOf("") }
    var regEmail by rememberSaveable { mutableStateOf("") }
    var regPassword by rememberSaveable { mutableStateOf("") }
    var regConfirm by rememberSaveable { mutableStateOf("") }
    var showRegPass by rememberSaveable { mutableStateOf(false) }
    var showRegConfirm by rememberSaveable { mutableStateOf(false) }

    // Recovery state
    var recEmail by rememberSaveable { mutableStateOf("") }
    var recCedula by rememberSaveable { mutableStateOf("") }
    var recPassword by rememberSaveable { mutableStateOf("") }
    var recConfirm by rememberSaveable { mutableStateOf("") }
    var showRecPass by rememberSaveable { mutableStateOf(false) }

    val focus = LocalFocusManager.current
    val loginIdFocus = remember { FocusRequester() }
    val loginPassFocus = remember { FocusRequester() }
    val regNameFocus = remember { FocusRequester() }
    val regCedulaFocus = remember { FocusRequester() }
    val regEmailFocus = remember { FocusRequester() }
    val regPassFocus = remember { FocusRequester() }
    val regConfirmFocus = remember { FocusRequester() }
    val recEmailFocus = remember { FocusRequester() }
    val recCedulaFocus = remember { FocusRequester() }
    val recPassFocus = remember { FocusRequester() }
    val recConfirmFocus = remember { FocusRequester() }

    fun switchMode(next: String) {
        mode = next
        error = ""
        attempted = false
        focus.clearFocus()
    }

    fun submitLogin() {
        attempted = true
        val res = Auth.authenticate(identifier, loginPassword, accounts)
        if (res.account != null) {
            focus.clearFocus()
            error = ""
            onAuthenticated(res.account, null, rememberSession, "Bienvenido, ${res.account.name}.")
        } else {
            error = res.error ?: "No se pudo iniciar sesión."
            if (Auth.identifierError(identifier) != null) loginIdFocus.requestFocus()
            else loginPassFocus.requestFocus()
        }
    }

    fun submitRegister() {
        attempted = true
        val res = Auth.register(regName, regCedula, regEmail, regPassword, regConfirm, accounts)
        if (res.account != null) {
            focus.clearFocus()
            error = ""
            onAuthenticated(
                res.account,
                accounts + res.account,
                rememberSession,
                "Cuenta creada. Bienvenido, ${res.account.name}."
            )
        } else {
            error = res.error ?: "Revisa los campos e inténtalo nuevamente."
            when {
                Booking.nameError(regName) != null -> regNameFocus.requestFocus()
                Booking.idError(regCedula) != null -> regCedulaFocus.requestFocus()
                Booking.emailError(regEmail) != null -> regEmailFocus.requestFocus()
                Auth.passwordError(regPassword) != null -> regPassFocus.requestFocus()
                Auth.confirmPasswordError(regPassword, regConfirm) != null -> regConfirmFocus.requestFocus()
            }
        }
    }

    fun submitRecovery() {
        attempted = true
        val res = Auth.resetPassword(recEmail, recCedula, recPassword, recConfirm, accounts)
        if (res.account != null) {
            focus.clearFocus()
            error = ""
            val updated = accounts.map { if (it.id == res.account.id) res.account else it }
            onAuthenticated(
                res.account,
                updated,
                rememberSession,
                "Contraseña actualizada. Sesión iniciada como ${res.account.name}."
            )
        } else {
            error = res.error ?: "No se pudo restablecer la contraseña."
            when {
                Booking.emailError(recEmail) != null -> recEmailFocus.requestFocus()
                Booking.idError(recCedula) != null -> recCedulaFocus.requestFocus()
                Auth.passwordError(recPassword) != null -> recPassFocus.requestFocus()
                Auth.confirmPasswordError(recPassword, recConfirm) != null -> recConfirmFocus.requestFocus()
            }
        }
    }

    val screenTitle = when (mode) {
        "register" -> "Crear cuenta"
        "recover" -> "Recuperar acceso"
        else -> "Iniciar sesión"
    }
    val screenSubtitle = when (mode) {
        "register" -> "Regístrate una sola vez para agendar, consultar y gestionar tus citas de rehabilitación."
        "recover" -> "Verifica tu correo y tu cédula para crear una nueva contraseña."
        else -> "Accede a tus citas de rehabilitación en el Hospital Básico Guaranda."
    }

    Page(title = screenTitle, subtitle = screenSubtitle, scrollKey = mode) {
        Card(
            shape = RoundedCornerShape(16.dp),
            border = if (contrast) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
            colors = CardDefaults.cardColors(
                containerColor = if (contrast) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF004394),
                contentColor = Color.White
            )
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(painterResource(R.drawable.iess_logo), null, Modifier.width(64.dp).height(36.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Servicio de Rehabilitación", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Hospital Básico Guaranda · Accesibilidad disponible en la barra superior.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        if (reasonMessage.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.primary)
                    Text(reasonMessage, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("login" to "Iniciar sesión", "register" to "Crear cuenta").forEach { (key, label) ->
                val selected = mode == key
                FilterChip(
                    selected = selected,
                    onClick = { switchMode(key) },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                    } else null,
                    label = { Text(label, style = MaterialTheme.typography.titleSmall) },
                    modifier = Modifier.heightIn(min = 52.dp)
                )
            }
        }

        if (error.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp).semantics { liveRegion = LiveRegionMode.Assertive; error(error) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                    Text(error, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
            }
        }

        when (mode) {
            "login" -> {
                Panel {
                    Text("Ingresa con tu cuenta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Correo electrónico o cédula *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.PersonOutline, null) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { loginPassFocus.requestFocus() }),
                        isError = attempted && Auth.identifierError(identifier) != null,
                        supportingText = {
                            Text(
                                if (attempted && Auth.identifierError(identifier) != null) Auth.identifierError(identifier)!!
                                else "Usa tu correo o tus 10 dígitos de cédula."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(loginIdFocus)
                    )
                    OutlinedTextField(
                        value = loginPassword,
                        onValueChange = { loginPassword = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Contraseña *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                        visualTransformation = if (showLoginPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showLoginPass = !showLoginPass }) {
                                Icon(
                                    if (showLoginPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    if (showLoginPass) "Ocultar contraseña" else "Mostrar contraseña"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitLogin() }),
                        isError = attempted && loginPassword.isEmpty(),
                        supportingText = {
                            Text(
                                if (attempted && loginPassword.isEmpty()) "Escribe tu contraseña."
                                else "Puedes mostrar la contraseña o pegarla desde un gestor."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(loginPassFocus)
                    )
                    Setting(
                        title = "Mantener sesión iniciada",
                        description = "Recuerda tu acceso al volver a abrir la app en este teléfono.",
                        checked = rememberSession
                    ) { rememberSession = it }
                    Action("Ingresar a mi cuenta", { submitLogin() }, icon = Icons.AutoMirrored.Outlined.Login)
                    OutlinedAction("Crear cuenta nueva", Icons.Outlined.PersonAdd) { switchMode("register") }
                    TextButton(
                        onClick = { switchMode("recover") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("¿Olvidaste tu contraseña?")
                    }
                }
            }

            "register" -> {
                Panel {
                    Text("Datos del paciente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                    Text("Los campos con * son obligatorios.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = regName,
                        onValueChange = { regName = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Nombre completo *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.PersonOutline, null) },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { regCedulaFocus.requestFocus() }),
                        isError = attempted && Booking.nameError(regName) != null,
                        supportingText = {
                            Text(
                                if (attempted && Booking.nameError(regName) != null) Booking.nameError(regName)!!
                                else "Ejemplo: Rosa García."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(regNameFocus)
                    )
                    OutlinedTextField(
                        value = regCedula,
                        onValueChange = { input ->
                            regCedula = input.filter { it.isDigit() }.take(10)
                            if (error.isNotEmpty()) error = ""
                        },
                        label = { Text("Cédula de 10 dígitos *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.Badge, null) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { regEmailFocus.requestFocus() }),
                        isError = (attempted || regCedula.length == 10) && Booking.idError(regCedula) != null,
                        supportingText = {
                            val count = "${regCedula.length}/10 dígitos"
                            val idErr = Booking.idError(regCedula)
                            val province = Booking.cedulaProvince(regCedula)
                            when {
                                province != null -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text("Cédula ecuatoriana válida · $province")
                                }
                                (attempted || regCedula.length == 10) && idErr != null -> Text(idErr)
                                else -> Text("Validación oficial de cédula ecuatoriana ($count).")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(regCedulaFocus)
                    )
                    OutlinedTextField(
                        value = regEmail,
                        onValueChange = { regEmail = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Correo electrónico *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.Email, null) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { regPassFocus.requestFocus() }),
                        isError = attempted && Booking.emailError(regEmail) != null,
                        supportingText = {
                            Text(
                                if (attempted && Booking.emailError(regEmail) != null) Booking.emailError(regEmail)!!
                                else "Ejemplo: nombre@correo.com."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(regEmailFocus)
                    )
                    OutlinedTextField(
                        value = regPassword,
                        onValueChange = { regPassword = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Contraseña *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.Lock, null) },
                        visualTransformation = if (showRegPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showRegPass = !showRegPass }) {
                                Icon(
                                    if (showRegPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    if (showRegPass) "Ocultar contraseña" else "Mostrar contraseña"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(onNext = { regConfirmFocus.requestFocus() }),
                        isError = attempted && Auth.passwordError(regPassword) != null,
                        supportingText = {
                            PasswordRequirements(regPassword)
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(regPassFocus)
                    )
                    OutlinedTextField(
                        value = regConfirm,
                        onValueChange = { regConfirm = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Confirmar contraseña *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.LockReset, null) },
                        visualTransformation = if (showRegConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showRegConfirm = !showRegConfirm }) {
                                Icon(
                                    if (showRegConfirm) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    if (showRegConfirm) "Ocultar confirmación" else "Mostrar confirmación"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submitRegister() }),
                        isError = attempted && Auth.confirmPasswordError(regPassword, regConfirm) != null,
                        supportingText = {
                            if (attempted) Auth.confirmPasswordError(regPassword, regConfirm)?.let { Text(it) }
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(regConfirmFocus)
                    )
                    Setting(
                        title = "Mantener sesión iniciada",
                        description = "Recuerda tu acceso en este teléfono.",
                        checked = rememberSession
                    ) { rememberSession = it }
                    Action("Crear cuenta e ingresar", { submitRegister() }, icon = Icons.Outlined.PersonAdd)
                    OutlinedAction("Ya tengo cuenta · Iniciar sesión") { switchMode("login") }
                }
            }

            else -> {
                Panel {
                    Text("Restablecer contraseña", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                    OutlinedTextField(
                        value = recEmail,
                        onValueChange = { recEmail = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Correo electrónico registrado *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { recCedulaFocus.requestFocus() }),
                        isError = attempted && Booking.emailError(recEmail) != null,
                        modifier = Modifier.fillMaxWidth().focusRequester(recEmailFocus)
                    )
                    OutlinedTextField(
                        value = recCedula,
                        onValueChange = { recCedula = it.filter { c -> c.isDigit() }.take(10); if (error.isNotEmpty()) error = "" },
                        label = { Text("Cédula de 10 dígitos *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { recPassFocus.requestFocus() }),
                        isError = (attempted || recCedula.length == 10) && Booking.idError(recCedula) != null,
                        supportingText = {
                            val province = Booking.cedulaProvince(recCedula)
                            val idErr = Booking.idError(recCedula)
                            when {
                                province != null -> Text("Cédula válida · $province")
                                (attempted || recCedula.length == 10) && idErr != null -> Text(idErr)
                                else -> Text("${recCedula.length}/10 dígitos.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(recCedulaFocus)
                    )
                    OutlinedTextField(
                        value = recPassword,
                        onValueChange = { recPassword = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Nueva contraseña *") },
                        singleLine = true,
                        visualTransformation = if (showRecPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showRecPass = !showRecPass }) {
                                Icon(
                                    if (showRecPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    if (showRecPass) "Ocultar contraseña" else "Mostrar contraseña"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { recConfirmFocus.requestFocus() }),
                        isError = attempted && Auth.passwordError(recPassword) != null,
                        supportingText = { PasswordRequirements(recPassword) },
                        modifier = Modifier.fillMaxWidth().focusRequester(recPassFocus)
                    )
                    OutlinedTextField(
                        value = recConfirm,
                        onValueChange = { recConfirm = it; if (error.isNotEmpty()) error = "" },
                        label = { Text("Confirmar nueva contraseña *") },
                        singleLine = true,
                        visualTransformation = if (showRecPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitRecovery() }),
                        isError = attempted && Auth.confirmPasswordError(recPassword, recConfirm) != null,
                        modifier = Modifier.fillMaxWidth().focusRequester(recConfirmFocus)
                    )
                    Action("Guardar nueva contraseña", { submitRecovery() }, icon = Icons.Outlined.CheckCircle)
                    OutlinedAction("Volver a iniciar sesión") { switchMode("login") }
                }
            }
        }

        Panel {
            Text("¿Solo quieres consultar información?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            Text(
                "Puedes revisar especialistas, horarios disponibles, ejercicios guiados y datos del hospital sin iniciar sesión. Solo te pediremos tu cuenta para agendar o gestionar citas.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedAction("Explorar sin cuenta", Icons.Outlined.Explore) { onExploreAsGuest() }
        }
    }
}

@Composable
private fun PasswordRequirements(password: String) {
    val rules = listOf(
        (password.length >= 8) to "Mínimo 8 caracteres",
        password.any { it.isLetter() } to "Al menos una letra",
        password.any { it.isDigit() } to "Al menos un número"
    )
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        rules.forEach { (met, text) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    if (met) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    null,
                    Modifier.size(15.dp),
                    tint = if (met) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text)
            }
        }
    }
}
