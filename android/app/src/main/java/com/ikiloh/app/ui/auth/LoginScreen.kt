package com.ikiloh.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
fun LoginScreen(
    onLoggedIn: (role: String) -> Unit,
    onGoRegister: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
) {
    val state = viewModel.state

    // Saat login sukses, pindah halaman satu kali saja
    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { role ->
            viewModel.onNavigated()
            onLoggedIn(role)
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
            modifier = Modifier
                .size(128.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(SkyContainer),
        )
        Text("Selamat Datang Kembali", style = MaterialTheme.typography.headlineMedium, color = Navy, textAlign = TextAlign.Center)
        Text("Masuk untuk mulai memesan", style = MaterialTheme.typography.bodyMedium, color = InkMuted)

        IkilohCard(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                IkilohTextField(
                    label = "Email",
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    placeholder = "nama@email.com",
                    leadingIcon = Icons.Filled.Email,
                    keyboardType = KeyboardType.Email,
                    error = state.emailError,
                    enabled = !state.loading,
                )
                IkilohTextField(
                    label = "Password",
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = "Masukkan password",
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    error = state.passwordError,
                    enabled = !state.loading,
                )
                if (state.error != null) ErrorBanner(state.error)
                PrimaryButton("Masuk", onClick = viewModel::login, loading = state.loading)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Belum punya akun? ", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            Text(
                "Daftar",
                style = MaterialTheme.typography.labelLarge,
                color = ActionBlue,
                modifier = Modifier.clickable(onClick = onGoRegister).padding(8.dp),
            )
        }
    }
}