package com.ikiloh.app.ui.customer

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Category
import com.ikiloh.app.data.model.Menu
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.model.dataOrNull
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class MenuListUiState(
    val query: String = "",
    val categoryId: Int? = null,
    val categories: List<Category> = emptyList(),
    val menus: List<Menu> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
)

class MenuViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).menuRepository

    var state by mutableStateOf(MenuListUiState())
        private set

    private var fetchJob: Job? = null

    init {
        viewModelScope.launch { state = state.copy(categories = repo.categories().dataOrNull().orEmpty()) }
        fetch()
    }

    /** Dipanggil setiap ketikan. Menunggu 400 ms sebelum memanggil API (debounce). */
    fun onQueryChange(q: String) {
        state = state.copy(query = q)
        fetch(delayMs = 400)
    }

    fun onCategorySelect(id: Int?) {
        state = state.copy(categoryId = id)
        fetch()
    }

    fun clearFilters() {
        state = state.copy(query = "", categoryId = null)
        fetch()
    }

    fun retry() {
        viewModelScope.launch { state = state.copy(categories = repo.categories().dataOrNull().orEmpty()) }
        fetch()
    }

    private fun fetch(delayMs: Long = 0) {
        fetchJob?.cancel()                         // batalkan permintaan sebelumnya
        fetchJob = viewModelScope.launch {
            if (delayMs > 0) delay(delayMs)
            state = state.copy(loading = true, error = null)
            when (val r = repo.menus(state.query.trim(), state.categoryId)) {
                is Resource.Success -> state = state.copy(loading = false, menus = r.data.orEmpty())
                is Resource.Error -> state = state.copy(loading = false, error = r.message)
            }
        }
    }
}