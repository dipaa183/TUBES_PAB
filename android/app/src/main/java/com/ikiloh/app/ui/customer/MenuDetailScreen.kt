package com.ikiloh.app.ui.customer

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.Topping
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.ErrorState
import com.ikiloh.app.ui.components.IkilohCard
import com.ikiloh.app.ui.components.IkilohTextField
import com.ikiloh.app.ui.components.LoadingBox
import com.ikiloh.app.ui.components.PrimaryButton
import com.ikiloh.app.ui.components.QtyStepper
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun MenuDetailScreen(
    menuId: Int,
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    viewModel: MenuDetailViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current

    LaunchedEffect(menuId) { viewModel.load(menuId) }

    val menu = state.menu

    Box(Modifier.fillMaxSize()) {
        when {
            menu == null && state.loading -> LoadingBox()
            menu == null -> ErrorState(state.error ?: "Menu tidak ditemukan", onRetry = { viewModel.load(menuId) })
            else -> Column(Modifier.fillMaxSize()) {

                // ---- Bagian yang bisa digulir ----
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    MenuImage(
                        menu.imageUrl,
                        Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                            .background(SkyContainer),
                    )

                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(menu.name, style = MaterialTheme.typography.headlineLarge, color = Navy)
                            Text(menu.price.toRupiah(), style = MaterialTheme.typography.titleLarge, color = ActionBlue)
                            if (!menu.description.isNullOrBlank()) {
                                Text(menu.description, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                            }
                        }

                        // ---- Topping ----
                        if (state.toppings.isNotEmpty()) {
                            Text("Pilih Topping", style = MaterialTheme.typography.headlineSmall, color = Navy)
                            IkilohCard(Modifier.fillMaxWidth()) {
                                state.toppings.forEach { topping ->
                                    ToppingRow(
                                        topping = topping,
                                        checked = topping.id in state.selectedToppingIds,
                                        onToggle = { viewModel.toggleTopping(topping.id) },
                                    )
                                }
                            }
                        }

                        // ---- Jumlah dan catatan ----
                        IkilohCard(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Jumlah Pesanan", style = MaterialTheme.typography.titleMedium, color = Ink)
                                QtyStepper(
                                    qty = state.qty,
                                    onDecrease = viewModel::decrease,
                                    onIncrease = viewModel::increase,
                                    decreaseEnabled = state.qty > 1,
                                )
                            }
                            Spacer(Modifier.size(12.dp))
                            IkilohTextField(
                                label = "Catatan (opsional)",
                                value = state.note,
                                onValueChange = viewModel::onNoteChange,
                                placeholder = "Contoh: es-nya sedikit saja",
                                singleLine = false,
                            )
                        }
                    }
                }

                // ---- Bar bawah: total harga dan tombol ----
                Surface(color = CardWhite, shadowElevation = 8.dp) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Total Harga", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            Text(state.total.toRupiah(), style = MaterialTheme.typography.headlineSmall, color = Navy)
                        }
                        PrimaryButton(
                            text = if (menu.isAvailable) "Tambah ke Keranjang" else "Menu Habis",
                            enabled = menu.isAvailable,
                            modifier = Modifier.weight(1.4f),
                            onClick = {
                                cartVm.add(menu, state.qty, state.selectedToppings, state.note.trim())
                                Toast.makeText(context, "${menu.name} ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
                                onBack()
                            },
                        )
                    }
                }
            }
        }

        // ---- Tombol melayang: kembali dan keranjang ----
        FloatingRoundButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali ke daftar menu", tint = Navy) }

        FloatingRoundButton(
            onClick = onOpenCart,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
        ) {
            BadgedBox(badge = {
                if (cartVm.totalQty > 0) Badge(containerColor = ErrorRed, contentColor = Color.White) { Text("${cartVm.totalQty}") }
            }) { Icon(Icons.Filled.ShoppingBag, "Keranjang", tint = Navy) }
        }
    }
}

@Composable
private fun ToppingRow(topping: Topping, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,                    // klik ditangani oleh seluruh baris
            colors = CheckboxDefaults.colors(checkedColor = ActionBlue, checkmarkColor = Ink, uncheckedColor = Outline),
        )
        Spacer(Modifier.width(12.dp))
        Text(topping.name, style = MaterialTheme.typography.bodyLarge, color = Ink, modifier = Modifier.weight(1f))
        Text("+${topping.price.toRupiah()}", style = MaterialTheme.typography.labelMedium, color = ActionBlue)
    }
}

@Composable
private fun FloatingRoundButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = CardWhite,
        shadowElevation = 4.dp,
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}