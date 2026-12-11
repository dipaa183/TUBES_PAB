package com.ikiloh.app.ui.admin

import androidx.compose.runtime.Composable
import com.ikiloh.app.ui.components.ScreenPlaceholder

@Composable
fun AdminToppingScreen(onBack: () -> Unit) {
    ScreenPlaceholder("Kelola Topping", "Anggota D", listOf("Kembali" to onBack))
}