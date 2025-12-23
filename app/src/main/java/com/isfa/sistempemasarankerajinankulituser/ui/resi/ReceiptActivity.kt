package com.isfa.sistempemasarankerajinankulituser.ui.resi

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetReceiptShipping
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityReceiptBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory

class ReceiptActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReceiptBinding
    private lateinit var receiptUploadViewModel: ReceiptViewModel
    private var idOrder: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReceiptBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        setupViewModel()
        getReceiptShipping()
        observeViewModel()
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        receiptUploadViewModel = ViewModelProvider(this, factory).get(ReceiptViewModel::class.java)
    }

    private fun observeViewModel() {
        receiptUploadViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        receiptUploadViewModel.data.observe(this) { results ->
            if (results != null) {
                setData(results)
            }
        }

        receiptUploadViewModel.message.observe(this) { message ->
            showToast(message)
        }

        receiptUploadViewModel.error.observe(this) { errorMsg ->
            Log.e("ProofUploadActivity", "Error: $errorMsg")
        }
    }

    private fun getReceiptShipping() {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)

        val sharedPrefToken = getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            receiptUploadViewModel.getReceiptShipping("Bearer $token", idOrder!!)
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }
    }

    private fun setData(data: ResultsGetReceiptShipping?) {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)
        binding.ivContentResiPengirimanIdPesanan.text = getString(R.string.id_order_default, idOrder.toString())
        binding.ivContentResiPengirimanTanggal.text = data?.tanggal
        binding.ivContentResiPengirimanNamaUser.text = data?.fullname
        binding.ivContentResiPengirimanNoresi.text = data?.noResi

        if (!data?.fotoResi.isNullOrEmpty()) {
            // Tampilkan gambar bukti transfer dari server
            displayUploadedImage(data?.fotoResi)
        } else {
            // Belum ada bukti transfer - tampilkan placeholder
            binding.ivProofFotoReceiptShipping.setImageResource(R.drawable.default_foto)
            showToast("Belum ada foto resi pengiriman yang diupload")
        }
    }

    private fun displayUploadedImage(imageUrl: String?) {
        if (imageUrl.isNullOrEmpty()) {
            showToast("URL gambar tidak ditemukan")
            binding.ivProofFotoReceiptShipping.setImageResource(R.drawable.default_foto)
            return
        }

        binding.ivProofFotoReceiptShipping.load(BASE_URL + "images/" + imageUrl) {
            placeholder(R.drawable.default_foto)
            error(R.drawable.error_image)
            crossfade(true)
        }

        Log.d("ProofUploadActivity", "Image URL: $imageUrl")
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRAIDORDER = "extra_id_order"
    }
}