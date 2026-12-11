@file:OptIn(ExperimentalMaterial3Api::class)

package com.ikiloh.app.ui.profile

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.ui.auth.SessionViewModel
import com.ikiloh.app.ui.components.DangerOutlinedButton
import com.ikiloh.app.ui.components.ErrorBanner
import com.ikiloh.app.ui.components.ErrorState
import com.ikiloh.app.ui.components.IkilohCard
import com.ikiloh.app.ui.components.LoadingBox
import com.ikiloh.app.ui.theme.*

@Composable
fun ProfileScreen(
    isAdmin: Boolean,
    onEditProfile: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenOrders: () -> Unit = {},
    onOpenReports: () -> Unit = {},
    onOpenToppings: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel(),
    session: SessionViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current
    var showLogout by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    // Muat ulang tiap kali layar ini muncul (termasuk saat kembali dari Edit Profil)
    LaunchedEffect(Unit) { viewModel.load() }

    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.messageShown()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.uploadPhoto(uri)
    }

    val user = state.user
    when {
        user == null && state.loading -> LoadingBox()
        user == null -> ErrorState(state.error ?: "Gagal memuat profil", onRetry = { viewModel.load() })
        else -> Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box {
                ProfileAvatar(user.photoUrl, 112.dp, state.uploadingPhoto)
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(36.dp)
                        .background(ActionBlue, CircleShape)
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.PhotoCamera, "Ubah foto profil", tint = Ink, modifier = Modifier.size(20.dp))
                }
            }

            if (isAdmin) {
                Surface(shape = PillShape, color = Jackfruit) {
                    Text("Admin", style = MaterialTheme.typography.labelSmall, color = Ink,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                }
            }
            Text(user.name, style = MaterialTheme.typography.headlineMedium, color = Navy)
            Text(user.email, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            if (!user.phone.isNullOrBlank()) {
                Text(user.phone, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            }
            if (state.error != null) ErrorBanner(state.error)

            Spacer(Modifier.size(4.dp))
            ProfileMenuRow(Icons.Filled.PersonOutline, "Edit Profil", onEditProfile)
            if (isAdmin) {
                ProfileMenuRow(Icons.Filled.BarChart, "Laporan Penjualan", onOpenReports)
                ProfileMenuRow(Icons.Filled.Icecream, "Kelola Topping", onOpenToppings)
            } else {
                ProfileMenuRow(Icons.Filled.ReceiptLong, "Riwayat Pesanan", onOpenOrders)
            }
            ProfileMenuRow(Icons.Filled.Info, "Tentang Ikiloh!") { showAbout = true }

            Spacer(Modifier.size(4.dp))
            DangerOutlinedButton("Keluar", onClick = { showLogout = true })
        }
    }

    // Dialog konfirmasi keluar (sesuai desain)
    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            containerColor = CardWhite,
            shape = CardShape,
            title = { Text("Keluar dari akun?", style = MaterialTheme.typography.headlineSmall, color = Navy) },
            text = { Text("Kamu harus masuk lagi untuk memesan.", color = InkMuted) },
            confirmButton = {
                TextButton(onClick = {
                    showLogout = false
                    session.logout(onLoggedOut)
                }) { Text("Keluar", color = ErrorRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showLogout = false }) {
                    Text("Batal", color = Navy, style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = CardWhite,
            shape = CardShape,
            title = { Text("Tentang Ikiloh!", style = MaterialTheme.typography.headlineSmall, color = Navy) },
            text = {
                Text(
                    "Ikiloh! Es Teler versi 1.0\n\nAplikasi pemesanan es teler dan jus segar. " +
                            "Dibuat untuk Tugas Besar Pengembangan Aplikasi Bergerak.",
                    color = InkMuted,
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("Tutup", color = ActionBlue, style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

@Composable
private fun ProfileMenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    IkilohCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).background(SkyContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = Navy, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = Ink, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = InkMuted)
        }
    }
}