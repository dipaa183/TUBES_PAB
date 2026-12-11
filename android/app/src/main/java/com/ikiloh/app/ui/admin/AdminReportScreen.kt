package com.ikiloh.app.ui.admin

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun AdminReportScreen(onBack: () -> Unit) {
    ScreenPlaceholder("Laporan Penjualan", "Anggota D", listOf("Kembali" to onBack))
}