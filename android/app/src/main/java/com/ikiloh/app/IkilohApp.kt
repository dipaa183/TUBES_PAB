package com.ikiloh.app

import android.app.Application
import com.ikiloh.app.data.local.TokenStore
import com.ikiloh.app.data.remote.RetrofitClient
import com.ikiloh.app.data.repository.AdminRepository
import com.ikiloh.app.data.repository.AuthRepository
import com.ikiloh.app.data.repository.MenuRepository
import com.ikiloh.app.data.repository.OrderRepository

class IkilohApp : Application() {

    lateinit var tokenStore: TokenStore
    lateinit var authRepository: AuthRepository
    lateinit var menuRepository: MenuRepository
    lateinit var orderRepository: OrderRepository
    lateinit var adminRepository: AdminRepository

    override fun onCreate() {
        super.onCreate()
        tokenStore = TokenStore(this)
        val api = RetrofitClient.create(tokenStore)
        authRepository = AuthRepository(api, tokenStore)
        menuRepository = MenuRepository(api)
        orderRepository = OrderRepository(api)
        adminRepository = AdminRepository(api)
    }
}