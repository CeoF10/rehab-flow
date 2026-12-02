package ec.edu.ueb.rehabflow

import org.junit.Assert.*
import org.junit.Test

class CaptionsTest {
    @Test fun parsesIdentifiersMultilineAndTimingSettings() {
        val cues=parseVtt("WEBVTT\n\n1\n00:00:01.250 --> 00:00:03.500 align:start\nPrimera línea\nSegunda línea\n\n00:05.000 --> 00:07.000\nTexto")
        assertEquals(2,cues.size)
        assertEquals(1250L,cues.first().start)
        assertEquals(3500L,cues.first().end)
        assertEquals("Primera línea\nSegunda línea",cues.first().text)
        assertEquals(5000L,cues.last().start)
    }
}
