package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetShipping
import retrofit2.HttpException
import kotlinx.coroutines.launch
import org.json.JSONObject

class ShippingViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _dataShipping = MutableLiveData<ResultsGetShipping?>()
    val dataShipping: LiveData<ResultsGetShipping?> = _dataShipping

    private val _messageGetShipping = MutableLiveData<String>()
    val messageGetShipping: LiveData<String> = _messageGetShipping

    private val _orderGetShipping = MutableLiveData<Boolean>()
    val orderGetShipping: LiveData<Boolean> = _orderGetShipping

    private val _isOrderWithShippingLoading = MutableLiveData<Boolean>()
    val isOrderWithShippingLoading: LiveData<Boolean> = _isOrderWithShippingLoading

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
//                _messageGetShipping.value = response.meta?.message ?: "Berhasil mendapatkan data ongkir"
                _orderGetShipping.value = response.meta?.success ?: false

                Log.d(TAG, "CekResponseSukses: $response")

            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "").getJSONObject("meta").getString("message")
                } catch (ex: Exception) {
                    "Terjadi kesalahan"
                }

                _error.value = errorMessage
                _messageGetShipping.value = errorMessage
                _orderGetShipping.value = false

                Log.e(TAG, "CekResponseError: $errorMessage")
            } catch (e: Exception) {
                val errorMsg = e.message.toString()
                _error.value = errorMsg
                _messageGetShipping.value = errorMsg
                _orderGetShipping.value = false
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

                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponse Sukses: $response")

            }  catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "").getJSONObject("meta").getString("message")
                } catch (ex: Exception) {
                    "Terjadi kesalahan"
                }
                _error.value = errorMessage
                _message.value = errorMessage
                Log.e(TAG, "CekResponse Post Error: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponse Post Error: ${e.message.toString()}")

            } finally {
                _isOrderWithShippingLoading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "ShippingViewModel"
    }
}