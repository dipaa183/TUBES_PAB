package com.ikiloh.app.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ikiloh.app.data.model.OrderDetail
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.DateText
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun AdminOrderDetailScreen(
    orderId: Int,
    onBack: () -> Unit,
    viewModel: AdminOrderDetailViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current
    var confirmCancel by remember { mutableStateOf(false) }
    var showProof by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) { viewModel.load(orderId) }
    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.messageShown()
        }
    }

    Column(Modifier.fillMaxSize()) {
        IkilohTopBar("Detail Pesanan", onBack)

        val order = state.order
        when {
            order == null && state.loading -> LoadingBox()
            order == null -> ErrorState(state.error ?: "Pesanan tidak ditemukan", onRetry = { viewModel.load(orderId) })
            else -> {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // ---- Nomor dan status ----
                    IkilohCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Nomor Pesanan • ${DateText.time(order.createdAt)}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                Text("#${order.orderCode}", style = MaterialTheme.typography.headlineSmall, color = Navy)
                            }
                            OrderStatusBadge(order.status)
                        }
                    }

                    // ---- Pelanggan ----
                    IkilohCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(44.dp).background(SkyContainer, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Person, null, tint = Navy)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(order.customerName ?: "-", style = MaterialTheme.typography.titleMedium, color = Ink)
                                Text(order.customerPhone ?: "Tanpa nomor telepon", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                            }
                            Surface(shape = PillShape, color = SkyContainer) {
                                Text(
                                    if (order.orderType == "take_away") "Dibawa Pulang" else "Makan di Tempat",
                                    style = MaterialTheme.typography.labelSmall, color = Navy,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    // ---- Daftar pesanan ----
                    IkilohCard(Modifier.fillMaxWidth()) {
                        Text("Daftar Pesanan", style = MaterialTheme.typography.titleMedium, color = Navy)
                        Spacer(Modifier.size(8.dp))
                        order.items.forEach { item ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("${item.qty}x ${item.menuName}", style = MaterialTheme.typography.bodyMedium, color = Ink)
                                    if (item.toppings.isNotEmpty()) {
                                        Text(
                                            "Topping: " + item.toppings.joinToString(", ") { "${it.toppingName} (+${it.price.toRupiah()})" },
                                            style = MaterialTheme.typography.labelSmall, color = InkMuted,
                                        )
                                    }
                                }
                                Text(item.subtotal.toRupiah(), style = MaterialTheme.typography.bodyMedium, color = Ink)
                            }
                        }
                        if (!order.note.isNullOrBlank()) {
                            Spacer(Modifier.size(4.dp))
                            Text("Catatan: ${order.note}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = OutlineSoft)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Pembayaran", style = MaterialTheme.typography.titleMedium, color = Navy)
                            Text(order.total.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Navy)
                        }
                    }

                    // ---- Bukti pembayaran ----
                    IkilohCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bukti Pembayaran", style = MaterialTheme.typography.titleMedium, color = Navy)
                            if (!order.paymentProofUrl.isNullOrBlank()) {
                                Text("Ketuk untuk perbesar", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                        }
                        Spacer(Modifier.size(8.dp))
                        if (order.paymentProofUrl.isNullOrBlank()) {
                            Text("Pelanggan belum mengunggah bukti pembayaran.", style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                        } else {
                            Row(
                                Modifier.fillMaxWidth().clickable { showProof = true },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AsyncImage(
                                    model = order.paymentProofUrl,
                                    contentDescription = "Bukti pembayaran",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(SkyContainer),
                                )
                                Column(Modifier.weight(1f)) {
                                    Text("Bukti Transfer QRIS", style = MaterialTheme.typography.titleMedium, color = Ink)
                                }
                                Icon(Icons.Filled.ZoomIn, "Perbesar", tint = Navy)
                            }
                        }
                    }
                    Spacer(Modifier.size(8.dp))
                }

                ActionBar(order, state.busy, onStatus = viewModel::updateStatus, onCancel = { confirmCancel = true })
            }
        }
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text("Batalkan pesanan?") },
            text = { Text("Pesanan yang dibatalkan tidak dapat dikembalikan dan tidak dihitung sebagai omzet.") },
            confirmButton = {
                TextButton(onClick = { confirmCancel = false; viewModel.updateStatus("dibatalkan") }) {
                    Text("Ya, Batalkan", color = ErrorRed)
                }
            },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Tidak", color = Navy) } },
        )
    }

    val proofUrl = state.order?.paymentProofUrl
    if (showProof && !proofUrl.isNullOrBlank()) {
        Dialog(onDismissRequest = { showProof = false }) {
            Surface(shape = RoundedCornerShape(20.dp), color = CardWhite) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Bukti Pembayaran QRIS", style = MaterialTheme.typography.titleMedium, color = Navy)
                    AsyncImage(
                        model = proofUrl,
                        contentDescription = "Bukti pembayaran ukuran besar",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                    )
                    TextButton(onClick = { showProof = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Tutup", color = Navy)
                    }
                }
            }
        }
    }
}

/** Tombol aksi di bawah. Hanya yang sah untuk status saat ini yang ditampilkan. */
@Composable
private fun ActionBar(
    order: OrderDetail,
    busy: Boolean,
    onStatus: (String) -> Unit,
    onCancel: () -> Unit,
) {
    // status -> (teks tombol, status berikutnya)
    val next = when (order.status) {
        "menunggu" -> "Proses Pesanan" to "diproses"
        "diproses" -> "Tandai Siap" to "siap"
        "siap" -> "Selesaikan" to "selesai"
        else -> null
    }
    val canCancel = order.status == "menunggu" || order.status == "diproses"

    if (next == null) {
        Surface(color = CardWhite, shadowElevation = 8.dp) {
            Text(
                if (order.status == "selesai") "Pesanan ini sudah selesai." else "Pesanan ini telah dibatalkan.",
                style = MaterialTheme.typography.bodyMedium, color = InkMuted,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
        }
        return
    }

    Surface(color = CardWhite, shadowElevation = 8.dp) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton(
                text = next.first,
                loading = busy,
                onClick = { onStatus(next.second) },
                modifier = Modifier.fillMaxWidth(),
            )
            if (canCancel) {
                DangerOutlinedButton(text = "Batalkan", onClick = onCancel, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}