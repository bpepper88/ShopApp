package com.bpepper.shopapp.core.datasource.local

import com.bpepper.shopapp.core.data.datasource.CartDataSource
import com.bpepper.shopapp.core.datasource.local.dao.CartDao
import com.bpepper.shopapp.core.datasource.local.entity.CartItemEntity
import com.bpepper.shopapp.core.datasource.local.mapper.toDomain
import com.bpepper.shopapp.core.domain.model.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCartDataSource(
    private val cartDao: CartDao
) : CartDataSource {

    override fun observeCartItems(): Flow<List<CartItem>> =
        cartDao.observeItems().map { rows -> rows.map { it.toDomain() } }

    override fun observeItemCount(): Flow<Int> = cartDao.observeItemCount()

    override suspend fun addOrIncrement(productId: Int) {
        val current = cartDao.getQuantity(productId)
        if (current == null) {
            cartDao.upsert(CartItemEntity(productId, quantity = 1, addedAt = System.currentTimeMillis()))
        } else {
            cartDao.updateQuantity(productId, current + 1)
        }
    }

    override suspend fun setQuantity(productId: Int, quantity: Int) {
        val current = cartDao.getQuantity(productId)
        if (current == null) {
            cartDao.upsert(CartItemEntity(productId, quantity, addedAt = System.currentTimeMillis()))
        } else {
            cartDao.updateQuantity(productId, quantity)
        }
    }

    override suspend fun remove(productId: Int) = cartDao.delete(productId)

    override suspend fun clear() = cartDao.deleteAll()
}
