package com.bpepper.shopapp.feature.products.presentation.detail.model

/* User actions */
sealed interface ProductDetailAction {
    data object Retry : ProductDetailAction
    data object AddToCartClicked : ProductDetailAction
    data object NavigateBackClicked : ProductDetailAction
}
