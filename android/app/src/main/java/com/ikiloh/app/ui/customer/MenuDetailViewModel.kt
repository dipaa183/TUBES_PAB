package com.ikiloh.app.ui.customer

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Menu
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.model.Topping
import com.ikiloh.app.data.model.dataOrNull
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

data class MenuDetailUiState(
    val menu: Menu? = null,
    val toppings: List<Topping> = emptyList(),
    val selectedToppingIds: Set<Int> = emptySet(),
    val qty: Int = 1,
    val note: String = "",
    val loading: Boolean = true,
    val error: String? = null,
) {
    val selectedToppings: List<Topping> get() = toppings.filter { it.id in selectedToppingIds }
    val unitPrice: Int get() = (menu?.price ?: 0) + selectedToppings.sumOf { it.price }
    val total: Int get() = unitPrice * qty          // inilah yang tampil di bar bawah
}

class MenuDetailViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).menuRepository

    var state by mutableStateOf(MenuDetailUiState())
        private set

    fun load(menuId: Int) {
        viewModelScope.launch {
            state = state.copy(loading = true, error = null)

            // Dua permintaan berjalan bersamaan
            val menuDeferred = async { repo.menu(menuId) }
            val toppingDeferred = async { repo.toppings() }
            val menuResult = menuDeferred.await()
            val toppings = toppingDeferred.await().dataOrNull().orEmpty().filter { it.isAvailable }

            state = when (menuResult) {
                is Resource.Success -> state.copy(loading = false, menu = menuResult.data, toppings = toppings)
                is Resource.Error -> state.copy(loading = false, error = menuResult.message)
            }
        }
    }

    fun toggleTopping(id: Int) {
        val now = state.selectedToppingIds
        state = state.copy(selectedToppingIds = if (id in now) now - id else now + id)
    }

    fun increase() { if (state.qty < 99) state = state.copy(qty = state.qty + 1) }
    fun decrease() { if (state.qty > 1) state = state.copy(qty = state.qty - 1) }
    fun onNoteChange(v: String) { state = state.copy(note = v.take(100)) }
}