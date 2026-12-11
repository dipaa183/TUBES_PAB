package com.ikiloh.app.ui.customer

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun CheckoutScreen(
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onOrderCreated: (Int) -> Unit,
    viewModel: CheckoutViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onProofPicked(uri)
    }

    Column(Modifier.fillMaxSize()) {
        IkilohTopBar("Checkout", onBack)

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---- Jenis pesanan ----
            Row(
                Modifier.fillMaxWidth().clip(PillShape).background(SkyContainer).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                OrderTypeOption("Makan di Tempat", state.orderType == "dine_in", Modifier.weight(1f)) { viewModel.setOrderType("dine_in") }
                OrderTypeOption("Dibawa Pulang", state.orderType == "take_away", Modifier.weight(1f)) { viewModel.setOrderType("take_away") }
            }

            // ---- Ringkasan ----
            IkilohCard(Modifier.fillMaxWidth()) {
                Text("Ringkasan Pesanan", style = MaterialTheme.typography.titleMedium, color = Navy)
                Spacer(Modifier.size(8.dp))
                cartVm.items.forEach { item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("${item.qty}x ${item.menu.name}", style = MaterialTheme.typography.bodyMedium, color = Ink)
                            if (item.toppings.isNotEmpty()) {
                                Text("+ ${item.toppings.joinToString(", ") { it.name }}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                        }
                        Text(item.subtotal.toRupiah(), style = MaterialTheme.typography.bodyMedium, color = Ink)
                    }
                }
            }

            // ---- Pembayaran QRIS ----
            IkilohCard(Modifier.fillMaxWidth()) {
                Text("Pembayaran", style = MaterialTheme.typography.titleMedium, color = Navy)
                Text("Scan QRIS lalu unggah bukti pembayaran", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                Spacer(Modifier.size(12.dp))

                // Placeholder QRIS. Ganti dengan gambar QRIS asli UMKM bila sudah ada.
                Box(
                    Modifier.align(Alignment.CenterHorizontally).size(160.dp)
                        .clip(RoundedCornerShape(16.dp)).background(CardWhite),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp), color = CardWhite,
                        border = BorderStroke(1.dp, Outline), modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.QrCode2, null, tint = Navy, modifier = Modifier.size(96.dp))
                                Text("QRIS Ikiloh!", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                        }
                    }
                }
                Spacer(Modifier.size(12.dp))

                if (state.proofUri == null) {
                    Surface(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(16.dp),
                        color = SkyContainer,
                        border = BorderStroke(1.dp, if (state.proofError) ErrorRed else ActionBlue),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.AddPhotoAlternate, null, tint = Navy, modifier = Modifier.size(32.dp))
                            Text("Unggah Bukti Pembayaran", style = MaterialTheme.typography.titleMedium, color = Navy)
                            Text("Format JPG atau PNG", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                    if (state.proofError) {
                        Text("Bukti pembayaran wajib diunggah", style = MaterialTheme.typography.labelSmall, color = ErrorRed, modifier = Modifier.padding(top = 4.dp))
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(
                            model = state.proofUri,
                            contentDescription = "Bukti pembayaran",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(SkyContainer),
                        )
                        Column(Modifier.weight(1f)) {
                            Text("Bukti terunggah", style = MaterialTheme.typography.titleMedium, color = Ink)
                            Row {
                                Text(
                                    "Ganti", style = MaterialTheme.typography.labelMedium, color = ActionBlue,
                                    modifier = Modifier.clickable {
                                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }.padding(vertical = 8.dp, horizontal = 4.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "Hapus", style = MaterialTheme.typography.labelMedium, color = ErrorRed,
                                    modifier = Modifier.clickable { viewModel.removeProof() }.padding(vertical = 8.dp, horizontal = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            // ---- Catatan ----
            IkilohTextField(
                label = "Catatan (opsional)",
                value = state.note,
                onValueChange = viewModel::onNoteChange,
                placeholder = "Contoh: Tolong pisahkan es batunya ya",
                singleLine = false,
            )

            state.error?.let { ErrorBanner(it) }
            Spacer(Modifier.size(8.dp))
        }

        // ---- Bar bawah ----
        Surface(color = CardWhite, shadowElevation = 8.dp) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Total Bayar", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    Text(cartVm.totalPrice.toRupiah(), style = MaterialTheme.typography.headlineSmall, color = Navy)
                }
                PrimaryButton(
                    text = "Buat Pesanan",
                    loading = state.submitting,
                    modifier = Modifier.weight(1.2f),
                    onClick = {
                        viewModel.submit(cartVm) { orderId, proofOk ->
                            if (!proofOk) {
                                Toast.makeText(
                                    context,
                                    "Pesanan dibuat, tetapi bukti belum terunggah. Unggah ulang di detail pesanan.",
                                    Toast.LENGTH_LONG,
                                ).show()
                            }
                            onOrderCreated(orderId)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun OrderTypeOption(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        shape = PillShape,
        color = if (selected) ActionBlue else androidx.compose.ui.graphics.Color.Transparent,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) Ink else InkMuted)
        }
    }
}