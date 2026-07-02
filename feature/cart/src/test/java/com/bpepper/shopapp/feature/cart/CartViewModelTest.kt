package com.bpepper.shopapp.feature.cart

import app.cash.turbine.test
import com.bpepper.shopapp.core.domain.model.Cart
import com.bpepper.shopapp.core.domain.model.CartItem
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.domain.repository.CartRepository
import com.bpepper.shopapp.core.domain.usecase.ClearCartUseCase
import com.bpepper.shopapp.core.domain.usecase.ObserveCartUseCase
import com.bpepper.shopapp.core.domain.usecase.RemoveFromCartUseCase
import com.bpepper.shopapp.core.domain.usecase.UpdateCartQuantityUseCase
import com.bpepper.shopapp.feature.cart.presentation.CartViewModel
import com.bpepper.shopapp.feature.cart.presentation.model.CartAction
import com.bpepper.shopapp.feature.cart.presentation.model.CartEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeCartRepository(initial: Cart = Cart.EMPTY) : CartRepository {
    val cart = MutableStateFlow(initial)

    override fun observeCart(): Flow<Cart> = cart
    override fun observeItemCount(): Flow<Int> = cart.map { it.totalQuantity }

    override suspend fun addToCart(productId: Int) = increment(productId, +1)
    override suspend fun updateQuantity(productId: Int, quantity: Int) {
        cart.value = Cart(
            cart.value.items.mapNotNull {
                if (it.product.id != productId) it
                else if (quantity <= 0) null
                else it.copy(quantity = quantity)
            }
        )
    }

    override suspend fun removeFromCart(productId: Int) {
        cart.value = Cart(cart.value.items.filterNot { it.product.id == productId })
    }

    override suspend fun clearCart() {
        cart.value = Cart.EMPTY
    }

    private fun increment(productId: Int, delta: Int) {
        cart.value = Cart(cart.value.items.map {
            if (it.product.id == productId) it.copy(quantity = it.quantity + delta) else it
        })
    }
}

private fun product(id: Int, price: Double = 10.0) = Product(
    id = id, title = "Product $id", price = price, description = "d",
    category = "c", imageUrl = "u", rating = 4.0, ratingCount = 1
)

class CartViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun buildViewModel(repo: CartRepository) = CartViewModel(
        observeCart = ObserveCartUseCase(repo),
        updateQuantity = UpdateCartQuantityUseCase(repo),
        removeFromCart = RemoveFromCartUseCase(repo),
        clearCart = ClearCartUseCase(repo)
    )

    @Test
    fun `state reflects the cart totals`() = runTest {
        val repo = FakeCartRepository(Cart(listOf(CartItem(product(1, 10.0), quantity = 2))))
        val viewModel = buildViewModel(repo)

        viewModel.uiState.test {
            // The initial placeholder may be conflated away, so await the first loaded state.
            var state = awaitItem()
            while (state.isLoading) state = awaitItem()
            assertEquals(2, state.totalQuantity)
            assertEquals(20.0, state.totalPrice, 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `checkout clears the cart and emits an order-placed event`() = runTest {
        val repo = FakeCartRepository(Cart(listOf(CartItem(product(1, 10.0), quantity = 2))))
        val viewModel = buildViewModel(repo)

        // An active uiState subscriber makes the stateIn cache hold the loaded total.
        viewModel.uiState.test {
            var state = awaitItem()
            while (state.isLoading) state = awaitItem()
            assertEquals(20.0, state.totalPrice, 0.001)

            viewModel.events.test {
                viewModel.onAction(CartAction.Checkout)
                val event = awaitItem()
                assertTrue(event is CartEvent.OrderPlaced)
                assertEquals(20.0, (event as CartEvent.OrderPlaced).total, 0.001)
            }
            cancelAndIgnoreRemainingEvents()
        }
        assertTrue(repo.cart.value.isEmpty)
    }

    @Test
    fun `remove action removes the line from the cart`() = runTest {
        val repo = FakeCartRepository(
            Cart(listOf(CartItem(product(1), 1), CartItem(product(2), 1)))
        )
        val viewModel = buildViewModel(repo)

        viewModel.onAction(CartAction.Remove(productId = 1))

        assertEquals(listOf(2), repo.cart.value.items.map { it.product.id })
    }
}
