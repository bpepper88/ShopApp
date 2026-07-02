package com.bpepper.shopapp.feature.products.presentation.list

import com.bpepper.shopapp.core.domain.model.Cart
import com.bpepper.shopapp.core.domain.model.Product
import com.bpepper.shopapp.core.domain.common.Result
import com.bpepper.shopapp.core.domain.repository.CartRepository
import com.bpepper.shopapp.core.domain.repository.ProductRepository
import com.bpepper.shopapp.core.domain.usecase.AddToCartUseCase
import com.bpepper.shopapp.core.domain.usecase.GetProductsUseCase
import com.bpepper.shopapp.core.domain.usecase.SearchProductsUseCase
import com.bpepper.shopapp.feature.products.MainDispatcherRule
import com.bpepper.shopapp.feature.products.presentation.list.model.ProductListAction
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private class FakeProductRepository(private val products: List<Product>) : ProductRepository {
    override fun getProducts(): Flow<Result<List<Product>>> =
        flowOf(Result.Loading, Result.Success(products))

    override fun getProduct(id: Int): Flow<Result<Product>> =
        flowOf(Result.Success(products.first { it.id == id }))
}

private class NoOpCartRepository : CartRepository {
    override fun observeCart(): Flow<Cart> = MutableStateFlow(Cart.EMPTY)
    override fun observeItemCount(): Flow<Int> = MutableStateFlow(0)
    override suspend fun addToCart(productId: Int) = Unit
    override suspend fun updateQuantity(productId: Int, quantity: Int) = Unit
    override suspend fun removeFromCart(productId: Int) = Unit
    override suspend fun clearCart() = Unit
}

private fun product(id: Int, title: String) = Product(
    id = id, title = title, price = 10.0, description = "d",
    category = "c", imageUrl = "u", rating = 4.0, ratingCount = 1
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProductListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val products = listOf(
        product(1, "Blue Backpack"),
        product(2, "Red Sneakers"),
        product(3, "Blue Jeans")
    )

    private fun buildViewModel() = ProductListViewModel(
        getProducts = GetProductsUseCase(FakeProductRepository(products)),
        addToCart = AddToCartUseCase(NoOpCartRepository()),
        searchProducts = SearchProductsUseCase()
    )

    @Test
    fun `initial products render without waiting out the debounce window`() =
        runTest(mainDispatcherRule.dispatcher) {
            val viewModel = buildViewModel()

            advanceUntilIdle()

            assertEquals(3, viewModel.uiState.value.products.size)
        }

    @Test
    fun `rapid search queries only filter once, using the last value, after the debounce window`() =
        runTest(mainDispatcherRule.dispatcher) {
            val viewModel = buildViewModel()
            advanceUntilIdle()

            viewModel.onAction(ProductListAction.SearchQueryChanged("b"))
            viewModel.onAction(ProductListAction.SearchQueryChanged("bl"))
            viewModel.onAction(ProductListAction.SearchQueryChanged("blue"))

            // The text field reflects every keystroke immediately...
            assertEquals("blue", viewModel.uiState.value.searchQuery)
            // ...but filtering hasn't run yet, so the full list is still showing.
            assertEquals(3, viewModel.uiState.value.products.size)

            advanceTimeBy(301)
            runCurrent()

            // Only one filter pass happened, using the final query.
            assertEquals(listOf(1, 3), viewModel.uiState.value.products.map { it.id })
        }

    @Test
    fun `clearing the search query resolves instantly back to the full list`() =
        runTest(mainDispatcherRule.dispatcher) {
            val viewModel = buildViewModel()
            advanceUntilIdle()

            viewModel.onAction(ProductListAction.SearchQueryChanged("blue"))
            advanceTimeBy(301)
            runCurrent()
            assertEquals(2, viewModel.uiState.value.products.size)

            viewModel.onAction(ProductListAction.SearchQueryChanged(""))
            advanceUntilIdle()

            assertEquals(3, viewModel.uiState.value.products.size)
        }
}
