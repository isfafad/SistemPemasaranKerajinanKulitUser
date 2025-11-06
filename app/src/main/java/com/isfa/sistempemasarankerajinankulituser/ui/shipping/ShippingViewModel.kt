package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemProvinsi
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetShipping
import kotlinx.coroutines.launch

class ShippingViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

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

    companion object {
        private const val TAG = "ShippingViewModel"
    }
}