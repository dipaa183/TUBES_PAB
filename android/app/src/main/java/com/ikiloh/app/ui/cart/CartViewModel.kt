package com.ikiloh.app.ui.cart

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ikiloh.app.data.model.CreateOrderRequest
import com.ikiloh.app.data.model.Menu
import com.ikiloh.app.data.model.OrderItemRequest
import com.ikiloh.app.data.model.Topping

data class CartItem(
    val id: Long = System.nanoTime(),      // penanda unik tiap baris keranjang
    val menu: Menu,
    val qty: Int,
    val toppings: List<Topping>,
    val note: String = "",
) {
    val unitPrice: Int get() = menu.price + toppings.sumOf { it.price }
    val subtotal: Int get() = unitPrice * qty
}

/** Keranjang di memori. Satu instance dibagi ke semua layar pelanggan. */
class CartViewModel : ViewModel() {

    var items by mutableStateOf<List<CartItem>>(emptyList())
        private set

    val totalPrice: Int get() = items.sumOf { it.subtotal }
    val totalQty: Int get() = items.sumOf { it.qty }

    /** Menu + topping + catatan yang sama persis digabung jumlahnya. */
    fun add(menu: Menu, qty: Int, toppings: List<Topping>, note: String = "") {
        val key = toppings.map { it.id }.sorted()
        val same = items.find {
            it.menu.id == menu.id && it.note == note && it.toppings.map { t -> t.id }.sorted() == key
        }
        items = if (same != null) {
            items.map { if (it.id == same.id) it.copy(qty = (it.qty + qty).coerceAtMost(99)) else it }
        } else {
            items + CartItem(menu = menu, qty = qty.coerceIn(1, 99), toppings = toppings, note = note)
        }
    }

    fun setQty(itemId: Long, qty: Int) {
        items = if (qty <= 0) items.filter { it.id != itemId }
        else items.map { if (it.id == itemId) it.copy(qty = qty.coerceAtMost(99)) else it }
    }

    fun remove(itemId: Long) { items = items.filter { it.id != itemId } }
    fun clear() { items = emptyList() }

    /** Bentuk permintaan untuk POST /api/orders. Catatan per item digabung ke catatan pesanan. */
    fun toOrderRequest(orderType: String, note: String?): CreateOrderRequest {
        val itemNotes = items.filter { it.note.isNotBlank() }
            .joinToString("; ") { "${it.menu.name}: ${it.note}" }
        val fullNote = listOfNotNull(note?.takeIf { it.isNotBlank() }, itemNotes.takeIf { it.isNotBlank() })
            .joinToString(" | ")
            .take(255)                      // kolom note di database maksimal 255 karakter
            .ifBlank { null }

        return CreateOrderRequest(
            orderType = orderType,
            note = fullNote,
            items = items.map { OrderItemRequest(it.menu.id, it.qty, it.toppings.map { t -> t.id }) },
        )
    }
}