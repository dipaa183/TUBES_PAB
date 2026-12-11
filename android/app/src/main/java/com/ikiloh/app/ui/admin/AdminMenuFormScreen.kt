package com.ikiloh.app.ui.admin

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

/** menuId == null berarti mode tambah menu baru. */
@Composable
fun AdminMenuFormScreen(menuId: Int?, onBack: () -> Unit) {
    ScreenPlaceholder(
        if (menuId == null) "Tambah Menu" else "Edit Menu #$menuId", "Anggota D",
        listOf("Kembali" to onBack),
    )
}