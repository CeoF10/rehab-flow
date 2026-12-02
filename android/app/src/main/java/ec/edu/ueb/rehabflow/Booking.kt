package ec.edu.ueb.rehabflow

import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

val Ecuador: ZoneId = ZoneId.of("America/Guayaquil")
private val esEc: Locale = Locale.forLanguageTag("es-EC")
val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", esEc)
val shortDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM", esEc)

fun prettyDate(date: String): String =
    LocalDate.parse(date).format(dateFormat).replaceFirstChar { it.titlecase(esEc) }

fun shortDate(date: LocalDate): String =
    date.format(shortDateFormat).replaceFirstChar { it.titlecase(esEc) }

fun pluralize(count: Int, singular: String, plural: String): String =
    "$count ${if (count == 1) singular else plural}"

fun formatDuration(millis: Int): String {
    val safe = millis.coerceAtLeast(0)
    val totalSeconds = safe / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

data class Professional(
    val id: Int,
    val name: String,
    val specialty: String,
    val focus: String,
    val schedule: String,
    val days: List<Int>,
    val hours: List<String>
)

data class Exercise(
    val title: String,
    val file: String,
    val level: String,
    val duration: String,
    val description: String,
    val transcript: String,
    val steps: List<String>,
    val author: String
)

data class Appointment(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val professionalId: Int,
    val date: String,
    val hour: String,
    val cancelled: Boolean = false,
    val ownerId: String = ""
) {
    val code get() = "IESS-" + id.take(8).uppercase(Locale.ROOT)
    val start: LocalDateTime get() = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(hour))
    fun status(clock: Clock = Clock.system(Ecuador)): String = when {
        cancelled -> "Cancelada"
        start.isBefore(LocalDateTime.now(clock)) -> "Pasada"
        else -> "Próxima"
    }
}

object Booking {
    fun nameError(name: String): String? =
        if (name.trim().length < 3) "Escribe tu nombre completo (mínimo 3 caracteres). Ejemplo: Rosa García." else null

    fun idError(id: String): String? =
        if (!id.matches(Regex("[0-9]{10}"))) "Escribe los 10 dígitos de tu cédula, sin espacios ni guiones. Ejemplo: 0201458932." else null

    fun emailError(email: String): String? =
        if (!email.trim().matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))) "Escribe un correo válido. Ejemplo: nombre@correo.com." else null

    fun slots(
        professional: Professional,
        date: LocalDate,
        appointments: List<Appointment>,
        excludingId: String? = null,
        clock: Clock = Clock.system(Ecuador)
    ): List<String> {
        val now = LocalDateTime.now(clock)
        if (date.isBefore(now.toLocalDate()) || date.dayOfWeek.value !in professional.days) return emptyList()
        return professional.hours.filter { hour ->
            LocalDateTime.of(date, LocalTime.parse(hour)).isAfter(now) &&
                appointments.none {
                    !it.cancelled && it.id != excludingId &&
                        it.professionalId == professional.id && it.date == date.toString() && it.hour == hour
                }
        }
    }

    fun availableDays(
        professional: Professional,
        appointments: List<Appointment>,
        excludingId: String? = null,
        clock: Clock = Clock.system(Ecuador)
    ): List<LocalDate> =
        (0L..30L).map { LocalDate.now(clock).plusDays(it) }
            .filter { slots(professional, it, appointments, excludingId, clock).isNotEmpty() }

    fun nextAvailableSlot(
        professional: Professional,
        appointments: List<Appointment>,
        excludingId: String? = null,
        clock: Clock = Clock.system(Ecuador)
    ): Pair<LocalDate, String>? {
        val day = availableDays(professional, appointments, excludingId, clock).firstOrNull() ?: return null
        val hour = slots(professional, day, appointments, excludingId, clock).firstOrNull() ?: return null
        return day to hour
    }

    fun upcomingWorkdays(count: Int = 5, clock: Clock = Clock.system(Ecuador)): List<LocalDate> {
        val days = mutableListOf<LocalDate>()
        var cursor = LocalDate.now(clock)
        while (days.size < count) {
            if (cursor.dayOfWeek != DayOfWeek.SATURDAY && cursor.dayOfWeek != DayOfWeek.SUNDAY) {
                days.add(cursor)
            }
            cursor = cursor.plusDays(1)
        }
        return days
    }

    // Revalidate at confirmation: a draft is never itself a reservation.
    fun confirm(
        name: String,
        professional: Professional,
        date: String,
        hour: String,
        appointments: List<Appointment>,
        replacing: Appointment? = null,
        clock: Clock = Clock.system(Ecuador),
        ownerId: String = replacing?.ownerId ?: ""
    ): Appointment {
        require(nameError(name) == null) { "Revisa el nombre de la persona." }
        require(replacing == null || (!replacing.cancelled && replacing.start.isAfter(LocalDateTime.now(clock)))) {
            "Solo puedes reprogramar una cita próxima."
        }
        require(hour in slots(professional, LocalDate.parse(date), appointments, replacing?.id, clock)) {
            "Ese horario ya no está disponible. Elige otro cupo."
        }
        return Appointment(
            id = replacing?.id ?: UUID.randomUUID().toString(),
            name = name.trim(),
            professionalId = professional.id,
            date = date,
            hour = hour,
            cancelled = false,
            ownerId = ownerId
        )
    }
}
