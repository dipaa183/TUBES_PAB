package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun OrderDetailScreen(orderId: Int, onBack: () -> Unit) {
    ScreenPlaceholder("Detail Pesanan #$orderId", "Anggota C", listOf("Kembali" to onBack))
}