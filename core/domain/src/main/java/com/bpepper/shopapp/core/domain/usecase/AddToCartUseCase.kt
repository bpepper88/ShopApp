package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.repository.CartRepository

/** Adds one unit of a product to the basket. */
class AddToCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(productId: Int) = repository.addToCart(productId)
}
