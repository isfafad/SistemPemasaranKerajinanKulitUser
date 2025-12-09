package com.isfa.sistempemasarankerajinankulituser.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart.CartViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart.OrderStatusViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog.CatalogViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.home.HomeViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.profile.ProfileViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.chat.ChatViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.detailproduct.DetailProductViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.livechat.LivechatViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.login.LoginViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.proofupload.ProofUploadViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.register.RegisterViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.resi.ReceiptViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.shipping.ShippingViewModel

class ViewModelFactory(private val repository: DataRepository) :
    ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        when {
            modelClass.isAssignableFrom(RegisterViewModel::class.java) -> {
                RegisterViewModel(repository) as T
            }
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CatalogViewModel::class.java) -> {
                CatalogViewModel(repository) as T
            }
            modelClass.isAssignableFrom(DetailProductViewModel::class.java) -> {
                DetailProductViewModel(repository) as T
            }
            modelClass.isAssignableFrom(CartViewModel::class.java) -> {
                CartViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OrderStatusViewModel::class.java) -> {
                OrderStatusViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ShippingViewModel::class.java) -> {
                ShippingViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ProofUploadViewModel::class.java) -> {
                ProofUploadViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ChatViewModel::class.java) -> {
                ChatViewModel(repository) as T
            }
            modelClass.isAssignableFrom(LivechatViewModel::class.java) -> {
                LivechatViewModel(repository) as T
            }
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ReceiptViewModel::class.java) -> {
                ReceiptViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: " + modelClass.name)
        }
}