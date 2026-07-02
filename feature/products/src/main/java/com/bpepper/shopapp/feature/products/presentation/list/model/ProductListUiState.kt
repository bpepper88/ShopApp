package com.bpepper.shopapp.feature.products.presentation.list.model

import com.bpepper.shopapp.core.domain.common.AppErrors
import com.bpepper.shopapp.core.domain.model.Product

/* Screen state */
data class ProductListUiState(
    val isLoading: Boolean = true,
    val products: List<Product> = emptyList(),
    val error: AppErrors? = null,
    val searchQuery: String = ""
)
