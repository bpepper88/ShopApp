package com.bpepper.shopapp.feature.cart.presentation.model

import com.bpepper.shopapp.core.domain.model.CartItem

data class CartUiState(
    val isLoading: Boolean = true,
    val items: List<CartItem> = emptyList(),
    val totalQuantity: Int = 0,
    val totalPrice: Double = 0.0
) {
    val isEmpty: Boolean get() = !isLoading && items.isEmpty()
}
