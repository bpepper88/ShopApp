package com.bpepper.shopapp.core.data.repository

import com.bpepper.shopapp.core.data.datasource.CartDataSource
import com.bpepper.shopapp.core.domain.model.Cart
import com.bpepper.shopapp.core.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Wraps the persistent [CartDataSource] and exposes the basket as a [Cart].
 */
class CartRepositoryImpl(
    private val cartDataSource: CartDataSource
) : CartRepository {

    override fun observeCart(): Flow<Cart> =
        cartDataSource.observeCartItems().map { Cart(it) }

    override fun observeItemCount(): Flow<Int> = cartDataSource.observeItemCount()

    override suspend fun addToCart(productId: Int) = cartDataSource.addOrIncrement(productId)

    override suspend fun updateQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) cartDataSource.remove(productId)
        else cartDataSource.setQuantity(productId, quantity)
    }

    override suspend fun removeFromCart(productId: Int) = cartDataSource.remove(productId)

    override suspend fun clearCart() = cartDataSource.clear()
}
