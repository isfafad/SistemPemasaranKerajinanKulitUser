package com.isfa.sistempemasarankerajinankulituser.ui.detailproduct

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulituser.MainActivity
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.RecommendationsItem
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsDetailProduct
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityDetailProductBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import java.text.NumberFormat
import java.util.Locale

class DetailProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailProductBinding
    private lateinit var detailProductViewModel: DetailProductViewModel
    private var idProduct: Int? = null
    private var quantity = 1
    private var stockProduct = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        detailProductViewModel = ViewModelProvider(this, factory).get(DetailProductViewModel::class.java)

        getDetailProduct()
        observeViewModel()

        binding.tvJumlah.text = quantity.toString()

        binding.btnPlus.setOnClickListener {
            if (quantity < stockProduct) {
                quantity++
                binding.tvJumlah.text = quantity.toString()
            } else {
                Toast.makeText(this, "Stok tidak mencukupi", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.tvJumlah.text = quantity.toString()
            }
        }

        binding.btnTambahProduk.setOnClickListener {
            if (validateStock()) {
                addCartItem()
            }
        }

        binding.btnLihatKeranjang.setOnClickListener{
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_KERANJANG)
            startActivity(intent)
        }
    }

    private fun getDetailProduct() {
        idProduct = intent.getIntExtra(EXTRAIDPRODUCT, 0)

        val sharedPrefToken = this.getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            detailProductViewModel.getDetailProduct("Bearer $token", idProduct!! )
        } else {
            Toast.makeText(this, "Token atau Id product tidak ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        // Get Detail Product
        detailProductViewModel.isDetailLoading.observe(this) { isLoading ->
            showLoading(isLoading)
        }
        detailProductViewModel.dataProductDetail.observe(this) { results ->
            if (results != null) {
                setData(results)
            }
        }

        // Add Cart Item
        detailProductViewModel.isAddToCartLoading.observe(this){ isLoading ->
            showLoading(isLoading)
        }

        detailProductViewModel.message.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
        detailProductViewModel.error.observe(this) { errorMsg ->
            Log.e("DetailProductActivity", "Error: $errorMsg")
        }
    }

    private fun setData(data: ResultsDetailProduct?) {
        binding.ivDetailGambar.load(BASE_URL + "images/" + data?.product?.gambar) {
            placeholder(R.drawable.default_foto)
            error(R.drawable.error_image)
        }

        val formattedPrice = binding.root.context.getString(
            R.string.string_format_detail_harga_produk,
            data?.product?.harga?.let { formatRupiah(it) }
        )
        binding.tvDetailHargaProduk.text = formattedPrice

        binding.tvDetailNamaProduk.text = data?.product?.nama

        val formatStok = binding.root.context.getString(
            R.string.detail_string_format_stok_produk,
            formatStok(data?.product?.stok!!)
        )
        binding.tvDetailStokProduk.text = formatStok

        stockProduct = data.product.stok

        binding.tvDetailDetailProduk.text = data.product.deskripsi

        data.recommendations?.let { showRecyclerList(it) }
    }

    private fun showRecyclerList(results: List<RecommendationsItem?>) {
        binding.rvRecommendation.layoutManager = GridLayoutManager(binding.root.context, 2)

        val adapter = ListRecommendationAdapter()
        adapter.submitList(results)
        binding.rvRecommendation.adapter = adapter
    }

    private fun validateStock(): Boolean {
        val quantityText: String = binding.tvJumlah.text.toString()
        val quantityAsInt: Int = quantityText.toIntOrNull() ?: 0

        return when {
            quantityAsInt <= 0 -> {
                Toast.makeText(this, "Jumlah harus lebih dari 0", Toast.LENGTH_SHORT).show()
                false
            }
            quantityAsInt > stockProduct -> {
                Toast.makeText(this, "Stok tidak mencukupi. Stok tersedia: $stockProduct", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    private fun addCartItem(){
        idProduct = intent.getIntExtra(EXTRAIDPRODUCT, 0)
        val quantityText: String = binding.tvJumlah.text.toString()
        val quantityAsInt: Int = quantityText.toIntOrNull() ?: 0
        Log.d("CekQuantity", "Quantity: $quantityAsInt ID Product: $idProduct")

        val sharedPrefToken = this.getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null){
            detailProductViewModel.addCartItem("Bearer $token", idProduct!!, quantityAsInt)
        } else {
            Toast.makeText(this, "Token atau Id product tidak ditemukan", Toast.LENGTH_SHORT).show()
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

    private fun formatStok(stok: Int): String {
        return String.format("%,d", stok).replace(',', '.')
    }

    companion object {
        const val EXTRAIDPRODUCT = "extra_id_product"
    }
}

