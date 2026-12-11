package com.ikiloh.app.ui.customer

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.remote.uriToImagePart
import com.ikiloh.app.ui.cart.CartViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CheckoutUiState(
    val orderType: String = "dine_in",          // dine_in | take_away
    val note: String = "",
    val proofUri: Uri? = null,
    val proofError: Boolean = false,
    val submitting: Boolean = false,
    val error: String? = null,
)

class CheckoutViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).orderRepository

    var state by mutableStateOf(CheckoutUiState())
        private set

    fun setOrderType(type: String) { state = state.copy(orderType = type) }
    fun onNoteChange(v: String) { state = state.copy(note = v.take(150)) }
    fun onProofPicked(uri: Uri?) { if (uri != null) state = state.copy(proofUri = uri, proofError = false) }
    fun removeProof() { state = state.copy(proofUri = null) }

    /**
     * Langkah 1: buat pesanan. Langkah 2: unggah bukti bayar.
     * onDone(orderId, proofOk) dipanggil bila pesanan berhasil dibuat.
     */
    fun submit(cartVm: CartViewModel, onDone: (orderId: Int, proofOk: Boolean) -> Unit) {
        if (state.submitting) return                       // cegah ketuk ganda
        val proof = state.proofUri
        if (proof == null) {
            state = state.copy(proofError = true)           // validasi: bukti wajib
            return
        }
        if (cartVm.items.isEmpty()) {
            state = state.copy(error = "Keranjang kosong")
            return
        }

        viewModelScope.launch {
            state = state.copy(submitting = true, error = null)

            val request = cartVm.toOrderRequest(state.orderType, state.note.trim())
            when (val created = repo.createOrder(request)) {
                is Resource.Error -> state = state.copy(submitting = false, error = created.message)
                is Resource.Success -> {
                    val order = created.data!!
                    cartVm.clear()                           // pesanan sudah tersimpan di server

                    val part = withContext(Dispatchers.IO) { app.uriToImagePart("proof", proof) }
                    val proofOk = part != null && repo.uploadProof(order.id, part) is Resource.Success

                    state = state.copy(submitting = false)
                    onDone(order.id, proofOk)
                }
            }
        }
    }
}