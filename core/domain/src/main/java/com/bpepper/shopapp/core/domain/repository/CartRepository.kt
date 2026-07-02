package com.bpepper.shopapp.core.domain.repository

import com.bpepper.shopapp.core.domain.model.Cart
import kotlinx.coroutines.flow.Flow

interface CartRepository {

    /**
     * Re-emits whenever an item is added, removed or its
     * quantity changes. The basket is persisted locally, so it survives process death and is
     * available offline.
     */
    fun observeCart(): Flow<Cart>

    /**
     * Streams total number of items in the basket (sum of quantities). Drives the
     * cart badge in the bottom navigation.
     */
    fun observeItemCount(): Flow<Int>

    /** Adds one unit of [productId], incrementing the quantity if it is already in the basket. */
    suspend fun addToCart(productId: Int)

    /** Sets the absolute [quantity] for [productId]. A quantity of zero or less removes the line. */
    suspend fun updateQuantity(productId: Int, quantity: Int)

    /** Removes [productId] from the basket entirely. */
    suspend fun removeFromCart(productId: Int)

    /** Empties the basket. */
    suspend fun clearCart()
}
