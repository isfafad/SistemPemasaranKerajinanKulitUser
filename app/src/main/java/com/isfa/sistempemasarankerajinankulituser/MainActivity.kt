package com.isfa.sistempemasarankerajinankulituser

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityMainBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.home.HomeViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.detailproduct.DetailProductActivity
import com.isfa.sistempemasarankerajinankulituser.ui.login.LoginViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var homeViewModel: HomeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        if (intent.getBooleanExtra("from_notification", false)) {
            val productId = intent.getIntExtra("product_id", 0)
            if (productId != 0) {
                val detailIntent = Intent(this, DetailProductActivity::class.java)
                detailIntent.putExtra(DetailProductActivity.EXTRAIDPRODUCT, productId)
                startActivity(detailIntent)
            }
        }

        // Request permission untuk notifikasi (Android 13+)
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS")
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf("android.permission.POST_NOTIFICATIONS"),
                    101
                )
            }
        }

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                // Kirim device token ke backend
                Log.d("FCM_TOKEN", "Token: $token")
                sendTokenToServer(token)
            } else {
                Log.e("FCM_TOKEN", "Failed to get token", task.exception)
            }
        }

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        homeViewModel = ViewModelProvider(this, factory).get(HomeViewModel::class.java)

        observeViewModel()

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_fragment_activity_main)

        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,
                R.id.navigation_catalog,
                R.id.navigation_cart,
                R.id.navigation_order_status,
                R.id.navigation_profile
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val targetFragment = intent?.getStringExtra(EXTRA_TARGET_FRAGMENT)

        if (targetFragment == FRAGMENT_KERANJANG) {
            binding.navView.selectedItemId = R.id.navigation_cart
            intent.removeExtra(EXTRA_TARGET_FRAGMENT)
        }else if (targetFragment == FRAGMENT_ORDER_STATUS) {
            binding.navView.selectedItemId = R.id.navigation_order_status
            intent.removeExtra(EXTRA_TARGET_FRAGMENT)
        }else if (targetFragment == FRAGMENT_PROFILE) {
            binding.navView.selectedItemId = R.id.navigation_profile
            intent.removeExtra(EXTRA_TARGET_FRAGMENT)
        }
    }

    private fun observeViewModel() {

        homeViewModel.message.observe(this) { message ->
            // Tampilkan pesan
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        homeViewModel.error.observe(this) { errorMsg ->
            Log.e("LoginFragment", "Error: $errorMsg")
        }
    }

    private fun sendTokenToServer(deviceToken: String) {
        val sharedPrefToken = this@MainActivity.getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            homeViewModel.saveDeviceToken("Bearer $token", deviceToken)
        } else {
            Toast.makeText(this, "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_TARGET_FRAGMENT = "EXTRA_TARGET_FRAGMENT"
        const val FRAGMENT_KERANJANG = "FRAGMENT_KERANJANG"
        const val FRAGMENT_ORDER_STATUS = "FRAGMENT_ORDER_STATUS"
        const val FRAGMENT_PROFILE = "FRAGMENT_PROFILE"
    }
}