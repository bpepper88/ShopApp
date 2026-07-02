package com.bpepper.shopapp.core.domain.repository

import com.bpepper.shopapp.core.domain.common.Result
import com.bpepper.shopapp.core.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {

    /**
     * Streams the product catalogue, offline-first.
     *
     * Emission order:
     * 1. [Result.Loading] immediately.
     * 2. [Result.Success] with the cached list, if Room already holds products.
     * 3. [Result.Success] with the refreshed list after a successful network fetch.
     * 4. [Result.Error] only if the network fails **and** the cache was empty.
     */
    fun getProducts(): Flow<Result<List<Product>>>

    /**
     * Streams a single product by [id] with the same offline-first semantics as [getProducts].
     */
    fun getProduct(id: Int): Flow<Result<Product>>
}
