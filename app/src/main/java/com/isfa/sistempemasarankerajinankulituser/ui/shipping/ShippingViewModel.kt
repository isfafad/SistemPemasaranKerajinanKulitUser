package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetShipping
import retrofit2.HttpException
import com.google.gson.Gson
import com.isfa.sistempemasarankerajinankulituser.data.response.CreateOrderWithShippingResponse
import kotlinx.coroutines.launch

class ShippingViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _isOrderWithShippingLoading = MutableLiveData<Boolean>()
    val isOrderWithShippingLoading: LiveData<Boolean> = _isOrderWithShippingLoading

    private val _dataShipping = MutableLiveData<ResultsGetShipping?>()
    val dataShipping: LiveData<ResultsGetShipping?> = _dataShipping

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getShipping(token: String, id_keranjang: Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getShipping(token, id_keranjang)

                _dataShipping.value = response.results
                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    fun createOrderWithShipping(
        token: String,
        id_keranjang : Int,
        biaya_ongkir : Int,
        provinsi : String,
        kota : String,
        kurir : String,
        alamat_lengkap : String
    ){
        viewModelScope.launch {
            _isOrderWithShippingLoading.value = true
            try {
                val response = repository.createOrderWithShipping(
                    token, id_keranjang, biaya_ongkir, provinsi, kota, kurir, alamat_lengkap
                )

                _message.value = response.meta?.message ?: "Order berhasil dibuat"
                Log.d(TAG, "CekResponse Sukses: $response")

            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    val gson = Gson()
                    val errorResponse = gson.fromJson(errorBody, CreateOrderWithShippingResponse::class.java)
                    errorResponse.meta?.message ?: "Error: ${e.code()}"
                } catch (jsonException: Exception) {
                    "Error: ${e.code()} - ${e.message()}"
                }

                _error.value = errorMessage
                _message.value = errorMessage
                Log.e(TAG, "CekResponseError: $errorMessage")

            } catch (e: Exception) {
                val errorMsg = e.message.toString()
                _error.value = errorMsg
                _message.value = errorMsg
                Log.e(TAG, "CekResponseError: $errorMsg")

            } finally {
                _isOrderWithShippingLoading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "ShippingViewModel"
    }
}