package com.isfa.sistempemasarankerajinankulituser.data.repository

import com.isfa.sistempemasarankerajinankulituser.data.response.AddCartItemResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.AddOrUpdateCartItemResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.CatalogResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.ChangePasswordResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.CreateOrderWithCodResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.CreateOrderWithShippingResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.DeleteCartItemResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.DetailProductResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.EditProfileResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetAllOrderResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetCartResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetCategoryFilterProductResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetChatResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetProfileResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetProofOfPaymentResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetReceiptShippingResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.GetShippingResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.LivechatResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.LoginResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.RegisterResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.SaveDeviceToken
import com.isfa.sistempemasarankerajinankulituser.data.response.SendChatResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.SendLivechatResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.UploadProofOfPaymentResponse
import com.isfa.sistempemasarankerajinankulituser.data.retrofit.ApiService
import okhttp3.MultipartBody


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

    suspend fun register(username: String, email: String, password: String) : RegisterResponse{
        return apiService.register(username, email, password)
    }

    suspend fun login(email : String, password : String ) : LoginResponse{
        return apiService.login(email, password)
    }

    suspend fun getAllProduct(token : String) : CatalogResponse {
        return apiService.getAllProduct(token)
    }

    suspend fun getCategoryFilterProduct(token: String, idCategory : Int) : GetCategoryFilterProductResponse{
        return apiService.getFilterCategoryProduct(token, idCategory)
    }

    suspend fun getDetailProduct(token : String, idProduct : Int) : DetailProductResponse{
        return apiService.getDetailProduct(token, idProduct)
    }

    suspend fun addCartItem(token: String, idProduct: Int, quantity : Int) : AddCartItemResponse {
        return apiService.addCartItem(token, idProduct, quantity)
    }

    suspend fun getCart(token: String) : GetCartResponse {
        return apiService.getCart(token)
    }

    suspend fun deleteCart(token: String, idProduct: Int) : DeleteCartItemResponse {
        return apiService.deleteCart(token, idProduct)
    }

    suspend fun getProfile(token: String) : GetProfileResponse {
        return apiService.getProfile(token)
    }

    suspend fun editProfile(token: String, username: String, fullname: String, email: String, noHp: String, ) : EditProfileResponse{
        return apiService.editProfile(token, username, fullname, email, noHp)
    }

    suspend fun updateCartItem(token: String, idProduct: Int, quantity : Int) : AddOrUpdateCartItemResponse {
        return apiService.updateCartItem(token, idProduct, quantity)
    }


    suspend fun createOrderWithCod(token: String, idKeranjang : Int) : CreateOrderWithCodResponse {
        return apiService.createOrderWithCod(token, idKeranjang)
    }

    suspend fun getAllOrder(token: String) : GetAllOrderResponse {
        return apiService.getAllOrder(token)
    }

    suspend fun getShipping(token: String, idKeranjang: Int) : GetShippingResponse {
        return apiService.getShipping(token, idKeranjang)
    }

    suspend fun createOrderWithShipping(token: String, idKeranjang: Int, biayaOngkir: Int, provinsi: String, kota: String, kurir: String, alamatLengkap: String) : CreateOrderWithShippingResponse {
        return apiService.createOrderWithShipping(token, idKeranjang, biayaOngkir, provinsi, kota, kurir, alamatLengkap)
    }

    suspend fun getProofOfPayment(token: String, idOrder: Int) : GetProofOfPaymentResponse {
        return apiService.getProofOfPayment(token, idOrder)
    }

    suspend fun getReceiptShipping(token: String, idOrder: Int) : GetReceiptShippingResponse {
        return apiService.getReceiptShipping(token, idOrder)
    }

    suspend fun uploadProofOfPayment(token : String, idOrder : Int, image : MultipartBody.Part) : UploadProofOfPaymentResponse {
        return apiService.uploadProofOfPayment(token, idOrder, image)
    }

    suspend fun changePassword(token: String, oldPassword: String, newPassword: String, confirmPassword: String) : ChangePasswordResponse {
        return apiService.changePassword(token, oldPassword, newPassword, confirmPassword)
    }

    suspend fun getChat(token: String, orderId: Int) : GetChatResponse {
        return apiService.getChatMessages(token, orderId)
    }

    suspend fun sendChatMessage(token: String, orderId: Int, message: String) : SendChatResponse {
        return apiService.sendChatMessage(token, orderId, message)
    }

    suspend fun getLivechat(token: String, roomId: Int): LivechatResponse {
        return apiService.getLivechatHistory(token, roomId)
    }

    suspend fun sendLivechatMessage(token: String, roomId: Int, message: String): SendLivechatResponse {
        return apiService.sendLivechatMessage(token, roomId, message)
    }

    suspend fun saveDeviceToken(token: String, deviceToken: String): SaveDeviceToken{
        return apiService.saveDeviceToken(token, deviceToken)
    }
}
