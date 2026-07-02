package com.bpepper.shopapp.core.domain.model

/* The whole basket.*/
data class Cart(
    val items: List<CartItem>
) {
    val totalQuantity: Int get() = items.sumOf { it.quantity }
    val totalPrice: Double get() = items.sumOf { it.lineTotal }
    val isEmpty: Boolean get() = items.isEmpty()

    companion object {
        val EMPTY = Cart(emptyList())
    }
}
