@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.encaja.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.encaja.app.Totals
import com.encaja.app.data.CashMovementEntity
import com.encaja.app.data.SaleEntity
import com.encaja.app.data.ShiftEntity
import com.encaja.app.data.ShiftTotal
import com.encaja.app.day
import com.encaja.app.money
import com.encaja.app.moneySigned
import com.encaja.app.time

@Composable
fun HistoryScreen(
    shifts: List<ShiftEntity>,
    totals: List<ShiftTotal>,
    onRange: (Int) -> Unit,
    onBack: () -> Unit,
    onOpenDetail: (Long) -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(7) }
    val totalsById = totals.associateBy({ it.shiftId }, { it.total })
    val ventasPeriodo = shifts.sumOf { totalsById[it.id] ?: 0.0 }

    AppScaffold(title = "Historial", onBack = onBack) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0 to "Hoy", 7 to "7 días", 30 to "30 días", 365 to "Año").forEach { (days, label) ->
                FilterChip(
                    selected = selected == days,
                    onClick = { selected = days; onRange(days) },
                    label = { Text(label, fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        StatCard(
            "Período",
            listOf(
                "Turnos" to shifts.size.toString(),
                "Ventas" to money(ventasPeriodo)
            ),
            highlight = true
        )
        if (shifts.isEmpty()) {
            Text("Todavía no hay turnos en este período.", fontSize = 14.sp)
        }
        shifts.forEach { s ->
            Card(
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDetail(s.id) }
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${day(s.openedAt)} · ${s.employee}", fontWeight = FontWeight.SemiBold)
                        Text(money(totalsById[s.id] ?: 0.0), fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "${s.shiftName} · ${time(s.openedAt)}" +
                            (s.closedAt?.let { " a ${time(it)}" } ?: " · EN CURSO"),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    s.difference?.let { d ->
                        Text(
                            "Diferencia de caja: ${moneySigned(d)}",
                            fontSize = 12.sp,
                            color = if (kotlin.math.abs(d) < 0.5) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShiftDetailScreen(
    shift: ShiftEntity,
    sales: List<SaleEntity>,
    movements: List<CashMovementEntity>,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit
) {
    val t = Totals.of(shift, sales, movements)
    AppScaffold(
        title = "${shift.employee} · ${day(shift.openedAt)}",
        subtitle = shift.shiftName,
        onBack = onBack
    ) {
        StatCard(
            "Ventas",
            listOf("Total (${t.cantidadVentas} ops.)" to money(t.ventas)) +
                t.porCategoria.map { (c, v) -> c to money(v) }
        )
        StatCard("Medios de pago", t.porMedio.map { (p, v) -> p to money(v) })
        StatCard(
            "Cierre",
            listOfNotNull(
                "Apertura" to money(t.apertura),
                "Caja esperada" to money(shift.expectedCash ?: t.cajaEsperada),
                shift.closingCash?.let { "Contado" to money(it) },
                shift.difference?.let { "Diferencia" to moneySigned(it) }
            ),
            highlight = true
        )
        shift.note?.let { Text("Observaciones: $it", fontSize = 13.sp) }
        if (movements.isNotEmpty()) {
            StatCard("Movimientos", movements.map { "${it.type} · ${it.description}" to money(it.amount) })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onShare, modifier = Modifier.weight(1f)) { Text("Compartir resumen") }
            TextButton(onClick = onExport, modifier = Modifier.weight(1f)) { Text("Exportar CSV") }
        }
    }
}
