package com.ikiloh.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.R
import com.ikiloh.app.ui.components.ErrorBanner
import com.ikiloh.app.ui.components.IkilohCard
import com.ikiloh.app.ui.components.IkilohTextField
import com.ikiloh.app.ui.components.PrimaryButton
import com.ikiloh.app.ui.theme.*

@Composable
fun RegisterScreen(
    onRegistered: (role: String) -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: RegisterViewModel = viewModel(),
) {
    val state = viewModel.state

    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { role ->
            viewModel.onNavigated()
            onRegistered(role)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(
            painterResource(R.drawable.logo_ikiloh),
            contentDescription = "Logo Ikiloh! Es Teler",
            modifier = Modifier.size(88.dp).clip(CircleShape).background(SkyContainer),
        )
        Text("Buat Akun Baru", style = MaterialTheme.typography.headlineMedium, color = Navy)
        Text(
            "Daftar untuk mulai memesan es teler & jus segar",
            style = MaterialTheme.typography.bodyMedium, color = InkMuted, textAlign = TextAlign.Center,
        )

        IkilohCard(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                IkilohTextField("Nama Lengkap", state.name, viewModel::onNameChange,
                    placeholder = "Masukkan nama lengkap", leadingIcon = Icons.Filled.Person,
                    error = state.nameError, enabled = !state.loading)
                IkilohTextField("Email", state.email, viewModel::onEmailChange,
                    placeholder = "nama@email.com", leadingIcon = Icons.Filled.Email,
                    keyboardType = KeyboardType.Email, error = state.emailError, enabled = !state.loading)
                IkilohTextField("No. HP", state.phone, viewModel::onPhoneChange,
                    placeholder = "08xxxxxxxxxx", leadingIcon = Icons.Filled.Call,
                    keyboardType = KeyboardType.Phone, error = state.phoneError, enabled = !state.loading)
                IkilohTextField("Password", state.password, viewModel::onPasswordChange,
                    placeholder = "Minimal 6 karakter", leadingIcon = Icons.Filled.Lock,
                    isPassword = true, error = state.passwordError, enabled = !state.loading)
                IkilohTextField("Konfirmasi Password", state.confirm, viewModel::onConfirmChange,
                    placeholder = "Ulangi password", leadingIcon = Icons.Filled.LockReset,
                    isPassword = true, error = state.confirmError, enabled = !state.loading)

                if (state.error != null) ErrorBanner(state.error)
                PrimaryButton("Daftar", onClick = viewModel::register, loading = state.loading)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Sudah punya akun? ", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            Text(
                "Masuk",
                style = MaterialTheme.typography.labelLarge,
                color = ActionBlue,
                modifier = Modifier.clickable(onClick = onBackToLogin).padding(8.dp),
            )
        }
    }
}