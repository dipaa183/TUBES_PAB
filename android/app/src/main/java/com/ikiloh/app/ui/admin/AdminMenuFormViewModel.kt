package com.ikiloh.app.ui.admin

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ikiloh.app.IkilohApp
import com.ikiloh.app.data.model.Category
import com.ikiloh.app.data.model.Resource
import com.ikiloh.app.data.model.dataOrNull
import com.ikiloh.app.data.remote.uriToImagePart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MenuFormUiState(
    val isEdit: Boolean = false,
    val loading: Boolean = false,
    val loadError: String? = null,
    val name: String = "",
    val categoryId: Int? = null,
    val price: String = "",
    val description: String = "",
    val available: Boolean = true,
    val imageUri: Uri? = null,
    val existingImageUrl: String? = null,
    val categories: List<Category> = emptyList(),
    val nameError: String? = null,
    val priceError: String? = null,
    val categoryError: String? = null,
    val saving: Boolean = false,
    val error: String? = null,
)

class AdminMenuFormViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repo = (app as IkilohApp).menuRepository
    private var menuId: Int? = null
    private var loaded = false

    var state by mutableStateOf(MenuFormUiState())
        private set

    /** id null = tambah baru. Aman dipanggil berulang (hanya memuat sekali). */
    fun load(id: Int?) {
        if (loaded) return
        loaded = true
        menuId = id
        viewModelScope.launch {
            state = state.copy(isEdit = id != null, loading = true, loadError = null)
            val cats = repo.categories().dataOrNull().orEmpty()
            if (id == null) {
                state = state.copy(categories = cats, categoryId = cats.firstOrNull()?.id, loading = false)
                return@launch
            }
            when (val r = repo.menu(id)) {
                is Resource.Success -> {
                    val m = r.data
                    state = if (m == null) state.copy(loading = false, categories = cats, loadError = "Menu tidak ditemukan")
                    else state.copy(
                        loading = false, categories = cats,
                        name = m.name, categoryId = m.categoryId, price = m.price.toString(),
                        description = m.description.orEmpty(), available = m.isAvailable,
                        existingImageUrl = m.imageUrl,
                    )
                }
                is Resource.Error -> {
                    loaded = false                      // izinkan coba lagi
                    state = state.copy(loading = false, categories = cats, loadError = r.message)
                }
            }
        }
    }

    fun retry() = load(menuId)

    fun onName(v: String) { state = state.copy(name = v.take(100), nameError = null) }
    fun onCategory(id: Int) { state = state.copy(categoryId = id, categoryError = null) }
    fun onPrice(v: String) { state = state.copy(price = v.filter { it.isDigit() }.take(7), priceError = null) }
    fun onDescription(v: String) { state = state.copy(description = v.take(255)) }
    fun onAvailable(v: Boolean) { state = state.copy(available = v) }
    fun onImagePicked(uri: Uri?) { if (uri != null) state = state.copy(imageUri = uri) }

    fun save(onSaved: () -> Unit) {
        if (state.saving) return
        val s = state

        // ---- Validasi ----
        val nameErr = if (s.name.isBlank()) "Nama menu wajib diisi" else null
        val priceInt = s.price.toIntOrNull()
        val priceErr = when {
            s.price.isBlank() -> "Harga wajib diisi"
            priceInt == null || priceInt <= 0 -> "Harga harus lebih dari 0"
            else -> null
        }
        val catErr = if (s.categoryId == null) "Pilih kategori" else null
        if (nameErr != null || priceErr != null || catErr != null) {
            state = s.copy(nameError = nameErr, priceError = priceErr, categoryError = catErr)
            return
        }

        viewModelScope.launch {
            state = state.copy(saving = true, error = null)

            val part = s.imageUri?.let { uri -> withContext(Dispatchers.IO) { app.uriToImagePart("image", uri) } }
            if (s.imageUri != null && part == null) {
                state = state.copy(saving = false, error = "Gambar tidak dapat dibaca, coba pilih foto lain")
                return@launch
            }

            val id = menuId
            val result: Resource<*> = if (id == null) {
                val created = repo.createMenu(
                    name = s.name.trim(), categoryId = s.categoryId!!, price = priceInt!!,
                    description = s.description.trim(), image = part,
                )
                // createMenu tidak punya isAvailable (menu baru otomatis tersedia).
                // Bila admin mematikan "Tersedia", lanjutkan dengan satu pembaruan.
                val newMenu = created.dataOrNull()
                if (!s.available && newMenu != null) {
                    repo.updateMenu(
                        id = newMenu.id, name = newMenu.name, categoryId = newMenu.categoryId,
                        price = newMenu.price, description = newMenu.description,
                        isAvailable = false, image = null,
                    )
                } else created
            } else {
                repo.updateMenu(
                    id = id, name = s.name.trim(), categoryId = s.categoryId!!, price = priceInt!!,
                    description = s.description.trim(), isAvailable = s.available, image = part,
                )
            }

            when (result) {
                is Resource.Success -> { state = state.copy(saving = false); onSaved() }
                is Resource.Error -> state = state.copy(saving = false, error = result.message)
            }
        }
    }
}