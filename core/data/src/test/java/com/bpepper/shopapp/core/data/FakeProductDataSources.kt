package com.bpepper.shopapp.core.data

import com.bpepper.shopapp.core.data.datasource.LocalProductDataSource
import com.bpepper.shopapp.core.data.datasource.RemoteProductDataSource
import com.bpepper.shopapp.core.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory remote source. Either returns [products] or throws [error] to simulate a failure. */
class FakeRemoteProductDataSource(
    var products: List<Product> = emptyList(),
    var error: Exception? = null
) : RemoteProductDataSource {

    override suspend fun getProducts(): List<Product> = error?.let { throw it } ?: products

    override suspend fun getProduct(id: Int): Product =
        error?.let { throw it } ?: products.first { it.id == id }
}

/** In-memory Room stand-in backed by a StateFlow so observers see upserts immediately. */
class FakeLocalProductDataSource(
    initial: List<Product> = emptyList()
) : LocalProductDataSource {

    private val state = MutableStateFlow(initial)

    override fun observeProducts(): Flow<List<Product>> = state

    override fun observeProduct(id: Int): Flow<Product?> =
        state.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getCachedProducts(): List<Product> = state.value

    override suspend fun upsertProducts(products: List<Product>) {
        val merged = state.value.associateBy { it.id }.toMutableMap()
        products.forEach { merged[it.id] = it }
        state.value = merged.values.sortedBy { it.id }
    }
}

fun product(id: Int, price: Double = 10.0, title: String = "Product $id") = Product(
    id = id,
    title = title,
    price = price,
    description = "desc $id",
    category = "cat",
    imageUrl = "http://img/$id",
    rating = 4.0,
    ratingCount = 10
)
