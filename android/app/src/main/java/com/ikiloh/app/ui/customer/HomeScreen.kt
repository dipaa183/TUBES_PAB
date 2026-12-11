package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun HomeScreen(
    cartVm: CartViewModel,
    onOpenMenu: (Int) -> Unit,
    onOpenMenuTab: () -> Unit,
    onOpenCart: () -> Unit,
) {
    ScreenPlaceholder(
        "Beranda", "Anggota B",
        listOf("Buka Detail Menu #1" to { onOpenMenu(1) }, "Lihat Semua Menu" to onOpenMenuTab, "Keranjang" to onOpenCart),
    )
}