package com.ikiloh.app.ui.profile

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.model.User
import com.ikiloh.app.data.remote.uriToImagePart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ProfileUiState(
    val user: User? = null,
    val loading: Boolean = true,
    // isian form edit
    val name: String = "",
    val phone: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val saving: Boolean = false,
    val uploadingPhoto: Boolean = false,
    val error: String? = null,
    val message: String? = null,        // pesan sukses (snackbar / toast)
)

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).authRepository

    var state by mutableStateOf(ProfileUiState())
        private set

    /** prefill = true: isi form edit dengan data dari server. */
    fun load(prefill: Boolean = false) {
        viewModelScope.launch {
            state = state.copy(loading = state.user == null, error = null)
            when (val r = repo.me()) {
                is Resource.Success -> {
                    val u = r.data
                    val isiForm = prefill && u != null && state.name.isEmpty() && state.phone.isEmpty()
                    state = state.copy(
                        loading = false,
                        user = u,
                        name = if (isiForm) u!!.name else state.name,
                        phone = if (isiForm) (u!!.phone ?: "") else state.phone,
                    )
                }
                is Resource.Error -> state = state.copy(loading = false, error = r.message)
            }
        }
    }

    fun onNameChange(v: String) { state = state.copy(name = v, nameError = null, error = null) }
    fun onPhoneChange(v: String) { state = state.copy(phone = v.filter { it.isDigit() }, phoneError = null, error = null) }
    fun messageShown() { state = state.copy(message = null) }

    fun save() {
        val nameErr = if (state.name.isBlank()) "Nama wajib diisi" else null
        val phoneErr = if (!Regex("^08\\d{8,12}$").matches(state.phone)) "Nomor HP harus diawali 08 (10-14 digit)" else null
        if (nameErr != null || phoneErr != null) {
            state = state.copy(nameError = nameErr, phoneError = phoneErr)
            return
        }

        state = state.copy(saving = true, error = null)
        viewModelScope.launch {
            when (val r = repo.updateProfile(state.name.trim(), state.phone)) {
                is Resource.Success -> state = state.copy(
                    saving = false,
                    user = r.data ?: state.user,
                    message = "Profil berhasil diperbarui",
                )
                is Resource.Error -> state = state.copy(saving = false, error = r.message)
            }
        }
    }

    fun uploadPhoto(uri: Uri) {
        viewModelScope.launch {
            state = state.copy(uploadingPhoto = true, error = null)

            // Decode + kompres gambar di thread latar
            val part = withContext(Dispatchers.IO) {
                getApplication<Application>().uriToImagePart("photo", uri)
            }
            if (part == null) {
                state = state.copy(uploadingPhoto = false, error = "Gagal membaca gambar")
                return@launch
            }

            when (val r = repo.uploadPhoto(part)) {
                is Resource.Success -> state = state.copy(
                    uploadingPhoto = false,
                    user = r.data ?: state.user,
                    message = "Foto profil berhasil diperbarui",
                )
                is Resource.Error -> state = state.copy(uploadingPhoto = false, error = r.message)
            }
        }
    }
}