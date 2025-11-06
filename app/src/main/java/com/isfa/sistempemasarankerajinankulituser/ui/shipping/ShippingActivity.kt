package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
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
import com.isfa.sistempemasarankerajinankulituser.BuildConfig
import com.isfa.sistempemasarankerajinankulituser.data.repository.RajaOngkirRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemCity
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemProvinsi
import com.isfa.sistempemasarankerajinankulituser.ui.RajaOngkirViewModelFactory
import java.text.NumberFormat
import java.util.Locale

class ShippingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityShippingBinding
    private lateinit var shippingViewModel: ShippingViewModel
    private lateinit var rajaOngkirViewModel: RajaOngkirViewModel

    private val RAJA_ONGKIR_API_KEY = BuildConfig.RAJA_ONGKIR_API_KEY

    private var spinner_province: Spinner? = null
    private var spinner_city: Spinner? = null
    private var spinner_kurir: Spinner? = null

    private var idProvince : Int? = null
    private var idCity : Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShippingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        spinner_province = binding.spinnerOngkirProvinsi
        spinner_city = binding.spinnerOngkirKota
        spinner_kurir = binding.spinnerOngkirKurir

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        shippingViewModel = ViewModelProvider(this, factory).get(ShippingViewModel::class.java)

        val apiServiceRajaOngkir = ApiConfig.getRajaOngkirApiService()
        val repositoryRajaOngkir = RajaOngkirRepository.getInstance(apiServiceRajaOngkir)
        val factoryRajaOngkir = RajaOngkirViewModelFactory(repositoryRajaOngkir)
        rajaOngkirViewModel = ViewModelProvider(this, factoryRajaOngkir).get(RajaOngkirViewModel::class.java)

        getShipping()
        getProvinces(RAJA_ONGKIR_API_KEY)

        spinner_city?.isEnabled = false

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

        shippingViewModel.dataShipping.observe(this) { results ->
            if (results != null) {
               setData(results)
            }
        }

        rajaOngkirViewModel.dataRajaOngkirProvinsi.observe(this){ items ->
            setSpinnerProvince(items)
        }

        rajaOngkirViewModel.dataRajaOngkirCity.observe(this){ items ->
            setSpinnerCity(items)
            spinner_city?.isEnabled = true
        }

        rajaOngkirViewModel.messageProvinces.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        rajaOngkirViewModel.messageCity.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        shippingViewModel.message.observe(this) { message ->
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

    private fun getProvinces(apiKey : String){
        rajaOngkirViewModel.getProvinces(apiKey)
    }

    private fun setSpinnerProvince (items: List<DataItemProvinsi?>) {
        val itemProvince = items.map{"${it?.name}"}
        val adapterProvince = ArrayAdapter(
            this@ShippingActivity, R.layout.spinner_item, itemProvince
        )
        adapterProvince.setDropDownViewResource(R.layout.spinner_item)
        spinner_province?.adapter = adapterProvince
        spinner_province?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedItemProvince = parent.getItemAtPosition(position).toString()
                idProvince = items[position]?.id
                Toast.makeText(parent.context, "Selected: $selectedItemProvince", Toast.LENGTH_SHORT).show()
                getCitys(RAJA_ONGKIR_API_KEY)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                spinner_city?.adapter = null
            }
        }
    }

    private fun getCitys(apiKey: String){
        rajaOngkirViewModel.getCity(apiKey, idProvince!!)
    }

    private fun setSpinnerCity (items: List<DataItemCity?>) {
        val itemCity = items.map{"${it?.name}"}
        val adapterProvince = ArrayAdapter(
            this@ShippingActivity, R.layout.spinner_item, itemCity
        )
        adapterProvince.setDropDownViewResource(R.layout.spinner_item)
        spinner_city?.adapter = adapterProvince
        spinner_city?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedItemCity = parent.getItemAtPosition(position).toString()
                idCity = items[position]?.id
                Toast.makeText(parent.context, "Selected: $selectedItemCity", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
//                spinner_district?.adapter = null
            }
        }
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