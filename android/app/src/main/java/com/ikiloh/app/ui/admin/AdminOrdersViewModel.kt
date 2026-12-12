package com.ikiloh.app.ui.admin

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.OrderSummary
import com.ikiloh.app.data.model.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AdminOrdersUiState(
    val query: String = "",
    val status: String? = null,          // null = Semua
    val orders: List<OrderSummary> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
)

class AdminOrdersViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).orderRepository

    var state by mutableStateOf(AdminOrdersUiState())
        private set

    private var job: Job? = null

    fun onQueryChange(q: String) {
        state = state.copy(query = q)
        fetch(delayMs = 400)                   // debounce
    }

    fun onStatusSelect(status: String?) {
        state = state.copy(status = status)
        fetch()
    }

    /** Dipanggil tiap layar dibuka agar daftar selalu segar. */
    fun refresh() = fetch()

    private fun fetch(delayMs: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            if (delayMs > 0) delay(delayMs)
            val silent = state.orders.isNotEmpty()
            if (!silent) state = state.copy(loading = true, error = null)
            when (val r = repo.orders(state.status, state.query.trim().ifBlank { null })) {
                is Resource.Success -> state = state.copy(loading = false, orders = r.data.orEmpty(), error = null)
                is Resource.Error -> state = state.copy(loading = false, error = if (silent) null else r.message)
            }
        }
    }
}