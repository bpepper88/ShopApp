package com.bpepper.shopapp.core.data.repository

import com.bpepper.shopapp.core.data.datasource.LocalProductDataSource
import com.bpepper.shopapp.core.data.datasource.RemoteProductDataSource
import com.bpepper.shopapp.core.domain.common.AppErrors
import com.bpepper.shopapp.core.domain.common.Result
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

/**
 * Offline-first product repository. The local cache is the source of truth: cached data is shown
 * immediately, then a network refresh updates the cache and re-emits.
 */
class ProductRepositoryImpl(
    private val remoteDataSource: RemoteProductDataSource,
    private val localDataSource: LocalProductDataSource
) : ProductRepository {

    override fun getProducts(): Flow<Result<List<Product>>> = flow {
        emit(Result.Loading)
        val cached = localDataSource.getCachedProducts()
        if (cached.isNotEmpty()) emit(Result.Success(cached))
        try {
            val remote = remoteDataSource.getProducts()
            localDataSource.upsertProducts(remote)
            emit(Result.Success(localDataSource.getCachedProducts()))
        } catch (e: Exception) {
            if (cached.isEmpty()) emit(Result.Error(AppErrors.Product.FetchFailed))
        }
    }

    override fun getProduct(id: Int): Flow<Result<Product>> = flow {
        emit(Result.Loading)
        val cached = localDataSource.observeProduct(id).first()
        if (cached != null) emit(Result.Success(cached))
        try {
            val remote = remoteDataSource.getProduct(id)
            localDataSource.upsertProducts(listOf(remote))
            emit(Result.Success(localDataSource.observeProduct(id).first()!!))
        } catch (e: Exception) {
            if (cached == null) emit(Result.Error(AppErrors.Product.NotFound))
        }
    }
}
