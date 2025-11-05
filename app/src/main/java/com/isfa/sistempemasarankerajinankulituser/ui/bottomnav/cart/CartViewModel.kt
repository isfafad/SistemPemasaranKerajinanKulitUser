package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ItemsItemCart
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetCart
import kotlinx.coroutines.launch

class CartViewModel (private val repository: DataRepository) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _dataCart = MutableLiveData<ResultsGetCart?>()
    val dataCart: LiveData<ResultsGetCart?> = _dataCart

    private val _dataItemCart = MutableLiveData<List<ItemsItemCart?>>()
    val dataItemCart: LiveData<List<ItemsItemCart?>> = _dataItemCart

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getCart(token: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getCart(token)

                _dataCart.value = response.results
                _dataItemCart.value = response.results?.items?: emptyList()
                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponse Sukses: $response")

            } catch (e: Exception) {
                _error.value = e.message.toString()
                _message.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "CartViewModel"
    }
}