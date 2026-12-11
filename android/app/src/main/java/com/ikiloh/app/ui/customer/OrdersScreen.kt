package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun OrdersScreen(onOpenOrder: (Int) -> Unit) {
    ScreenPlaceholder(
        "Riwayat Pesanan", "Anggota C",
        listOf("Buka Detail Pesanan #1" to { onOpenOrder(1) }),
    )
}