package com.bpepper.shopapp

import android.app.Application
import com.bpepper.shopapp.core.data.di.dataModule
import com.bpepper.shopapp.core.datasource.local.di.localDatasourceModule
import com.bpepper.shopapp.core.datasource.remote.di.remoteDatasourceModule
import com.bpepper.shopapp.feature.cart.di.cartModule
import com.bpepper.shopapp.feature.products.di.productsModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ShopApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ShopApplication)
            modules(
                remoteDatasourceModule,
                localDatasourceModule,
                dataModule,
                productsModule,
                cartModule
            )
        }
    }
}
