package com.bpepper.shopapp.core.domain.model

/**
 * A single line in the basket: the full [product] plus how many the user wants.
 */
data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Double get() = product.price * quantity
}
