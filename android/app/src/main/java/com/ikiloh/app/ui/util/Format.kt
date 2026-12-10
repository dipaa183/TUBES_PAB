package com.ikiloh.app.ui.util

import java.text.NumberFormat
import java.util.Locale

// 10000 -> "Rp10.000"
fun Int.toRupiah(): String =
    "Rp" + NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)