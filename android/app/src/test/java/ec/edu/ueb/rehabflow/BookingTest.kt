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
    private val a = Appointment("original", "Persona ficticia", 1, day.toString(), "09:30")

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
        val updated = Booking.confirm("Persona ficticia", p, day.toString(), "09:30", listOf(a), a, clock)
        assertEquals(a.id, updated.id)
        assertEquals(a.code, updated.code)
        assertTrue(updated.code.startsWith("IESS-"))
    }

    @Test(expected = IllegalArgumentException::class) fun duplicateCannotBeConfirmed() {
        Booking.confirm("Persona ficticia", p, day.toString(), "09:30", listOf(a), clock = clock)
    }

    @Test(expected = IllegalArgumentException::class) fun cancelledAppointmentCannotBeRescheduled() {
        Booking.confirm("Persona ficticia", p, day.toString(), "10:00", listOf(a), a.copy(cancelled = true), clock)
    }

    @Test fun validationExplainsInvalidInputs() {
        assertNotNull(Booking.idError("1234"))
        assertNotNull(Booking.idError("１２３４５６７８９０"))
        assertNull(Booking.idError("1234567890"))
        assertNotNull(Booking.nameError("  "))
        assertNull(Booking.nameError("Ana Pérez"))
        assertNotNull(Booking.emailError("correo@"))
        assertNull(Booking.emailError("ana@ejemplo.com"))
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

    @Test fun formattingHelpersHandleSpanishGrammarAndDuration() {
        assertEquals("1 cita", pluralize(1, "cita", "citas"))
        assertEquals("3 citas", pluralize(3, "cita", "citas"))
        assertEquals("0:00", formatDuration(-500))
        assertEquals("3:13", formatDuration(193_000))
        assertTrue(prettyDate("2026-11-23").first().isUpperCase())
    }
}
