package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.common.Result
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

/** Streams a single product, offline-first. */
class GetProductDetailUseCase(private val repository: ProductRepository) {
    operator fun invoke(id: Int): Flow<Result<Product>> = repository.getProduct(id)
}
