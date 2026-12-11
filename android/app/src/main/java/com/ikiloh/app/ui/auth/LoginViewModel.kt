package com.ikiloh.app.ui.auth

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Resource
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val loading: Boolean = false,
    val error: String? = null,          // error dari server, tampil di banner
    val loggedInRole: String? = null,   // terisi saat login sukses -> Screen berpindah halaman
)

class LoginViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).authRepository

    var state by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(v: String) { state = state.copy(email = v, emailError = null, error = null) }
    fun onPasswordChange(v: String) { state = state.copy(password = v, passwordError = null, error = null) }
    fun onNavigated() { state = state.copy(loggedInRole = null) }

    fun login() {
        val email = state.email.trim()

        // 1) Validasi input di sisi aplikasi (syarat tugas)
        val emailErr = when {
            email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val passErr = if (state.password.isBlank()) "Password wajib diisi" else null
        if (emailErr != null || passErr != null) {
            state = state.copy(emailError = emailErr, passwordError = passErr)
            return
        }

        // 2) Panggil API
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val r = repo.login(email, state.password)) {
                is Resource.Success -> {
                    val role = r.data?.user?.role
                    state = if (role != null) state.copy(loading = false, loggedInRole = role)
                    else state.copy(loading = false, error = "Respons server tidak valid")
                }
                is Resource.Error -> state = state.copy(loading = false, error = r.message)
            }
        }
    }
}