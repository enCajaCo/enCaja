package com.encaja.app

import com.encaja.app.data.CashMovementEntity
import com.encaja.app.data.Catalog
import com.encaja.app.data.SaleEntity
import com.encaja.app.data.ShiftEntity

/** Resumen calculado de un turno: ventas, medios de pago, movimientos y arqueo. */
data class Totals(
    val apertura: Double = 0.0,
    val ventas: Double = 0.0,
    val ventasEfectivo: Double = 0.0,
    val cantidadVentas: Int = 0,
    val porCategoria: Map<String, Double> = emptyMap(),
    val porMedio: Map<String, Double> = emptyMap(),
    val ingresos: Double = 0.0,
    val egresos: Double = 0.0,
    val egresosPorTipo: Map<String, Double> = emptyMap()
) {
    /** Lo que debería haber en la caja: apertura + ventas en efectivo + ingresos - egresos. */
    val cajaEsperada: Double get() = apertura + ventasEfectivo + ingresos - egresos

    fun diferencia(contado: Double): Double = contado - cajaEsperada

    companion object {
        fun of(
            shift: ShiftEntity?,
            sales: List<SaleEntity>,
            movements: List<CashMovementEntity>
        ): Totals {
            val validas = sales.filter { !it.voided }
            val ingresos = movements.filter { it.type == Catalog.INGRESO }
            val egresos = movements.filter { it.type != Catalog.INGRESO }
            return Totals(
                apertura = shift?.openingCash ?: 0.0,
                ventas = validas.sumOf { it.amount },
                ventasEfectivo = validas.filter { it.payment == Catalog.EFECTIVO }.sumOf { it.amount },
                cantidadVentas = validas.size,
                porCategoria = validas.groupBy { it.category }
                    .mapValues { entry -> entry.value.sumOf { it.amount } },
                porMedio = validas.groupBy { it.payment }
                    .mapValues { entry -> entry.value.sumOf { it.amount } },
                ingresos = ingresos.sumOf { it.amount },
                egresos = egresos.sumOf { it.amount },
                egresosPorTipo = egresos.groupBy { it.type }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }
            )
        }
    }
}
