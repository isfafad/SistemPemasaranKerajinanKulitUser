package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsItemAllOrder
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentOrderStatusBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart.OrderStatusViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.proofupload.ProofUploadActivity

class OrderStatusFragment : Fragment() {

    private var _binding: FragmentOrderStatusBinding? = null
    private val binding get() = _binding!!
    private lateinit var orderStatusViewModel: OrderStatusViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentOrderStatusBinding.inflate(inflater, container, false)
        val root: View = binding.root

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        orderStatusViewModel = ViewModelProvider(this, factory).get(OrderStatusViewModel::class.java)

        setupRecyclerView()

        getAllOrderStatus()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvKelolaProduk.layoutManager = layoutManager
        binding.rvKelolaProduk.adapter = ListOrderStatusAdapter(
            onResiClick = { item ->
                navigateToResi(item)
            },
            onChatClick = { item ->
                navigateToChat(item)
            },
            onBuktiTransferClick = { item ->
                navigateToBuktiTransfer(item)
            }
        )
    }

    private fun navigateToResi(item: ResultsItemAllOrder) {
//        val intent = Intent(requireActivity(), )
    }

    private fun navigateToChat(item: ResultsItemAllOrder) {
        // TODO: Implementasi navigasi ke halaman chat
        Toast.makeText(requireContext(), "Chat untuk Order ID: ${item.id}", Toast.LENGTH_SHORT).show()

    }

    private fun navigateToBuktiTransfer(item: ResultsItemAllOrder) {
        val intent = Intent(requireActivity(), ProofUploadActivity::class.java)
        intent.putExtra(ProofUploadActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun getAllOrderStatus(){
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            orderStatusViewModel.getAllOrder("Bearer $token")
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        // Get Cart
        orderStatusViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        orderStatusViewModel.data.observe(viewLifecycleOwner) { resultsItem ->
            if (resultsItem != null) {
                showRecyclerList(resultsItem)
            } else {
                showRecyclerList(emptyList())
            }
        }

        orderStatusViewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        orderStatusViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("CartFragment", "Error: $errorMsg")
        }
    }

    private fun showRecyclerList(results: List<ResultsItemAllOrder?>) {
        (binding.rvKelolaProduk.adapter as? ListOrderStatusAdapter)?.submitList(results)
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}