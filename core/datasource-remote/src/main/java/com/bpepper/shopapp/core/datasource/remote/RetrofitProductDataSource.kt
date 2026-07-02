package com.bpepper.shopapp.core.datasource.remote

import com.bpepper.shopapp.core.data.datasource.RemoteProductDataSource
import com.bpepper.shopapp.core.datasource.remote.api.ProductApiService
import com.bpepper.shopapp.core.datasource.remote.mapper.toDomain
import com.bpepper.shopapp.core.domain.model.Product

class RetrofitProductDataSource(
    private val api: ProductApiService
) : RemoteProductDataSource {

    override suspend fun getProducts(): List<Product> =
        api.getProducts().map { it.toDomain() }

    override suspend fun getProduct(id: Int): Product =
        api.getProduct(id).toDomain()
}
