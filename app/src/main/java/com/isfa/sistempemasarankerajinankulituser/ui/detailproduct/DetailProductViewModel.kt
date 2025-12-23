package com.isfa.sistempemasarankerajinankulituser.ui.detailproduct

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsDetailProduct
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class DetailProductViewModel (private val repository: DataRepository) : ViewModel(){

    private val _isDetailLoading = MutableLiveData<Boolean>()
    val isDetailLoading: LiveData<Boolean> = _isDetailLoading

    private val _isAddToCartLoading = MutableLiveData<Boolean>()
    val isAddToCartLoading: LiveData<Boolean> = _isAddToCartLoading

    private val _dataProductDetail = MutableLiveData<ResultsDetailProduct?>()
    val dataProductDetail: LiveData<ResultsDetailProduct?> = _dataProductDetail

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getDetailProduct(token: String, id_product: Int) {
        viewModelScope.launch {
            _isDetailLoading.value = true
            try {
                val response = repository.getDetailProduct(token, id_product)

                _dataProductDetail.value = response.results
//                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponse Sukses: $response")

            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "").getJSONObject("meta").getString("message")
                } catch (ex: Exception) {
                    "Terjadi kesalahan"
                }
                _error.value = errorMessage
                _message.value = errorMessage
                Log.e(TAG, "CekResponseError: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponse Error: ${e.message.toString()}")

            } finally {
                _isDetailLoading.value = false
            }
        }
    }

    fun addCartItem(token: String, id_product: Int, quantity: Int) {
        viewModelScope.launch {
            _isAddToCartLoading.value = true
            try {
                val response = repository.addCartItem(token, id_product, quantity)

                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponse Post Sukses: $response")

            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "").getJSONObject("meta").getString("message")
                } catch (ex: Exception) {
                    "Terjadi kesalahan"
                }
                _error.value = errorMessage
                _message.value = errorMessage
                Log.e(TAG, "CekResponseError: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponse Post Error: ${e.message.toString()}")

            } finally {
                _isAddToCartLoading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "DetailProductViewModel"
    }
}