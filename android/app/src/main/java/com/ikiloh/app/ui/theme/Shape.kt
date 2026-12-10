package com.ikiloh.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val PillShape = RoundedCornerShape(50)          // tombol, chip, badge
val CardShape = RoundedCornerShape(20.dp)       // kartu
val InputShape = RoundedCornerShape(14.dp)      // kolom isian

val IkilohShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = InputShape,
    medium = InputShape,
    large = CardShape,
    extraLarge = RoundedCornerShape(24.dp),
)