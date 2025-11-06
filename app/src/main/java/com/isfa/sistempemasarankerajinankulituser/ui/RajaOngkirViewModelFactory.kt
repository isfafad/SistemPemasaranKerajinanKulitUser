package com.isfa.sistempemasarankerajinankulituser.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulituser.data.repository.RajaOngkirRepository
import com.isfa.sistempemasarankerajinankulituser.ui.shipping.RajaOngkirViewModel

class RajaOngkirViewModelFactory (private val repository: RajaOngkirRepository) :
    ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            when {
                modelClass.isAssignableFrom(RajaOngkirViewModel::class.java) -> {
                    RajaOngkirViewModel(repository) as T
                }
                else -> throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
            }

}