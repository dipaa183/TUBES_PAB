package com.ikiloh.app.data.repository

import com.ikiloh.app.data.local.TokenStore
import com.ikiloh.app.data.model.*
import com.ikiloh.app.data.remote.ApiService
import com.ikiloh.app.data.remote.safeApiCall
import okhttp3.MultipartBody

class AuthRepository(private val api: ApiService, val tokenStore: TokenStore) {

    suspend fun login(email: String, password: String): Resource<AuthData> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        saveSession(result)
        return result
    }

    suspend fun register(name: String, email: String, phone: String?, password: String): Resource<AuthData> {
        val result = safeApiCall { api.register(RegisterRequest(name, email, phone, password)) }
        saveSession(result)
        return result
    }

    private suspend fun saveSession(result: Resource<AuthData>) {
        if (result is Resource.Success) {
            val data = result.data ?: return
            tokenStore.save(data.token, data.user.role, data.user.name)
        }
    }

    suspend fun me(): Resource<User> = safeApiCall { api.me() }

    /** Logout: beri tahu server, lalu hapus token di HP (inilah logout yang sebenarnya pada JWT). */
    suspend fun logout() {
        safeApiCall { api.logout() }
        tokenStore.clear()
    }

    suspend fun updateProfile(name: String, phone: String?): Resource<User> {
        val result = safeApiCall { api.updateProfile(ProfileRequest(name, phone)) }
        if (result is Resource.Success) {
            result.data?.let { tokenStore.saveName(it.name) }   // sinkronkan nama tersimpan di HP
        }
        return result
    }

    suspend fun uploadPhoto(photo: MultipartBody.Part): Resource<User> =
        safeApiCall { api.uploadPhoto(photo) }
}