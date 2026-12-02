package ec.edu.ueb.rehabflow

import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class BookingTest {
    // Monday, 09:00 in Ecuador; host timezone must not affect results.
    private val clock = Clock.fixed(Instant.parse("2026-11-23T14:00:00Z"), Ecuador)
    private val p = Professional(1, "Profesional ficticio", "Fisioterapia", "", "", listOf(1, 2, 3, 4, 5), listOf("08:00", "09:00", "09:30", "10:00"))
    private val day = LocalDate.parse("2026-11-23")
    private val a = Appointment("original", "Rosa García", 1, day.toString(), "09:30")

    @Test fun pastAndCurrentSlotsAreExcluded() {
        assertEquals(listOf("09:30", "10:00"), Booking.slots(p, day, emptyList(), clock = clock))
        assertTrue(Booking.slots(p, day.minusDays(1), emptyList(), clock = clock).isEmpty())
    }

    @Test fun weekendIsNotOffered() {
        assertTrue(Booking.slots(p, LocalDate.parse("2026-11-28"), emptyList(), clock = clock).isEmpty())
    }

    @Test fun occupancyIsPerProfessionalAndCancelledSlotsAreReleased() {
        assertEquals(listOf("10:00"), Booking.slots(p, day, listOf(a), clock = clock))
        assertEquals(listOf("09:30", "10:00"), Booking.slots(p, day, listOf(a.copy(cancelled = true)), clock = clock))
        assertEquals(listOf("09:30", "10:00"), Booking.slots(p.copy(id = 2), day, listOf(a), clock = clock))
    }

    @Test fun reschedulingRetainsCodeAndMayKeepOwnSlot() {
        val updated = Booking.confirm("Rosa García", p, day.toString(), "09:30", listOf(a), a, clock)
        assertEquals(a.id, updated.id)
        assertEquals(a.code, updated.code)
        assertTrue(updated.code.startsWith("IESS-"))
    }

    @Test(expected = IllegalArgumentException::class) fun duplicateCannotBeConfirmed() {
        Booking.confirm("Rosa García", p, day.toString(), "09:30", listOf(a), clock = clock)
    }

    @Test(expected = IllegalArgumentException::class) fun cancelledAppointmentCannotBeRescheduled() {
        Booking.confirm("Rosa García", p, day.toString(), "10:00", listOf(a), a.copy(cancelled = true), clock)
    }

    @Test fun validatesEcuadorianCedulaAlgorithmAndProvinces() {
        // Invalid lengths, repeated digits, invalid province, invalid 3rd digit, wrong check digit
        assertNotNull(Booking.idError("1234"))
        assertNotNull(Booking.idError("０２０１４５８９３２"))
        assertNotNull(Booking.idError("0000000000"))
        assertNotNull(Booking.idError("2222222222"))
        assertNotNull(Booking.idError("1234567890"))
        assertNotNull(Booking.idError("9901458932")) // invalid province 99
        assertNotNull(Booking.idError("0261458932")) // invalid 3rd digit 6
        assertNotNull(Booking.idError("0201458939")) // wrong check digit

        // Valid Ecuadorian cedulas (Module 10)
        assertNull(Booking.idError("0201458932"))
        assertEquals("Bolívar", Booking.cedulaProvince("0201458932"))
        assertNull(Booking.idError("1710034065"))
        assertEquals("Pichincha", Booking.cedulaProvince("1710034065"))
        assertNull(Booking.idError("0926687856"))
        assertEquals("Guayas", Booking.cedulaProvince("0926687856"))
    }

    @Test fun validatesFullNameAndEmailStrictly() {
        assertNotNull(Booking.nameError("  "))
        assertNotNull(Booking.nameError("Ana")) // missing last name
        assertNotNull(Booking.nameError("Ana 123")) // numbers not allowed
        assertNull(Booking.nameError("Ana Pérez"))
        assertNull(Booking.nameError("José María Toaza"))

        assertNotNull(Booking.emailError("correo@"))
        assertNotNull(Booking.emailError("ana..perez@correo.com"))
        assertNotNull(Booking.emailError("ana@correo.c"))
        assertNull(Booking.emailError("ana@ejemplo.com"))
        assertNull(Booking.emailError("paciente@ueb.edu.ec"))
    }

    @Test fun reminderStatusNeverClaimsAttendance() {
        assertEquals("Próxima", a.status(clock))
        assertEquals("Cancelada", a.copy(cancelled = true).status(clock))
        assertEquals("Pasada", a.copy(hour = "08:00").status(clock))
    }

    @Test fun nextAvailableSlotSkipsOccupiedSlots() {
        assertEquals(day to "09:30", Booking.nextAvailableSlot(p, emptyList(), clock = clock))
        assertEquals(day to "10:00", Booking.nextAvailableSlot(p, listOf(a), clock = clock))
    }

    @Test fun upcomingWorkdaysExcludeWeekends() {
        val workdays = Booking.upcomingWorkdays(5, clock = clock)
        assertEquals(5, workdays.size)
        assertTrue(workdays.none { it.dayOfWeek == DayOfWeek.SATURDAY || it.dayOfWeek == DayOfWeek.SUNDAY })
    }

    @Test fun symptomGuideMapsEverydayNeedsToMatchingSpecialists() {
        assertEquals(1, Booking.guideFor("muscular")?.professionalId)
        assertEquals(2, Booking.guideFor("articular")?.professionalId)
        assertEquals(3, Booking.guideFor("diario")?.professionalId)
        assertEquals(4, Booking.guideFor("neuro")?.professionalId)
        assertNull(Booking.guideFor("desconocido"))
    }

    @Test fun formattingHelpersHandleSpanishGrammarAndDuration() {
        assertEquals("1 cita", pluralize(1, "cita", "citas"))
        assertEquals("3 citas", pluralize(3, "cita", "citas"))
        assertEquals("0:00", formatDuration(-500))
        assertEquals("3:13", formatDuration(193_000))
        assertTrue(prettyDate("2026-11-23").first().isUpperCase())
    }
}
