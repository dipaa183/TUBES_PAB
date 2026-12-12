package com.ikiloh.app.ui.admin

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.DashboardData
import com.ikiloh.app.data.model.Resource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AdminDashboardUiState(
    val name: String = "",
    val data: DashboardData? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

class AdminDashboardViewModel(app: Application) : AndroidViewModel(app) {
    private val ikilohApp = app as IkilohApp
    private val repo = ikilohApp.adminRepository

    var state by mutableStateOf(AdminDashboardUiState())
        private set

    init {
        viewModelScope.launch {
            state = state.copy(name = ikilohApp.tokenStore.name.first().orEmpty())
        }
    }

    /** Dipanggil tiap layar dibuka. Bila data sudah ada, perbarui diam-diam. */
    fun load() {
        viewModelScope.launch {
            val silent = state.data != null
            if (!silent) state = state.copy(loading = true, error = null)
            when (val r = repo.dashboard()) {
                is Resource.Success -> state = state.copy(loading = false, data = r.data, error = null)
                is Resource.Error -> if (!silent) state = state.copy(loading = false, error = r.message)
            }
        }
    }
}