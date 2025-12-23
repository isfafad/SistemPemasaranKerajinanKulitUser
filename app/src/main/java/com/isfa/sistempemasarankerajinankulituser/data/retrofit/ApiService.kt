package com.isfa.sistempemasarankerajinankulituser.data.retrofit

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
import com.isfa.sistempemasarankerajinankulituser.data.response.RajaOngkirCalculatCostResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.RajaOngkirCityResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.RajaOngkirDistrictResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.RajaOngkirProvinceResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.RegisterResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.SaveDeviceToken
import com.isfa.sistempemasarankerajinankulituser.data.response.SendChatResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.SendLivechatResponse
import com.isfa.sistempemasarankerajinankulituser.data.response.UploadProofOfPaymentResponse
import okhttp3.MultipartBody
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {

    @FormUrlEncoded
    @POST("user/register")
    suspend fun register(
        @Field("username") username: String,
        @Field("email") email: String,
        @Field("password") password: String,
    ): RegisterResponse

    @FormUrlEncoded
    @POST("user/login")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String,
    ): LoginResponse

    @GET("user/getallproduct")
    suspend fun getAllProduct(
        @Header("Authorization") token: String
    ): CatalogResponse

    @GET("user/getallproduct/filter/{id_category}")
    suspend fun getFilterCategoryProduct(
        @Header("Authorization") token: String,
        @Path("id_category") id_category: Int
    ): GetCategoryFilterProductResponse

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

    @DELETE("user/deletecart/items/{product_id}")
    suspend fun deleteCart(
        @Header("Authorization") token: String,
        @Path("product_id") product_id: Int
    ): DeleteCartItemResponse

    @GET("user/getprofile")
    suspend fun getProfile(
        @Header("Authorization") token: String
    ): GetProfileResponse

    @FormUrlEncoded
    @POST("user/getprofile/edit")
    suspend fun editProfile(
        @Header("Authorization") token: String,
        @Field("username") username: String,
        @Field("fullname") fullname: String,
        @Field("email") email: String,
        @Field("no_hp") noHp: String,
    ): EditProfileResponse

    @FormUrlEncoded
    @POST("user/postaddcart/items")
    suspend fun updateCartItem(
        @Header("Authorization") token: String,
        @Field("product_id") id_product: Int,
        @Field("quantity") quantity: Int
    ): AddOrUpdateCartItemResponse

    @POST("user/postcod/order/{id_keranjang}")
    suspend fun createOrderWithCod(
        @Header("Authorization") token: String,
        @Path("id_keranjang") id_keranjang: Int
    ): CreateOrderWithCodResponse

    @GET("user/getallorder")
    suspend fun getAllOrder(
        @Header("Authorization") token: String
    ): GetAllOrderResponse

    @GET("user/getshipping/order/{id_keranjang}")
    suspend fun getShipping(
        @Header("Authorization") token: String,
        @Path("id_keranjang") id_keranjang: Int
    ): GetShippingResponse

    @GET("api/v1/destination/province")
    suspend fun getProvinces(
        @Header("Key") apiKey: String
    ): RajaOngkirProvinceResponse

    @GET("api/v1/destination/city/{province_id}")
    suspend fun getCity(
        @Header("Key") apiKey: String,
        @Path("province_id") idProvince: Int
    ): RajaOngkirCityResponse

    @GET("api/v1/destination/district/{city_id}")
    suspend fun getDistrict(
        @Header("Key") apiKey: String,
        @Path("city_id") idCity: Int
    ) : RajaOngkirDistrictResponse

    @FormUrlEncoded
    @POST("api/v1/calculate/district/domestic-cost")
    suspend fun calculateCost(
        @Header("key") apiKey: String,
        @Field("origin") originDistrictId: Int,
        @Field("destination") destinationDistrictId: Int,
        @Field("weight") weight: Int,
        @Field("courier") courier: String,
        @Field("price") priceSort: String = "lowest"
    ): RajaOngkirCalculatCostResponse

    @FormUrlEncoded
    @POST("user/postshipping/order/{id_keranjang}")
    suspend fun createOrderWithShipping(
        @Header("Authorization") token: String,
        @Path("id_keranjang") idKeranjang: Int,
        @Field("biaya_ongkir") biayaOngkir: Int,
        @Field("provinsi") provinsi: String,
        @Field("kota") kota: String,
        @Field("kurir") kurir: String,
        @Field("alamat_lengkap") alamatLengkap: String
    ):CreateOrderWithShippingResponse

    @GET("user/getallorder/order/proofoftransfer/{id_order}")
    suspend fun getProofOfPayment(
        @Header("Authorization") token: String,
        @Path("id_order") idOrder: Int
    ): GetProofOfPaymentResponse

    @GET("user/getallorder/order/receiptshipping/{id_order}")
    suspend fun getReceiptShipping(
        @Header("Authorization") token: String,
        @Path("id_order") idOrder: Int
    ): GetReceiptShippingResponse

    @Multipart
    @POST("user/post/order/proofoftransfer/{id_order}")
    suspend fun uploadProofOfPayment(
        @Header("Authorization") token: String,
        @Path("id_order") idOrder: Int,
        @Part image: MultipartBody.Part
    ): UploadProofOfPaymentResponse

    @FormUrlEncoded
    @POST("user/getprofile/changepassword")
    suspend fun changePassword(
        @Header("Authorization") token: String,
        @Field("old_password") email: String,
        @Field("new_password") password: String,
        @Field("confirm_password") confirmPassword: String
    ): ChangePasswordResponse

    @GET("user/chat/history/{id_order}")
    suspend fun getChatMessages(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int
    ): GetChatResponse

    @FormUrlEncoded
    @POST("user/send/message/{id_order}")
    suspend fun sendChatMessage(
        @Header("Authorization") token: String,
        @Path("id_order") orderId: Int,
        @Field("message") message : String,
    ): SendChatResponse

    @GET("user/livechat/history/{room_id}")
    suspend fun getLivechatHistory(
        @Header("Authorization") token: String,
        @Path("room_id") roomId: Int
    ): LivechatResponse

    @FormUrlEncoded
    @POST("user/send/messagelivechat/{room_id}")
    suspend fun sendLivechatMessage(
        @Header("Authorization") token: String,
        @Path("room_id") roomId: Int,
        @Field("message") message : String,
    ): SendLivechatResponse

    @FormUrlEncoded
    @POST("user/device-token")
    suspend fun saveDeviceToken(
        @Header("Authorization") token: String,
        @Field("device_token") deviceToken: String
    ): SaveDeviceToken
}