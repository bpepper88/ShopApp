package com.bpepper.shopapp.core.data

import app.cash.turbine.test
import com.bpepper.shopapp.core.data.repository.ProductRepositoryImpl
import com.bpepper.shopapp.core.domain.common.AppErrors
import com.bpepper.shopapp.core.domain.common.Result
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ProductRepositoryImplTest {

    @Test
    fun `empty cache then remote success emits loading then refreshed list`() = runTest {
        val remote = FakeRemoteProductDataSource(products = listOf(product(1), product(2)))
        val local = FakeLocalProductDataSource()
        val repository = ProductRepositoryImpl(remote, local)

        repository.getProducts().test {
            assertEquals(Result.Loading, awaitItem())
            val success = awaitItem() as Result.Success
            assertEquals(listOf(1, 2), success.data.map { it.id })
            awaitComplete()
        }
        // Network result was written to the cache.
        assertEquals(listOf(1, 2), local.getCachedProducts().map { it.id })
    }

    @Test
    fun `cached data is emitted before the network refresh`() = runTest {
        val remote = FakeRemoteProductDataSource(products = listOf(product(1), product(2)))
        val local = FakeLocalProductDataSource(initial = listOf(product(1)))
        val repository = ProductRepositoryImpl(remote, local)

        repository.getProducts().test {
            assertEquals(Result.Loading, awaitItem())
            val cached = awaitItem() as Result.Success
            assertEquals(listOf(1), cached.data.map { it.id })
            val refreshed = awaitItem() as Result.Success
            assertEquals(listOf(1, 2), refreshed.data.map { it.id })
            awaitComplete()
        }
    }

    @Test
    fun `network failure with empty cache surfaces an error`() = runTest {
        val remote = FakeRemoteProductDataSource(error = IOException("offline"))
        val local = FakeLocalProductDataSource()
        val repository = ProductRepositoryImpl(remote, local)

        repository.getProducts().test {
            assertEquals(Result.Loading, awaitItem())
            assertEquals(Result.Error(AppErrors.Product.FetchFailed), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `network failure with cached data keeps showing the cache`() = runTest {
        val remote = FakeRemoteProductDataSource(error = IOException("offline"))
        val local = FakeLocalProductDataSource(initial = listOf(product(1)))
        val repository = ProductRepositoryImpl(remote, local)

        repository.getProducts().test {
            assertEquals(Result.Loading, awaitItem())
            val cached = awaitItem() as Result.Success
            assertEquals(listOf(1), cached.data.map { it.id })
            awaitComplete() // no error is emitted because we have cached data
        }
    }
}
