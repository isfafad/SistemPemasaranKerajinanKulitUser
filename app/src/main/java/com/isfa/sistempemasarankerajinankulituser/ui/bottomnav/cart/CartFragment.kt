package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart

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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.MainActivity
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ItemsItemCart
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetCart
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentCartBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.ui.shipping.ShippingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private lateinit var cartViewModel: CartViewModel
    private val listCartAdapter = ListCartAdapter()
    var id_keranjang : Int? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentCartBinding.inflate(inflater, container, false)
        val root: View = binding.root

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        cartViewModel = ViewModelProvider(this, factory).get(CartViewModel::class.java)

        binding.rvKeranjang.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = listCartAdapter
        }
        getDataCart()
        observeViewModel()

        binding.btnPesanCod.setOnClickListener{
            createOrderCod()
        }

        binding.btnPesanPaket.setOnClickListener{
            val intent = Intent(requireActivity(), ShippingActivity::class.java)
            intent.putExtra(ShippingActivity.EXTRAIDKERANJANG, id_keranjang)
            startActivity(intent)
        }
    }

    private fun getDataCart(){
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            cartViewModel.getCart("Bearer $token")
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        // Get Cart
        cartViewModel.isCartLoading.observe(viewLifecycleOwner) { isLoading ->
            showLoading(isLoading)
        }

        cartViewModel.dataItemCart.observe(viewLifecycleOwner) { resultsItem ->
            if (resultsItem != null) {
                showRecyclerList(resultsItem)
            } else {
                showRecyclerList(emptyList())
            }
        }

        cartViewModel.dataCart.observe(viewLifecycleOwner) { resultCart ->
            if (resultCart != null) {
                setData(resultCart)
            }
        }

        // Create Order With Cod
        cartViewModel.isOrderWithCodLoading.observe(viewLifecycleOwner){ isLoading ->
            showLoading(isLoading)
        }

        cartViewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        cartViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("CartFragment", "Error: $errorMsg")
        }
    }

    private fun showRecyclerList(results: List<ItemsItemCart?>) {
        listCartAdapter.submitList(results)
    }

    private fun setData(data: ResultsGetCart?) {
        val formatTotalBerat = binding.root.context.getString(
            R.string.keranjang_isi_total_berat_barang,
            data?.jumlahBerat?.let { formatTotalBerat(it) }
        )
        binding.tvKeranjangIsiTotalBeratBarang.text = formatTotalBerat

        val formattedPriceSubtotal = binding.root.context.getString(
            R.string.keranjang_isi_subtotal,
            data?.totalSementara?.let { formatRupiah(it) }
        )
        binding.tvKeranjangIsiSubtotal.text = formattedPriceSubtotal

        val formattedPriceTotal = binding.root.context.getString(
            R.string.keranjang_isi_total,
            data?.totalSementara?.let { formatRupiah(it) }
        )
        binding.tvKeranjangIsiTotal.text = formattedPriceTotal

        id_keranjang = data?.id
    }

    private fun createOrderCod(){
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            cartViewModel.createOrderWithCod("Bearer $token", id_keranjang!!)
            lifecycleScope.launch {
                delay(1500)
                val intent = Intent(requireActivity(), MainActivity::class.java)
                intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_ORDER_STATUS)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        } else {
            Toast.makeText(requireActivity(), "Token atau id keranjang tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun formatRupiah(harga: Int): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        return formatter.format(harga)
    }

    private fun formatTotalBerat(stok: Int): String {
        return String.format("%,d", stok).replace(',', '.')
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

