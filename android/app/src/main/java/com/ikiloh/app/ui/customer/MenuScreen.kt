package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun MenuScreen(
    cartVm: CartViewModel,
    onOpenMenu: (Int) -> Unit,
    onOpenCart: () -> Unit,
) {
    ScreenPlaceholder(
        "Daftar Menu", "Anggota B",
        listOf("Buka Detail Menu #2" to { onOpenMenu(2) }, "Keranjang" to onOpenCart),
    )
}