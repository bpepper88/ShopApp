package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.repository.CartRepository

/** Empties the basket, e.g. after checkout. */
class ClearCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke() = repository.clearCart()
}
