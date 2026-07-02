package com.bpepper.shopapp.core.datasource.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.bpepper.shopapp.core.datasource.local.entity.CartItemEntity
import com.bpepper.shopapp.core.datasource.local.entity.CartItemWithProduct
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query(
        "SELECT p.*, c.quantity AS quantity FROM cart_items c " +
            "INNER JOIN products p ON p.id = c.productId " +
            "ORDER BY c.addedAt ASC"
    )
    fun observeItems(): Flow<List<CartItemWithProduct>>

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items")
    fun observeItemCount(): Flow<Int>

    @Query("SELECT quantity FROM cart_items WHERE productId = :productId")
    suspend fun getQuantity(productId: Int): Int?

    @Upsert
    suspend fun upsert(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE productId = :productId")
    suspend fun updateQuantity(productId: Int, quantity: Int)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun delete(productId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun deleteAll()
}
