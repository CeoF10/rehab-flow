package ec.edu.ueb.rehabflow

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("rehabflow_demo", Context.MODE_PRIVATE)
    private val content = JSONObject(context.assets.open("contenido.json").bufferedReader().use { it.readText() })

    val professionals = content.getJSONArray("especialistas").mapObjects { p ->
        Professional(
            id = p.getInt("id"),
            name = p.getString("nombre"),
            specialty = p.getString("especialidad"),
            focus = p.getString("enfoque"),
            schedule = p.getString("horario"),
            days = p.getJSONArray("dias").let { a -> (0 until a.length()).map { a.getInt(it) } },
            hours = p.getJSONArray("horas").strings()
        )
    }

    val exercises = content.getJSONArray("ejercicios").mapObjects { e ->
        Exercise(
            title = e.getString("titulo"),
            file = e.getString("video").substringAfterLast('/').removeSuffix(".mp4"),
            level = e.optString("nivel", "Nivel general"),
            duration = e.getString("duracion"),
            description = e.getString("desc"),
            transcript = e.getString("transcripcion"),
            steps = e.getJSONArray("pasos").strings(),
            author = e.getString("especialista")
        )
    }

    fun appointments(): List<Appointment> = runCatching {
        JSONArray(prefs.getString("appointments", "[]")).mapObjects { p ->
            Appointment(
                id = p.getString("id"),
                name = p.getString("name"),
                professionalId = p.getInt("professionalId"),
                date = p.getString("date"),
                hour = p.getString("hour"),
                cancelled = p.getBoolean("cancelled"),
                ownerId = p.optString("ownerId", "")
            )
        }
    }.getOrDefault(emptyList())

    fun save(appointments: List<Appointment>) {
        val a = JSONArray()
        appointments.forEach { p ->
            a.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("professionalId", p.professionalId)
                put("date", p.date)
                put("hour", p.hour)
                put("cancelled", p.cancelled)
                put("ownerId", p.ownerId)
            })
        }
        prefs.edit { putString("appointments", a.toString()) }
    }

    fun accounts(): List<PatientAccount> = runCatching {
        JSONArray(prefs.getString("accounts", "[]")).mapObjects { a ->
            PatientAccount(
                id = a.getString("id"),
                name = a.getString("name"),
                email = a.getString("email"),
                cedulaHash = a.getString("cedulaHash"),
                passwordHash = a.getString("passwordHash"),
                salt = a.getString("salt")
            )
        }
    }.getOrDefault(emptyList())

    fun saveAccounts(accounts: List<PatientAccount>) {
        val array = JSONArray()
        accounts.forEach { acc ->
            array.put(JSONObject().apply {
                put("id", acc.id)
                put("name", acc.name)
                put("email", acc.email)
                put("cedulaHash", acc.cedulaHash)
                put("passwordHash", acc.passwordHash)
                put("salt", acc.salt)
            })
        }
        prefs.edit { putString("accounts", array.toString()) }
    }

    fun sessionAccountId(): String = prefs.getString("sessionAccountId", "") ?: ""

    fun setSessionAccountId(id: String) {
        prefs.edit { putString("sessionAccountId", id) }
    }

    fun text(key: String): String = prefs.getString(key, "") ?: ""
    fun flag(key: String, default: Boolean = false): Boolean = prefs.getBoolean(key, default)
    fun float(key: String, default: Float = 1.0f): Float = prefs.getFloat(key, default)

    fun set(key: String, value: String) {
        prefs.edit { putString(key, value) }
    }

    fun set(key: String, value: Boolean) {
        prefs.edit { putBoolean(key, value) }
    }

    fun set(key: String, value: Float) {
        prefs.edit { putFloat(key, value) }
    }

    fun clearData() {
        prefs.edit {
            remove("appointments")
            remove("accounts")
            remove("sessionAccountId")
            remove("name")
            remove("email")
        }
    }
}

private fun JSONArray.strings(): List<String> = (0 until length()).map { getString(it) }
private fun <T> JSONArray.mapObjects(f: (JSONObject) -> T): List<T> = (0 until length()).map { f(getJSONObject(it)) }
