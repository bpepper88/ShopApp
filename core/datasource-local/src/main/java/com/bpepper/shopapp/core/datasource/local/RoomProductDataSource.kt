package com.bpepper.shopapp.core.datasource.local

import com.bpepper.shopapp.core.data.datasource.LocalProductDataSource
import com.bpepper.shopapp.core.datasource.local.dao.ProductDao
import com.bpepper.shopapp.core.datasource.local.mapper.toDomain
import com.bpepper.shopapp.core.datasource.local.mapper.toEntity
import com.bpepper.shopapp.core.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProductDataSource(
    private val productDao: ProductDao
) : LocalProductDataSource {

    override fun observeProducts(): Flow<List<Product>> =
        productDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeProduct(id: Int): Flow<Product?> =
        productDao.observeById(id).map { it?.toDomain() }

    override suspend fun getCachedProducts(): List<Product> =
        productDao.getAll().map { it.toDomain() }

    override suspend fun upsertProducts(products: List<Product>) =
        productDao.upsertAll(products.map { it.toEntity() })
}
