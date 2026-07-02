package com.bpepper.shopapp.feature.products.presentation.detail.model

import com.bpepper.shopapp.core.domain.common.AppErrors
import com.bpepper.shopapp.core.domain.model.Product

/* Screen state */
data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val product: Product? = null,
    val error: AppErrors? = null
)
