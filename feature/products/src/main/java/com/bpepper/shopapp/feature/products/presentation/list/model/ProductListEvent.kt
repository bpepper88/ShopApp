package com.bpepper.shopapp.feature.products.presentation.list.model

/* One-off effects */
sealed interface ProductListEvent {
    data class NavigateToDetail(val id: Int) : ProductListEvent
    data class ShowAddedToCart(val title: String) : ProductListEvent
}
