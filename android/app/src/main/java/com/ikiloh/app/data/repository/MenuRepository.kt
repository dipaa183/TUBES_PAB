package com.ikiloh.app.data.repository

import com.ikiloh.app.data.model.*
import com.ikiloh.app.data.remote.ApiService
import com.ikiloh.app.data.remote.safeApiCall
import com.ikiloh.app.data.remote.toTextBody
import okhttp3.MultipartBody

class MenuRepository(private val api: ApiService) {

    suspend fun categories(): Resource<List<Category>> = safeApiCall { api.getCategories() }

    suspend fun menus(search: String? = null, categoryId: Int? = null): Resource<List<Menu>> =
        safeApiCall { api.getMenus(search?.takeIf { it.isNotBlank() }, categoryId) }

    suspend fun menu(id: Int): Resource<Menu> = safeApiCall { api.getMenu(id) }

    suspend fun toppings(): Resource<List<Topping>> = safeApiCall { api.getToppings() }

    // ----- khusus admin -----
    suspend fun createMenu(
        name: String, categoryId: Int, price: Int, description: String?, image: MultipartBody.Part?,
    ): Resource<Menu> = safeApiCall {
        api.createMenu(name.toTextBody(), categoryId.toString().toTextBody(), price.toString().toTextBody(),
            description?.toTextBody(), image)
    }

    suspend fun updateMenu(
        id: Int, name: String, categoryId: Int, price: Int, description: String?,
        isAvailable: Boolean, image: MultipartBody.Part?,
    ): Resource<Menu> = safeApiCall {
        api.updateMenu(id, name.toTextBody(), categoryId.toString().toTextBody(), price.toString().toTextBody(),
            description?.toTextBody(), isAvailable.toString().toTextBody(), image)
    }

    suspend fun deleteMenu(id: Int): Resource<Any> = safeApiCall { api.deleteMenu(id) }

    suspend fun createTopping(name: String, price: Int): Resource<Topping> =
        safeApiCall { api.createTopping(ToppingRequest(name, price)) }

    suspend fun updateTopping(id: Int, name: String, price: Int, isAvailable: Boolean): Resource<Topping> =
        safeApiCall { api.updateTopping(id, ToppingRequest(name, price, isAvailable)) }

    suspend fun deleteTopping(id: Int): Resource<Any> = safeApiCall { api.deleteTopping(id) }
}