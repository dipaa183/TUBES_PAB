package com.ikiloh.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.DayStat
import com.ikiloh.app.data.model.RecentOrder
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.DateText
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun AdminDashboardScreen(
    onOpenOrder: (Int) -> Unit,
    onOpenOrdersTab: () -> Unit,
    onOpenReports: () -> Unit,
    viewModel: AdminDashboardViewModel = viewModel(),
) {
    val state = viewModel.state
    LaunchedEffect(Unit) { viewModel.load() }

    val data = state.data
    when {
        data == null && state.loading -> LoadingBox()
        data == null -> ErrorState(state.error ?: "Gagal memuat dashboard", onRetry = viewModel::load)
        else -> Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---- Sapaan dan lencana pesanan menunggu ----
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    val nama = state.name.substringBefore(" ").ifBlank { "Admin" }
                    Text("Halo, $nama! 👋", style = MaterialTheme.typography.headlineMedium, color = Navy)
                    Text(DateText.todayLong(), style = MaterialTheme.typography.bodySmall, color = InkMuted)
                }
                if (data.pendingOrders > 0) {
                    Surface(onClick = onOpenOrdersTab, shape = PillShape, color = Jackfruit) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, null, tint = Ink, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${data.pendingOrders} Menunggu", style = MaterialTheme.typography.labelMedium, color = Ink)
                        }
                    }
                }
            }

            // ---- Kartu statistik ----
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Pesanan Hari Ini", "${data.ordersToday}", Icons.Filled.ReceiptLong, Modifier.weight(1f))
                StatCard("Omzet Hari Ini", data.revenueToday.toRupiah(), Icons.Filled.Payments, Modifier.weight(1f))
            }
            IkilohCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Menu Terlaris", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        Text(
                            data.bestSeller?.menuName ?: "Belum ada penjualan",
                            style = MaterialTheme.typography.titleMedium, color = Navy,
                        )
                        data.bestSeller?.let {
                            Text("${it.qty} terjual", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                    Box(Modifier.size(44.dp).background(Jackfruit, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.LocalFireDepartment, null, tint = Ink)
                    }
                }
            }

            // ---- Grafik mingguan ----
            IkilohCard(Modifier.fillMaxWidth(), onClick = onOpenReports) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Penjualan Mingguan", style = MaterialTheme.typography.titleMedium, color = Navy)
                        Text("Total 7 hari terakhir", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    }
                    Text(data.weeklySales.sumOf { it.total }.toRupiah(), style = MaterialTheme.typography.titleMedium, color = ActionBlueHover)
                }
                Spacer(Modifier.size(16.dp))
                WeeklyChart(data.weeklySales)
            }

            // ---- Pesanan terbaru ----
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Pesanan Terbaru", style = MaterialTheme.typography.headlineSmall, color = Navy)
                TextButton(onClick = onOpenOrdersTab) { Text("Lihat Semua", color = ActionBlue) }
            }
            if (data.recentOrders.isEmpty()) {
                Text("Belum ada pesanan.", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            } else {
                data.recentOrders.forEach { RecentOrderRow(it) { onOpenOrder(it.id) } }
            }
            Spacer(Modifier.size(8.dp))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    IkilohCard(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted, modifier = Modifier.weight(1f))
            Box(Modifier.size(32.dp).background(SkyContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Navy, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.size(8.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = Navy, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Grafik batang sederhana. Tinggi batang = total / total tertinggi. Hari terakhir berwarna Navy. */
@Composable
private fun WeeklyChart(days: List<DayStat>) {
    if (days.isEmpty()) {
        Text("Belum ada data penjualan.", style = MaterialTheme.typography.bodySmall, color = InkMuted)
        return
    }
    val max = days.maxOf { it.total }.coerceAtLeast(1)
    Row(
        Modifier.fillMaxWidth().height(170.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        days.forEachIndexed { i, d ->
            val fraction = (d.total.toFloat() / max).coerceIn(0.03f, 1f)   // minimal 3% agar tetap terlihat
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (i == days.lastIndex) Navy else ActionBlue),
                    )
                }
                Spacer(Modifier.size(6.dp))
                Text(DateText.dayShort(d.date), style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 1)
            }
        }
    }
}

@Composable
private fun RecentOrderRow(order: RecentOrder, onClick: () -> Unit) {
    IkilohCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("#${order.orderCode}", style = MaterialTheme.typography.titleMedium, color = Navy)
                Text(order.customerName ?: "-", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(order.total.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Ink)
                OrderStatusBadge(order.status)
            }
        }
    }
}