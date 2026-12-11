package com.ikiloh.app.data.repository

import com.ikiloh.app.data.model.*
import com.ikiloh.app.data.remote.ApiService
import com.ikiloh.app.data.remote.safeApiCall
import okhttp3.MultipartBody

class OrderRepository(private val api: ApiService) {

    suspend fun createOrder(request: CreateOrderRequest): Resource<OrderDetail> =
        safeApiCall { api.createOrder(request) }

    suspend fun orders(status: String? = null, search: String? = null): Resource<List<OrderSummary>> =
        safeApiCall { api.getOrders(status, search?.takeIf { it.isNotBlank() }) }

    suspend fun order(id: Int): Resource<OrderDetail> = safeApiCall { api.getOrder(id) }

    suspend fun cancel(id: Int): Resource<OrderDetail> = safeApiCall { api.cancelOrder(id) }

    suspend fun uploadProof(id: Int, proof: MultipartBody.Part): Resource<OrderDetail> =
        safeApiCall { api.uploadPaymentProof(id, proof) }

    // khusus admin
    suspend fun updateStatus(id: Int, status: String): Resource<OrderDetail> =
        safeApiCall { api.updateOrderStatus(id, StatusRequest(status)) }
}