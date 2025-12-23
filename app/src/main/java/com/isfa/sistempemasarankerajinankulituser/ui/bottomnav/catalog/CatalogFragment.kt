package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsItemCatalog
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentCatalogBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory

class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!
    private lateinit var catalogViewModel: CatalogViewModel
    private val sharedViewModel: SharedCatalogViewModel by activityViewModels()
    private var categoryId: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupViewModel()
        observeSharedViewModel()
        observeCatalogViewModel()
        setupToolbarMenu()

        if (sharedViewModel.selectedCategoryId.value == null) {
            loadProducts()
        }
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        catalogViewModel = ViewModelProvider(this, factory)[CatalogViewModel::class.java]
    }

    private fun observeSharedViewModel() {
        sharedViewModel.selectedCategoryId.observe(viewLifecycleOwner) { categoryId ->
            this.categoryId = categoryId
            Log.d("CatalogFragment", "Category ID dari SharedViewModel: $categoryId")

            // Load products setiap kali category ID berubah
            loadProducts()
        }
    }

    private fun setupToolbarMenu() {
        // Mengakses toolbar dari binding
        binding.toolbarCart.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.filter_bahan -> {
                    categoryId = 1
                    loadProducts()
                    true
                }
                R.id.filter_case -> {
                    categoryId = 2
                    loadProducts()
                    true
                }
                R.id.filter_dompet -> {
                    categoryId = 3
                    loadProducts()
                    true
                }
                R.id.filter_sabuk -> {
                    categoryId = 5
                    loadProducts()
                    true
                }
                R.id.filter_sandal -> {
                    categoryId = 6
                    loadProducts()
                    true
                }
                R.id.filter_sepatu -> {
                    categoryId = 7
                    loadProducts()
                    true
                }
                R.id.filter_strap_jam_tangan -> {
                    categoryId = 8
                    loadProducts()
                    true
                }
                R.id.filter_tas -> {
                    categoryId = 9
                    loadProducts()
                    true
                }
                R.id.filter_topi_kulit -> {
                    categoryId = 10
                    loadProducts()
                    true
                }

                R.id.filter_all -> {
                    categoryId = null
                    loadProducts()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadProducts() {
        val sharedPrefToken = requireActivity()
            .getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null) {
            catalogViewModel.loadProducts("Bearer $token", categoryId)
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeCatalogViewModel() {
        catalogViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        catalogViewModel.data.observe(viewLifecycleOwner) { results ->
            if (results.isNotEmpty()) {
                showRecyclerListCatalog(results)
            } else {
                Toast.makeText(requireActivity(), "Tidak ada produk", Toast.LENGTH_SHORT).show()
            }
        }

        catalogViewModel.message.observe(viewLifecycleOwner) { message ->
            Log.d("CatalogFragment", "Message: $message")
        }

        catalogViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(requireActivity(), errorMsg, Toast.LENGTH_SHORT).show()
            Log.e("CatalogFragment", "Error: $errorMsg")
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showRecyclerListCatalog(results: List<ResultsItemCatalog?>) {
        binding.rvCatalog.layoutManager = GridLayoutManager(requireContext(), 2)
        val adapter = ListCatalogAdapter()
        adapter.submitList(results)
        binding.rvCatalog.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}