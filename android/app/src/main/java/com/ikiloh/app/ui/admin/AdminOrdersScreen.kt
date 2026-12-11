package com.ikiloh.app.ui.admin

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun AdminOrdersScreen(onOpenOrder: (Int) -> Unit) {
    ScreenPlaceholder("Kelola Pesanan", "Anggota D", listOf("Detail Pesanan #1" to { onOpenOrder(1) }))
}