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
import com.google.android.material.snackbar.Snackbar
import android.view.Gravity
import android.widget.FrameLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private lateinit var cartViewModel: CartViewModel
    private lateinit var listCartAdapter: ListCartAdapter

    var id_keranjang : Int? = null
    var quantity: Int? = null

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

        setupRecyclerView()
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

    private fun setupRecyclerView() {
        binding.rvKeranjang.layoutManager = LinearLayoutManager(requireContext())
        listCartAdapter = ListCartAdapter(
            onPlusClick = { item ->
                addItem(item)
            },
            onMinusClick = { item ->
                reduceItem(item)
            },
            onDeleteClick = { item ->
                deleteItem(item)
            },
        )
        binding.rvKeranjang.adapter = listCartAdapter
    }

    private fun addItem(item: ItemsItemCart) {
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
           val stok = item.produk?.stok ?: 0
           if ((item.jumlahItem ?: 0) < stok) {
               showLoading(true)

               item.produk?.id?.let { productId ->
                   viewLifecycleOwner.lifecycleScope.launch {
                       try {
                           cartViewModel.updateCartItem("Bearer $token", productId, (item.jumlahItem ?: 0) + 1)
                           // Delay kecil untuk memastikan backend sudah update
                           delay(300)

                           getDataCart()
                       } catch (e: Exception) {
                           showLoading(false)
                           Toast.makeText(requireActivity(), "Gagal update: ${e.message}", Toast.LENGTH_SHORT).show()
                       }
                   }
               }
           } else {
               Toast.makeText(requireActivity(), "Stok tidak mencukupi", Toast.LENGTH_SHORT).show()
           }
       } else {
           Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
       }
    }

    private fun reduceItem(item: ItemsItemCart) {
       val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
       val token = sharedPrefToken.getString("token", null)
       if (token != null) {
           if ((item.jumlahItem ?: 0) > 1) {
               showLoading(true)

               item.produk?.id?.let { productId ->
                   viewLifecycleOwner.lifecycleScope.launch {
                       try {
                           cartViewModel.updateCartItem("Bearer $token", productId, (item.jumlahItem ?: 0) - 1)
                           // Delay kecil untuk memastikan backend sudah update
                           delay(300)

                           getDataCart()
                       } catch (e: Exception) {
                           showLoading(false)
                           Toast.makeText(requireActivity(), "Gagal update: ${e.message}", Toast.LENGTH_SHORT).show()
                       }
                   }
               }
           } else {
               Toast.makeText(requireActivity(), "Jumlah tidak dapat kurang dari 1", Toast.LENGTH_SHORT).show()
           }
       } else {
           Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
       }
    }

    private fun deleteItem(item: ItemsItemCart) {
        val sharedPrefToken = requireActivity().getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
                showLoading(true)

                item.produk?.id?.let { productId ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        try {
                            cartViewModel.deleteCartItem("Bearer $token", productId)
                            // Delay kecil untuk memastikan backend sudah update
                            delay(300)

                            getDataCart()
                        } catch (e: Exception) {
                            showLoading(false)
                            Toast.makeText(requireActivity(), "Gagal update: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
        } else {
            Toast.makeText(requireActivity(), "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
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

        cartViewModel.messageCreateOrder.observe(viewLifecycleOwner) { message ->
            val snackbar = Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG)
                .setDuration(5000)

            val view = snackbar.view
            val params = view.layoutParams as FrameLayout.LayoutParams
            params.gravity = Gravity.CENTER
            view.layoutParams = params

            snackbar.show()
        }

        cartViewModel.orderSuccess.observe(viewLifecycleOwner) { isSuccess ->
            lifecycleScope.launch {
                if (isSuccess) {
                    delay(1500)
                    val intent = Intent(requireActivity(), MainActivity::class.java)
                    intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_ORDER_STATUS)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                } else {
                    delay(5000)
                    val intent = Intent(requireActivity(), MainActivity::class.java)
                    intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PROFILE)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }
            }
        }

        cartViewModel.message.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireActivity(), message, Toast.LENGTH_SHORT).show()
        }

        cartViewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Log.e("CartFragment", "Error: $errorMsg")
        }
    }

    private fun showRecyclerList(results: List<ItemsItemCart?>) {
        listCartAdapter.submitList(results.filterNotNull())

        if (results.isEmpty()) {
            binding.rvKeranjang.visibility = View.GONE
            binding.emptyStateLayout.visibility = View.VISIBLE

            binding.tvKeranjangTotalBeratBarang.visibility = View.GONE
            binding.tvKeranjangIsiTotalBeratBarang.visibility = View.GONE
            binding.tvKeranjangInvoice.visibility = View.GONE
            binding.clKeranjangSubtotal.visibility = View.GONE
            binding.clKeranjangBiayaPengiriman.visibility = View.GONE
            binding.clKeranjangTotal.visibility = View.GONE
            binding.tvKeranjangMetodePemb.visibility = View.GONE
            binding.llBtnEditHapus.visibility = View.GONE
        } else {
            binding.rvKeranjang.visibility = View.VISIBLE
            binding.emptyStateLayout.visibility = View.GONE

            // Tampilkan kembali semua elemen
            binding.tvKeranjangTotalBeratBarang.visibility = View.VISIBLE
            binding.tvKeranjangIsiTotalBeratBarang.visibility = View.VISIBLE
            binding.tvKeranjangInvoice.visibility = View.VISIBLE
            binding.clKeranjangSubtotal.visibility = View.VISIBLE
            binding.clKeranjangBiayaPengiriman.visibility = View.VISIBLE
            binding.clKeranjangTotal.visibility = View.VISIBLE
            binding.tvKeranjangMetodePemb.visibility = View.VISIBLE
            binding.llBtnEditHapus.visibility = View.VISIBLE
        }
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

