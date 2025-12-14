package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.profile

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetProfile
import kotlinx.coroutines.launch

class ProfileViewModel (private val repository: DataRepository) : ViewModel(){

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _dataProfile = MutableLiveData<ResultsGetProfile>()
    val dataProfile: LiveData<ResultsGetProfile> = _dataProfile

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun getProfile(token: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getProfile(token)

                _dataProfile.value = response.results!!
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

    fun changePassword(token: String, oldPassword: String, newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.changePassword(token, oldPassword, newPassword, confirmPassword)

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

    fun editProfile(token: String, username: String, fullname: String, email: String, phone: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.editProfile(token, username, fullname, email, phone)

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
        private const val TAG = "ProfileViewModel"
    }
}