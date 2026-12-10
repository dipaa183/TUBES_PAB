package com.ikiloh.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.toRupiah

@Preview(showBackground = true, heightDp = 900)
@Composable
fun ThemeCheck() {
    IkilohTheme {
        Surface(Modifier.fillMaxSize(), color = IceBackground) {
            var email by remember { mutableStateOf("") }
            var pass by remember { mutableStateOf("") }
            Column(
                Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Ikiloh!", style = MaterialTheme.typography.displayLarge, color = Navy)
                Text("Segernya Bikin Nagih", style = MaterialTheme.typography.bodyLarge, color = InkMuted)

                IkilohTextField("Email", email, { email = it }, placeholder = "nama@email.com", leadingIcon = Icons.Filled.Email)
                IkilohTextField("Password", pass, { pass = it }, leadingIcon = Icons.Filled.Lock, isPassword = true, error = "Password minimal 6 karakter")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IkilohChip("Semua", true) {}
                    IkilohChip("Es Teler", false) {}
                    IkilohChip("Jus", false) {}
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OrderStatusBadge("menunggu"); OrderStatusBadge("diproses"); OrderStatusBadge("siap")
                    OrderStatusBadge("selesai"); OrderStatusBadge("dibatalkan")
                }

                PrimaryButton("Masuk", {})
                PrimaryButton("Memuat", {}, loading = true)
                DangerOutlinedButton("Keluar", {})

                IkilohCard {
                    Text("Es Teler Kuah Original", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(10000.toRupiah(), style = MaterialTheme.typography.titleMedium, color = ActionBlue)
                }
            }
        }
    }
}