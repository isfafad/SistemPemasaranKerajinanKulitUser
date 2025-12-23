package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus.viewpager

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
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentOrderListBinding
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentOrderStatusBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart.OrderStatusViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus.ListOrderStatusAdapter
import com.isfa.sistempemasarankerajinankulituser.ui.chat.ChatActivity
import com.isfa.sistempemasarankerajinankulituser.ui.proofupload.ProofUploadActivity
import com.isfa.sistempemasarankerajinankulituser.ui.resi.ReceiptActivity

class OrderListFragment : Fragment() {

    private var _binding: FragmentOrderListBinding? = null
    private val binding get() = _binding!!
    private lateinit var orderStatusViewModel: OrderStatusViewModel
    private lateinit var statusCategory: String // "menunggu_pembayaran", "pengemasan", "pengiriman", "selesai"

    companion object {
        private const val ARG_STATUS_CATEGORY = "status_category"

        fun newInstance(statusCategory: String) = OrderListFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_STATUS_CATEGORY, statusCategory)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusCategory = arguments?.getString(ARG_STATUS_CATEGORY) ?: ""
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderListBinding.inflate(inflater, container, false)
        return binding.root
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
        binding.rvOrderList.layoutManager = layoutManager
        binding.rvOrderList.adapter = ListOrderStatusAdapter(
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
        val intent = Intent(requireActivity(), ReceiptActivity::class.java)
        intent.putExtra(ReceiptActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun navigateToChat(item: ResultsItemAllOrder) {
        val intent = Intent(requireActivity(), ChatActivity::class.java)
        intent.putExtra(ChatActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun navigateToBuktiTransfer(item: ResultsItemAllOrder) {
        val intent = Intent(requireActivity(), ProofUploadActivity::class.java)
        intent.putExtra(ProofUploadActivity.EXTRAIDORDER, item.id)
        startActivity(intent)
    }

    private fun getAllOrderStatus() {
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
            orderStatusViewModel.getAllOrder("Bearer $token")
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        orderStatusViewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        orderStatusViewModel.data.observe(viewLifecycleOwner) { resultsItem ->
            if (resultsItem != null) {
                // Filter berdasarkan kategori status
                val filteredList = filterByStatusCategory(resultsItem)
                showRecyclerList(filteredList)
            } else {
                showRecyclerList(emptyList())
            }
        }

        orderStatusViewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        orderStatusViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("OrderListFragment", "Error: $errorMsg")
        }
    }

    private fun filterByStatusCategory(allOrders: List<ResultsItemAllOrder?>): List<ResultsItemAllOrder?> {
        return when (statusCategory) {
            "menunggu_pembayaran" -> {
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    when (metodePembayaran) {
                        "cod" -> status.contains("menunggu pertemuan janji") ||
                                status.contains("menunggu") && !status.contains("pembayaran")
                        "kirim paket"-> status.contains("menunggu pembayaran") ||
                                status == "menunggu pembayaran"
                        else -> false
                    }
                }
            }

            "verifikasi" -> {
                // Tab 2: Verifikasi
                // Untuk Paket: Menunggu Verifikasi Admin
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    if (metodePembayaran == "kirim paket") {
                        status.contains("menunggu verifikasi")
                    } else {
                        false
                    }
                }
            }

            "pengemasan" -> {
                // Tab : Pengemasan
                // Untuk Paket: Sedang Dikemas, Pembayaran Gagal
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    if (metodePembayaran == "kirim paket") {
                        status.contains("menunggu verifikasi") ||
                                status.contains("sedang dikemas") ||
                                status.contains("pengemasan") ||
                                status.contains("pembayaran gagal")
                    } else {
                        false
                    }
                }
            }

            "pengiriman" -> {
                // Tab 4: Pengiriman
                // Hanya untuk Paket
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    val metodePembayaran = order?.metodePembayaran?.lowercase() ?: ""

                    if (metodePembayaran == "kirim paket") {
                        status.contains("pengiriman") ||
                                status.contains("dikirim")
                    } else {
                        false
                    }
                }
            }

            "selesai" -> {
                // Tab 5: Selesai
                // Untuk COD & Paket: Gagal Dan Diterima
                allOrders.filter { order ->
                    val status = order?.status?.lowercase() ?: ""
                    status.contains("selesai") ||
                            status.contains("diterima") ||
                            status.contains("gagal") && !status.contains("pembayaran")
                }
            }

            else -> allOrders
        }
    }

    private fun showRecyclerList(results: List<ResultsItemAllOrder?>) {
        (binding.rvOrderList.adapter as? ListOrderStatusAdapter)?.submitList(results)

        if (results.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.rvOrderList.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.rvOrderList.visibility = View.VISIBLE
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}