@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.encaja.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import com.encaja.app.data.CashMovementEntity
import com.encaja.app.data.Catalog
import com.encaja.app.money
import com.encaja.app.time

@Composable
fun MovementScreen(
    movements: List<CashMovementEntity>,
    onBack: () -> Unit,
    onAdd: (String, Double, String) -> Unit,
    onDelete: (Long) -> Unit
) {
    var type by rememberSaveable { mutableStateOf(Catalog.movementTypes.first()) }
    var amount by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    val value = amount.toDoubleOrNull() ?: 0.0

    AppScaffold(title = "Movimiento de caja", onBack = onBack) {
        Text(
            "Gasto, pago a proveedor y retiro descuentan de la caja. Ingreso la aumenta.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Catalog.movementTypes.forEach { t ->
                FilterChip(
                    selected = type == t,
                    onClick = { type = t },
                    label = { Text(t, fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() }.take(9) },
            label = { Text("Importe") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it.take(80) },
            label = { Text("Descripción (a quién / por qué)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        BigButton("GUARDAR ${money(value)}", enabled = value > 0 && description.isNotBlank()) {
            onAdd(type, value, description.trim())
            amount = ""
            description = ""
        }

        if (movements.isNotEmpty()) {
            HorizontalDivider()
            Text("Movimientos del turno", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            movements.forEach { m ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${m.type} · ${money(m.amount)}", fontWeight = FontWeight.SemiBold)
                            Text(
                                "${time(m.timestamp)} · ${m.description}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onDelete(m.id) }) { Text("Borrar", fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}
