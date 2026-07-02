package com.bpepper.shopapp.feature.products.presentation.list.model

/* User actions */
sealed interface ProductListAction {
    data object Retry : ProductListAction
    data class ProductClicked(val id: Int) : ProductListAction
    data class AddToCartClicked(val id: Int) : ProductListAction
    data class SearchQueryChanged(val query: String) : ProductListAction
}
