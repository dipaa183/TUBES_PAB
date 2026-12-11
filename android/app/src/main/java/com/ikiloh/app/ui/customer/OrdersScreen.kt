package com.ikiloh.app.ui.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.OrderSummary
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.DateText
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun OrdersScreen(
    onOpenOrder: (Int) -> Unit,
    onBrowseMenu: () -> Unit = {},
    viewModel: OrdersViewModel = viewModel(),
) {
    val state = viewModel.state
    LaunchedEffect(Unit) { viewModel.load() }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Riwayat Pesanan", style = MaterialTheme.typography.headlineMedium, color = Navy)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OrderTab.entries.forEach { tab ->
                    IkilohChip(tab.label, state.tab == tab) { viewModel.selectTab(tab) }
                }
            }
        }
        Spacer(Modifier.size(8.dp))

        when {
            state.loading && state.orders.isEmpty() -> LoadingBox()
            state.error != null && state.orders.isEmpty() -> ErrorState(state.error, onRetry = viewModel::load)
            state.visible.isEmpty() -> EmptyState(
                icon = Icons.Filled.ReceiptLong,
                title = "Belum ada pesanan",
                message = "Pesananmu akan muncul di sini setelah kamu memesan.",
                actionText = "Lihat Menu",
                onAction = onBrowseMenu,
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.visible, key = { it.id }) { order ->
                    OrderCard(order) { onOpenOrder(order.id) }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: OrderSummary, onClick: () -> Unit) {
    IkilohCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("#${order.orderCode}", style = MaterialTheme.typography.titleMedium, color = Navy)
            OrderStatusBadge(order.status)
        }
        Spacer(Modifier.size(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${DateText.date(order.createdAt)} • ${order.itemCount} item", style = MaterialTheme.typography.bodySmall, color = InkMuted)
            Text(order.total.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Ink)
        }
    }
}