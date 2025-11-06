package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsItemAllOrder
import kotlinx.coroutines.launch

class OrderStatusViewModel (private val repository: DataRepository): ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _data = MutableLiveData<List<ResultsItemAllOrder?>>()
    val data: LiveData<List<ResultsItemAllOrder?>> = _data

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getAllOrder(token : String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getAllOrder(token)

                _data.value = response.results?: emptyList()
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
        private const val TAG = "OrderStatusViewModel"
    }
}