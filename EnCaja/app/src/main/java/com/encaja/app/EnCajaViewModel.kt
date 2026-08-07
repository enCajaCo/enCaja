package com.encaja.app

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.encaja.app.data.CashMovementEntity
import com.encaja.app.data.EnCajaDatabase
import com.encaja.app.data.Prefs
import com.encaja.app.data.SaleEntity
import com.encaja.app.data.Settings
import com.encaja.app.data.ShiftEntity
import com.encaja.app.data.ShiftTotal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class EnCajaViewModel(private val app: Application) : ViewModel() {

    private val dao = EnCajaDatabase.get(app).dao()
    private val prefs = Prefs(app)

    var settings by mutableStateOf(prefs.load())
        private set

    fun saveSettings(newSettings: Settings) {
        prefs.save(newSettings)
        settings = prefs.load()
    }

    val currentShift: StateFlow<ShiftEntity?> =
        dao.currentShift().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val sales: StateFlow<List<SaleEntity>> = currentShift
        .flatMapLatest { shift -> if (shift == null) flowOf(emptyList()) else dao.sales(shift.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val movements: StateFlow<List<CashMovementEntity>> = currentShift
        .flatMapLatest { shift -> if (shift == null) flowOf(emptyList()) else dao.movements(shift.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totals: StateFlow<Totals> =
        combine(currentShift, sales, movements) { shift, s, m -> Totals.of(shift, s, m) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Totals())

    private val range = MutableStateFlow(daysAgo(7) to Long.MAX_VALUE)

    val history: StateFlow<List<ShiftEntity>> = range
        .flatMapLatest { (from, to) -> dao.shiftsBetween(from, to) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val historyTotals: StateFlow<List<ShiftTotal>> =
        dao.salesTotals().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setRangeDays(days: Int) {
        range.value = (if (days <= 0) startOfToday() else daysAgo(days)) to Long.MAX_VALUE
    }

    /** Último cierre, para mostrar el resumen apenas se cierra la caja. */
    var lastClosed by mutableStateOf<Pair<ShiftEntity, Totals>?>(null)
        private set

    fun dismissLastClosed() { lastClosed = null }

    fun openShift(employee: String, shiftName: String, cash: Double) = viewModelScope.launch {
        dao.insertShift(
            ShiftEntity(
                employee = employee,
                shiftName = shiftName,
                openedAt = System.currentTimeMillis(),
                openingCash = cash
            )
        )
    }

    fun addSale(shiftId: Long, amount: Double, category: String, payment: String) =
        viewModelScope.launch {
            dao.insertSale(
                SaleEntity(
                    shiftId = shiftId,
                    timestamp = System.currentTimeMillis(),
                    amount = amount,
                    category = category,
                    payment = payment
                )
            )
        }

    fun voidSale(id: Long) = viewModelScope.launch { dao.voidSale(id) }

    fun addMovement(shiftId: Long, type: String, amount: Double, description: String) =
        viewModelScope.launch {
            dao.insertMovement(
                CashMovementEntity(
                    shiftId = shiftId,
                    timestamp = System.currentTimeMillis(),
                    type = type,
                    amount = amount,
                    description = description
                )
            )
        }

    fun deleteMovement(id: Long) = viewModelScope.launch { dao.deleteMovement(id) }

    fun closeShift(shift: ShiftEntity, counted: Double, note: String) = viewModelScope.launch {
        val t = Totals.of(shift, dao.salesOnce(shift.id), dao.movementsOnce(shift.id))
        val esperada = t.cajaEsperada
        val diferencia = counted - esperada
        dao.closeShift(
            id = shift.id,
            closedAt = System.currentTimeMillis(),
            counted = counted,
            expected = esperada,
            difference = diferencia,
            note = note.ifBlank { null }
        )
        val closed = dao.shiftById(shift.id)
        if (closed != null) lastClosed = closed to t
    }

    /** Carga un turno cerrado con su detalle para la pantalla de historial. */
    fun loadDetail(shiftId: Long, onLoaded: (ShiftEntity?, List<SaleEntity>, List<CashMovementEntity>) -> Unit) =
        viewModelScope.launch {
            onLoaded(dao.shiftById(shiftId), dao.salesOnce(shiftId), dao.movementsOnce(shiftId))
        }

    // ---------- Resumen y exportación ----------

    fun summaryText(shift: ShiftEntity, t: Totals, counted: Double?): String = buildString {
        appendLine("${settings.businessName} · Cierre de caja")
        appendLine("${shift.employee} · ${shift.shiftName}")
        appendLine("${day(shift.openedAt)}  ${time(shift.openedAt)} - ${shift.closedAt?.let { time(it) } ?: "en curso"}")
        appendLine("—")
        appendLine("Apertura: ${money(t.apertura)}")
        appendLine("Ventas (${t.cantidadVentas}): ${money(t.ventas)}")
        t.porCategoria.forEach { (c, v) -> appendLine("  · $c: ${money(v)}") }
        appendLine("Medios de pago:")
        t.porMedio.forEach { (p, v) -> appendLine("  · $p: ${money(v)}") }
        if (t.ingresos > 0) appendLine("Ingresos de caja: ${money(t.ingresos)}")
        if (t.egresos > 0) {
            appendLine("Egresos de caja: ${money(t.egresos)}")
            t.egresosPorTipo.forEach { (tipo, v) -> appendLine("  · $tipo: ${money(v)}") }
        }
        appendLine("—")
        appendLine("Caja esperada: ${money(t.cajaEsperada)}")
        if (counted != null) {
            appendLine("Contado: ${money(counted)}")
            appendLine("Diferencia: ${moneySigned(counted - t.cajaEsperada)}")
        }
        shift.note?.let { appendLine("Nota: $it") }
    }

    fun shareText(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir resumen"))
    }

    fun exportCsv(context: Context, shiftId: Long) = viewModelScope.launch {
        val shift = dao.shiftById(shiftId) ?: return@launch
        val ventas = dao.salesOnce(shiftId)
        val movs = dao.movementsOnce(shiftId)
        val csv = buildString {
            appendLine("Tipo;Fecha;Hora;Importe;Categoria/Tipo;Medio/Descripcion;Estado")
            ventas.forEach {
                appendLine(
                    "Venta;${day(it.timestamp)};${time(it.timestamp)};${"%.2f".format(it.amount)};" +
                        "${it.category};${it.payment};${if (it.voided) "ANULADA" else "OK"}"
                )
            }
            movs.forEach {
                appendLine(
                    "Movimiento;${day(it.timestamp)};${time(it.timestamp)};${"%.2f".format(it.amount)};" +
                        "${it.type};${it.description.replace(';', ',')};OK"
                )
            }
        }
        val dir = File(context.cacheDir, "export").apply { mkdirs() }
        val file = File(dir, "encaja_${shift.employee}_${day(shift.openedAt).replace('/', '-')}_${shift.id}.csv")
        file.writeText(csv)
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Exportar CSV"))
    }

    companion object {
        fun factory(app: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    EnCajaViewModel(app) as T
            }
    }
}
