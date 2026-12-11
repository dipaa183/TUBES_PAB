package com.ikiloh.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.remote.ApiConfig
import com.ikiloh.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun NetworkCheck() {
    val app = LocalContext.current.applicationContext as IkilohApp
    val scope = rememberCoroutineScope()
    var log by remember { mutableStateOf("Belum ada tes") }
    var loading by remember { mutableStateOf(false) }

    Column(
        Modifier.statusBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tes Koneksi API", style = MaterialTheme.typography.headlineMedium, color = Navy)
        Text("Server: ${ApiConfig.BASE_URL}", style = MaterialTheme.typography.bodyMedium, color = InkMuted)

        PrimaryButton("1. Tes Login Admin", loading = loading, onClick = {
            scope.launch {
                loading = true
                val r = app.authRepository.login("admin@ikiloh.com", "admin123")
                log = when (r) {
                    is Resource.Success -> "LOGIN OK: ${r.data?.user?.name} (${r.data?.user?.role})"
                    is Resource.Error -> "GAGAL: ${r.message}"
                }
                loading = false
            }
        })

        PrimaryButton("2. Tes Ambil Menu", loading = loading, onClick = {
            scope.launch {
                loading = true
                val r = app.menuRepository.menus()
                log = when (r) {
                    is Resource.Success -> "MENU OK: ${r.data.orEmpty().size} menu\n" +
                            r.data.orEmpty().joinToString("\n") { "- ${it.name}" } +
                            "\nGambar: ${r.data?.firstOrNull()?.imageUrl}"
                    is Resource.Error -> "GAGAL (${r.code}): ${r.message}"
                }
                loading = false
            }
        })

        Text(log, style = MaterialTheme.typography.bodyLarge, color = Ink)
    }
}