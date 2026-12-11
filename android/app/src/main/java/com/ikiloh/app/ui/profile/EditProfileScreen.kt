@file:OptIn(ExperimentalMaterial3Api::class)

package com.ikiloh.app.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.ui.components.ErrorBanner
import com.ikiloh.app.ui.components.IkilohCard
import com.ikiloh.app.ui.components.IkilohTextField
import com.ikiloh.app.ui.components.PrimaryButton
import com.ikiloh.app.ui.theme.*

@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val state = viewModel.state
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.load(prefill = true) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.uploadPhoto(uri)
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali ke profil", tint = Navy)
                }
                Text("Edit Profil", style = MaterialTheme.typography.headlineMedium, color = Navy)
            }

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProfileAvatar(state.user?.photoUrl, 112.dp, state.uploadingPhoto)
                Surface(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = PillShape,
                    color = SkyContainer,
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.PhotoCamera, null, tint = Navy, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ganti Foto", style = MaterialTheme.typography.labelMedium, color = Navy)
                    }
                }
            }

            IkilohCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IkilohTextField(
                        label = "Nama Lengkap",
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        placeholder = "Masukkan nama lengkap",
                        error = state.nameError,
                        enabled = !state.saving,
                    )
                    IkilohTextField(
                        label = "No. HP",
                        value = state.phone,
                        onValueChange = viewModel::onPhoneChange,
                        placeholder = "08xxxxxxxxxx",
                        keyboardType = KeyboardType.Phone,
                        error = state.phoneError,
                        enabled = !state.saving,
                    )
                    IkilohTextField(
                        label = "Email",
                        value = state.user?.email ?: "",
                        onValueChange = {},
                        enabled = false,
                    )
                    Text("Email tidak dapat diubah", style = MaterialTheme.typography.labelSmall, color = InkMuted)

                    if (state.error != null) ErrorBanner(state.error)
                    PrimaryButton("Simpan Perubahan", onClick = viewModel::save, loading = state.saving)
                }
            }
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
}