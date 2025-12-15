package com.isfa.sistempemasarankerajinankulituser.ui.register

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog.CatalogViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog.CatalogViewModel.Companion
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class RegisterViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun userRegister(username : String, email: String, password: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.register(username, email, password)

                _message.value = response.meta?.message!!
                Log.d(TAG, "CekResponseSukses: $response")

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
                Log.e(TAG, "CekResponseError: ${e.message.toString()}")

            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        private const val TAG = "RegisterViewModel"
    }
}