package com.bpepper.shopapp.feature.products.presentation.detail.model

/* One-off effects */
sealed interface ProductDetailEvent {
    data object NavigateBack : ProductDetailEvent
    data object ShowAddedToCart : ProductDetailEvent
}
