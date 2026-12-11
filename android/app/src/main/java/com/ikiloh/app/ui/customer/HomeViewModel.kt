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
import com.ikiloh.app.data.model.Topping
import com.ikiloh.app.data.model.dataOrNull
import com.ikiloh.app.data.model.errorOrNull
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class HomeUiState(
    val userName: String = "",
    val photoUrl: String? = null,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Int? = null,
    val menus: List<Menu> = emptyList(),
    val toppings: List<Topping> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
) {
    val visibleMenus: List<Menu>
        get() = menus.filter { selectedCategoryId == null || it.categoryId == selectedCategoryId }

    /** Menu untuk banner: menu pertama yang tersedia. */
    val featured: Menu? get() = menus.firstOrNull { it.isAvailable }
}

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val ikilohApp = app as IkilohApp
    private val menuRepo = ikilohApp.menuRepository
    private val authRepo = ikilohApp.authRepository

    var state by mutableStateOf(HomeUiState())
        private set

    init {
        // Tampilkan nama tersimpan lebih dulu agar sapaan langsung muncul
        viewModelScope.launch { state = state.copy(userName = authRepo.tokenStore.name.first().orEmpty()) }
        load()
    }

    fun load() {
        viewModelScope.launch {
            state = state.copy(loading = true, error = null)

            // Empat permintaan sekaligus (paralel)
            val menus = async { menuRepo.menus() }
            val cats = async { menuRepo.categories() }
            val tops = async { menuRepo.toppings() }
            val me = async { authRepo.me() }

            val menuResult = menus.await()
            val user = me.await().dataOrNull()

            state = state.copy(
                loading = false,
                menus = menuResult.dataOrNull().orEmpty(),
                categories = cats.await().dataOrNull().orEmpty(),
                toppings = tops.await().dataOrNull().orEmpty().filter { it.isAvailable },
                userName = user?.name ?: state.userName,
                photoUrl = user?.photoUrl,
                error = menuResult.errorOrNull(),
            )
        }
    }

    fun selectCategory(id: Int?) { state = state.copy(selectedCategoryId = id) }
}