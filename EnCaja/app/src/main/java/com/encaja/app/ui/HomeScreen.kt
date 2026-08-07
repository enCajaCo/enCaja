package com.encaja.app.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.encaja.app.Totals
import com.encaja.app.data.ShiftEntity
import com.encaja.app.money
import com.encaja.app.time

@Composable
fun HomeScreen(
    shift: ShiftEntity,
    totals: Totals,
    onSale: () -> Unit,
    onMovement: () -> Unit,
    onManage: () -> Unit,
    onHistory: () -> Unit
) {
    AppScaffold(
        title = "Hola, ${shift.employee}",
        subtitle = "${shift.shiftName} · abierta ${time(shift.openedAt)}",
        actions = { TextButton(onClick = onHistory) { Text("Historial") } }
    ) {
        Text(
            "Ventas del turno: ${money(totals.ventas)}",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text("${totals.cantidadVentas} operaciones · efectivo ${money(totals.ventasEfectivo)}", fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        BigButton("NUEVA VENTA", onClick = onSale)
        SecondaryButton("MOVIMIENTO DE CAJA", onClick = onMovement)
        SecondaryButton("GESTIÓN / CIERRE", onClick = onManage)
    }
}
