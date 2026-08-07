@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.encaja.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.encaja.app.data.Catalog
import com.encaja.app.data.SaleEntity
import com.encaja.app.money
import com.encaja.app.time

@Composable
fun SaleScreen(
    categories: List<String>,
    quickAmounts: List<Int>,
    sales: List<SaleEntity>,
    onBack: () -> Unit,
    onSale: (Double, String, String) -> Unit,
    onVoid: (Long) -> Unit
) {
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(categories.firstOrNull() ?: "Varios") }
    var payment by rememberSaveable { mutableStateOf(Catalog.EFECTIVO) }
    var toVoid by remember { mutableStateOf<SaleEntity?>(null) }

    val value = amount.toDoubleOrNull() ?: 0.0

    toVoid?.let { sale ->
        ConfirmDialog(
            title = "Anular venta",
            message = "Se anula la venta de ${money(sale.amount)} (${sale.category} · ${sale.payment}). " +
                "Queda registrada como anulada.",
            confirmText = "Anular",
            onConfirm = { onVoid(sale.id); toVoid = null },
            onDismiss = { toVoid = null }
        )
    }

    AppScaffold(title = "Nueva venta", onBack = onBack) {
        AmountDisplay(amount)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickAmounts.take(4).forEach { q ->
                TextButton(
                    onClick = { amount = ((value + q).toLong()).toString() },
                    modifier = Modifier.weight(1f)
                ) { Text("+$q", fontSize = 13.sp) }
            }
        }

        Text("Categoría", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { c ->
                FilterChip(
                    selected = category == c,
                    onClick = { category = c },
                    label = { Text(c) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Text("Medio de pago", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Catalog.payments.forEach { p ->
                FilterChip(
                    selected = payment == p,
                    onClick = { payment = p },
                    label = { Text(p, fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Keypad { key ->
            amount = when (key) {
                "⌫" -> amount.dropLast(1)
                else -> (amount + key).trimStart('0').take(9)
            }
        }

        BigButton("COBRAR ${money(value)}", enabled = value > 0) {
            onSale(value, category, payment)
            amount = ""
            payment = Catalog.EFECTIVO
        }

        if (sales.isNotEmpty()) {
            HorizontalDivider()
            Text("Últimas ventas", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            sales.take(8).forEach { sale ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .height(44.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                money(sale.amount),
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (sale.voided) TextDecoration.LineThrough else null
                            )
                            Text(
                                "${time(sale.timestamp)} · ${sale.category} · ${sale.payment}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (sale.voided) {
                            Text("ANULADA", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                        } else {
                            TextButton(onClick = { toVoid = sale }) { Text("Anular", fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }
}
