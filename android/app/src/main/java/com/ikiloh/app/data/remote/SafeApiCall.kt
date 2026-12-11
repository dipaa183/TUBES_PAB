package com.ikiloh.app.data.remote

import com.google.gson.Gson
import com.ikiloh.app.data.model.ApiResponse
import com.ikiloh.app.data.model.Resource
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Resource<T> {
    return try {
        val res = call()
        if (res.isSuccessful) {
            val body = res.body()
            if (body != null && body.success) {
                Resource.Success(body.data, body.message ?: "")
            } else {
                Resource.Error(body?.message ?: "Respons server tidak valid", res.code())
            }
        } else {
            // Error dari server (400, 401, 403, 404, 409, ...): ambil pesan dari JSON
            val raw = res.errorBody()?.string()
            val msg = try {
                Gson().fromJson(raw, ApiResponse::class.java)?.message
            } catch (e: Exception) {
                null
            }
            Resource.Error(msg ?: "Terjadi kesalahan (kode ${res.code()})", res.code())
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        android.util.Log.e("IkilohApi", "Gagal konek: ${e.javaClass.simpleName}: ${e.message}", e)
        Resource.Error("Tidak dapat terhubung ke server (${e.javaClass.simpleName}). Pastikan server menyala.")
    } catch (e: Exception) {
        Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
    }
}