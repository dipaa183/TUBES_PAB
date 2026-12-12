package com.ikiloh.app.ui.admin

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ikiloh.app.ui.theme.*

/** Dialog konfirmasi hapus (sesuai desain "Hapus menu ini?"). */
@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.DeleteForever, null, tint = ErrorRed, modifier = Modifier.size(32.dp)) },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Hapus", color = ErrorRed) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = Navy) } },
    )
}

/** Saklar hijau untuk "Tersedia". */
@Composable
fun AvailabilitySwitch(checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = Avocado,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = Outline,
            uncheckedBorderColor = Outline,
        ),
    )
}