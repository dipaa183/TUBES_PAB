@file:OptIn(ExperimentalMaterial3Api::class)

package com.ikiloh.app.ui.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.DayStat
import com.ikiloh.app.data.model.ReportData
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.DateText
import com.ikiloh.app.ui.util.toRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AdminReportScreen(
    onBack: () -> Unit,
    viewModel: AdminReportViewModel = viewModel(),
) {
    val state = viewModel.state
    var showPicker by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        IkilohTopBar("Laporan Penjualan", onBack)

        // ---- Pilihan rentang ----
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReportRange.entries.forEach { r ->
                IkilohChip(r.label, state.range == r) { viewModel.selectRange(r) }
            }
            IkilohChip(
                if (state.range == null) "${DateText.dayMonth(state.customFrom)} - ${DateText.dayMonth(state.customTo)}" else "Pilih Tanggal",
                state.range == null,
            ) { showPicker = true }
        }
        Spacer(Modifier.size(8.dp))
        if (state.loading && state.data != null) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = ActionBlue, trackColor = SkyContainer)
        }

        val data = state.data
        when {
            data == null && state.loading -> LoadingBox()
            data == null -> ErrorState(state.error ?: "Gagal memuat laporan", onRetry = viewModel::retry)
            else -> ReportContent(data)
        }
    }

    if (showPicker) {
        RangePickerDialog(
            onDismiss = { showPicker = false },
            onConfirm = { from, to -> showPicker = false; viewModel.selectDates(from, to) },
        )
    }
}

@Composable
private fun ReportContent(data: ReportData) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ---- Ringkasan ----
        IkilohCard(Modifier.fillMaxWidth()) {
            Text("Total Omzet", style = MaterialTheme.typography.labelSmall, color = InkMuted)
            Text(data.totalRevenue.toRupiah(), style = MaterialTheme.typography.headlineLarge, color = Navy)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IkilohCard(Modifier.weight(1f)) {
                Text("Jumlah Pesanan", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Text("${data.totalOrders}", style = MaterialTheme.typography.headlineMedium, color = Navy)
            }
            IkilohCard(Modifier.weight(1f)) {
                Text("Rata-rata Pesanan", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Text(data.averageOrder.toRupiah(), style = MaterialTheme.typography.headlineMedium, color = Navy)
            }
        }

        // ---- Pendapatan harian ----
        IkilohCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Pendapatan Harian", style = MaterialTheme.typography.titleMedium, color = Navy)
                Text(
                    if (data.from == data.to) DateText.date(data.from) else "${DateText.dayMonth(data.from)} - ${DateText.date(data.to)}",
                    style = MaterialTheme.typography.labelSmall, color = InkMuted,
                )
            }
            Spacer(Modifier.size(16.dp))
            if (data.daily.isEmpty() || data.totalOrders == 0) {
                Text("Belum ada penjualan pada periode ini.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            } else {
                LineChart(data.daily)
                Spacer(Modifier.size(6.dp))
                ChartLabels(data.daily)
            }
        }

        // ---- Menu terlaris ----
        IkilohCard(Modifier.fillMaxWidth()) {
            Text("Menu Terlaris", style = MaterialTheme.typography.titleMedium, color = Navy)
            Spacer(Modifier.size(12.dp))
            if (data.topMenus.isEmpty()) {
                Text("Belum ada data.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            } else {
                val maxQty = data.topMenus.maxOf { it.qty }.coerceAtLeast(1)
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    data.topMenus.forEachIndexed { i, m ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${i + 1}. ${m.menuName}", style = MaterialTheme.typography.bodyMedium, color = Ink, modifier = Modifier.weight(1f))
                                Text("${m.qty} terjual", style = MaterialTheme.typography.labelMedium, color = ActionBlueHover)
                            }
                            Box(Modifier.fillMaxWidth().height(8.dp).background(SkyContainer, RoundedCornerShape(4.dp))) {
                                Box(
                                    Modifier.fillMaxWidth(m.qty.toFloat() / maxQty).fillMaxHeight()
                                        .background(if (i == 0) Navy else ActionBlue, RoundedCornerShape(4.dp)),
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.size(8.dp))
    }
}

/** Grafik garis sederhana, digambar dengan Canvas. */
@Composable
private fun LineChart(days: List<DayStat>) {
    val max = days.maxOf { it.total }.coerceAtLeast(1)
    val lineColor = ActionBlue
    val fillColor = SkyContainer
    val dotColor = Navy

    Canvas(Modifier.fillMaxWidth().height(160.dp)) {
        val w = size.width
        val h = size.height
        val top = 8.dp.toPx()
        val pad = 6.dp.toPx()

        fun x(i: Int) = if (days.size == 1) w / 2 else pad + (w - 2 * pad) * i / (days.size - 1)
        fun y(v: Int) = h - (v.toFloat() / max) * (h - top)

        if (days.size > 1) {
            val fill = Path().apply {
                moveTo(x(0), h)
                days.forEachIndexed { i, d -> lineTo(x(i), y(d.total)) }
                lineTo(x(days.lastIndex), h)
                close()
            }
            drawPath(fill, fillColor)

            val line = Path().apply {
                days.forEachIndexed { i, d -> if (i == 0) moveTo(x(i), y(d.total)) else lineTo(x(i), y(d.total)) }
            }
            drawPath(line, lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        days.forEachIndexed { i, d -> drawCircle(dotColor, radius = 4.dp.toPx(), center = Offset(x(i), y(d.total))) }
    }
}

@Composable
private fun ChartLabels(days: List<DayStat>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        if (days.size <= 7) {
            days.forEach { Text(DateText.dayShort(it.date), style = MaterialTheme.typography.labelSmall, color = InkMuted) }
        } else {
            // Rentang panjang: tampilkan awal, tengah, akhir saja
            listOf(days.first(), days[days.size / 2], days.last()).forEach {
                Text(DateText.dayMonth(it.date), style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }
        }
    }
}

@Composable
private fun RangePickerDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    val picker = rememberDateRangePickerState()
    val start = picker.selectedStartDateMillis
    val end = picker.selectedEndDateMillis

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = start != null && end != null,
                onClick = { onConfirm(isoDate(start!!), isoDate(end!!)) },
            ) { Text("Terapkan", color = Navy) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = Navy) } },
    ) {
        DateRangePicker(state = picker, modifier = Modifier.height(500.dp))
    }
}

/** Milidetik (UTC tengah malam) menjadi "yyyy-MM-dd". */
private fun isoDate(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(millis))