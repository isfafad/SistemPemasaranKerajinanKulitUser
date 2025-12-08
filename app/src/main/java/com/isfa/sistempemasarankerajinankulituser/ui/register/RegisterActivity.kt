package com.isfa.sistempemasarankerajinankulituser.ui.register

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityRegisterBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.ui.login.LoginActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var registerViewModel: RegisterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        registerViewModel = ViewModelProvider(this, factory).get(RegisterViewModel::class.java)

        observeViewModel()

        binding.btnRegister.setOnClickListener {
            val username = binding.etUsernameRegister.text.toString().trim()
            val emailRegister = binding.etEmailRegister.text.toString().trim()
            val passwordRegister = binding.etPasswordRegister.text.toString().trim()

            when {
                username.isEmpty() -> {
                    Toast.makeText(this, "Isi Username terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                emailRegister.isEmpty() -> {
                    Toast.makeText(this, "Isi Email terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                passwordRegister.isEmpty() -> {
                    Toast.makeText(this, "Isi Password terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            registerViewModel.userRegister(username, emailRegister, passwordRegister)

            lifecycleScope.launch {
                delay(1500)
                val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                startActivity(intent)
            }
        }

        binding.btnToLogin.setOnClickListener{
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        registerViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        registerViewModel.message.observe(this) { message ->
            // Tampilkan pesan (misal: "Register berhasil" atau "Email sudah pernah digunakan")
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        registerViewModel.error.observe(this) { errorMsg ->
            Log.e("LoginFragment", "Error: $errorMsg")
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }
}