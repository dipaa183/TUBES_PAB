package com.ikiloh.app.data.remote

import com.ikiloh.app.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ---------- AUTH ----------
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    @GET("api/auth/me")
    suspend fun me(): Response<ApiResponse<User>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    // ---------- PROFIL ----------
    @PUT("api/profile")
    suspend fun updateProfile(@Body body: ProfileRequest): Response<ApiResponse<User>>

    @Multipart
    @POST("api/profile/photo")
    suspend fun uploadPhoto(@Part photo: MultipartBody.Part): Response<ApiResponse<User>>

    // ---------- KATEGORI ----------
    @GET("api/categories")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>

    // ---------- MENU ----------
    @GET("api/menus")
    suspend fun getMenus(
        @Query("search") search: String? = null,
        @Query("category") categoryId: Int? = null,
    ): Response<ApiResponse<List<Menu>>>

    @GET("api/menus/{id}")
    suspend fun getMenu(@Path("id") id: Int): Response<ApiResponse<Menu>>

    @Multipart
    @POST("api/menus")
    suspend fun createMenu(
        @Part("name") name: RequestBody,
        @Part("category_id") categoryId: RequestBody,
        @Part("price") price: RequestBody,
        @Part("description") description: RequestBody?,
        @Part image: MultipartBody.Part?,
    ): Response<ApiResponse<Menu>>

    @Multipart
    @PUT("api/menus/{id}")
    suspend fun updateMenu(
        @Path("id") id: Int,
        @Part("name") name: RequestBody?,
        @Part("category_id") categoryId: RequestBody?,
        @Part("price") price: RequestBody?,
        @Part("description") description: RequestBody?,
        @Part("is_available") isAvailable: RequestBody?,
        @Part image: MultipartBody.Part?,
    ): Response<ApiResponse<Menu>>

    @DELETE("api/menus/{id}")
    suspend fun deleteMenu(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ---------- TOPPING ----------
    @GET("api/toppings")
    suspend fun getToppings(): Response<ApiResponse<List<Topping>>>

    @POST("api/toppings")
    suspend fun createTopping(@Body body: ToppingRequest): Response<ApiResponse<Topping>>

    @PUT("api/toppings/{id}")
    suspend fun updateTopping(@Path("id") id: Int, @Body body: ToppingRequest): Response<ApiResponse<Topping>>

    @DELETE("api/toppings/{id}")
    suspend fun deleteTopping(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ---------- PESANAN ----------
    @POST("api/orders")
    suspend fun createOrder(@Body body: CreateOrderRequest): Response<ApiResponse<OrderDetail>>

    @GET("api/orders")
    suspend fun getOrders(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null,
    ): Response<ApiResponse<List<OrderSummary>>>

    @GET("api/orders/{id}")
    suspend fun getOrder(@Path("id") id: Int): Response<ApiResponse<OrderDetail>>

    @PATCH("api/orders/{id}/status")
    suspend fun updateOrderStatus(@Path("id") id: Int, @Body body: StatusRequest): Response<ApiResponse<OrderDetail>>

    @PATCH("api/orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") id: Int): Response<ApiResponse<OrderDetail>>

    @Multipart
    @POST("api/orders/{id}/payment-proof")
    suspend fun uploadPaymentProof(
        @Path("id") id: Int,
        @Part proof: MultipartBody.Part,
    ): Response<ApiResponse<OrderDetail>>

    // ---------- ADMIN ----------
    @GET("api/admin/dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DashboardData>>

    @GET("api/admin/reports")
    suspend fun getReports(
        @Query("range") range: Int? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
    ): Response<ApiResponse<ReportData>>
}