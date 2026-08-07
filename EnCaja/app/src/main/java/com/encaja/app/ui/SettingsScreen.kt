package com.encaja.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import com.encaja.app.data.Settings

@Composable
fun SettingsScreen(
    settings: Settings,
    onBack: () -> Unit,
    onSave: (Settings) -> Unit
) {
    var business by rememberSaveable { mutableStateOf(settings.businessName) }
    var employees by rememberSaveable { mutableStateOf(settings.employees.joinToString(", ")) }
    var shifts by rememberSaveable { mutableStateOf(settings.shifts.joinToString(", ")) }
    var categories by rememberSaveable { mutableStateOf(settings.categories.joinToString(", ")) }
    var quick by rememberSaveable { mutableStateOf(settings.quickAmounts.joinToString(", ")) }
    var pin by rememberSaveable { mutableStateOf(settings.pin) }

    fun parse(text: String) = text.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    AppScaffold(title = "Ajustes", onBack = onBack) {
        Text(
            "Separá cada opción con una coma.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Field("Nombre del negocio", business) { business = it }
        Field("Empleados", employees) { employees = it }
        Field("Turnos", shifts) { shifts = it }
        Field("Categorías de venta", categories) { categories = it }
        Field("Montos rápidos", quick, numeric = false) { quick = it }
        OutlinedTextField(
            value = pin,
            onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8) },
            label = { Text("PIN de gestión") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth()
        )
        BigButton("GUARDAR") {
            onSave(
                Settings(
                    businessName = business.trim(),
                    employees = parse(employees).ifEmpty { settings.employees },
                    shifts = parse(shifts).ifEmpty { settings.shifts },
                    categories = parse(categories).take(4).ifEmpty { settings.categories },
                    quickAmounts = parse(quick).mapNotNull { it.toIntOrNull() }
                        .ifEmpty { settings.quickAmounts },
                    pin = pin.ifBlank { settings.pin }
                )
            )
            onBack()
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    numeric: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number)
        else KeyboardOptions.Default,
        modifier = Modifier.fillMaxWidth()
    )
}
