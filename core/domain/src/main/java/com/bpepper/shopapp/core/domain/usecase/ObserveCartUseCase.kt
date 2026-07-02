package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.model.Cart
import com.bpepper.shopapp.core.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow

/** Observes the current basket and its derived totals. */
class ObserveCartUseCase(private val repository: CartRepository) {
    operator fun invoke(): Flow<Cart> = repository.observeCart()
}
