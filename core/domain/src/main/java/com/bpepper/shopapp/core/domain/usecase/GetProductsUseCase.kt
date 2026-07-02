package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.common.Result
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

/** Streams the offline-first product catalogue. */
class GetProductsUseCase(private val repository: ProductRepository) {
    operator fun invoke(): Flow<Result<List<Product>>> = repository.getProducts()
}
