package com.bpepper.shopapp.feature.cart.presentation.model

sealed interface CartEvent {
    data class OrderPlaced(val total: Double) : CartEvent
}
