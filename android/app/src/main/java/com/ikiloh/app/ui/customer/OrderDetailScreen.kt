package com.ikiloh.app.ui.customer

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ikiloh.app.data.model.OrderDetail
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.DateText
import com.ikiloh.app.ui.util.toRupiah

private class Step(val status: String, val title: String, val icon: ImageVector, val hint: String)

private val steps = listOf(
    Step("menunggu", "Menunggu Konfirmasi", Icons.Filled.Schedule, "Sedang dicek oleh kasir"),
    Step("diproses", "Diproses", Icons.Filled.Blender, "Pesananmu sedang dibuat"),
    Step("siap", "Siap Diambil", Icons.Filled.TakeoutDining, "Silakan ambil pesananmu"),
    Step("selesai", "Selesai", Icons.Filled.CheckCircle, "Terima kasih sudah memesan!"),
)

@Composable
fun OrderDetailScreen(
    orderId: Int,
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current
    var confirmCancel by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { viewModel.uploadProof(it) }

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
            else -> Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // ---- Nomor dan status ----
                IkilohCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Nomor Pesanan", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            Text("#${order.orderCode}", style = MaterialTheme.typography.headlineSmall, color = Navy)
                            Text(DateText.dateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                        OrderStatusBadge(order.status)
                    }
                }

                // ---- Progres ----
                IkilohCard(Modifier.fillMaxWidth()) {
                    Text("Progres Pesanan", style = MaterialTheme.typography.titleMedium, color = Navy)
                    Spacer(Modifier.size(12.dp))
                    if (order.status == "dibatalkan") {
                        Surface(shape = RoundedCornerShape(12.dp), color = ErrorContainer, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Filled.Cancel, null, tint = ErrorRed)
                                Text("Pesanan ini telah dibatalkan.", style = MaterialTheme.typography.bodyMedium, color = OnErrorContainer)
                            }
                        }
                    } else {
                        val current = steps.indexOfFirst { it.status == order.status }.coerceAtLeast(0)
                        steps.forEachIndexed { i, s ->
                            TimelineRow(s, done = i < current, active = i == current, last = i == steps.lastIndex)
                        }
                    }
                }

                // ---- Rincian ----
                IkilohCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Rincian Pesanan", style = MaterialTheme.typography.titleMedium, color = Navy)
                        Surface(shape = PillShape, color = SkyContainer) {
                            Text(
                                if (order.orderType == "take_away") "Dibawa Pulang" else "Makan di Tempat",
                                style = MaterialTheme.typography.labelSmall, color = Navy,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(Modifier.size(8.dp))
                    order.items.forEach { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text("${item.qty}x ${item.menuName}", style = MaterialTheme.typography.bodyMedium, color = Ink)
                                if (item.toppings.isNotEmpty()) {
                                    Text("Topping: ${item.toppings.joinToString(", ") { it.toppingName }}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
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
                    Spacer(Modifier.size(12.dp))
                    PaymentProofRow(order, busy = state.busy) {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                }

                // ---- Batalkan (hanya saat menunggu) ----
                if (order.status == "menunggu") {
                    DangerOutlinedButton(
                        text = "Batalkan Pesanan",
                        onClick = { confirmCancel = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.size(16.dp))
            }
        }
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text("Batalkan pesanan?") },
            text = { Text("Pesanan yang dibatalkan tidak dapat dikembalikan.") },
            confirmButton = {
                TextButton(onClick = { confirmCancel = false; viewModel.cancel() }) {
                    Text("Ya, Batalkan", color = ErrorRed)
                }
            },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Tidak", color = Navy) } },
        )
    }
}

@Composable
private fun PaymentProofRow(order: OrderDetail, busy: Boolean, onPick: () -> Unit) {
    if (!order.paymentProofUrl.isNullOrBlank()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = order.paymentProofUrl,
                contentDescription = "Bukti pembayaran",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(SkyContainer),
            )
            Column {
                Text("Bukti Pembayaran QRIS", style = MaterialTheme.typography.titleMedium, color = Ink)
                Text("Diunggah ${DateText.dateTime(order.createdAt)}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }
        }
    } else if (order.status == "menunggu") {
        // Pengaman: pesanan terbuat tetapi bukti belum masuk
        PrimaryButton(text = "Unggah Bukti Pembayaran", onClick = onPick, loading = busy, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun TimelineRow(step: Step, done: Boolean, active: Boolean, last: Boolean) {
    val reached = done || active
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(40.dp).background(if (reached) ActionBlue else SkyContainerHigh, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (done) Icons.Filled.Check else step.icon, null, tint = if (reached) Ink else InkMuted, modifier = Modifier.size(22.dp))
            }
            if (!last) {
                Box(Modifier.width(2.dp).weight(1f).background(if (done) ActionBlue else Outline))
            }
        }
        Column(Modifier.padding(bottom = if (last) 0.dp else 20.dp).padding(top = 8.dp)) {
            Text(
                step.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (reached) Navy else InkMuted,
            )
            if (active) Text(step.hint, style = MaterialTheme.typography.labelSmall, color = InkMuted)
        }
    }
}