package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetShipping
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityShippingBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import java.text.NumberFormat
import java.util.Locale

class ShippingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityShippingBinding
    private lateinit var shippingViewModel: ShippingViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShippingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        shippingViewModel = ViewModelProvider(this, factory).get(ShippingViewModel::class.java)

        getShipping()
        observeViewModel()
    }

    private fun getShipping(){
        val idKeranjang = intent.getIntExtra(EXTRAIDKERANJANG, 0)

        val sharedPrefToken = this.getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            shippingViewModel.getShipping("Bearer $token", idKeranjang!!)
        } else {
            Toast.makeText(this, "Token atau Id keranjang tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        shippingViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        shippingViewModel.data.observe(this) { results ->
            if (results != null) {
               setData(results)
            }
        }

        shippingViewModel.message.observe(this) { message ->
            // Tampilkan pesan (misal: "Login berhasil" atau "Email tidak ditemukan")
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        shippingViewModel.error.observe(this) { errorMsg ->
            Log.e("LoginFragment", "Error: $errorMsg")
        }
    }

    private fun setData(data: ResultsGetShipping?) {
        val formatTotalBerat = binding.root.context.getString(
            R.string.ongkir_isi_total_berat_barang,
            data?.jumlahBerat?.let { formatTotalBerat(it) }
        )
        binding.tvOngkirIsiTotalBeratBarang.text = formatTotalBerat

        val formattedPriceSubtotal = binding.root.context.getString(
            R.string.ongkir_harga_subtotal,
            data?.subtotal?.let { formatRupiah(it) }
        )
        binding.tvOngkirIsiSubtotal.text = formattedPriceSubtotal

        val formattedPriceTotal = binding.root.context.getString(
            R.string.ongkir_harga_total,
            data?.subtotal?.let { formatRupiah(it) }
        )
        binding.tvOngkirHargaTotalPengirimanPaket.text = formattedPriceTotal

    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun formatTotalBerat(stok: Int): String {
        return String.format("%,d", stok).replace(',', '.')
    }

    private fun formatRupiah(harga: Int): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        return formatter.format(harga)
    }

    companion object {
        const val EXTRAIDKERANJANG = "extra_id_keranjang"
    }

}