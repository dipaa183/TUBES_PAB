package com.ikiloh.app.ui.admin

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun AdminMenuScreen(
    onAddMenu: () -> Unit,
    onEditMenu: (Int) -> Unit,
    onOpenToppings: () -> Unit,
) {
    ScreenPlaceholder(
        "Kelola Menu", "Anggota D",
        listOf("Tambah Menu" to onAddMenu, "Edit Menu #1" to { onEditMenu(1) }, "Kelola Topping" to onOpenToppings),
    )
}