package com.encaja.app.data

import android.content.Context

data class Settings(
    val businessName: String = "EnCaja",
    val employees: List<String> = listOf("Natalia", "Rocío", "Encargado"),
    val shifts: List<String> = listOf("09:30 – 16:00", "16:00 – 23:00"),
    val categories: List<String> = listOf("Cigarrillos", "Varios"),
    val quickAmounts: List<Int> = listOf(500, 1000, 2000, 5000),
    val pin: String = "1234"
)

class Prefs(context: Context) {

    private val sp = context.applicationContext.getSharedPreferences("encaja", Context.MODE_PRIVATE)

    fun load(): Settings {
        val d = Settings()
        return Settings(
            businessName = sp.getString("business", d.businessName) ?: d.businessName,
            employees = list("employees", d.employees),
            shifts = list("shifts", d.shifts),
            categories = list("categories", d.categories),
            quickAmounts = list("quick", d.quickAmounts.map { it.toString() })
                .mapNotNull { it.toIntOrNull() }
                .ifEmpty { d.quickAmounts },
            pin = sp.getString("pin", d.pin) ?: d.pin
        )
    }

    fun save(s: Settings) {
        sp.edit()
            .putString("business", s.businessName.ifBlank { "EnCaja" })
            .putString("employees", s.employees.joinToString("|"))
            .putString("shifts", s.shifts.joinToString("|"))
            .putString("categories", s.categories.joinToString("|"))
            .putString("quick", s.quickAmounts.joinToString("|"))
            .putString("pin", s.pin.ifBlank { "1234" })
            .apply()
    }

    private fun list(key: String, fallback: List<String>): List<String> {
        val raw = sp.getString(key, null) ?: return fallback
        val parsed = raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }
        return parsed.ifEmpty { fallback }
    }
}
