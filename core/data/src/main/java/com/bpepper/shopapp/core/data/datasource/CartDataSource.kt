package com.bpepper.shopapp.core.data.datasource

import com.bpepper.shopapp.core.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction over the persistent basket. Joins stored quantities with the
 * cached product rows so callers receive fully-formed [CartItem]s.
 */
interface CartDataSource {

    /* Emits the basket lines, re-emitting whenever quantities change. */
    fun observeCartItems(): Flow<List<CartItem>>

    /* Emits the summed quantity across all lines (0 when empty). */
    fun observeItemCount(): Flow<Int>

    /* Adds one unit of [productId], incrementing an existing line if present. */
    suspend fun addOrIncrement(productId: Int)

    /* Overwrites the quantity for [productId]. */
    suspend fun setQuantity(productId: Int, quantity: Int)

    /* Deletes the item for [productId]. */
    suspend fun remove(productId: Int)

    /* Deletes all items. */
    suspend fun clear()
}
