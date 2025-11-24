package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel


class SharedCatalogViewModel : ViewModel() {
    private val _selectedCategoryId = MutableLiveData<Int?>()
    val selectedCategoryId: LiveData<Int?> = _selectedCategoryId

    fun setCategoryId(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun clearCategoryId() {
        _selectedCategoryId.value = null
    }
}