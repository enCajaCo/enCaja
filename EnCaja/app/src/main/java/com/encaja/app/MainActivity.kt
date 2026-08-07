package com.encaja.app

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.encaja.app.data.CashMovementEntity
import com.encaja.app.data.SaleEntity
import com.encaja.app.data.ShiftEntity
import com.encaja.app.ui.AppScaffold
import com.encaja.app.ui.EmployeeScreen
import com.encaja.app.ui.EnCajaTheme
import com.encaja.app.ui.HistoryScreen
import com.encaja.app.ui.HomeScreen
import com.encaja.app.ui.ManageScreen
import com.encaja.app.ui.MovementScreen
import com.encaja.app.ui.OpeningScreen
import com.encaja.app.ui.PinDialog
import com.encaja.app.ui.SaleScreen
import com.encaja.app.ui.SettingsScreen
import com.encaja.app.ui.ShiftDetailScreen
import com.encaja.app.ui.ShiftScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EnCajaTheme { EnCajaApp() } }
    }
}

private const val HOME = "home"
private const val SALE = "sale"
private const val MOVEMENT = "movement"
private const val MANAGE = "manage"
private const val HISTORY = "history"
private const val DETAIL = "detail"
private const val SETTINGS = "settings"

@Composable
fun EnCajaApp() {
    val context = LocalContext.current
    val vm: EnCajaViewModel = viewModel(
        factory = EnCajaViewModel.factory(context.applicationContext as Application)
    )

    val shift by vm.currentShift.collectAsStateWithLifecycle()
    val sales by vm.sales.collectAsStateWithLifecycle()
    val movements by vm.movements.collectAsStateWithLifecycle()
    val totals by vm.totals.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val historyTotals by vm.historyTotals.collectAsStateWithLifecycle()
    val settings = vm.settings

    var route by rememberSaveable { mutableStateOf(HOME) }
    var employee by rememberSaveable { mutableStateOf<String?>(null) }
    var shiftName by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingRoute by rememberSaveable { mutableStateOf<String?>(null) }
    var unlocked by rememberSaveable { mutableStateOf(false) }
    var detailId by rememberSaveable { mutableStateOf(0L) }
    var detail by remember {
        mutableStateOf<Triple<ShiftEntity, List<SaleEntity>, List<CashMovementEntity>>?>(null)
    }

    fun go(target: String, protected: Boolean = false) {
        if (protected && !unlocked) pendingRoute = target else route = target
    }

    BackHandler(enabled = route != HOME) {
        route = if (route == DETAIL) HISTORY else HOME
        detail = null
    }

    pendingRoute?.let { target ->
        PinDialog(
            expectedPin = settings.pin,
            onOk = { unlocked = true; route = target; pendingRoute = null },
            onDismiss = { pendingRoute = null }
        )
    }

    vm.lastClosed?.let { (closedShift, t) ->
        val summary = vm.summaryText(closedShift, t, closedShift.closingCash)
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Caja cerrada") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(summary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.shareText(context, summary) }) { Text("Compartir") }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.dismissLastClosed()
                    employee = null
                    shiftName = null
                    unlocked = false
                    route = HOME
                }) { Text("Listo") }
            }
        )
    }

    if (route == DETAIL) {
        LaunchedEffect(detailId) {
            vm.loadDetail(detailId) { s, sa, mv -> if (s != null) detail = Triple(s, sa, mv) }
        }
    }

    when {
        route == SETTINGS -> SettingsScreen(
            settings = settings,
            onBack = { route = HOME },
            onSave = { vm.saveSettings(it) }
        )

        route == HISTORY -> HistoryScreen(
            shifts = history,
            totals = historyTotals,
            onRange = { vm.setRangeDays(it) },
            onBack = { route = HOME },
            onOpenDetail = { id -> detailId = id; detail = null; route = DETAIL }
        )

        route == DETAIL -> {
            val d = detail
            if (d == null) {
                AppScaffold(title = "Cargando…", onBack = { route = HISTORY }) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                val (s, sa, mv) = d
                ShiftDetailScreen(
                    shift = s,
                    sales = sa,
                    movements = mv,
                    onBack = { route = HISTORY; detail = null },
                    onShare = {
                        vm.shareText(context, vm.summaryText(s, Totals.of(s, sa, mv), s.closingCash))
                    },
                    onExport = { vm.exportCsv(context, s.id) }
                )
            }
        }

        shift == null -> when {
            employee == null -> EmployeeScreen(
                businessName = settings.businessName,
                employees = settings.employees,
                onSettings = { go(SETTINGS, protected = true) },
                onHistory = { go(HISTORY, protected = true) },
                onSelect = { employee = it }
            )
            shiftName == null -> ShiftScreen(
                employee = employee!!,
                shifts = settings.shifts,
                onBack = { employee = null },
                onSelect = { shiftName = it }
            )
            else -> OpeningScreen(
                employee = employee!!,
                shiftName = shiftName!!,
                onBack = { shiftName = null },
                onOpen = { cash -> vm.openShift(employee!!, shiftName!!, cash); route = HOME }
            )
        }

        else -> {
            val current = shift!!
            when (route) {
                SALE -> SaleScreen(
                    categories = settings.categories,
                    quickAmounts = settings.quickAmounts,
                    sales = sales,
                    onBack = { route = HOME },
                    onSale = { amount, category, payment ->
                        vm.addSale(current.id, amount, category, payment)
                    },
                    onVoid = { vm.voidSale(it) }
                )

                MOVEMENT -> MovementScreen(
                    movements = movements,
                    onBack = { route = HOME },
                    onAdd = { type, amount, description ->
                        vm.addMovement(current.id, type, amount, description)
                    },
                    onDelete = { vm.deleteMovement(it) }
                )

                MANAGE -> ManageScreen(
                    shift = current,
                    totals = totals,
                    onBack = { route = HOME },
                    onShare = { vm.shareText(context, vm.summaryText(current, totals, null)) },
                    onExport = { vm.exportCsv(context, current.id) },
                    onClose = { counted, note -> vm.closeShift(current, counted, note) }
                )

                else -> HomeScreen(
                    shift = current,
                    totals = totals,
                    onSale = { route = SALE },
                    onMovement = { route = MOVEMENT },
                    onManage = { go(MANAGE, protected = true) },
                    onHistory = { go(HISTORY, protected = true) }
                )
            }
        }
    }
}
