package com.encaja.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shifts")
data class ShiftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employee: String,
    val shiftName: String,
    val openedAt: Long,
    val openingCash: Double,
    val closedAt: Long? = null,
    val closingCash: Double? = null,
    val expectedCash: Double? = null,
    val difference: Double? = null,
    val note: String? = null,
    val status: String = "OPEN"
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shiftId: Long,
    val timestamp: Long,
    val amount: Double,
    val category: String,
    val payment: String,
    val voided: Boolean = false
)

@Entity(tableName = "cash_movements")
data class CashMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shiftId: Long,
    val timestamp: Long,
    val type: String,
    val amount: Double,
    val description: String
)

data class ShiftTotal(val shiftId: Long, val total: Double)

object Catalog {
    const val EFECTIVO = "Efectivo"
    val payments = listOf(EFECTIVO, "Débito", "Crédito", "Transferencia", "QR")
    const val INGRESO = "Ingreso"
    val movementTypes = listOf("Gasto", "Proveedor", "Retiro", INGRESO)
}
