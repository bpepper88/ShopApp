package com.bpepper.shopapp.core.datasource.remote.di

import com.bpepper.shopapp.core.data.datasource.RemoteProductDataSource
import com.bpepper.shopapp.core.datasource.remote.RetrofitProductDataSource
import com.bpepper.shopapp.core.datasource.remote.api.ProductApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val BASE_URL = "https://fakestoreapi.com/"

val remoteDatasourceModule = module {

    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<ProductApiService> {
        get<Retrofit>().create(ProductApiService::class.java)
    }

    single<RemoteProductDataSource> { RetrofitProductDataSource(get()) }
}
