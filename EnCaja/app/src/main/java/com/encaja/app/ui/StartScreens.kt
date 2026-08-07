package com.encaja.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.encaja.app.money

@Composable
fun EmployeeScreen(
    businessName: String,
    employees: List<String>,
    onSettings: () -> Unit,
    onHistory: () -> Unit,
    onSelect: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        Text(businessName, fontSize = 40.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text("¿Quién está trabajando?", fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))
        employees.forEach { name -> BigButton(name) { onSelect(name) } }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            TextButton(onClick = onHistory) { Text("Historial") }
            TextButton(onClick = onSettings) { Text("Ajustes") }
        }
    }
}

@Composable
fun ShiftScreen(employee: String, shifts: List<String>, onBack: () -> Unit, onSelect: (String) -> Unit) {
    AppScaffold(title = "Turno", subtitle = employee, onBack = onBack) {
        Text("Seleccioná el turno", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        shifts.forEach { s -> BigButton(s) { onSelect(s) } }
    }
}

@Composable
fun OpeningScreen(
    employee: String,
    shiftName: String,
    onBack: () -> Unit,
    onOpen: (Double) -> Unit
) {
    var amount by rememberSaveable { mutableStateOf("") }
    AppScaffold(title = "Apertura de caja", subtitle = "$employee · $shiftName", onBack = onBack) {
        Text("¿Con cuánto dinero arranca la caja?", fontSize = 16.sp)
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() }.take(9) },
            label = { Text("Dinero inicial") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Text(money(amount.toDoubleOrNull() ?: 0.0), fontSize = 30.sp, fontWeight = FontWeight.Bold)
        BigButton("ABRIR CAJA", enabled = amount.isNotBlank()) {
            onOpen(amount.toDoubleOrNull() ?: 0.0)
        }
    }
}
