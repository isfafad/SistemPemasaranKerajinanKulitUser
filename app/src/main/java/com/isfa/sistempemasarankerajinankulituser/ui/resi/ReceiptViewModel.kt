package com.isfa.sistempemasarankerajinankulituser.ui.resi

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetReceiptShipping
import kotlinx.coroutines.launch

class ReceiptViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _data = MutableLiveData<ResultsGetReceiptShipping?>()
    val data: LiveData<ResultsGetReceiptShipping?> = _data

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getReceiptShipping(token: String, idOrder : Int) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getReceiptShipping(token, idOrder)

                _data.value = response.results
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
        private const val TAG = "ProofUploadViewModel"
    }
}