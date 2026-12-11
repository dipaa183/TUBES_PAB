package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun CheckoutScreen(
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onOrderCreated: (orderId: Int) -> Unit,
) {
    ScreenPlaceholder(
        "Checkout", "Anggota C",
        listOf("Simulasi pesanan #1 berhasil" to { onOrderCreated(1) }, "Kembali" to onBack),
    )
}