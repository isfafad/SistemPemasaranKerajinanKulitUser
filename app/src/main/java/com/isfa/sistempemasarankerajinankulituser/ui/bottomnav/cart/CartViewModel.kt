package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ItemsItemCart
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetCart
import com.isfa.sistempemasarankerajinankulituser.ui.detailproduct.DetailProductViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.detailproduct.DetailProductViewModel.Companion
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class CartViewModel (private val repository: DataRepository) : ViewModel() {

    private val _isCartLoading = MutableLiveData<Boolean>()
    val isCartLoading: LiveData<Boolean> = _isCartLoading

    private val _isOrderWithCodLoading = MutableLiveData<Boolean>()
    val isOrderWithCodLoading: LiveData<Boolean> = _isOrderWithCodLoading

    private val _dataCart = MutableLiveData<ResultsGetCart?>()
    val dataCart: LiveData<ResultsGetCart?> = _dataCart

    private val _dataItemCart = MutableLiveData<List<ItemsItemCart?>>()
    val dataItemCart: LiveData<List<ItemsItemCart?>> = _dataItemCart

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _messageCreateOrder = MutableLiveData<String>()
    val messageCreateOrder: LiveData<String> = _messageCreateOrder

    private val _orderSuccess = MutableLiveData<Boolean>()
    val orderSuccess: LiveData<Boolean> = _orderSuccess

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getCart(token: String) {
        viewModelScope.launch {
            _isCartLoading.value = true
            try {
                val response = repository.getCart(token)

                _dataCart.value = response.results
                _dataItemCart.value = response.results?.items?: emptyList()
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
                Log.e(TAG, "CekResponse Error: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _isCartLoading.value = false
            }
        }
    }

    fun deleteCartItem(token: String, idProduct: Int) {
        viewModelScope.launch {
            _isCartLoading.value = true
            try {
                val response = repository.deleteCart(token, idProduct)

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
                Log.e(TAG, "CekResponse Post Error: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponse Post Error: ${e.message.toString()}")

            } finally {
                _isCartLoading.value = false
            }
        }
    }

    fun updateCartItem(token: String, id_product: Int, quantity: Int) {
        viewModelScope.launch {
            _isCartLoading.value = true
            try {
                val response = repository.updateCartItem(token, id_product, quantity)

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
                Log.e(TAG, "CekResponse Post Error: $errorMessage")
            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponse Post Error: ${e.message.toString()}")

            } finally {
                _isCartLoading.value = false
            }
        }
    }

    fun createOrderWithCod(token: String, id_keranjang : Int) {
        viewModelScope.launch {
            _isOrderWithCodLoading.value = true
            try {
                val response = repository.createOrderWithCod(token, id_keranjang)

                _orderSuccess.value = response.meta?.success ?: false
                _messageCreateOrder.value = response.meta?.message ?: "Berhasil"
                Log.d(TAG, "CekResponse Sukses: $response")

            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorBody ?: "").getJSONObject("meta").getString("message")
                } catch (ex: Exception) {
                    "Terjadi kesalahan"
                }
                _orderSuccess.value = false
                _error.value = errorMessage
                _messageCreateOrder.value = errorMessage
                Log.e(TAG, "CekResponseError: $errorMessage")
            } catch (e: Exception) {
                _orderSuccess.value = false
                _error.value = e.message.toString()
                _messageCreateOrder.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _isOrderWithCodLoading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "CartViewModel"
    }
}