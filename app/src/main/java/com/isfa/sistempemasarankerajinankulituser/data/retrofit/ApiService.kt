package com.isfa.sistempemasarankerajinankulituser.data.retrofit

import com.isfa.sistempemasarankerajinankulituser.data.response.CatalogResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.LoginResponse
import okhttp3.MultipartBody
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @FormUrlEncoded
    @POST("user/login")
    suspend fun UserLogin(
        @Field("email") email: String,
        @Field("password") password: String,
    ): LoginResponse

    @GET("user/getallproduct")
    suspend fun GetAllProduct(
        @Header("Authorization") token: String
    ): CatalogResponse

}