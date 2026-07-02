package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.model.Product

/**
 * Filters [products] by title.
 */
class SearchProductsUseCase {
    operator fun invoke(products: List<Product>, query: String): List<Product> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return products
        return products.filter { it.title.contains(trimmed, ignoreCase = true) }
    }
}
