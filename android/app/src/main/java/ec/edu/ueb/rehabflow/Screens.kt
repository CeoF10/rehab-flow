package ec.edu.ueb.rehabflow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(
    currentAccount: PatientAccount?,
    appointments: List<Appointment>,
    professionals: List<Professional>,
    contrast: Boolean,
    onStart: () -> Unit,
    onStartWithProfessional: (Int) -> Unit,
    onOpenAuth: (String) -> Unit,
    go: (String) -> Unit,
    hasDraft: Boolean
) {
    var selectedSymptom by rememberSaveable { mutableStateOf("") }
    val greeting = if (currentAccount != null) {
        "Hola, ${currentAccount.name.substringBefore(' ')}"
    } else {
        "Tu rehabilitación,\npaso a paso"
    }
    val subtitle = if (currentAccount != null) {
        "Gestiona tus citas de rehabilitación y rutinas guiadas en el Hospital Básico Guaranda."
    } else {
        "Explora especialistas, disponibilidad y ejercicios. Inicia sesión cuando desees agendar tu cita."
    }
    Page(greeting, subtitle) {
        if (currentAccount != null) {
            StatusBadge(
                label = "Sesión activa · ${currentAccount.email}",
                icon = Icons.Outlined.VerifiedUser,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            Panel {
                Text("¿Deseas agendar o ver tus citas?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                Text("Inicia sesión o crea tu cuenta para reservar horarios y recibir recordatorios.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onOpenAuth("login") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                    ) { Text("Iniciar sesión") }
                    OutlinedButton(
                        onClick = { onOpenAuth("register") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                    ) { Text("Crear cuenta") }
                }
            }
        }
        Action(
            text = if (hasDraft) "Continuar solicitud" else "Solicitar una cita",
            onClick = onStart,
            icon = Icons.Outlined.EditCalendar
        )
        Card(
            shape = RoundedCornerShape(16.dp),
            border = if (contrast) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
            colors = CardDefaults.cardColors(
                containerColor = if (contrast) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF004394),
                contentColor = Color.White
            )
        ) {
            Column {
                Image(
                    painter = painterResource(R.drawable.rehabilitacion),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(175.dp),
                    contentScale = ContentScale.Crop
                )
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painterResource(R.drawable.iess_logo), null, Modifier.width(68.dp).height(38.dp))
                        Column(Modifier.padding(start = 12.dp)) {
                            Text("Hospital Básico Guaranda", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Dr. Humberto del Pozo Saltos", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
                        }
                    }
                    Text("Un solo recorrido guiado con ayudas de texto, contraste, controles amplios y voz disponibles en todo momento.")
                }
            }
        }
        Panel {
            Text("Cómo agendar tu cita", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("1. Tus datos", "2. Profesional", "3. Fecha y hora", "4. Confirmar").forEach { step ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(step, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        val upcoming = appointments.filter { it.status() == "Próxima" }.minByOrNull { it.start }
        if (upcoming != null) {
            val pro = professionals.first { it.id == upcoming.professionalId }
            Panel {
                StatusBadge(
                    label = "Tu próxima cita",
                    icon = Icons.Outlined.EventAvailable,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text("${prettyDate(upcoming.date)} · ${upcoming.hour}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${pro.name} · ${pro.specialty}\nCódigo ${upcoming.code}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedAction("Ver y gestionar cita", Icons.Outlined.CalendarMonth) { go("Mis citas") }
            }
        }
        Panel {
            Text("¿No sabes qué especialista elegir?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            Text(
                "Toca lo que más se parezca a tu necesidad y te sugerimos el área adecuada.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Booking.symptomGuides.forEach { guide ->
                    val isSelected = selectedSymptom == guide.key
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSymptom = if (isSelected) "" else guide.key },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                        } else null,
                        label = { Text(guide.label) },
                        modifier = Modifier.heightIn(min = 56.dp)
                    )
                }
            }
            val guide = Booking.guideFor(selectedSymptom)
            val recommended = guide?.let { g -> professionals.firstOrNull { it.id == g.professionalId } }
            if (guide != null && recommended != null) {
                HorizontalDivider()
                Column(
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(
                        label = "Área sugerida · ${recommended.specialty}",
                        icon = Icons.Outlined.MedicalServices,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(recommended.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${guide.reason}\nHorario: ${recommended.schedule}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Action("Agendar con ${recommended.name}", { onStartWithProfessional(recommended.id) }, icon = Icons.Outlined.EditCalendar)
                    if (guide.suggestsExercises) {
                        OutlinedAction("Ver ejercicios guiados", Icons.Outlined.PlayCircle) { go("Ejercicios") }
                    }
                }
            }
        }
        Text("Servicios disponibles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        MenuItem("Profesionales", "Especialistas y horarios de atención", Icons.Outlined.Groups) { go("Profesionales") }
        MenuItem("Disponibilidad", "Consulta cupos antes de agendar", Icons.Outlined.EventAvailable) { go("Disponibilidad") }
        MenuItem("Ejercicios guiados", "Videos con subtítulos y transcripción", Icons.Outlined.PlayCircle) { go("Ejercicios") }
        MenuItem("Centro de atención", "Dirección, teléfono y mapa en Guaranda", Icons.Outlined.LocalHospital) { go("Centro") }
        Text(
            "Puedes activar texto grande, alto contraste, espaciado amplio o lectura por voz en el botón de Accesibilidad de la cabecera.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun MenuItem(title: String, subtitle: String, icon: ImageVector, action: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    OutlinedCard(
        onClick = action,
        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            if (focused) 3.dp else 1.dp,
            if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.padding(16.dp).heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(icon, null, Modifier.padding(10.dp).size(24.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.ChevronRight, null)
        }
    }
}

@Composable
fun MoreScreen(
    currentAccount: PatientAccount?,
    upcomingCount: Int,
    activeAidsCount: Int,
    onOpenAuth: () -> Unit,
    onLogout: () -> Unit,
    go: (String) -> Unit,
    accessibility: () -> Unit
) {
    Page("Más opciones", "Accesos directos del servicio de rehabilitación del IESS Guaranda.") {
        if (currentAccount != null) {
            Panel {
                StatusBadge(
                    label = "Cuenta activa",
                    icon = Icons.Outlined.VerifiedUser,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(currentAccount.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(currentAccount.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedAction("Cerrar sesión", Icons.AutoMirrored.Outlined.Logout) { onLogout() }
            }
        } else {
            MenuItem("Iniciar sesión o crear cuenta", "Accede a tus citas y recordatorios", Icons.AutoMirrored.Outlined.Login, onOpenAuth)
        }
        MenuItem("Profesionales", "Especialidades, búsqueda y filtros", Icons.Outlined.Groups) { go("Profesionales") }
        MenuItem("Disponibilidad", "Horarios libres por día y especialista", Icons.Outlined.EventAvailable) { go("Disponibilidad") }
        MenuItem(
            "Recordatorios",
            if (upcomingCount > 0) "${pluralize(upcomingCount, "cita próxima", "citas próximas")} y preparación" else "Tus próximas citas y recomendaciones",
            Icons.Outlined.NotificationsActive
        ) { go("Recordatorios") }
        MenuItem("Centro de atención", "Dirección, teléfono y ubicación", Icons.Outlined.LocalHospital) { go("Centro") }
        MenuItem("Mis datos", "Actualiza tu nombre y correo o cierra sesión", Icons.Outlined.PersonOutline) { go("Registro") }
        MenuItem(
            "Accesibilidad",
            if (activeAidsCount > 0) "${pluralize(activeAidsCount, "ayuda activa", "ayudas activas")} · W3C WCAG" else "Texto, contraste, espaciado, controles y voz",
            Icons.Outlined.AccessibilityNew,
            accessibility
        )
        MenuItem("Privacidad y datos", "Gestión de la información en tu dispositivo", Icons.Outlined.PrivacyTip) { go("Privacidad") }
    }
}

@Composable
fun ProfessionalsScreen(
    professionals: List<Professional>,
    appointments: List<Appointment>,
    onSelect: (Int) -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedArea by rememberSaveable { mutableStateOf("Todas") }
    val areas = remember(professionals) { listOf("Todas") + professionals.map { it.specialty }.distinct() }

    Page("Profesionales", "Conoce al equipo de rehabilitación, filtra por especialidad y solicita tu cita.") {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar nombre o especialidad") },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Outlined.Close, "Borrar búsqueda")
                    }
                }
            },
            singleLine = true
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            areas.forEach { area ->
                val isSelected = selectedArea == area
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedArea = area },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                    } else null,
                    label = { Text(area) },
                    modifier = Modifier.heightIn(min = 52.dp)
                )
            }
        }
        val results = professionals.filter {
            (selectedArea == "Todas" || it.specialty == selectedArea) &&
                "${it.name} ${it.specialty} ${it.focus}".contains(search.trim(), ignoreCase = true)
        }
        Text(
            pluralize(results.size, "profesional", "profesionales"),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        results.forEach { p ->
            val nextSlot = Booking.nextAvailableSlot(p, appointments)
            Panel {
                StatusBadge(
                    label = p.specialty,
                    icon = Icons.Outlined.MedicalServices,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(p.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
                Text(p.focus)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Schedule, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(p.schedule, style = MaterialTheme.typography.bodyMedium)
                }
                if (nextSlot != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.EventAvailable, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(
                            "Próximo horario: ${shortDate(nextSlot.first)} · ${nextSlot.second}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Action("Solicitar con ${p.name}", { onSelect(p.id) })
            }
        }
        if (results.isEmpty()) {
            Panel {
                Text("No encontramos coincidencias.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Prueba con Fisioterapia o restablece la búsqueda y los filtros.")
                OutlinedAction("Ver todos los profesionales") {
                    search = ""
                    selectedArea = "Todas"
                }
            }
        }
    }
}

@Composable
fun AvailabilityScreen(
    professionals: List<Professional>,
    appointments: List<Appointment>,
    onSelect: (Int, String, String) -> Unit
) {
    var professionalId by rememberSaveable { mutableIntStateOf(professionals.first().id) }
    var date by rememberSaveable { mutableStateOf("") }
    var hour by rememberSaveable { mutableStateOf("") }
    val p = professionals.first { it.id == professionalId }
    val workdays = remember { Booking.upcomingWorkdays(5) }

    Page("Disponibilidad", "Consulta los horarios libres por especialista durante los próximos días.") {
        Text("Especialista", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        professionals.forEach { pro ->
            val totalNext5 = workdays.sumOf { d -> Booking.slots(pro, d, appointments).size }
            Choice(
                selected = professionalId == pro.id,
                title = pro.name,
                subtitle = "${pro.specialty} · ${pluralize(totalNext5, "cupo", "cupos")} en los próximos 5 días laborables"
            ) {
                professionalId = pro.id
                date = ""
                hour = ""
            }
        }
        Panel {
            Text(
                "Próximos 5 días laborables · ${p.name}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                workdays.forEach { day ->
                    val count = Booking.slots(p, day, appointments).size
                    val isSelected = date == day.toString()
                    FilterChip(
                        selected = isSelected,
                        enabled = count > 0,
                        onClick = { date = day.toString(); hour = "" },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                        } else null,
                        label = {
                            Text(if (count > 0) "${shortDate(day)} ($count)" else "${shortDate(day)} · Sin atención")
                        },
                        modifier = Modifier.heightIn(min = 52.dp)
                    )
                }
            }
        }
        DateAndSlots(p, appointments, null, date, hour, { date = it; hour = "" }, { hour = it })
        Action("Solicitar este cupo", { onSelect(p.id, date, hour) }, date.isNotEmpty() && hour.isNotEmpty())
    }
}

@Composable
fun HistoryScreen(
    appointments: List<Appointment>,
    professionals: List<Professional>,
    onCancel: (Appointment) -> Unit,
    onEdit: (Appointment) -> Unit,
    onStart: () -> Unit,
    onPrivacy: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("Todas") }
    var cancelId by rememberSaveable { mutableStateOf<String?>(null) }

    Page("Mis citas", "Consulta, reprograma o cancela tus citas programadas.") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Todas", "Próxima", "Pasada", "Cancelada").forEach { label ->
                val isSelected = filter == label
                FilterChip(
                    selected = isSelected,
                    onClick = { filter = label },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                    } else null,
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 56.dp)
                )
            }
        }
        val filtered = appointments.filter { filter == "Todas" || it.status() == filter }.sortedByDescending { it.start }
        Text(
            pluralize(filtered.size, "cita", "citas"),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        if (filtered.isEmpty()) Panel {
            Text(
                if (appointments.isEmpty()) "Aún no tienes citas registradas" else "No hay citas en «$filter»",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                if (appointments.isEmpty()) "Elige un especialista y un horario disponible para agendar tu primera atención."
                else "Prueba con otro estado para ver el resto de tus citas."
            )
        }
        filtered.forEach { a ->
            val status = a.status()
            val pro = professionals.first { it.id == a.professionalId }
            val (badgeIcon, badgeBg, badgeFg) = when (status) {
                "Próxima" -> Triple(Icons.Outlined.EventAvailable, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                "Cancelada" -> Triple(Icons.Outlined.Cancel, MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                else -> Triple(Icons.Outlined.History, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Panel {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusBadge(status, badgeIcon, badgeBg, badgeFg)
                    Text(
                        a.code,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                Text("${prettyDate(a.date)} · ${a.hour}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("${pro.name} · ${pro.specialty}\nPaciente: ${a.name}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (status == "Próxima") {
                    Action("Reprogramar ${a.code}", { onEdit(a) }, icon = Icons.Outlined.EditCalendar)
                    OutlinedAction("Cancelar ${a.code}", Icons.Outlined.Cancel) { cancelId = a.id }
                }
            }
        }
        Action("Solicitar una cita", onStart, icon = Icons.Outlined.Add)
        OutlinedAction("Privacidad y datos", Icons.Outlined.PrivacyTip) { onPrivacy() }
    }
    val cancelling = appointments.firstOrNull { it.id == cancelId }
    if (cancelling != null) AlertDialog(
        onDismissRequest = { cancelId = null },
        title = { Text("¿Cancelar esta cita?") },
        text = { Text("${cancelling.code}\n${prettyDate(cancelling.date)} a las ${cancelling.hour}. El horario quedará disponible nuevamente. Puedes conservarla si cambiaste de idea.") },
        confirmButton = {
            TextButton(onClick = { onCancel(cancelling); cancelId = null }) { Text("Sí, cancelar cita") }
        },
        dismissButton = {
            TextButton(onClick = { cancelId = null }) { Text("Conservar cita") }
        }
    )
}

@Composable
fun RemindersScreen(
    appointments: List<Appointment>,
    professionals: List<Professional>,
    onHistory: () -> Unit,
    onStart: () -> Unit
) {
    Page("Recordatorios", "Revisa tus próximas citas y prepárate antes de acudir al hospital.") {
        val upcoming = appointments.filter { it.status() == "Próxima" }.sortedBy { it.start }
        if (upcoming.isEmpty()) {
            Panel {
                Text("Todo al día", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("No tienes citas próximas. Cuando confirmes una cita, verás aquí el recordatorio con fecha y hora.")
                Action("Solicitar una cita", onStart, icon = Icons.Outlined.EditCalendar)
            }
        }
        upcoming.forEach { a ->
            val pro = professionals.first { it.id == a.professionalId }
            val days = ChronoUnit.DAYS.between(LocalDate.now(Ecuador), LocalDate.parse(a.date))
            val countdown = when (days) {
                0L -> "Tu cita es hoy"
                1L -> "Tu cita es mañana"
                else -> "Tu cita es en $days días"
            }
            Panel {
                StatusBadge(
                    label = countdown,
                    icon = Icons.Outlined.NotificationsActive,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text("${prettyDate(a.date)} · ${a.hour}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("${pro.specialty} · ${pro.name}\nHospital Básico Guaranda · ${a.code}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Action("Gestionar en Mis citas", onHistory)
            }
        }
        Panel {
            Text("Antes de acudir", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            listOf(
                "Documento de identidad (cédula).",
                "Indicación u orden médica si cuentas con ella.",
                "Llega 15 minutos antes de tu cita."
            ).forEach { tip ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.CheckCircle, null, Modifier.padding(top = 2.dp).size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(tip)
                }
            }
        }
    }
}

@Composable
fun CenterScreen(open: (String) -> Unit, onStart: () -> Unit) {
    Page("Centro de atención", "Ubicación y contacto del servicio de rehabilitación en Guaranda.") {
        Image(
            painter = painterResource(R.drawable.hospital),
            contentDescription = "Fachada del Hospital Básico Guaranda del IESS",
            modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(14.dp)),
            contentScale = ContentScale.Crop
        )
        Panel {
            Text("Hospital Básico Guaranda", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Dr. Humberto del Pozo Saltos · Red de Salud IESS", color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider()
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Dirección", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Augusto Chávez S/N, vía a Ambato, Guaranda, Bolívar")
                }
            }
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Phone, null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Teléfono", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("03 298 2019")
                }
            }
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.primary)
                Text("Confirma los horarios vigentes directamente con el hospital o en el directorio de unidades médicas del IESS.")
            }
            Action("Abrir teléfono", { open("tel:032982019") }, icon = Icons.Outlined.Phone)
            OutlinedAction("Ver ubicación en mapas", Icons.Outlined.Map) { open("geo:0,0?q=Hospital+Basico+Guaranda+IESS") }
            OutlinedAction("Consultar directorio IESS", Icons.AutoMirrored.Outlined.OpenInNew) { open("https://www.iess.gob.ec/es/mapa-de-unidades-medicas") }
        }
        Panel {
            Text("¿Listo para solicitar una cita?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Elige un especialista y agenda tu horario en pocos pasos.")
            Action("Solicitar una cita", onStart, icon = Icons.Outlined.EditCalendar)
        }
    }
}

@Composable
fun RegistrationScreen(
    account: PatientAccount?,
    accounts: List<PatientAccount>,
    onUpdateAccount: (PatientAccount) -> Unit,
    onLogout: () -> Unit,
    onStart: () -> Unit
) {
    var name by rememberSaveable(account?.id) { mutableStateOf(account?.name ?: "") }
    var email by rememberSaveable(account?.id) { mutableStateOf(account?.email ?: "") }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    val nameFocus = remember { FocusRequester() }
    val emailFocus = remember { FocusRequester() }
    val focus = LocalFocusManager.current

    fun submit() {
        if (account == null) return
        attempted = true
        val normalizedEmail = Auth.normalizeEmail(email)
        val duplicateEmail = accounts.any { it.id != account.id && Auth.normalizeEmail(it.email) == normalizedEmail }
        when {
            Booking.nameError(name) != null -> {
                message = Booking.nameError(name)!!
                nameFocus.requestFocus()
            }
            Booking.emailError(email) != null -> {
                message = Booking.emailError(email)!!
                emailFocus.requestFocus()
            }
            duplicateEmail -> {
                message = "Ese correo ya pertenece a otra cuenta en este dispositivo."
                emailFocus.requestFocus()
            }
            else -> {
                focus.clearFocus()
                message = ""
                onUpdateAccount(account.copy(name = name.trim(), email = normalizedEmail))
            }
        }
    }

    Page("Mis datos", "Actualiza tus datos de paciente o administra tu sesión.") {
        if (account != null) {
            Panel {
                StatusBadge(
                    label = "Sesión activa",
                    icon = Icons.Outlined.VerifiedUser,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(account.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(account.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("Los campos marcados con * son obligatorios.")
        if (message.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
            ) {
                Text(
                    message,
                    Modifier.fillMaxWidth().padding(14.dp).semantics { liveRegion = LiveRegionMode.Assertive; error(message) },
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth().focusRequester(nameFocus),
            label = { Text("Nombre completo *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { emailFocus.requestFocus() }),
            isError = attempted && Booking.nameError(name) != null,
            supportingText = { if (attempted) Booking.nameError(name)?.let { Text(it) } }
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth().focusRequester(emailFocus),
            label = { Text("Correo electrónico *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            isError = attempted && Booking.emailError(email) != null,
            supportingText = { if (attempted) Booking.emailError(email)?.let { Text(it) } }
        )
        Action("Guardar mis datos", { submit() }, icon = Icons.Outlined.Save)
        OutlinedAction("Solicitar una cita ahora", Icons.Outlined.EditCalendar) { onStart() }
        OutlinedAction("Cerrar sesión", Icons.AutoMirrored.Outlined.Logout) { onLogout() }
    }
}

@Composable
fun PrivacyScreen(
    currentAccount: PatientAccount?,
    appointmentCount: Int,
    onClearAppointments: () -> Unit,
    onDeleteAccount: () -> Unit,
    onOpenAuth: () -> Unit
) {
    var deletingAppointments by remember { mutableStateOf(false) }
    var deletingAccount by remember { mutableStateOf(false) }

    Page("Privacidad y datos", "Administra la información almacenada en tu dispositivo.") {
        Panel {
            Text("Resumen de tu cuenta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (currentAccount != null) {
                Text("• Cuenta activa: ${currentAccount.name} (${currentAccount.email})\n• Citas guardadas: ${pluralize(appointmentCount, "cita", "citas")}")
            } else {
                Text("Estás explorando sin cuenta. No tienes citas ni perfil activo en esta sesión.")
            }
        }
        Panel {
            Text("Protección de tu información", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("Tu cuenta, tus citas y tus preferencias de accesibilidad se guardan en el almacenamiento privado de este dispositivo.")
            Text("Tu contraseña y tu cédula se protegen mediante hash criptográfico local (SHA-256) y nunca se guardan en texto plano dentro de tus citas.")
            Text("Si borras tus datos o tu cuenta, tus ajustes de accesibilidad se conservarán para tu comodidad.")
        }
        if (currentAccount != null) {
            OutlinedAction(
                text = "Borrar mis citas guardadas",
                icon = Icons.Outlined.DeleteSweep,
                enabled = appointmentCount > 0
            ) { deletingAppointments = true }
            OutlinedAction(
                text = "Eliminar mi cuenta y mis citas",
                icon = Icons.Outlined.DeleteOutline
            ) { deletingAccount = true }
        } else {
            Action("Iniciar sesión o crear cuenta", onOpenAuth, icon = Icons.AutoMirrored.Outlined.Login)
        }
    }
    if (deletingAppointments) AlertDialog(
        onDismissRequest = { deletingAppointments = false },
        title = { Text("¿Borrar tus citas guardadas?") },
        text = { Text("Se eliminarán todas tus citas en este dispositivo, pero conservarás tu cuenta activa.") },
        confirmButton = {
            TextButton(onClick = { onClearAppointments(); deletingAppointments = false }) { Text("Borrar citas") }
        },
        dismissButton = {
            TextButton(onClick = { deletingAppointments = false }) { Text("Conservar") }
        }
    )
    if (deletingAccount) AlertDialog(
        onDismissRequest = { deletingAccount = false },
        title = { Text("¿Eliminar tu cuenta del dispositivo?") },
        text = { Text("Se eliminarán tu cuenta, tus datos personales y todas tus citas guardadas en este teléfono. Esta acción no se puede deshacer.") },
        confirmButton = {
            TextButton(onClick = { onDeleteAccount(); deletingAccount = false }) { Text("Eliminar cuenta") }
        },
        dismissButton = {
            TextButton(onClick = { deletingAccount = false }) { Text("Conservar cuenta") }
        }
    )
}
