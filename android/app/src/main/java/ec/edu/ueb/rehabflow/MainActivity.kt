package ec.edu.ueb.rehabflow

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import java.util.Locale

class Draft : ViewModel() {
    var active by mutableStateOf(false)
    var name by mutableStateOf("")
    var identity by mutableStateOf("")
    var professionalId by mutableIntStateOf(1)
    var date by mutableStateOf("")
    var hour by mutableStateOf("")
    var step by mutableIntStateOf(0)
    var editingId by mutableStateOf<String?>(null)
    var preselected by mutableStateOf(false)

    fun reset(
        profile: String,
        professional: Int = 1,
        initialDate: String = "",
        initialHour: String = "",
        isPreselected: Boolean = false
    ) {
        active = true
        name = profile
        identity = ""
        professionalId = professional
        date = initialDate
        hour = initialHour
        step = 0
        editingId = null
        preselected = isPreselected
    }
}

class MainActivity : ComponentActivity() {
    private var speech: TextToSpeech? = null
    private var voiceReady = false
    private var isSpeakingState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = LocalStore(this)
        val initialRate = store.float("speechRate", 1.0f)
        speech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val locales = listOf(
                    Locale.forLanguageTag("es-EC"),
                    Locale.forLanguageTag("es-ES"),
                    Locale.forLanguageTag("es")
                )
                voiceReady = locales.any { locale ->
                    val result = speech?.setLanguage(locale)
                    result != null && result >= TextToSpeech.LANG_AVAILABLE
                }
                speech?.setSpeechRate(initialRate)
                speech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        runOnUiThread { isSpeakingState = true }
                    }
                    override fun onDone(utteranceId: String?) {
                        runOnUiThread { isSpeakingState = false }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        runOnUiThread { isSpeakingState = false }
                    }
                    override fun onError(utteranceId: String?, errorCode: Int) {
                        runOnUiThread { isSpeakingState = false }
                    }
                })
            }
        }
        val draft = ViewModelProvider(this)[Draft::class.java]
        setContent {
            RehabApp(
                store = store,
                draft = draft,
                isSpeaking = isSpeakingState,
                speak = ::speak,
                stop = ::stopSpeaking,
                setSpeechRate = { rate -> speech?.setSpeechRate(rate) },
                open = ::openLink
            )
        }
    }

    private fun speak(text: String) {
        if (voiceReady) {
            isSpeakingState = true
            speech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "iess_rehabilitacion")
        } else {
            isSpeakingState = false
            Toast.makeText(
                this,
                "La voz en español no está disponible en este dispositivo. Puedes usar TalkBack o leer el texto.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun stopSpeaking() {
        speech?.stop()
        isSpeakingState = false
    }

    private fun openLink(uri: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri.toUri()))
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(this, "No hay una aplicación instalada para abrir este enlace.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onStop() {
        stopSpeaking()
        super.onStop()
    }

    override fun onDestroy() {
        speech?.shutdown()
        super.onDestroy()
    }
}

// WCAG 1.4.12 Text Spacing: optional wider line height (>= 1.5x) and letter spacing (>= 0.08em).
private fun buildTypography(wideSpacing: Boolean): Typography {
    val base = Typography()
    if (!wideSpacing) return base
    fun TextStyle.spaced(): TextStyle = copy(
        lineHeight = if (fontSize.isSp) fontSize * 1.65f else lineHeight,
        letterSpacing = 0.08.em
    )
    return Typography(
        displayLarge = base.displayLarge.spaced(),
        displayMedium = base.displayMedium.spaced(),
        displaySmall = base.displaySmall.spaced(),
        headlineLarge = base.headlineLarge.spaced(),
        headlineMedium = base.headlineMedium.spaced(),
        headlineSmall = base.headlineSmall.spaced(),
        titleLarge = base.titleLarge.spaced(),
        titleMedium = base.titleMedium.spaced(),
        titleSmall = base.titleSmall.spaced(),
        bodyLarge = base.bodyLarge.spaced(),
        bodyMedium = base.bodyMedium.spaced(),
        bodySmall = base.bodySmall.spaced(),
        labelLarge = base.labelLarge.spaced(),
        labelMedium = base.labelMedium.spaced(),
        labelSmall = base.labelSmall.spaced()
    )
}

@Composable
fun RehabApp(
    store: LocalStore,
    draft: Draft,
    isSpeaking: Boolean,
    speak: (String) -> Unit,
    stop: () -> Unit,
    setSpeechRate: (Float) -> Unit,
    open: (String) -> Unit
) {
    var accounts by remember { mutableStateOf(store.accounts()) }
    var currentAccountId by rememberSaveable {
        val saved = store.sessionAccountId()
        mutableStateOf(if (accounts.any { it.id == saved }) saved else "")
    }
    val currentAccount = accounts.firstOrNull { it.id == currentAccountId }

    var page by rememberSaveable { mutableStateOf(if (currentAccount != null) "Inicio" else "Acceso") }
    var previousPage by rememberSaveable { mutableStateOf(if (currentAccount != null) "Inicio" else "Acceso") }
    var authReason by rememberSaveable { mutableStateOf("") }
    var authInitialMode by rememberSaveable { mutableStateOf("login") }

    // Pending action remembered when a guest taps a gated feature (booking / Mis citas / etc.)
    var pendingRoute by rememberSaveable { mutableStateOf("") }
    var pendingPro by rememberSaveable { mutableIntStateOf(1) }
    var pendingDate by rememberSaveable { mutableStateOf("") }
    var pendingHour by rememberSaveable { mutableStateOf("") }
    var pendingPreselected by rememberSaveable { mutableStateOf(false) }

    var appointments by remember { mutableStateOf(store.appointments()) }
    var largeText by rememberSaveable { mutableStateOf(store.flag("largeText")) }
    var largeControls by rememberSaveable { mutableStateOf(store.flag("largeControls")) }
    var contrast by rememberSaveable { mutableStateOf(store.flag("contrast")) }
    var wideSpacing by rememberSaveable { mutableStateOf(store.flag("wideSpacing")) }
    var speechRate by rememberSaveable { mutableFloatStateOf(store.float("speechRate", 1.0f)) }
    var accessibility by rememberSaveable { mutableStateOf(false) }
    var leaveTo by remember { mutableStateOf<String?>(null) }
    var confirmLogout by remember { mutableStateOf(false) }
    var receipt by rememberSaveable { mutableStateOf("") }
    var notice by rememberSaveable { mutableStateOf("") }
    val density = LocalDensity.current
    val view = LocalView.current

    val myAppointments = remember(appointments, currentAccountId) {
        if (currentAccountId.isEmpty()) emptyList()
        else appointments.filter { it.ownerId == currentAccountId || it.ownerId.isEmpty() }
    }

    SideEffect {
        val activity = view.context as? android.app.Activity
        if (activity != null) WindowCompat.getInsetsController(activity.window, view).apply {
            // Top bar is always dark (#004394 IESS blue or #000000 high contrast), so status icons stay light.
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = !contrast
        }
    }

    // WCAG 2.2 AA/AAA verified palette ratios
    val colors = if (contrast) darkColorScheme(
        primary = Color(0xFFFFD700),
        onPrimary = Color.Black,
        secondary = Color(0xFFFFD700),
        primaryContainer = Color(0xFF1F1F1F),
        onPrimaryContainer = Color.White,
        secondaryContainer = Color(0xFF333333),
        onSecondaryContainer = Color.White,
        surface = Color.Black,
        onSurface = Color.White,
        surfaceVariant = Color(0xFF171717),
        onSurfaceVariant = Color.White,
        background = Color.Black,
        onBackground = Color.White,
        outline = Color(0xFFE5E5E5),
        error = Color(0xFFFFB4AB),
        errorContainer = Color(0xFF2B1212),
        onErrorContainer = Color(0xFFFFDAD6)
    ) else lightColorScheme(
        primary = Color(0xFF004394),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE6EEFA),
        onPrimaryContainer = Color(0xFF092766),
        secondary = Color(0xFF294E9B),
        secondaryContainer = Color(0xFFE6EEFA),
        onSecondaryContainer = Color(0xFF092766),
        background = Color(0xFFF5F7FA),
        surface = Color.White,
        onSurface = Color(0xFF17223B),
        surfaceVariant = Color(0xFFEBF0F7),
        onSurfaceVariant = Color(0xFF334155),
        outline = Color(0xFF5A6B82),
        error = Color(0xFF9B1C1C),
        errorContainer = Color(0xFFFDECEC),
        onErrorContainer = Color(0xFF7F1D1D)
    )

    val subPages = listOf("Profesionales", "Disponibilidad", "Recordatorios", "Centro", "Registro", "Privacidad")
    val topTabs = listOf("Inicio", "Mis citas", "Ejercicios", "Más")
    val gatedPages = setOf("Mis citas", "Recordatorios", "Registro")

    fun openAuth(reason: String = "", mode: String = "login", targetRoute: String = "") {
        stop()
        authReason = reason
        authInitialMode = mode
        pendingRoute = targetRoute
        previousPage = page
        page = "Acceso"
        notice = ""
    }

    fun go(target: String) {
        stop()
        if (page == "Nueva cita" && target != page) {
            leaveTo = target
            return
        }
        if (currentAccount == null && target in gatedPages) {
            val reason = when (target) {
                "Mis citas" -> "Inicia sesión o crea tu cuenta para ver, reprogramar o cancelar tus citas."
                "Recordatorios" -> "Inicia sesión o crea tu cuenta para consultar los recordatorios de tus citas."
                else -> "Inicia sesión o crea tu cuenta para administrar tus datos personales."
            }
            openAuth(reason = reason, mode = "login", targetRoute = target)
            return
        }
        previousPage = page
        page = target
        notice = ""
    }

    fun start(professional: Int = 1, date: String = "", hour: String = "", preselected: Boolean = false) {
        if (currentAccount == null) {
            pendingPro = professional
            pendingDate = date
            pendingHour = hour
            pendingPreselected = preselected
            openAuth(
                reason = "Inicia sesión o crea tu cuenta para solicitar tu cita. Conservaremos tu selección.",
                mode = "login",
                targetRoute = "Nueva cita"
            )
            return
        }
        draft.reset(currentAccount.name, professional, date, hour, isPreselected = preselected)
        previousPage = page
        page = "Nueva cita"
        notice = ""
    }

    fun goBack() {
        when {
            page == "Nueva cita" && draft.step > 0 -> {
                stop()
                draft.step--
            }
            page == "Nueva cita" -> {
                leaveTo = previousPage.takeUnless { it == "Nueva cita" || it == "Confirmación" || it == "Acceso" } ?: "Inicio"
            }
            page == "Confirmación" -> go("Inicio")
            page == "Acceso" && previousPage != "Acceso" -> {
                stop()
                pendingRoute = ""
                authReason = ""
                page = previousPage.takeUnless { it in gatedPages || it == "Nueva cita" || it == "Confirmación" } ?: "Inicio"
            }
            page in subPages -> {
                val fallback = if (previousPage in listOf("Inicio", "Mis citas", "Más")) previousPage else "Más"
                go(fallback)
            }
            else -> go("Inicio")
        }
    }

    fun save(updated: List<Appointment>) {
        store.save(updated)
        appointments = updated
    }

    fun performLogout() {
        stop()
        currentAccountId = ""
        store.setSessionAccountId("")
        draft.reset("")
        draft.active = false
        pendingRoute = ""
        authReason = ""
        authInitialMode = "login"
        previousPage = "Acceso"
        page = "Acceso"
        notice = "Cerraste sesión correctamente."
    }

    fun screenNarration(): String {
        val upcomingCount = myAppointments.count { it.status() == "Próxima" }
        return when (page) {
            "Acceso" -> "Pantalla de acceso a IESS Rehabilitación, Hospital Básico Guaranda. Puedes iniciar sesión con tu correo o cédula, crear una cuenta nueva, o elegir explorar sin cuenta para consultar especialistas, horarios y ejercicios."
            "Inicio" -> buildString {
                append("Inicio. Servicio de Rehabilitación Física del IESS en el Hospital Básico Guaranda. ")
                if (currentAccount != null) append("Sesión iniciada como ${currentAccount.name}. ")
                else append("Estás explorando sin cuenta. ")
                append("Puedes solicitar una cita en tres pasos y revisarla antes de confirmar. ")
                if (upcomingCount > 0) append("Tienes ${pluralize(upcomingCount, "cita próxima", "citas próximas")}. ")
                append("También puedes consultar especialistas, disponibilidad y ejercicios guiados.")
            }
            "Nueva cita" -> {
                val steps = listOf("Tus datos", "Profesional", "Fecha y hora", "Revisa tu cita")
                val pro = store.professionals.firstOrNull { it.id == draft.professionalId }
                "Solicitud de cita médica. Paso ${draft.step + 1} de 4: ${steps[draft.step]}. " +
                    when (draft.step) {
                        0 -> "Ingresa tu nombre completo y tu número de cédula de diez dígitos. La cédula no se almacena."
                        1 -> "Elige el especialista que te atenderá. Selección actual: ${pro?.name ?: "ninguno"}."
                        2 -> "Elige un día y una hora disponible con ${pro?.name ?: "tu especialista"}."
                        else -> "Revisa el resumen para ${draft.name} con ${pro?.name} el ${if (draft.date.isNotEmpty()) prettyDate(draft.date) else "sin fecha"} a las ${draft.hour}."
                    }
            }
            "Confirmación" -> {
                val a = appointments.firstOrNull { it.id == receipt }
                if (a != null) "Cita confirmada con código ${a.code} para el ${prettyDate(a.date)} a las ${a.hour} en el Hospital Básico Guaranda."
                else "Confirmación de cita."
            }
            "Mis citas" -> "Mis citas. Tienes ${pluralize(myAppointments.size, "cita registrada", "citas registradas")}, de las cuales $upcomingCount están próximas. Puedes filtrar por estado, reprogramar o cancelar."
            "Profesionales" -> "Profesionales de rehabilitación. Hay ${store.professionals.size} especialistas en Fisioterapia, Traumatología, Terapia Ocupacional y Neurología. Puedes buscar por nombre o filtrar por especialidad."
            "Disponibilidad" -> "Disponibilidad de horarios. Consulta los cupos libres por especialista y fecha para iniciar tu solicitud."
            "Ejercicios" -> "Ejercicios guiados de rehabilitación. Videos con subtítulos sincronizados, pasos clave y transcripción completa."
            "Recordatorios" -> "Recordatorios. ${if (upcomingCount > 0) "Tienes ${pluralize(upcomingCount, "próxima cita", "próximas citas")}." else "No tienes próximas citas programadas."} Revisa también las recomendaciones antes de acudir."
            "Centro" -> "Centro de atención. Hospital Básico Guaranda, Doctor Humberto del Pozo Saltos, Augusto Chávez sin número, vía a Ambato. Teléfono 03 298 2019."
            "Registro" -> "Mis datos. Consulta o actualiza tu nombre y correo, o cierra tu sesión en este dispositivo."
            "Privacidad" -> "Privacidad y datos. Tus citas y datos personales permanecen protegidos en este dispositivo."
            else -> "Más opciones: profesionales, disponibilidad, recordatorios, centro de atención, mis datos, accesibilidad y privacidad."
        }
    }

    val activeAidsCount = listOf(largeText, contrast, largeControls, wideSpacing).count { it }
    val upcomingCount = myAppointments.count { it.status() == "Próxima" }
    val typography = remember(wideSpacing) { buildTypography(wideSpacing) }

    MaterialTheme(colorScheme = colors, typography = typography) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, density.fontScale * if (largeText) 1.2f else 1f),
            LocalMinimumInteractiveComponentSize provides if (largeControls) 64.dp else 56.dp
        ) {
            BackHandler(enabled = page != "Inicio" && !(page == "Acceso" && previousPage == "Acceso")) { goBack() }
            Scaffold(
                containerColor = colors.background,
                topBar = {
                    val headerBg = if (contrast) Color.Black else Color(0xFF004394)
                    val headerFg = Color.White
                    val showBack = page !in topTabs && !(page == "Acceso" && previousPage == "Acceso")
                    Surface(
                        color = headerBg,
                        contentColor = headerFg,
                        shadowElevation = if (contrast) 0.dp else 2.dp,
                        border = if (contrast) BorderStroke(1.dp, colors.primary) else null
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (showBack) {
                                IconButton(onClick = { goBack() }) {
                                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver", tint = if (contrast) colors.primary else headerFg)
                                }
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.iess_logo),
                                    contentDescription = "IESS",
                                    modifier = Modifier.padding(start = 4.dp).width(54.dp).height(30.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "IESS Rehabilitación",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (contrast) colors.primary else headerFg
                                )
                                Text(
                                    "Hospital Básico Guaranda",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = headerFg.copy(alpha = 0.92f)
                                )
                            }
                            BadgedBox(
                                badge = {
                                    if (activeAidsCount > 0) {
                                        Badge(
                                            containerColor = if (contrast) colors.primary else Color(0xFFFFD700),
                                            contentColor = Color.Black
                                        ) {
                                            Text(activeAidsCount.toString(), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            ) {
                                IconButton(onClick = { accessibility = true }) {
                                    Icon(
                                        Icons.Outlined.AccessibilityNew,
                                        if (activeAidsCount > 0) "Abrir accesibilidad ($activeAidsCount ayudas activas)" else "Abrir accesibilidad",
                                        tint = if (contrast) colors.primary else headerFg
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    if (page != "Acceso" && page != "Nueva cita" && page != "Confirmación") NavigationBar(
                        containerColor = colors.surface,
                        modifier = Modifier.heightIn(
                            min = if (density.fontScale * (if (largeText) 1.2f else 1f) > 1.5f) 132.dp else 80.dp
                        )
                    ) {
                        listOf(
                            "Inicio" to Icons.Outlined.Home,
                            "Mis citas" to Icons.Outlined.CalendarMonth,
                            "Ejercicios" to Icons.Outlined.PlayCircle,
                            "Más" to Icons.Outlined.GridView
                        ).forEach { (label, icon) ->
                            val selected = page == label || (label == "Más" && page !in listOf("Inicio", "Mis citas", "Ejercicios"))
                            NavigationBarItem(
                                selected = selected,
                                onClick = { go(label) },
                                icon = {
                                    if (label == "Mis citas" && upcomingCount > 0) {
                                        BadgedBox(badge = {
                                            Badge(containerColor = colors.primary, contentColor = colors.onPrimary) {
                                                Text(upcomingCount.toString())
                                            }
                                        }) { Icon(icon, null) }
                                    } else {
                                        Icon(icon, null)
                                    }
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.padding(padding).imePadding().fillMaxSize()) {
                    if (isSpeaking) {
                        Surface(
                            color = colors.primary,
                            contentColor = colors.onPrimary
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.VolumeUp, null)
                                Text(
                                    "Leyendo en voz alta…",
                                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                                    style = MaterialTheme.typography.labelLarge
                                )
                                TextButton(
                                    onClick = stop,
                                    colors = ButtonDefaults.textButtonColors(contentColor = colors.onPrimary)
                                ) {
                                    Icon(Icons.Outlined.StopCircle, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Detener")
                                }
                            }
                        }
                    }
                    if (notice.isNotEmpty()) {
                        Surface(
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                            border = if (contrast) BorderStroke(1.dp, colors.primary) else null
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, null, tint = colors.primary)
                                Text(
                                    notice,
                                    Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IconButton(onClick = { notice = "" }) {
                                    Icon(Icons.Outlined.Close, "Cerrar aviso")
                                }
                            }
                        }
                    }
                    when (page) {
                        "Acceso" -> AuthScreen(
                            accounts = accounts,
                            contrast = contrast,
                            initialMode = authInitialMode,
                            reasonMessage = authReason,
                            onAuthenticated = { account, updatedAccounts, rememberSession, welcome ->
                                if (updatedAccounts != null) {
                                    accounts = updatedAccounts
                                    store.saveAccounts(updatedAccounts)
                                }
                                currentAccountId = account.id
                                store.setSessionAccountId(if (rememberSession) account.id else "")
                                store.set("name", account.name)
                                store.set("email", account.email)
                                authReason = ""
                                val target = pendingRoute
                                pendingRoute = ""
                                if (target == "Nueva cita") {
                                    draft.reset(account.name, pendingPro, pendingDate, pendingHour, isPreselected = pendingPreselected)
                                    pendingPreselected = false
                                    previousPage = "Inicio"
                                    page = "Nueva cita"
                                    notice = welcome
                                } else {
                                    previousPage = "Inicio"
                                    page = if (target.isNotEmpty()) target else "Inicio"
                                    notice = welcome
                                }
                            },
                            onExploreAsGuest = {
                                pendingRoute = ""
                                authReason = ""
                                previousPage = "Inicio"
                                page = "Inicio"
                                notice = ""
                            }
                        )
                        "Inicio" -> HomeScreen(
                            currentAccount = currentAccount,
                            appointments = myAppointments,
                            professionals = store.professionals,
                            contrast = contrast,
                            onStart = {
                                if (draft.active && currentAccount != null) {
                                    previousPage = page
                                    page = "Nueva cita"
                                } else start()
                            },
                            onStartWithProfessional = { proId -> start(professional = proId, preselected = true) },
                            onOpenAuth = { mode -> openAuth(mode = mode) },
                            go = ::go,
                            hasDraft = draft.active && currentAccount != null
                        )
                        "Nueva cita" -> BookingScreen(
                            draft = draft,
                            professionals = store.professionals,
                            appointments = appointments,
                            savedProfileName = currentAccount?.name ?: store.text("name"),
                            accountCedulaHash = currentAccount?.cedulaHash ?: "",
                            speak = speak,
                            stop = stop
                        ) { professional ->
                            try {
                                val replacing = draft.editingId?.let { id -> appointments.firstOrNull { it.id == id } }
                                val result = Booking.confirm(
                                    name = draft.name,
                                    professional = professional,
                                    date = draft.date,
                                    hour = draft.hour,
                                    appointments = appointments,
                                    replacing = replacing,
                                    ownerId = currentAccount?.id ?: ""
                                )
                                save(if (replacing == null) appointments + result else appointments.map { if (it.id == replacing.id) result else it })
                                draft.identity = ""
                                draft.active = false
                                draft.preselected = false
                                receipt = result.id
                                page = "Confirmación"
                                stop()
                                null
                            } catch (e: IllegalArgumentException) {
                                e.message ?: "Revisa el horario e inténtalo otra vez."
                            }
                        }
                        "Confirmación" -> ReceiptScreen(
                            a = appointments.firstOrNull { it.id == receipt },
                            professionals = store.professionals,
                            speak = speak,
                            stop = stop,
                            onHistory = { go("Mis citas") },
                            onNew = { start() }
                        )
                        "Mis citas" -> HistoryScreen(
                            appointments = myAppointments,
                            professionals = store.professionals,
                            onCancel = { a ->
                                save(appointments.map { if (it.id == a.id) it.copy(cancelled = true) else it })
                                notice = "Cita ${a.code} cancelada. El horario vuelve a estar disponible."
                            },
                            onEdit = { a ->
                                draft.reset(a.name, a.professionalId, a.date, a.hour)
                                draft.editingId = a.id
                                draft.step = 2
                                previousPage = "Mis citas"
                                page = "Nueva cita"
                                notice = ""
                            },
                            onStart = { start() },
                            onPrivacy = { go("Privacidad") }
                        )
                        "Profesionales" -> ProfessionalsScreen(
                            professionals = store.professionals,
                            appointments = appointments
                        ) { proId -> start(professional = proId, preselected = true) }
                        "Disponibilidad" -> AvailabilityScreen(
                            professionals = store.professionals,
                            appointments = appointments
                        ) { p, d, h -> start(professional = p, date = d, hour = h, preselected = true) }
                        "Ejercicios" -> ExercisesScreen(store.exercises, speak, stop)
                        "Recordatorios" -> RemindersScreen(
                            appointments = myAppointments,
                            professionals = store.professionals,
                            onHistory = { go("Mis citas") },
                            onStart = { start() }
                        )
                        "Centro" -> CenterScreen(open = open, onStart = { start() })
                        "Registro" -> RegistrationScreen(
                            account = currentAccount,
                            accounts = accounts,
                            onUpdateAccount = { updated ->
                                val nextList = accounts.map { if (it.id == updated.id) updated else it }
                                accounts = nextList
                                store.saveAccounts(nextList)
                                store.set("name", updated.name)
                                store.set("email", updated.email)
                                notice = "Tus datos se actualizaron correctamente."
                            },
                            onLogout = { confirmLogout = true },
                            onStart = { start() }
                        )
                        "Privacidad" -> PrivacyScreen(
                            currentAccount = currentAccount,
                            appointmentCount = myAppointments.size,
                            onClearAppointments = {
                                if (currentAccount != null) {
                                    val remaining = appointments.filter { it.ownerId != currentAccount.id && it.ownerId.isNotEmpty() }
                                    save(remaining)
                                    draft.reset("")
                                    draft.active = false
                                    notice = "Se borraron tus citas guardadas en este dispositivo."
                                }
                            },
                            onDeleteAccount = {
                                if (currentAccount != null) {
                                    val remainingAppointments = appointments.filter { it.ownerId != currentAccount.id && it.ownerId.isNotEmpty() }
                                    save(remainingAppointments)
                                    val remainingAccounts = accounts.filter { it.id != currentAccount.id }
                                    accounts = remainingAccounts
                                    store.saveAccounts(remainingAccounts)
                                    currentAccountId = ""
                                    store.setSessionAccountId("")
                                    store.set("name", "")
                                    store.set("email", "")
                                    draft.reset("")
                                    draft.active = false
                                    previousPage = "Acceso"
                                    page = "Acceso"
                                    notice = "Tu cuenta y tus citas se eliminaron de este dispositivo."
                                }
                            },
                            onOpenAuth = { openAuth(mode = "login") }
                        )
                        else -> MoreScreen(
                            currentAccount = currentAccount,
                            upcomingCount = upcomingCount,
                            activeAidsCount = activeAidsCount,
                            onOpenAuth = { openAuth(mode = "login") },
                            onLogout = { confirmLogout = true },
                            go = ::go
                        ) { accessibility = true }
                    }
                }
            }
            if (accessibility) AlertDialog(
                onDismissRequest = { accessibility = false },
                title = { Text("Accesibilidad", Modifier.semantics { heading() }) },
                text = {
                    Column(
                        Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Ajustes visuales, táctiles y de lectura conformes a las pautas W3C WCAG. Se aplican a toda la app sin perder tus datos.")
                        Setting("Texto grande", "Amplía el tamaño de letra además del ajuste de Android.", largeText) {
                            largeText = it; store.set("largeText", it)
                        }
                        Setting("Alto contraste", "Fondo negro, texto blanco y acciones amarillas (contraste AAA).", contrast) {
                            contrast = it; store.set("contrast", it)
                        }
                        Setting("Controles grandes", "Aumenta el área táctil mínima a 64 dp para facilitar el toque.", largeControls) {
                            largeControls = it; store.set("largeControls", it)
                        }
                        Setting("Espaciado amplio de lectura", "Aumenta el interlineado y espacio entre letras para lectura cómoda.", wideSpacing) {
                            wideSpacing = it; store.set("wideSpacing", it)
                        }
                        HorizontalDivider()
                        Text("Lectura en voz alta", style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                        Text("Velocidad de voz", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0.8f to "0.8x Lenta", 1.0f to "1.0x Normal", 1.25f to "1.25x Rápida").forEach { (rate, label) ->
                                FilterChip(
                                    selected = speechRate == rate,
                                    onClick = {
                                        speechRate = rate
                                        store.set("speechRate", rate)
                                        setSpeechRate(rate)
                                    },
                                    leadingIcon = if (speechRate == rate) {
                                        { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                                    } else null,
                                    label = { Text(label) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        OutlinedAction("Escuchar esta pantalla", Icons.AutoMirrored.Outlined.VolumeUp) {
                            speak(screenNarration())
                        }
                        OutlinedAction("Detener lectura", Icons.Outlined.StopCircle) { stop() }
                        Text(
                            "Compatible con TalkBack, teclado externo y Switch Access desde Ajustes de Android → Accesibilidad.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                        if (activeAidsCount > 0 || speechRate != 1.0f) {
                            TextButton(
                                onClick = {
                                    stop()
                                    largeText = false; store.set("largeText", false)
                                    contrast = false; store.set("contrast", false)
                                    largeControls = false; store.set("largeControls", false)
                                    wideSpacing = false; store.set("wideSpacing", false)
                                    speechRate = 1.0f; store.set("speechRate", 1.0f); setSpeechRate(1.0f)
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.RestartAlt, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restablecer valores predeterminados")
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { accessibility = false }) { Text("Listo") } }
            )
            if (leaveTo != null) AlertDialog(
                onDismissRequest = { leaveTo = null },
                title = { Text("¿Salir de la solicitud?") },
                text = { Text("Los datos ingresados se conservarán como borrador mientras la app siga abierta. Tu número de cédula no se almacena en el dispositivo.") },
                confirmButton = {
                    TextButton(onClick = {
                        previousPage = page
                        page = leaveTo!!
                        leaveTo = null
                        stop()
                    }) { Text("Salir y conservar") }
                },
                dismissButton = { TextButton(onClick = { leaveTo = null }) { Text("Seguir aquí") } }
            )
            if (confirmLogout) AlertDialog(
                onDismissRequest = { confirmLogout = false },
                title = { Text("¿Cerrar sesión?") },
                text = { Text("Tus citas seguirán guardadas en tu cuenta en este dispositivo. Podrás volver a ingresar cuando lo necesites.") },
                confirmButton = {
                    TextButton(onClick = { confirmLogout = false; performLogout() }) { Text("Cerrar sesión") }
                },
                dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancelar") } }
            )
        }
    }
}

// WCAG 2.5.5 Target Size & 4.1.2 Name/Role/Value: full-row toggleable Switch with visible focus outline.
@Composable
fun Setting(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .semantics(mergeDescendants = true) {
                contentDescription = title
                stateDescription = if (checked) "Activado" else "Desactivado"
            },
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = if (focused) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 4.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 10.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

@Composable
fun Page(title: String, subtitle: String = "", scrollKey: Any = title, content: @Composable ColumnScope.() -> Unit) {
    val scroll = key(scrollKey) { rememberScrollState() }
    Column(
        Modifier
            .fillMaxSize()
            .semantics { paneTitle = title }
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        if (subtitle.isNotEmpty()) {
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        content()
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
        Text(
            "IESS · Servicio de Rehabilitación Física · Hospital Básico Guaranda",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun Panel(content: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun Action(text: String, onClick: () -> Unit, enabled: Boolean = true, icon: ImageVector? = null) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        enabled = enabled,
        border = if (focused) BorderStroke(3.dp, MaterialTheme.colorScheme.onBackground) else null,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .onFocusChanged { focused = it.isFocused },
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
fun OutlinedAction(text: String, icon: ImageVector? = null, enabled: Boolean = true, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        border = BorderStroke(
            width = if (focused) 3.dp else 1.5.dp,
            color = if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .onFocusChanged { focused = it.isFocused },
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
fun StatusBadge(label: String, icon: ImageVector, containerColor: Color, contentColor: Color) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.45f))
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}
