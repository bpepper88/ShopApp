package com.bpepper.shopapp.core.datasource.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bpepper.shopapp.core.datasource.local.dao.CartDao
import com.bpepper.shopapp.core.datasource.local.dao.ProductDao
import com.bpepper.shopapp.core.datasource.local.entity.CartItemEntity
import com.bpepper.shopapp.core.datasource.local.entity.ProductEntity

@Database(
    entities = [ProductEntity::class, CartItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
}
