package com.bpepper.shopapp.core.datasource.local.di

import androidx.room.Room
import com.bpepper.shopapp.core.data.datasource.CartDataSource
import com.bpepper.shopapp.core.data.datasource.LocalProductDataSource
import com.bpepper.shopapp.core.datasource.local.AppDatabase
import com.bpepper.shopapp.core.datasource.local.RoomCartDataSource
import com.bpepper.shopapp.core.datasource.local.RoomProductDataSource
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val localDatasourceModule = module {
    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "shop_database")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    single { get<AppDatabase>().productDao() }
    single { get<AppDatabase>().cartDao() }
    single<LocalProductDataSource> { RoomProductDataSource(get()) }
    single<CartDataSource> { RoomCartDataSource(get()) }
}
