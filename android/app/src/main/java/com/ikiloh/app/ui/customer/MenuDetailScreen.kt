package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun MenuDetailScreen(
    menuId: Int,
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
) {
    ScreenPlaceholder(
        "Detail Menu #$menuId", "Anggota B",
        listOf("Ke Keranjang" to onOpenCart, "Kembali" to onBack),
    )
}