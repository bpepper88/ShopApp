package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.repository.CartRepository

/** Sets the absolute quantity for a basket line (zero removes it). */
class UpdateCartQuantityUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(productId: Int, quantity: Int) =
        repository.updateQuantity(productId, quantity)
}
