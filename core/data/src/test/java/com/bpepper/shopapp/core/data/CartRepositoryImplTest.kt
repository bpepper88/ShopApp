package com.bpepper.shopapp.core.data

import app.cash.turbine.test
import com.bpepper.shopapp.core.data.datasource.CartDataSource
import com.bpepper.shopapp.core.data.repository.CartRepositoryImpl
import com.bpepper.shopapp.core.domain.model.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakeCartDataSource(
    initial: List<CartItem> = emptyList()
) : CartDataSource {
    private val items = MutableStateFlow(initial)

    override fun observeCartItems(): Flow<List<CartItem>> = items
    override fun observeItemCount(): Flow<Int> = items.map { list -> list.sumOf { it.quantity } }

    override suspend fun addOrIncrement(productId: Int) {
        items.value = items.value.map {
            if (it.product.id == productId) it.copy(quantity = it.quantity + 1) else it
        }
    }

    override suspend fun setQuantity(productId: Int, quantity: Int) {
        items.value = items.value.map {
            if (it.product.id == productId) it.copy(quantity = quantity) else it
        }
    }

    override suspend fun remove(productId: Int) {
        items.value = items.value.filterNot { it.product.id == productId }
    }

    override suspend fun clear() {
        items.value = emptyList()
    }
}

class CartRepositoryImplTest {

    @Test
    fun `cart totals are derived from the lines`() = runTest {
        val dataSource = FakeCartDataSource(
            listOf(
                CartItem(product(1, price = 10.0), quantity = 2),
                CartItem(product(2, price = 5.5), quantity = 1)
            )
        )
        val repository = CartRepositoryImpl(dataSource)

        repository.observeCart().test {
            val cart = awaitItem()
            assertEquals(3, cart.totalQuantity)
            assertEquals(25.5, cart.totalPrice, 0.001)
            assertEquals(false, cart.isEmpty)
        }
    }

    @Test
    fun `updateQuantity with zero removes the line`() = runTest {
        val dataSource = FakeCartDataSource(listOf(CartItem(product(1), quantity = 1)))
        val repository = CartRepositoryImpl(dataSource)

        repository.updateQuantity(productId = 1, quantity = 0)

        repository.observeCart().test {
            assertEquals(true, awaitItem().isEmpty)
        }
    }
}
