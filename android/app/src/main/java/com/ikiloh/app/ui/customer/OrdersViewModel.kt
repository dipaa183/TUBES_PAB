package com.ikiloh.app.ui.customer

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.OrderSummary
import com.ikiloh.app.data.model.Resource
import kotlinx.coroutines.launch

enum class OrderTab(val label: String) { SEMUA("Semua"), DIPROSES("Diproses"), SELESAI("Selesai") }

data class OrdersUiState(
    val orders: List<OrderSummary> = emptyList(),
    val tab: OrderTab = OrderTab.SEMUA,
    val loading: Boolean = true,
    val error: String? = null,
) {
    /** Penyaringan dilakukan di HP, jadi pindah tab terasa instan. */
    val visible: List<OrderSummary>
        get() = when (tab) {
            OrderTab.SEMUA -> orders
            OrderTab.DIPROSES -> orders.filter { it.status in listOf("menunggu", "diproses", "siap") }
            OrderTab.SELESAI -> orders.filter { it.status in listOf("selesai", "dibatalkan") }
        }
}

class OrdersViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).orderRepository

    var state by mutableStateOf(OrdersUiState())
        private set

    fun selectTab(tab: OrderTab) { state = state.copy(tab = tab) }

    /** Dipanggil tiap layar dibuka. Bila data sudah ada, perbarui tanpa layar loading. */
    fun load() {
        viewModelScope.launch {
            val silent = state.orders.isNotEmpty()
            if (!silent) state = state.copy(loading = true, error = null)
            when (val r = repo.orders(null, null)) {
                is Resource.Success -> state = state.copy(loading = false, orders = r.data.orEmpty(), error = null)
                is Resource.Error -> if (!silent) state = state.copy(loading = false, error = r.message)
            }
        }
    }
}