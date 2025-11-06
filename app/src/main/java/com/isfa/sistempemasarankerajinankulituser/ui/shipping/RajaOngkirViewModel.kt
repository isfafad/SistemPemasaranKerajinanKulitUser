package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.RajaOngkirRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemCity
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemProvinsi
import kotlinx.coroutines.launch

class RajaOngkirViewModel (private val repository: RajaOngkirRepository) : ViewModel() {

    private val _dataRajaOngkirProvinces = MutableLiveData<List<DataItemProvinsi?>>()
    val dataRajaOngkirProvinsi: LiveData<List<DataItemProvinsi?>> = _dataRajaOngkirProvinces

    private val _messageProvinces = MutableLiveData<String>()
    val messageProvinces: LiveData<String> = _messageProvinces

    private val _dataRajaOngkirCity = MutableLiveData<List<DataItemCity?>>()
    val dataRajaOngkirCity: LiveData<List<DataItemCity?>> = _dataRajaOngkirCity

    private val _messageCity = MutableLiveData<String>()
    val messageCity: LiveData<String> = _messageCity

    fun getProvinces(apiKey : String){
        viewModelScope.launch {
            try {
                val responseProvince = repository.getProvinces(apiKey)

                _dataRajaOngkirProvinces.value = responseProvince.data?: emptyList()
                _messageProvinces.value = responseProvince.meta?.message!!
                Log.d(TAG, "CekResponse Sukses: $responseProvince")
            } catch (e : Exception){
                _messageProvinces.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            }
        }
    }

    fun getCity(apiKey : String, idCity : Int){
        viewModelScope.launch {
            try {
                val responseProvince = repository.getCity(apiKey, idCity)

                _dataRajaOngkirCity.value = responseProvince.data?: emptyList()
                _messageCity.value = responseProvince.meta?.message!!
                Log.d(TAG, "CekResponse Sukses: $responseProvince")
            } catch (e : Exception){
                _messageCity.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            }
        }
    }

    companion object {
        private const val TAG = "RajaOngkirViewModel"
    }
}