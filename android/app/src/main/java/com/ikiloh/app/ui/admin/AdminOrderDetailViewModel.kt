package com.ikiloh.app.ui.admin

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.OrderDetail
import com.ikiloh.app.data.model.Resource
import kotlinx.coroutines.launch

data class AdminOrderDetailUiState(
    val order: OrderDetail? = null,
    val loading: Boolean = true,
    val error: String? = null,
    val busy: Boolean = false,
    val message: String? = null,
)

class AdminOrderDetailViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).orderRepository
    private var orderId = -1

    var state by mutableStateOf(AdminOrderDetailUiState())
        private set

    fun load(id: Int) {
        orderId = id
        viewModelScope.launch {
            val silent = state.order?.id == id
            if (!silent) state = AdminOrderDetailUiState(loading = true)
            when (val r = repo.order(id)) {
                is Resource.Success -> state = state.copy(loading = false, order = r.data, error = null)
                is Resource.Error -> if (!silent) state = state.copy(loading = false, error = r.message)
            }
        }
    }

    /** status baru: diproses | siap | selesai | dibatalkan */
    fun updateStatus(newStatus: String) {
        if (state.busy) return
        viewModelScope.launch {
            state = state.copy(busy = true)
            when (val r = repo.updateStatus(orderId, newStatus)) {
                is Resource.Success -> {
                    state = state.copy(busy = false, message = "Status diperbarui")
                    load(orderId)
                }
                is Resource.Error -> state = state.copy(busy = false, message = r.message)
            }
        }
    }

    fun messageShown() { state = state.copy(message = null) }
}