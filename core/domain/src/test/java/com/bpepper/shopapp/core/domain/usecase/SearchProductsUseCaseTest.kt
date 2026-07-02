package com.bpepper.shopapp.core.domain.usecase

import com.bpepper.shopapp.core.domain.model.Product
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchProductsUseCaseTest {

    private val searchProducts = SearchProductsUseCase()

    private fun product(id: Int, title: String) = Product(
        id = id, title = title, price = 10.0, description = "d",
        category = "c", imageUrl = "u", rating = 4.0, ratingCount = 1
    )

    private val products = listOf(
        product(1, "Blue Backpack"),
        product(2, "Red Sneakers"),
        product(3, "Blue Jeans")
    )

    @Test
    fun `blank query returns the list unchanged`() {
        assertEquals(products, searchProducts(products, ""))
        assertEquals(products, searchProducts(products, "   "))
    }

    @Test
    fun `matches are case-insensitive and partial`() {
        val result = searchProducts(products, "blue")
        assertEquals(listOf(1, 3), result.map { it.id })
    }

    @Test
    fun `no match returns an empty list`() {
        assertEquals(emptyList<Product>(), searchProducts(products, "xyz"))
    }
}
