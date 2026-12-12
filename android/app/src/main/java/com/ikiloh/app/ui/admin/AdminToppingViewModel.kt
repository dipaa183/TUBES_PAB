package com.ikiloh.app.ui.admin

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.model.Topping
import com.ikiloh.app.data.model.ToppingRequest
import kotlinx.coroutines.launch

/** Isi bottom sheet. id null = topping baru. */
data class ToppingForm(
    val id: Int? = null,
    val name: String = "",
    val price: String = "",
    val nameError: String? = null,
    val priceError: String? = null,
    val saving: Boolean = false,
)

data class AdminToppingUiState(
    val toppings: List<Topping> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val message: String? = null,
    val form: ToppingForm? = null,
)

class AdminToppingViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).menuRepository

    var state by mutableStateOf(AdminToppingUiState())
        private set

    fun load() {
        viewModelScope.launch {
            val silent = state.toppings.isNotEmpty()
            if (!silent) state = state.copy(loading = true, error = null)
            when (val r = repo.toppings()) {
                is Resource.Success -> state = state.copy(loading = false, toppings = r.data.orEmpty(), error = null)
                is Resource.Error -> state = state.copy(loading = false, error = if (silent) null else r.message)
            }
        }
    }

    fun openAdd() { state = state.copy(form = ToppingForm()) }
    fun openEdit(t: Topping) { state = state.copy(form = ToppingForm(id = t.id, name = t.name, price = t.price.toString())) }
    fun closeForm() { state = state.copy(form = null) }

    fun onName(v: String) { state.form?.let { state = state.copy(form = it.copy(name = v.take(50), nameError = null)) } }
    fun onPrice(v: String) { state.form?.let { state = state.copy(form = it.copy(price = v.filter { c -> c.isDigit() }.take(6), priceError = null)) } }

    fun save() {
        val f = state.form ?: return
        if (f.saving) return

        val priceInt = f.price.toIntOrNull()
        val nameErr = if (f.name.isBlank()) "Nama topping wajib diisi" else null
        val priceErr = when {
            f.price.isBlank() -> "Harga wajib diisi"
            priceInt == null || priceInt <= 0 -> "Harga harus lebih dari 0"
            else -> null
        }
        if (nameErr != null || priceErr != null) {
            state = state.copy(form = f.copy(nameError = nameErr, priceError = priceErr))
            return
        }

        viewModelScope.launch {
            state = state.copy(form = f.copy(saving = true))
            val result: Resource<*> = if (f.id == null) {
                repo.createTopping(f.name.trim(), priceInt!!)
            } else {
                val current = state.toppings.firstOrNull { it.id == f.id }
                repo.updateTopping(f.id, f.name.trim(), priceInt!!, current?.isAvailable ?: true)
            }
            when (result) {
                is Resource.Success -> {
                    state = state.copy(form = null, message = if (f.id == null) "Topping ditambahkan" else "Topping diperbarui")
                    load()
                }
                is Resource.Error -> state = state.copy(form = f.copy(saving = false), message = result.message)
            }
        }
    }

    fun toggleAvailable(t: Topping) {
        viewModelScope.launch {
            val newValue = !t.isAvailable
            when (val r = repo.updateTopping(t.id, t.name, t.price, newValue)) {
                is Resource.Success -> state = state.copy(
                    toppings = state.toppings.map { if (it.id == t.id) it.copy(availableFlag = if (newValue) 1 else 0) else it },
                )
                is Resource.Error -> state = state.copy(message = r.message)
            }
        }
    }

    fun delete(t: Topping) {
        viewModelScope.launch {
            when (val r = repo.deleteTopping(t.id)) {
                is Resource.Success -> state = state.copy(toppings = state.toppings.filter { it.id != t.id }, message = "Topping dihapus")
                is Resource.Error -> state = state.copy(message = r.message)
            }
        }
    }

    fun messageShown() { state = state.copy(message = null) }
}