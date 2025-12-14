package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.MainActivity
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetProfile
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentEditProfileBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class EditProfileFragment : DialogFragment() {
    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProfileViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()

        dialog?.window?.let {
            val width = (resources.displayMetrics.widthPixels * 0.90).toInt()
            val height = WindowManager.LayoutParams.WRAP_CONTENT
            it.setLayout(width, height)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        getProfile()
        observeViewModel()

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.btnSave.setOnClickListener {
            val fullname = binding.etFullname.text.toString()
            val username = binding.etUsername.text.toString()
            val email = binding.etEmail.text.toString()
            val noHp = binding.etPhone.text.toString()
            when {
                fullname.isNullOrEmpty() -> {
                    Toast.makeText(requireActivity(), "Isi Nama Lengkap Anda terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                username.isNullOrEmpty() -> {
                    Toast.makeText(requireActivity(), "Isi Username Anda terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                email.isNullOrEmpty() -> {
                    Toast.makeText(requireActivity(), "Isi Email Anda terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                noHp.isNullOrEmpty() -> {
                    Toast.makeText(requireActivity(), "Isi Nomor Hp Anda Terlebih Dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                else -> {
                    val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
                    val token = sharedPrefToken.getString("token", null)

                    if (token != null) {
                        val finalFullname = fullname!!
                        val finalUsername = username!!
                        val finalEmail = email!!
                        val finalNoHp = noHp!!

                        viewModel.editProfile("Bearer $token", finalUsername, finalFullname, finalEmail, finalNoHp)

                        lifecycleScope.launch {
                            delay(1500)
                            val intent = Intent(requireActivity(), MainActivity::class.java)
                            intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PROFILE)
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        }
                    } else {
                        Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                }
            }
        }
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory).get(ProfileViewModel::class.java)
    }

    private fun getProfile() {
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null) {
            viewModel.getProfile("Bearer $token")
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        viewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        viewModel.dataProfile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                setData(profile)
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("EditProfileFragment", "Error: $errorMsg")
        }
    }

    private fun setData(data: ResultsGetProfile?) {
        binding.etUsername.setText(data?.username ?: "")
        binding.etEmail.setText(data?.email ?: "")

        if(!data?.fullName.isNullOrEmpty()) {
            binding.etFullname.setText(data?.fullName)
        } else {
            binding.etFullname.setText("")
        }

        if(!data?.noHp.isNullOrEmpty()) {
            binding.etPhone.setText(data?.fullName)
        } else {
            binding.etPhone.setText("")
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