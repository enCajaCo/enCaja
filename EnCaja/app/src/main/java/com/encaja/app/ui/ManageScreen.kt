package com.encaja.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.encaja.app.Totals
import com.encaja.app.data.ShiftEntity
import com.encaja.app.money
import com.encaja.app.moneySigned
import com.encaja.app.time

@Composable
fun ManageScreen(
    shift: ShiftEntity,
    totals: Totals,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onClose: (Double, String) -> Unit
) {
    var counted by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }

    val countedValue = counted.toDoubleOrNull()
    val diferencia = countedValue?.let { totals.diferencia(it) }

    if (confirming && countedValue != null) {
        ConfirmDialog(
            title = "Cerrar caja",
            message = "Contado ${money(countedValue)} sobre ${money(totals.cajaEsperada)} esperados. " +
                "Diferencia ${moneySigned(diferencia ?: 0.0)}. El turno queda cerrado y no se puede editar.",
            confirmText = "Cerrar caja",
            onConfirm = { confirming = false; onClose(countedValue, note) },
            onDismiss = { confirming = false }
        )
    }

    AppScaffold(
        title = "Gestión del turno",
        subtitle = "${shift.employee} · desde ${time(shift.openedAt)}",
        onBack = onBack
    ) {
        StatCard(
            "Ventas",
            listOf("Total (${totals.cantidadVentas} ops.)" to money(totals.ventas)) +
                totals.porCategoria.map { (c, v) -> c to money(v) }
        )
        StatCard("Medios de pago", totals.porMedio.map { (p, v) -> p to money(v) })
        StatCard(
            "Movimientos",
            listOfNotNull(
                if (totals.ingresos > 0) "Ingresos" to money(totals.ingresos) else null
            ) + totals.egresosPorTipo.map { (t, v) -> t to "- ${money(v)}" }
        )
        StatCard(
            "Arqueo",
            listOf(
                "Apertura" to money(totals.apertura),
                "Ventas en efectivo" to money(totals.ventasEfectivo),
                "Ingresos" to money(totals.ingresos),
                "Egresos" to "- ${money(totals.egresos)}",
                "Caja esperada" to money(totals.cajaEsperada)
            ),
            highlight = true
        )

        OutlinedTextField(
            value = counted,
            onValueChange = { counted = it.filter { c -> c.isDigit() }.take(9) },
            label = { Text("Dinero contado al cierre") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        if (diferencia != null) {
            Text(
                "Diferencia: ${moneySigned(diferencia)}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (kotlin.math.abs(diferencia) < 0.5) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(140) },
            label = { Text("Observaciones (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onShare, modifier = Modifier.weight(1f)) { Text("Compartir resumen") }
            TextButton(onClick = onExport, modifier = Modifier.weight(1f)) { Text("Exportar CSV") }
        }

        BigButton("CERRAR CAJA", enabled = countedValue != null) { confirming = true }
    }
}
