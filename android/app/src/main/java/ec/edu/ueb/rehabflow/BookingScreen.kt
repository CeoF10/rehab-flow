package ec.edu.ueb.rehabflow

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun BookingScreen(
    draft: Draft,
    professionals: List<Professional>,
    appointments: List<Appointment>,
    savedProfileName: String,
    accountCedulaHash: String = "",
    speak: (String) -> Unit,
    stop: () -> Unit,
    confirm: (Professional) -> String?
) {
    var attempted by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val nameFocus = remember { FocusRequester() }
    val idFocus = remember { FocusRequester() }
    val focus = LocalFocusManager.current
    val professional = professionals.first { it.id == draft.professionalId }
    val titles = listOf("Tus datos", "Profesional", "Fecha y hora", "Revisa tu cita")
    val shortSteps = listOf("1. Datos", "2. Profesional", "3. Fecha", "4. Revisar")
    val editingAppointment = draft.editingId?.let { id -> appointments.firstOrNull { it.id == id } }

    fun validateStep0() {
        attempted = true
        when {
            Booking.nameError(draft.name) != null -> {
                error = Booking.nameError(draft.name)!!
                nameFocus.requestFocus()
            }
            Booking.idError(draft.identity) != null -> {
                error = Booking.idError(draft.identity)!!
                idFocus.requestFocus()
            }
            else -> {
                focus.clearFocus()
                draft.step = 1
                error = ""
            }
        }
    }

    Page(
        title = if (draft.editingId == null) "Solicitar una cita" else "Reprogramar cita",
        subtitle = "Completa cada paso y revisa los detalles antes de confirmar.",
        scrollKey = draft.step
    ) {
        Text(
            "Paso ${draft.step + 1} de 4 · ${titles[draft.step]}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite; heading() }
        )
        LinearProgressIndicator(
            progress = { (draft.step + 1) / 4f },
            modifier = Modifier.fillMaxWidth().height(8.dp).semantics {
                contentDescription = "Avance de la solicitud: paso ${draft.step + 1} de 4"
            }
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            shortSteps.forEachIndexed { idx, label ->
                val done = idx < draft.step
                val current = idx == draft.step
                Surface(
                    color = when {
                        current -> MaterialTheme.colorScheme.primary
                        done -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = when {
                        current -> MaterialTheme.colorScheme.onPrimary
                        done -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (done) Icon(Icons.Outlined.CheckCircle, null, Modifier.size(14.dp))
                        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = if (current) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }

        if (editingAppointment != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.EditCalendar, null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Estás reprogramando la cita ${editingAppointment.code}. Tu código se conservará al confirmar el nuevo horario.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else if (draft.preselected && draft.step < 2) {
            val preSlot = if (draft.date.isNotEmpty() && draft.hour.isNotEmpty()) {
                " · ${prettyDate(draft.date)} · ${draft.hour}"
            } else ""
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.EventAvailable, null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Selección previa: ${professional.name} (${professional.specialty})$preSlot",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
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

        when (draft.step) {
            0 -> {
                Text("Ingresa los datos del paciente. Los campos con * son obligatorios.")
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { draft.name = it; if (error.isNotEmpty()) error = "" },
                    label = { Text("Nombre completo *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onNext = { idFocus.requestFocus() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(nameFocus),
                    isError = attempted && Booking.nameError(draft.name) != null,
                    supportingText = {
                        when {
                            attempted && Booking.nameError(draft.name) != null -> Text(Booking.nameError(draft.name)!!)
                            savedProfileName.isNotBlank() && draft.name == savedProfileName -> Text("Precargado desde Mis datos. Puedes editarlo si la cita es para otra persona.")
                            else -> Text("Ejemplo: Rosa García.")
                        }
                    }
                )
                OutlinedTextField(
                    value = draft.identity,
                    onValueChange = { input ->
                        draft.identity = input.filter { it.isDigit() }.take(10)
                        if (error.isNotEmpty()) error = ""
                    },
                    label = { Text("Cédula de 10 dígitos *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { validateStep0() }),
                    modifier = Modifier.fillMaxWidth().focusRequester(idFocus),
                    isError = (attempted || draft.identity.length == 10) && Booking.idError(draft.identity) != null,
                    supportingText = {
                        val count = "${draft.identity.length}/10 dígitos"
                        val idErr = Booking.idError(draft.identity)
                        val province = Booking.cedulaProvince(draft.identity)
                        val matchesAccount = accountCedulaHash.isNotEmpty() && province != null && Auth.hashCedula(draft.identity) == accountCedulaHash
                        when {
                            matchesAccount -> Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Cédula verificada con tu cuenta · $province. No se almacena en la cita.")
                            }
                            province != null -> Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Cédula ecuatoriana válida · $province. No se almacena al confirmar.")
                            }
                            (attempted || draft.identity.length == 10) && idErr != null -> Text(idErr)
                            else -> Text("Validación oficial de cédula ecuatoriana ($count). No se almacena al confirmar.")
                        }
                    }
                )
                Action("Continuar a profesional", { validateStep0() })
            }
            1 -> {
                Text("Selecciona el especialista que te atenderá en el Hospital Básico Guaranda.")
                professionals.forEach { p ->
                    val nextSlot = Booking.nextAvailableSlot(p, appointments, draft.editingId)
                    val nextLabel = if (nextSlot != null) {
                        "Próximo horario: ${shortDate(nextSlot.first)} · ${nextSlot.second}"
                    } else "Sin horarios disponibles en los próximos 30 días"
                    Choice(
                        selected = draft.professionalId == p.id,
                        title = p.name,
                        subtitle = "${p.specialty} · ${p.schedule}\n$nextLabel"
                    ) {
                        if (draft.professionalId != p.id) {
                            draft.professionalId = p.id
                            draft.date = ""
                            draft.hour = ""
                        }
                    }
                }
                Action("Continuar a fecha y hora", { draft.step = 2; error = "" })
            }
            2 -> {
                Panel {
                    Text(professional.specialty, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(professional.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(professional.schedule, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DateAndSlots(
                    p = professional,
                    appointments = appointments,
                    excluding = draft.editingId,
                    date = draft.date,
                    hour = draft.hour,
                    onDate = { draft.date = it; draft.hour = ""; error = "" },
                    onHour = { draft.hour = it; error = "" }
                )
                Action("Revisar cita", {
                    if (draft.date.isEmpty() || draft.hour.isEmpty()) {
                        error = "Selecciona una fecha y una hora disponible."
                    } else if (draft.hour !in Booking.slots(professional, LocalDate.parse(draft.date), appointments, draft.editingId)) {
                        draft.hour = ""
                        error = "Ese horario ya no está disponible. Selecciona otro cupo."
                    } else {
                        draft.step = 3
                        error = ""
                    }
                })
            }
            3 -> {
                Summary(draft.name, professional, draft.date, draft.hour)
                Text("Revisa todos los datos antes de confirmar. Puedes volver a los pasos anteriores sin perder lo ingresado.")
                OutlinedAction("Escuchar resumen", Icons.AutoMirrored.Outlined.VolumeUp) {
                    speak(
                        "Resumen de tu cita médica. Paciente: ${draft.name}. " +
                            "Especialista: ${professional.name}, ${professional.specialty}. " +
                            "Fecha: ${prettyDate(draft.date)} a las ${draft.hour}. " +
                            "Hospital Básico Guaranda. Revisa antes de confirmar."
                    )
                }
                OutlinedAction("Detener lectura", Icons.Outlined.StopCircle) { stop() }
                Action(
                    text = if (draft.editingId == null) "Confirmar cita" else "Confirmar nuevo horario",
                    icon = Icons.Outlined.CheckCircle,
                    onClick = {
                        val problem = confirm(professional)
                        if (problem != null) {
                            error = problem
                            draft.step = 2
                            draft.hour = ""
                        }
                    }
                )
            }
        }
        if (draft.step > 0) {
            OutlinedAction("Volver al paso anterior") {
                draft.step--
                error = ""
            }
        }
    }
}

@Composable
fun Choice(selected: Boolean, title: String, subtitle: String = "", onSelect: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (focused) 3.dp else if (selected) 2.dp else 1.dp,
            if (selected || focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            Modifier.padding(14.dp).heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = null)
            Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (selected) {
                    Text(
                        "Seleccionado",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun DateAndSlots(
    p: Professional,
    appointments: List<Appointment>,
    excluding: String?,
    date: String,
    hour: String,
    onDate: (String) -> Unit,
    onHour: (String) -> Unit
) {
    val context = LocalContext.current
    val calendarTheme = if (MaterialTheme.colorScheme.background == Color.Black) {
        R.style.Theme_RehabFlow_CalendarContrast
    } else {
        R.style.Theme_RehabFlow_Calendar
    }
    val days = Booking.availableDays(p, appointments, excluding)
    Text("1. Elige el día", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
    Text("Horarios disponibles en los próximos 30 días.")
    days.take(3).forEach { d ->
        val count = Booking.slots(p, d, appointments, excluding).size
        Choice(
            selected = date == d.toString(),
            title = prettyDate(d.toString()),
            subtitle = pluralize(count, "cupo disponible", "cupos disponibles")
        ) { onDate(d.toString()) }
    }
    OutlinedAction("Elegir otra fecha", Icons.Outlined.CalendarMonth) {
        val todayEc = LocalDate.now(Ecuador)
        val initial = if (date.isNotEmpty()) LocalDate.parse(date) else todayEc
        val minMillis = todayEc.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val maxMillis = todayEc.plusDays(30).atTime(23, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        DatePickerDialog(
            context,
            calendarTheme,
            { _, y, m, d -> onDate(LocalDate.of(y, m + 1, d).toString()) },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).apply {
            datePicker.minDate = minMillis
            datePicker.maxDate = maxMillis
        }.show()
    }
    if (date.isNotEmpty()) {
        Text(
            "Día elegido: ${prettyDate(date)}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        Text("2. Elige la hora", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        val slots = Booking.slots(p, LocalDate.parse(date), appointments, excluding)
        if (slots.isEmpty()) {
            Panel {
                Text(
                    "${p.name} atiende ${p.schedule} y no tiene cupos libres ese día. Elige una de las fechas sugeridas arriba o prueba otro día.",
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        } else {
            Text(
                "${pluralize(slots.size, "horario disponible", "horarios disponibles")} (hora de Ecuador).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Wrapping rows grow vertically when Android text size increases (WCAG 1.4.10 Reflow).
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                slots.forEach { h ->
                    val isSelected = hour == h
                    FilterChip(
                        selected = isSelected,
                        onClick = { onHour(h) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Outlined.Check, null, Modifier.size(18.dp)) }
                        } else null,
                        label = { Text(h, style = MaterialTheme.typography.titleSmall) },
                        modifier = Modifier.heightIn(min = 56.dp).semantics {
                            contentDescription = if (isSelected) "Hora $h, seleccionada" else "Hora $h"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, null, Modifier.padding(top = 2.dp).size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun Summary(name: String, professional: Professional, date: String, hour: String) {
    Panel {
        SummaryRow(Icons.Outlined.PersonOutline, "Paciente", name)
        HorizontalDivider()
        SummaryRow(Icons.Outlined.MedicalServices, "Profesional y especialidad", "${professional.name}\n${professional.specialty}")
        HorizontalDivider()
        SummaryRow(Icons.Outlined.Event, "Fecha y hora", "${prettyDate(date)}\n$hour · Hora de Ecuador")
        HorizontalDivider()
        SummaryRow(Icons.Outlined.LocalHospital, "Lugar de atención", "Hospital Básico Guaranda\nAugusto Chávez S/N, vía a Ambato")
    }
}

@Composable
fun ReceiptScreen(
    a: Appointment?,
    professionals: List<Professional>,
    speak: (String) -> Unit,
    stop: () -> Unit,
    onHistory: () -> Unit,
    onNew: () -> Unit
) {
    Page("Cita confirmada", "Tu cita de rehabilitación quedó registrada en el Hospital Básico Guaranda.") {
        if (a != null) {
            StatusBadge(
                label = "Confirmada · ${a.code}",
                icon = Icons.Outlined.CheckCircle,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                a.code,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Summary(a.name, professionals.first { it.id == a.professionalId }, a.date, a.hour)
            Panel {
                Text("Antes de acudir", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("• Lleva tu cédula de identidad y tu indicación médica.\n• Procura llegar 15 minutos antes de la hora agendada.")
            }
            OutlinedAction("Escuchar confirmación", Icons.AutoMirrored.Outlined.VolumeUp) {
                speak(
                    "Cita confirmada. Código ${a.code}. ${prettyDate(a.date)} a las ${a.hour} en el Hospital Básico Guaranda. " +
                        "Puedes reprogramarla o cancelarla en Mis citas."
                )
            }
            OutlinedAction("Detener lectura", Icons.Outlined.StopCircle) { stop() }
        }
        Action("Ver mis citas", onHistory, icon = Icons.Outlined.CalendarMonth)
        OutlinedAction("Solicitar otra cita") { onNew() }
    }
}
