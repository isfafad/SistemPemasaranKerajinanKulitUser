package com.isfa.sistempemasarankerajinankulituser.data.repository

import com.isfa.sistempemasarankerajinankulituser.data.response.CatalogResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.LoginResponse
import com.isfa.sistempemasarankerajinankulituser.data.retrofit.ApiService


class DataRepository private constructor(private val apiService: ApiService) {
    companion object {
        @Volatile
        private var INSTANCE: DataRepository? = null
        fun getInstance(
            apiService: ApiService,
        ): DataRepository = INSTANCE ?: synchronized(this) {
            DataRepository(apiService).also { INSTANCE = it }
        }
    }

    suspend fun userLogin(email : String, password : String ) : LoginResponse{
        return apiService.UserLogin(email, password)
    }

    suspend fun getAllProduct(token : String) : CatalogResponse {
        return apiService.GetAllProduct(token)
    }

}
