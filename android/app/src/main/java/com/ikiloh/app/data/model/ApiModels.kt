package com.ikiloh.app.data.model

import com.google.gson.annotations.SerializedName

// ---------- Pembungkus respons (format seragam backend) ----------
data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?,
)

/** Hasil akhir yang dipakai ViewModel: berhasil atau gagal dengan pesan. */
sealed class Resource<out T> {
    data class Success<T>(val data: T?, val message: String) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

// ---------- Auth & profil ----------
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val role: String,
    val photo: String?,
    @SerializedName("photo_url") val photoUrl: String?,
)

data class AuthData(val token: String, val user: User)
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val phone: String?, val password: String)
data class ProfileRequest(val name: String, val phone: String?)

// ---------- Menu, kategori, topping ----------
data class Category(val id: Int, val name: String)

data class Menu(
    val id: Int,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("category_name") val categoryName: String?,
    val name: String,
    val description: String?,
    val price: Int,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("is_available") val availableFlag: Int,
) {
    val isAvailable: Boolean get() = availableFlag == 1
}

data class Topping(
    val id: Int,
    val name: String,
    val price: Int,
    @SerializedName("is_available") val availableFlag: Int,
) {
    val isAvailable: Boolean get() = availableFlag == 1
}

data class ToppingRequest(
    val name: String,
    val price: Int,
    @SerializedName("is_available") val isAvailable: Boolean? = null,
)

// ---------- Pesanan ----------
data class OrderItemRequest(
    @SerializedName("menu_id") val menuId: Int,
    val qty: Int,
    @SerializedName("topping_ids") val toppingIds: List<Int>,
)

data class CreateOrderRequest(
    @SerializedName("order_type") val orderType: String,   // "dine_in" atau "take_away"
    val note: String?,
    val items: List<OrderItemRequest>,
)

data class StatusRequest(val status: String)

/** Dipakai di daftar pesanan (ringkas). */
data class OrderSummary(
    val id: Int,
    @SerializedName("order_code") val orderCode: String,
    @SerializedName("order_type") val orderType: String,
    val status: String,
    val total: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("customer_name") val customerName: String?,
    @SerializedName("item_count") val itemCount: Int,
)

data class OrderItemTopping(
    val id: Int,
    @SerializedName("topping_id") val toppingId: Int,
    @SerializedName("topping_name") val toppingName: String,
    val price: Int,
)

data class OrderItem(
    val id: Int,
    @SerializedName("menu_id") val menuId: Int,
    @SerializedName("menu_name") val menuName: String,
    val qty: Int,
    @SerializedName("unit_price") val unitPrice: Int,
    val subtotal: Int,
    val toppings: List<OrderItemTopping>,
)

/** Dipakai di halaman detail pesanan (lengkap). */
data class OrderDetail(
    val id: Int,
    @SerializedName("order_code") val orderCode: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("order_type") val orderType: String,
    val status: String,
    val total: Int,
    val note: String?,
    @SerializedName("payment_proof_url") val paymentProofUrl: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("customer_name") val customerName: String?,
    @SerializedName("customer_phone") val customerPhone: String?,
    val items: List<OrderItem>,
)

// ---------- Admin: dashboard & laporan ----------
data class BestSeller(@SerializedName("menu_name") val menuName: String, val qty: Int)
data class DayStat(val date: String, val total: Int, val orders: Int)

data class RecentOrder(
    val id: Int,
    @SerializedName("order_code") val orderCode: String,
    val status: String,
    val total: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("customer_name") val customerName: String?,
)

data class DashboardData(
    @SerializedName("orders_today") val ordersToday: Int,
    @SerializedName("revenue_today") val revenueToday: Int,
    @SerializedName("pending_orders") val pendingOrders: Int,
    @SerializedName("best_seller") val bestSeller: BestSeller?,
    @SerializedName("weekly_sales") val weeklySales: List<DayStat>,
    @SerializedName("recent_orders") val recentOrders: List<RecentOrder>,
)

data class TopMenu(
    @SerializedName("menu_name") val menuName: String,
    val qty: Int,
    val revenue: Int,
)

data class ReportData(
    val from: String,
    val to: String,
    @SerializedName("total_revenue") val totalRevenue: Int,
    @SerializedName("total_orders") val totalOrders: Int,
    @SerializedName("average_order") val averageOrder: Int,
    val daily: List<DayStat>,
    @SerializedName("top_menus") val topMenus: List<TopMenu>,
)

/** Ambil data kalau sukses, null kalau gagal. */
fun <T> Resource<T>.dataOrNull(): T? = if (this is Resource.Success) data else null

/** Ambil pesan error kalau gagal, null kalau sukses. */
fun Resource<*>.errorOrNull(): String? = if (this is Resource.Error) message else null