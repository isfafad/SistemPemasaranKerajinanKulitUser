package com.isfa.sistempemasarankerajinankulituser.data.repository

import com.isfa.sistempemasarankerajinankulituser.data.response.RajaOngkirCityResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.RajaOngkirProvinceResponse
import com.isfa.sistempemasarankerajinankulituser.data.retrofit.ApiService

class RajaOngkirRepository private constructor(private val apiService: ApiService) {
    companion object {
        @Volatile
        private var INSTANCE: RajaOngkirRepository? = null
        fun getInstance(
            apiService: ApiService,
        ): RajaOngkirRepository = INSTANCE ?: synchronized(this) {
            RajaOngkirRepository(apiService).also { INSTANCE = it }
        }
    }

    suspend fun getProvinces(apiKey : String) : RajaOngkirProvinceResponse {
        return apiService.getProvinces(apiKey)
    }

    suspend fun getCity(apiKey : String, idProvince : Int) : RajaOngkirCityResponse {
        return apiService.getCity(apiKey, idProvince)
    }
}