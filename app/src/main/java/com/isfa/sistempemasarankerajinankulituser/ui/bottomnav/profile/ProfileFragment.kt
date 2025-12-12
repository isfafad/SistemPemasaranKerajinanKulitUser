package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Html
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetProfile
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityReceiptBinding
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentProfileBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog.CatalogViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.login.LoginActivity
import com.isfa.sistempemasarankerajinankulituser.ui.resi.ReceiptActivity.Companion.EXTRAIDORDER
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var profileViewModel: ProfileViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        getProfile()
        observeViewModel()

        binding.rlPassword.setOnClickListener{
            val dialog = ChangePasswordFragment()
            dialog.show(parentFragmentManager, ChangePasswordFragment::class.java.simpleName)
        }

        binding.btnEditProfile.setOnClickListener{
            val dialog = EditProfileFragment()
            dialog.show(parentFragmentManager, EditProfileFragment::class.java.simpleName)
        }

        binding.btnLogout.setOnClickListener{
            val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
            with(sharedPrefToken.edit()) {
                remove("token")
                apply()
            }
            lifecycleScope.launch {
                Toast.makeText(requireActivity(), "Logout Berhasil", Toast.LENGTH_SHORT).show()
                delay(1500)
                val intent = Intent(requireActivity(), LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        profileViewModel = ViewModelProvider(this, factory).get(ProfileViewModel::class.java)
    }

    private fun getProfile() {
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null) {
            profileViewModel.getProfile("Bearer $token")
        } else {
            showToast("Token tidak ditemukan")
            return
        }
    }

    private fun observeViewModel() {
        profileViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        profileViewModel.dataProfile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                setData(profile)
            }
        }

        profileViewModel.message.observe(viewLifecycleOwner) { message ->
            showToast(message)
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun setData(data: ResultsGetProfile?) {
        binding.tvName.text = data?.username ?: "Username tidak tersedia"
        binding.tvProfileEmail.text = data?.email ?: "Email tidak tersedia"

        if(!data?.fullName.isNullOrEmpty()) {
            binding.tvProfileFullname.text = data?.fullName
        } else {
            val text = "<i>(Silakan isi Nama Anda terlebih dahulu dengan menekan Edit Profile)</i>"
            binding.tvProfileFullname.text = Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
        }

        if(!data?.noHp.isNullOrEmpty()) {
            binding.tvProfileTelp.text = data?.noHp
        } else {
            val text = "<i>(Silakan isi Nomor Telepon Anda terlebih dahulu dengan menekan Edit Profile)</i>"
            binding.tvProfileTelp.text = Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
