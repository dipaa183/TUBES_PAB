package com.ikiloh.app.ui.admin

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun AdminDashboardScreen(
    onOpenOrder: (Int) -> Unit,
    onOpenOrdersTab: () -> Unit,
    onOpenReports: () -> Unit,
) {
    ScreenPlaceholder(
        "Dashboard Admin", "Anggota D",
        listOf("Detail Pesanan #1" to { onOpenOrder(1) }, "Lihat Semua Pesanan" to onOpenOrdersTab, "Laporan Penjualan" to onOpenReports),
    )
}