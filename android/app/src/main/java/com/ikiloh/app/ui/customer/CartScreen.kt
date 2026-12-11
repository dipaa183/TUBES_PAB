package com.ikiloh.app.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ikiloh.app.ui.cart.CartItem
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun CartScreen(
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onCheckout: () -> Unit,
    onBrowseMenu: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        IkilohTopBar("Keranjang", onBack)

        if (cartVm.items.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.RemoveShoppingCart,
                title = "Keranjangmu masih kosong",
                message = "Yuk, pilih es teler atau jus segar favoritmu!",
                actionText = "Lihat Menu",
                onAction = onBrowseMenu,
            )
        } else {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(cartVm.items, key = { it.id }) { item ->
                    CartItemCard(
                        item = item,
                        onDecrease = { cartVm.setQty(item.id, item.qty - 1) },
                        onIncrease = { cartVm.setQty(item.id, item.qty + 1) },
                        onRemove = { cartVm.remove(item.id) },
                    )
                }
            }

            // ---- Ringkasan dan tombol checkout ----
            Surface(color = CardWhite, shadowElevation = 8.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal (${cartVm.totalQty} item)", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                        Text(cartVm.totalPrice.toRupiah(), style = MaterialTheme.typography.bodyMedium, color = Ink)
                    }
                    HorizontalDivider(color = OutlineSoft)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", style = MaterialTheme.typography.titleMedium, color = Navy)
                        Text(cartVm.totalPrice.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Navy)
                    }
                    PrimaryButton(text = "Checkout", onClick = onCheckout, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit,
) {
    IkilohCard(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MenuImage(
                item.menu.imageUrl,
                Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).background(SkyContainer),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        item.menu.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus ${item.menu.name}", tint = ErrorRed)
                    }
                }
                Text(
                    if (item.toppings.isEmpty()) "Tanpa topping" else item.toppings.joinToString(", ") { it.name },
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                )
                if (item.note.isNotBlank()) {
                    Text("Catatan: ${item.note}", style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(item.subtotal.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Navy)
                    QtyStepper(item.qty, onDecrease, onIncrease, decreaseEnabled = item.qty > 1)
                }
            }
        }
    }
}