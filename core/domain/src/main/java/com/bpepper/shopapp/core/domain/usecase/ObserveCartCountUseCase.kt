package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow

/** Observes the total item count for the cart badge. */
class ObserveCartCountUseCase(private val repository: CartRepository) {
    operator fun invoke(): Flow<Int> = repository.observeItemCount()
}
