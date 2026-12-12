package com.ikiloh.app.ui.admin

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

data class AdminMenuUiState(
    val query: String = "",
    val categoryId: Int? = null,
    val categories: List<Category> = emptyList(),
    val menus: List<Menu> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null,
)

class AdminMenuViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).menuRepository

    var state by mutableStateOf(AdminMenuUiState())
        private set

    private var job: Job? = null

    init {
        viewModelScope.launch { state = state.copy(categories = repo.categories().dataOrNull().orEmpty()) }
    }

    fun onQueryChange(q: String) { state = state.copy(query = q); fetch(delayMs = 400) }
    fun onCategorySelect(id: Int?) { state = state.copy(categoryId = id); fetch() }

    /** Dipanggil tiap layar dibuka agar daftar selalu segar (mis. setelah menyimpan form). */
    fun refresh() = fetch()

    private fun fetch(delayMs: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            if (delayMs > 0) delay(delayMs)
            val silent = state.menus.isNotEmpty()
            if (!silent) state = state.copy(loading = true, error = null)
            when (val r = repo.menus(state.query.trim(), state.categoryId)) {
                is Resource.Success -> state = state.copy(loading = false, menus = r.data.orEmpty(), error = null)
                is Resource.Error -> state = state.copy(loading = false, error = if (silent) null else r.message)
            }
        }
    }

    /** Pembaruan sebagian: hanya mengirim is_available. */
    fun toggleAvailable(menu: Menu) {
        viewModelScope.launch {
            val newValue = !menu.isAvailable
            // updateMenu mewajibkan semua field, jadi kirim ulang nilai yang sama
            when (val r = repo.updateMenu(
                id = menu.id, name = menu.name, categoryId = menu.categoryId, price = menu.price,
                description = menu.description, isAvailable = newValue, image = null,
            )) {
                is Resource.Success -> state = state.copy(
                    menus = state.menus.map { if (it.id == menu.id) it.copy(availableFlag = if (newValue) 1 else 0) else it },
                )
                is Resource.Error -> state = state.copy(message = r.message)
            }
        }
    }

    fun delete(menu: Menu) {
        viewModelScope.launch {
            when (val r = repo.deleteMenu(menu.id)) {
                is Resource.Success -> state = state.copy(
                    menus = state.menus.filter { it.id != menu.id },
                    message = "Menu dihapus",
                )
                // contoh: 409 "Menu sudah pernah dipesan, nonaktifkan saja"
                is Resource.Error -> state = state.copy(message = r.message)
            }
        }
    }

    fun messageShown() { state = state.copy(message = null) }
}