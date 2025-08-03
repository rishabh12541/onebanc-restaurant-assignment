package com.example.restaurantapp.data

import androidx.compose.runtime.mutableStateMapOf
import com.example.restaurantapp.data.models.Item

object CartManager {
    private val cartItems = mutableStateMapOf<String, CartItem>()

    data class CartItem(
        val item: Item,
        var quantity: Int,
        val cuisineId: String
    )

    fun addItem(item: Item, cuisineId: String) {
        val current = cartItems[item.id]
        if (current != null) {
            cartItems[item.id] = current.copy(quantity = current.quantity + 1) // REPLACE, not mutate
        } else {
            cartItems[item.id] = CartItem(item, 1, cuisineId)
        }
    }

    fun removeItem(item: Item) {
        val current = cartItems[item.id]
        if (current != null && current.quantity > 1) {
            cartItems[item.id] = current.copy(quantity = current.quantity - 1) // REPLACE
        } else {
            cartItems.remove(item.id)
        }
    }

    fun getItems(): List<CartItem> = cartItems.values.toList()

    fun getQuantity(itemId: String): Int {
        return cartItems[itemId]?.quantity ?: 0
    }

    fun getTotalAmount(): Int {
        return cartItems.values.sumOf {
            it.item.price.toInt() * it.quantity
        }
    }

    fun clearCart() {
        cartItems.clear()
    }
}
