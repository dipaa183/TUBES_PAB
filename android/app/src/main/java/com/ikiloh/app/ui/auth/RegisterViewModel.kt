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

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirm: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val loggedInRole: String? = null,
)

class RegisterViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).authRepository

    var state by mutableStateOf(RegisterUiState())
        private set

    fun onNameChange(v: String) { state = state.copy(name = v, nameError = null, error = null) }
    fun onEmailChange(v: String) { state = state.copy(email = v, emailError = null, error = null) }
    fun onPhoneChange(v: String) { state = state.copy(phone = v.filter { it.isDigit() }, phoneError = null, error = null) }
    fun onPasswordChange(v: String) { state = state.copy(password = v, passwordError = null, error = null) }
    fun onConfirmChange(v: String) { state = state.copy(confirm = v, confirmError = null, error = null) }
    fun onNavigated() { state = state.copy(loggedInRole = null) }

    fun register() {
        val s = state
        val email = s.email.trim()

        val nameErr = if (s.name.isBlank()) "Nama wajib diisi" else null
        val emailErr = when {
            email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val phoneErr = if (!Regex("^08\\d{8,12}$").matches(s.phone)) "Nomor HP harus diawali 08 (10-14 digit)" else null
        val passErr = if (s.password.length < 6) "Password minimal 6 karakter" else null
        val confirmErr = if (s.confirm != s.password) "Konfirmasi password tidak cocok" else null

        if (listOf(nameErr, emailErr, phoneErr, passErr, confirmErr).any { it != null }) {
            state = s.copy(
                nameError = nameErr, emailError = emailErr, phoneError = phoneErr,
                passwordError = passErr, confirmError = confirmErr,
            )
            return
        }

        state = s.copy(loading = true, error = null)
        viewModelScope.launch {
            when (val r = repo.register(s.name.trim(), email, s.phone, s.password)) {
                is Resource.Success -> {
                    val role = r.data?.user?.role
                    state = if (role != null) state.copy(loading = false, loggedInRole = role)
                    else state.copy(loading = false, error = "Respons server tidak valid")
                }
                is Resource.Error -> state =
                    if (r.code == 409) state.copy(loading = false, emailError = r.message)   // email sudah terdaftar
                    else state.copy(loading = false, error = r.message)
            }
        }
    }
}