package com.ikiloh.app.ui.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.OrderSummary
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.customer.SearchField
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.DateText
import com.ikiloh.app.ui.util.toRupiah

private val statusFilters = listOf(
    null to "Semua",
    "menunggu" to "Menunggu",
    "diproses" to "Diproses",
    "siap" to "Siap",
    "selesai" to "Selesai",
    "dibatalkan" to "Dibatalkan",
)

@Composable
fun AdminOrdersScreen(
    onOpenOrder: (Int) -> Unit,
    viewModel: AdminOrdersViewModel = viewModel(),
) {
    val state = viewModel.state
    LaunchedEffect(Unit) { viewModel.refresh() }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Kelola Pesanan", style = MaterialTheme.typography.headlineMedium, color = Navy)
                if (!state.loading || state.orders.isNotEmpty()) {
                    Surface(shape = PillShape, color = SkyContainer) {
                        Text(
                            "${state.orders.size} Pesanan",
                            style = MaterialTheme.typography.labelSmall, color = Navy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            SearchField(state.query, viewModel::onQueryChange, placeholder = "Cari nomor pesanan...")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                statusFilters.forEach { (value, label) ->
                    IkilohChip(label, state.status == value) { viewModel.onStatusSelect(value) }
                }
            }
        }
        Spacer(Modifier.size(8.dp))

        when {
            state.loading && state.orders.isEmpty() -> LoadingBox()
            state.error != null && state.orders.isEmpty() -> ErrorState(state.error, onRetry = viewModel::refresh)
            state.orders.isEmpty() -> EmptyState(
                icon = Icons.Filled.ReceiptLong,
                title = "Tidak ada pesanan",
                message = "Belum ada pesanan yang cocok dengan filter ini.",
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.orders, key = { it.id }) { order ->
                    AdminOrderCard(order) { onOpenOrder(order.id) }
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(order: OrderSummary, onClick: () -> Unit) {
    IkilohCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("#${order.orderCode}", style = MaterialTheme.typography.titleMedium, color = Navy)
                Text("• ${DateText.time(order.createdAt)}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }
            OrderStatusBadge(order.status)
        }
        Spacer(Modifier.size(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(order.customerName ?: "-", style = MaterialTheme.typography.bodyMedium, color = Ink)
                Text(
                    if (order.orderType == "take_away") "Dibawa Pulang" else "Makan di Tempat",
                    style = MaterialTheme.typography.labelSmall, color = InkMuted,
                )
            }
            Text(order.total.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Ink)
        }
    }
}