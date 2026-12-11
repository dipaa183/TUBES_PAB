package com.ikiloh.app.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Resource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SplashViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).authRepository

    /** Mengembalikan role ("admin"/"customer") jika sesi masih sah, atau null jika harus login. */
    suspend fun resolveStartRole(): String? {
        val token = repo.tokenStore.token.first()
        if (token.isNullOrBlank()) return null

        val savedRole = repo.tokenStore.role.first()
        val me = repo.me()                                    // cek token ke server

        if (me is Resource.Error && me.code == 401) {         // token kedaluwarsa / tidak sah
            repo.logout()
            return null
        }
        // Berhasil, atau server tidak terjangkau: pakai data terbaru / peran yang tersimpan
        return (me as? Resource.Success)?.data?.role ?: savedRole
    }
}

/** Dipakai layar mana pun yang punya tombol Keluar. */
class SessionViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).authRepository

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()      // hapus token di HP
            onDone()
        }
    }
}