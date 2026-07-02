package com.bpepper.shopapp.core.data.datasource

import com.bpepper.shopapp.core.domain.model.Product
import kotlinx.coroutines.flow.Flow

/* Abstraction over the local cache of products */
interface LocalProductDataSource {

    /* Emits the cached catalogue and re-emits on every change to the products table. */
    fun observeProducts(): Flow<List<Product>>

    /* Emits the cached product with [id], or null, re-emitting on change. */
    fun observeProduct(id: Int): Flow<Product?>

    /* A one-shot snapshot of the currently cached products. */
    suspend fun getCachedProducts(): List<Product>

    /* Inserts or updates [products] by primary key. */
    suspend fun upsertProducts(products: List<Product>)
}
