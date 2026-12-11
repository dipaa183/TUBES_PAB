package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun CartScreen(
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onCheckout: () -> Unit,
    onBrowseMenu: () -> Unit,
) {
    ScreenPlaceholder(
        "Keranjang", "Anggota C",
        listOf("Checkout" to onCheckout, "Lihat Menu" to onBrowseMenu, "Kembali" to onBack),
    )
}