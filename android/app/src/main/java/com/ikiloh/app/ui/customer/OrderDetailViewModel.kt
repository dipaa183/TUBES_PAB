package com.ikiloh.app.ui.customer

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.OrderDetail
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.remote.uriToImagePart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class OrderDetailUiState(
    val order: OrderDetail? = null,
    val loading: Boolean = true,
    val error: String? = null,
    val busy: Boolean = false,        // sedang membatalkan / mengunggah
    val message: String? = null,      // pesan singkat (Toast)
)

class OrderDetailViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).orderRepository
    private var orderId = -1

    var state by mutableStateOf(OrderDetailUiState())
        private set

    fun load(id: Int) {
        orderId = id
        viewModelScope.launch {
            // Bila data sudah ada, perbarui diam-diam tanpa layar loading.
            val silent = state.order?.id == id
            if (!silent) state = OrderDetailUiState(loading = true)
            when (val r = repo.order(id)) {
                is Resource.Success -> state = state.copy(loading = false, order = r.data, error = null)
                is Resource.Error -> state = if (silent) state else state.copy(loading = false, error = r.message)
            }
        }
    }

    fun cancel() {
        if (state.busy) return
        viewModelScope.launch {
            state = state.copy(busy = true)
            when (val r = repo.cancel(orderId)) {
                is Resource.Success -> {
                    state = state.copy(busy = false, message = "Pesanan dibatalkan")
                    load(orderId)
                }
                is Resource.Error -> state = state.copy(busy = false, message = r.message)
            }
        }
    }

    fun uploadProof(uri: Uri?) {
        if (uri == null || state.busy) return
        viewModelScope.launch {
            state = state.copy(busy = true)
            val part = withContext(Dispatchers.IO) { app.uriToImagePart("proof", uri) }
            if (part == null) {
                state = state.copy(busy = false, message = "Gambar tidak dapat dibaca, coba pilih foto lain")
                return@launch
            }
            when (val r = repo.uploadProof(orderId, part)) {
                is Resource.Success -> {
                    state = state.copy(busy = false, message = "Bukti pembayaran terunggah")
                    load(orderId)
                }
                is Resource.Error -> state = state.copy(busy = false, message = r.message)
            }
        }
    }

    fun messageShown() { state = state.copy(message = null) }
}