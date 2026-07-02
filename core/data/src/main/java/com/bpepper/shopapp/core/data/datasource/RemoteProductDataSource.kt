package com.bpepper.shopapp.core.data.datasource

import com.bpepper.shopapp.core.domain.model.Product

/* Abstraction over the network source of products. */
interface RemoteProductDataSource {

    /* Fetches the full product catalogue. @throws Exception on network/HTTP failure. */
    suspend fun getProducts(): List<Product>

    /* Fetches a single product by [id]. @throws Exception on failure or if it does not exist. */
    suspend fun getProduct(id: Int): Product
}
