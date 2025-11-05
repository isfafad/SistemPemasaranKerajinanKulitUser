package com.isfa.sistempemasarankerajinankulituser.data.retrofit

import com.isfa.sistempemasarankerajinankulituser.data.response.AddCartItemResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.CatalogResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.DetailProductResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetCartResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.LoginResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @FormUrlEncoded
    @POST("user/login")
    suspend fun Login(
        @Field("email") email: String,
        @Field("password") password: String,
    ): LoginResponse

    @GET("user/getallproduct")
    suspend fun getAllProduct(
        @Header("Authorization") token: String
    ): CatalogResponse

    @GET("user/getdetailproduct/{id_product}")
    suspend fun getDetailProduct(
        @Header("Authorization") token: String,
        @Path("id_product") id_product: Int
    ): DetailProductResponse

    @FormUrlEncoded
    @POST("user/postaddcart/items")
    suspend fun addCartItem(
        @Header("Authorization") token: String,
        @Field("product_id") id_product: Int,
        @Field("quantity") quantity: Int
    ): AddCartItemResponse

    @GET("user/getcart/items")
    suspend fun getCart(
        @Header("Authorization") token: String
    ): GetCartResponse
}