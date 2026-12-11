package com.ikiloh.app.ui.admin

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun AdminOrderDetailScreen(orderId: Int, onBack: () -> Unit) {
    ScreenPlaceholder("Detail Pesanan #$orderId", "Anggota D", listOf("Kembali" to onBack))
}