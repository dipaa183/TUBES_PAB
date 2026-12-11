package com.ikiloh.app.ui.customer

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun OrderSuccessScreen(
    orderId: Int,
    onViewOrder: () -> Unit,
    onHome: () -> Unit,
) {
    ScreenPlaceholder(
        "Pesanan #$orderId Berhasil", "Anggota C",
        listOf("Lihat Pesanan" to onViewOrder, "Kembali ke Beranda" to onHome),
    )
}