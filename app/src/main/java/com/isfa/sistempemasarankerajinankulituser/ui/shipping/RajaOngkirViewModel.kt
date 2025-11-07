package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.RajaOngkirRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItem
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemCity
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemDistrict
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

    private val _dataRajaOngkirDistrict = MutableLiveData<List<DataItemDistrict?>>()
    val dataRajaOngkirDistrict: LiveData<List<DataItemDistrict?>> = _dataRajaOngkirDistrict

    private val _messageDistrict = MutableLiveData<String>()
    val messageDistrict: LiveData<String> = _messageDistrict

    private val _resultShippingCost = MutableLiveData<DataItem?>()
    val resultShippingCost: LiveData<DataItem?> = _resultShippingCost

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getProvinces(apiKey : String){
        viewModelScope.launch {
            try {
                val responseProvince = repository.getProvinces(apiKey)

                _dataRajaOngkirProvinces.value = responseProvince.data?: emptyList()
                Log.d(TAG, "CekResponse Sukses: $responseProvince")
            } catch (e : Exception){
                _messageProvinces.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            }
        }
    }

    fun getCity(apiKey : String, idProvince : Int){
        viewModelScope.launch {
            try {
                val responseProvince = repository.getCity(apiKey, idProvince)

                _dataRajaOngkirCity.value = responseProvince.data?: emptyList()
                Log.d(TAG, "CekResponse Sukses: $responseProvince")
            } catch (e : Exception){
                _messageCity.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            }
        }
    }

    fun getDistrict(apiKey: String, idCity: Int){
        viewModelScope.launch {
            try {
                val responseProvince = repository.getDistrict(apiKey, idCity)

                _dataRajaOngkirDistrict.value = responseProvince.data?: emptyList()
                Log.d(TAG, "CekResponse Sukses: $responseProvince")
            } catch (e : Exception){
                _messageDistrict.value = e.message.toString()
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            }
        }
    }

    fun calculateCheapestCost(
        apiKey: String,
        originDistrictId: Int,
        destinationDistrictId: Int,
        weightInGrams: Int,
        courier: String
    ){
        viewModelScope.launch {
            try {
                val response = repository.calculateCost(
                    apiKey,
                    originDistrictId,
                    destinationDistrictId,
                    weightInGrams,
                    courier
                )
                if (response.meta?.status == "success") {
                    val dataList = response.data?.filterNotNull() ?: emptyList()
                    if (dataList.isNotEmpty()) {
                        val cheapestCost = dataList.minByOrNull { it.cost ?: Int.MAX_VALUE }
                        _resultShippingCost.value = cheapestCost
                        Log.d(TAG, "CekResponse Sukses: $response")
                    } else {
                        _error.value = "Tidak ada layanan pengiriman tersedia"
                    }
                } else {
                    _error.value = response.meta?.message ?: "Gagal menghitung ongkir"
                }
            } catch (e : Exception){
                _error.value = "Error: ${e.message}"
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")
            }
        }
    }

    companion object {
        private const val TAG = "RajaOngkirViewModel"
    }
}