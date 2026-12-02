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
    private val ecuadorProvinces = mapOf(
        1 to "Azuay",
        2 to "Bolívar",
        3 to "Cañar",
        4 to "Carchi",
        5 to "Cotopaxi",
        6 to "Chimborazo",
        7 to "El Oro",
        8 to "Esmeraldas",
        9 to "Guayas",
        10 to "Imbabura",
        11 to "Loja",
        12 to "Los Ríos",
        13 to "Manabí",
        14 to "Morona Santiago",
        15 to "Napo",
        16 to "Pastaza",
        17 to "Pichincha",
        18 to "Tungurahua",
        19 to "Zamora Chinchipe",
        20 to "Galápagos",
        21 to "Sucumbíos",
        22 to "Orellana",
        23 to "Santo Domingo de los Tsáchilas",
        24 to "Santa Elena",
        30 to "Exterior"
    )

    private val nameRegex = Regex("^[\\p{L}]+([\\s'-][\\p{L}]+)*$")
    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    fun nameError(name: String): String? {
        val clean = name.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return "Escribe tu nombre y apellido. Ejemplo: Rosa García."
        if (!nameRegex.matches(clean)) return "El nombre solo debe contener letras y espacios, sin números ni símbolos."
        val parts = clean.split(' ').filter { it.isNotEmpty() }
        if (parts.size < 2 || parts.any { it.length < 2 }) {
            return "Escribe tu nombre y al menos un apellido (mínimo 2 letras cada uno). Ejemplo: Rosa García."
        }
        return null
    }

    /**
     * Valida una cédula ecuatoriana oficial (Registro Civil del Ecuador):
     * 10 dígitos, código de provincia válido (01-24 o 30), tercer dígito 0-5 (persona natural)
     * y dígito verificador por algoritmo Módulo 10.
     */
    fun idError(id: String): String? {
        if (!id.matches(Regex("[0-9]{10}"))) {
            return "Escribe los 10 dígitos de tu cédula ecuatoriana, sin espacios ni guiones."
        }
        if (id.all { it == id[0] }) {
            return "Esa secuencia de dígitos repetidos no corresponde a una cédula válida."
        }
        val province = id.substring(0, 2).toInt()
        if (province !in ecuadorProvinces) {
            return "Los dos primeros dígitos ($province) no corresponden a una provincia válida del Ecuador (01 a 24, o 30)."
        }
        val thirdDigit = id[2].digitToInt()
        if (thirdDigit !in 0..5) {
            return "El tercer dígito de una cédula ecuatoriana debe estar entre 0 y 5."
        }
        val coefficients = intArrayOf(2, 1, 2, 1, 2, 1, 2, 1, 2)
        var sum = 0
        for (i in 0 until 9) {
            var product = id[i].digitToInt() * coefficients[i]
            if (product >= 10) product -= 9
            sum += product
        }
        val expectedCheckDigit = (10 - (sum % 10)) % 10
        val actualCheckDigit = id[9].digitToInt()
        if (actualCheckDigit != expectedCheckDigit) {
            return "El número de cédula no es válido en Ecuador (dígito verificador incorrecto). Revísalo e inténtalo nuevamente."
        }
        return null
    }

    fun cedulaProvince(id: String): String? {
        if (idError(id) != null) return null
        return ecuadorProvinces[id.substring(0, 2).toInt()]
    }

    fun emailError(email: String): String? {
        val clean = email.trim()
        if (clean.isEmpty()) return "Escribe tu correo electrónico. Ejemplo: nombre@correo.com."
        val localPart = clean.substringBefore('@', "")
        if (".." in clean || localPart.startsWith('.') || localPart.endsWith('.') || !emailRegex.matches(clean)) {
            return "Escribe un correo electrónico válido (ejemplo: nombre@correo.com o usuario@ueb.edu.ec)."
        }
        return null
    }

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

    data class SymptomGuide(
        val key: String,
        val label: String,
        val professionalId: Int,
        val reason: String,
        val suggestsExercises: Boolean = false
    )

    val symptomGuides: List<SymptomGuide> = listOf(
        SymptomGuide(
            key = "muscular",
            label = "Dolor muscular o rigidez",
            professionalId = 1,
            reason = "Ideal para recuperar movilidad, aliviar sobrecargas musculares y seguir rehabilitación física.",
            suggestsExercises = true
        ),
        SymptomGuide(
            key = "articular",
            label = "Golpes o articulaciones",
            professionalId = 2,
            reason = "Recomendado para golpes, fracturas, dolor en rodillas, hombros o lesiones óseas."
        ),
        SymptomGuide(
            key = "diario",
            label = "Tareas diarias o mano",
            professionalId = 3,
            reason = "Apoyo para recuperar autonomía al agarrar objetos, vestirse y realizar actividades cotidianas."
        ),
        SymptomGuide(
            key = "neuro",
            label = "Equilibrio o hormigueo",
            professionalId = 4,
            reason = "Indicado para valorar coordinación, sensibilidad, marcha o alteraciones neurológicas."
        )
    )

    fun guideFor(key: String): SymptomGuide? = symptomGuides.firstOrNull { it.key == key }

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
            name = name.trim().replace(Regex("\\s+"), " "),
            professionalId = professional.id,
            date = date,
            hour = hour,
            cancelled = false,
            ownerId = ownerId
        )
    }
}
