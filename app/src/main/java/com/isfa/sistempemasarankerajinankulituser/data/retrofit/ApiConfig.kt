package com.isfa.sistempemasarankerajinankulitadmin.data.retrofit

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.isfa.sistempemasarankerajinankulituser.BuildConfig
import com.isfa.sistempemasarankerajinankulituser.data.retrofit.ApiService
import okhttp3.Interceptor

class ApiConfig {
    companion object{
        val BASE_URL = BuildConfig.BASE_URL
        private const val RAJA_ONGKIR_BASE_URL = "https://rajaongkir.komerce.id/"

        private val loggingInterceptor = HttpLoggingInterceptor()
            .setLevel(HttpLoggingInterceptor.Level.BODY)

        private val urlLoggingInterceptor = Interceptor { chain ->
            val request = chain.request()
            Log.d("API_URL", "Full URL: ${request.url}")
            Log.d("API_HEADERS", "Headers: ${request.headers}")
            chain.proceed(request)
        }

        private val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(urlLoggingInterceptor)
            .build()

        fun getApiService(): ApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build()
            return retrofit.create(ApiService::class.java)
        }

        fun getRajaOngkirApiService(): ApiService {
            val retrofit = Retrofit.Builder()
                .baseUrl(RAJA_ONGKIR_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build()
            return retrofit.create(ApiService::class.java)
        }
    }
}