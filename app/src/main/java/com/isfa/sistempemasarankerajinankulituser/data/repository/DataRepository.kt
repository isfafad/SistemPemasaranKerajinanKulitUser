package com.isfa.sistempemasarankerajinankulituser.data.repository

import com.isfa.sistempemasarankerajinankulituser.data.response.AddCartItemResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.CatalogResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.CreateOrderWithCodResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.CreateOrderWithShippingResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.DetailProductResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetAllOrderResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetCartResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetShippingResponse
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

    suspend fun login(email : String, password : String ) : LoginResponse{
        return apiService.login(email, password)
    }

    suspend fun getAllProduct(token : String) : CatalogResponse {
        return apiService.getAllProduct(token)
    }

    suspend fun getDetailProduct(token : String, id_product : Int) : DetailProductResponse{
        return apiService.getDetailProduct(token, id_product)
    }

    suspend fun addCartItem(token: String, id_product: Int, quantity : Int) : AddCartItemResponse {
        return apiService.addCartItem(token, id_product, quantity)
    }

    suspend fun getCart(token: String) : GetCartResponse {
        return apiService.getCart(token)
    }

    suspend fun createOrderWithCod(token: String, id_keranjang : Int) : CreateOrderWithCodResponse {
        return apiService.createOrderWithCod(token, id_keranjang)
    }

    suspend fun getAllOrder(token: String) : GetAllOrderResponse {
        return apiService.getAllOrder(token)
    }

    suspend fun getShipping(token: String, id_keranjang: Int) : GetShippingResponse {
        return apiService.getShipping(token, id_keranjang)
    }

    suspend fun createOrderWithShipping(token: String, idKeranjang: Int, biayaOngkir: Int, provinsi: String, kota: String, kurir: String, alamatLengkap: String) : CreateOrderWithShippingResponse {
        return apiService.createOrderWithShipping(token, idKeranjang, biayaOngkir, provinsi, kota, kurir, alamatLengkap)
    }

}
