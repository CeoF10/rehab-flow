package ec.edu.ueb.rehabflow

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Before fun clearState() {
        ui.activity.getSharedPreferences("rehabflow_demo", 0).edit().clear().commit()
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
    }

    private fun click(text: String) {
        val node = ui.onNodeWithText(text)
        if (ui.onAllNodes(hasText(text) and hasAnyAncestor(hasScrollAction())).fetchSemanticsNodes().isNotEmpty()) {
            node.performScrollTo()
        }
        node.performClick()
        ui.waitForIdle()
    }

    private fun registerAndLogin(
        name: String = "Rosa García",
        cedula: String = "0201458932",
        email: String = "rosa@ejemplo.com",
        password: String = "rehab2026"
    ) {
        click("Crear cuenta nueva")
        ui.onNodeWithText("Nombre completo *").performScrollTo().performTextInput(name)
        ui.onNodeWithText("Cédula de 10 dígitos *").performScrollTo().performTextInput(cedula)
        ui.onNodeWithText("Correo electrónico *").performScrollTo().performTextInput(email)
        ui.onNodeWithText("Contraseña *").performScrollTo().performTextInput(password)
        ui.onNodeWithText("Confirmar contraseña *").performScrollTo().performTextInput(password)
        click("Crear cuenta e ingresar")
    }

    private fun photo(name: String) {
        ui.waitForIdle()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        Thread.sleep(700)
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        fun shell(command: String) {
            android.os.ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(command)).use { it.readBytes() }
        }
        shell("mkdir -p /sdcard/Download/RehabFlowVerified")
        shell("screencap -p /sdcard/Download/RehabFlowVerified/$name.png")
    }

    @Test fun registerBookingReschedulingCancellationAndPrivacy() {
        photo("00-acceso")
        registerAndLogin()
        photo("01-inicio")
        click("Solicitar una cita")
        click("Continuar a profesional")
        ui.onNodeWithText("Cédula de 10 dígitos *").performTextInput("0201458932")
        click("Continuar a profesional")
        click("Continuar a fecha y hora")
        val store = LocalStore(ui.activity)
        val p = store.professionals.first()
        val date = Booking.availableDays(p, emptyList()).first()
        click(prettyDate(date.toString()))
        click(Booking.slots(p, date, emptyList()).first())
        click("Revisar cita")
        photo("02-resumen")
        click("Confirmar cita")
        ui.onNodeWithText("Cita confirmada").assertExists()
        val first = store.appointments().single()
        assertTrue(first.code.startsWith("IESS-"))
        assertFalse(ui.activity.getSharedPreferences("rehabflow_demo", 0).all.toString().contains("0201458932"))
        click("Ver mis citas")
        click("Reprogramar ${first.code}")
        click("Revisar cita")
        click("Confirmar nuevo horario")
        assertEquals(first.id, store.appointments().single().id)
        click("Ver mis citas")
        click("Cancelar ${first.code}")
        click("Conservar cita")
        assertFalse(store.appointments().single().cancelled)
        click("Cancelar ${first.code}")
        click("Sí, cancelar cita")
        assertTrue(store.appointments().single().cancelled)
        photo("03-historial")
    }

    @Test fun accessibilityWcagControlsPreserveDraftAndSurviveRotation() {
        registerAndLogin(name = "Carlos Mendoza", cedula = "0201122330", email = "carlos@ejemplo.com")
        click("Solicitar una cita")
        ui.onNodeWithText("Cédula de 10 dígitos *").performTextInput("0201122330")
        ui.onNodeWithContentDescription("Abrir accesibilidad").performClick()
        ui.onNodeWithContentDescription("Texto grande").performClick()
        ui.onNodeWithContentDescription("Alto contraste").performClick()
        ui.onNodeWithContentDescription("Controles grandes").performScrollTo().performClick()
        ui.onNodeWithContentDescription("Espaciado amplio de lectura").performScrollTo().performClick()
        ui.onNodeWithText("Listo").performClick()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Nombre completo *").assertTextContains("Carlos Mendoza")
        ui.onNodeWithText("Cédula de 10 dígitos *").assertTextContains("0201122330")
        photo("04-accesibilidad")
        click("Continuar a profesional")
        ui.onNodeWithText("Paso 2 de 4 · Profesional").assertExists()
    }

    @Test fun guestCanBrowseProfessionalsAndVideosWithoutAccount() {
        click("Explorar sin cuenta")
        click("Profesionales")
        ui.onNodeWithText("Buscar nombre o especialidad").performTextInput("Fisioterapia")
        ui.onNodeWithText("1 profesional").assertExists()
        ui.onNodeWithText("Dra. María Toaza").assertExists()
        ui.onNodeWithText("Ejercicios").performClick()
        ui.onNodeWithText("Reproducir video").performScrollTo()
        try {
            ui.waitUntil(15000) { ui.onAllNodes(hasText("Reproducir video") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: Exception) {
            photo("05-video-diagnostico")
            throw e
        }
        click("Reproducir video")
        ui.waitUntil(15000) { ui.onAllNodesWithText("Pausar video").fetchSemanticsNodes().isNotEmpty() }
        click("Pausar video")
        click("Leer transcripción y pasos")
        ui.onNodeWithText("Transcripción").assertExists()
        photo("05-ejercicios")
    }

    @Test fun logoutReLoginAndAccountDeletionWorkCleanly() {
        registerAndLogin(name = "Ana Chimbo", cedula = "0205544331", email = "ana@ejemplo.com")
        ui.onNodeWithText("Más").performClick()
        click("Cerrar sesión")
        ui.onNodeWithText("Cerrar sesión").performClick()
        ui.waitForIdle()
        ui.onNodeWithText("Correo electrónico o cédula *").performScrollTo().performTextInput("0205544331")
        ui.onNodeWithText("Contraseña *").performScrollTo().performTextInput("rehab2026")
        click("Ingresar a mi cuenta")
        ui.onNodeWithText("Hola, Ana").assertExists()
        ui.onNodeWithText("Más").performClick()
        click("Privacidad y datos")
        click("Eliminar mi cuenta y mis citas")
        ui.onNodeWithText("Eliminar cuenta").performClick()
        ui.waitForIdle()
        assertTrue(LocalStore(ui.activity).accounts().isEmpty())
    }
}
