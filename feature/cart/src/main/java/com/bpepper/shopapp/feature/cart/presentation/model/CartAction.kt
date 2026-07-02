package com.bpepper.shopapp.feature.cart.presentation.model

sealed interface CartAction {
    data class Increment(val productId: Int) : CartAction
    data class Decrement(val productId: Int) : CartAction
    data class Remove(val productId: Int) : CartAction
    data object Clear : CartAction
    data object Checkout : CartAction
}
