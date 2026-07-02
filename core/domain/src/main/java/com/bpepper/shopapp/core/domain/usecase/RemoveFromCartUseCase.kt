package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.repository.CartRepository

/** Removes a product from the basket. */
class RemoveFromCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(productId: Int) = repository.removeFromCart(productId)
}
