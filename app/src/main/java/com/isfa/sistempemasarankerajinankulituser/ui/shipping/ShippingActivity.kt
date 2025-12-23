package com.isfa.sistempemasarankerajinankulituser.ui.shipping

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.view.Gravity
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsGetShipping
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityShippingBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.BuildConfig
import com.isfa.sistempemasarankerajinankulituser.MainActivity
import com.isfa.sistempemasarankerajinankulituser.data.repository.RajaOngkirRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItem
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemCity
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemDistrict
import com.isfa.sistempemasarankerajinankulituser.data.response.DataItemProvinsi
import com.isfa.sistempemasarankerajinankulituser.ui.RajaOngkirViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class ShippingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityShippingBinding
    private lateinit var shippingViewModel: ShippingViewModel
    private lateinit var rajaOngkirViewModel: RajaOngkirViewModel

    private val RAJA_ONGKIR_API_KEY = BuildConfig.RAJA_ONGKIR_API_KEY

    private var spinner_province: Spinner? = null
    private var spinner_city: Spinner? = null
    private var spinner_district: Spinner? = null
    private var spinner_kurir: Spinner? = null

    private var idProvince : Int? = null
    private var idCity : Int? = null
    private var idDistrict : Int? = null
    private var courier : String? = null
    private var weightInGram : Int? = null
    private var subTotal : Int? = null
    private var totalKeseluruhan : Int? = null
    private var shippingCost : Int? = null
    private var province : String? = null
    private var city : String? = null
    private var fullAddress : String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShippingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        spinner_province = binding.spinnerOngkirProvinsi
        spinner_city = binding.spinnerOngkirKota
        spinner_kurir = binding.spinnerOngkirKurir
        spinner_district = binding.spinnerOngkirKecamatan

        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        shippingViewModel = ViewModelProvider(this, factory).get(ShippingViewModel::class.java)

        val apiServiceRajaOngkir = ApiConfig.getRajaOngkirApiService()
        val repositoryRajaOngkir = RajaOngkirRepository.getInstance(apiServiceRajaOngkir)
        val factoryRajaOngkir = RajaOngkirViewModelFactory(repositoryRajaOngkir)
        rajaOngkirViewModel = ViewModelProvider(this, factoryRajaOngkir).get(RajaOngkirViewModel::class.java)

        getShipping()

        spinner_city?.isEnabled = false
        spinner_province?.isEnabled = false
        spinner_district?.isEnabled = false
        spinner_kurir?.isEnabled = false

        getProvinces(RAJA_ONGKIR_API_KEY)

        observeViewModel()

        binding.etOngkirAlamatLengkap.setText(fullAddress ?: "")
        binding.btnHitungOngkir.setOnClickListener{
            calculateCheapestCost()
        }

        binding.etOngkirAlamatLengkap.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                fullAddress = s.toString()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.btnOngkirPesanPaket.setOnClickListener{
            val currentFullAddress = binding.etOngkirAlamatLengkap.text.toString().trim()
            when {
                province.isNullOrEmpty() -> {
                    Toast.makeText(this, "Pilih Provinsi terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                city.isNullOrEmpty() -> {
                    Toast.makeText(this, "Pilih Kota terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                courier.isNullOrEmpty() -> {
                    Toast.makeText(this, "Pilih Kurir Terlebih Dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                currentFullAddress.isNullOrEmpty() -> {
                    Toast.makeText(this, "Isi Alamat Lengkap Terlebih Dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                shippingCost == null || shippingCost == 0 -> {
                    Toast.makeText(this, "Tekan tombol hitung ongkir terlebih dahulu", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                else -> {
                    val idKeranjang = intent.getIntExtra(EXTRAIDKERANJANG, 0)
                    val sharedPrefToken = this.getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
                    val token = sharedPrefToken.getString("token", null)

                    if (token != null) {
                        val finalShippingCost = shippingCost!!
                        val finalProvince = province!!
                        val finalCity = city!!
                        val finalCourier = courier!!
                        val finalFullAddress = fullAddress!!

                        shippingViewModel.createOrderWithShipping(
                            "Bearer $token",
                            idKeranjang,
                            finalShippingCost,
                            finalProvince,
                            finalCity,
                            finalCourier,
                            finalFullAddress
                        )

                        lifecycleScope.launch {
                            delay(1500)
                            val intent = Intent(this@ShippingActivity, MainActivity::class.java)
                            intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_ORDER_STATUS)
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                        }
                    } else {
                        Toast.makeText(this, "Token tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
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
        // Get Shipping
        shippingViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        shippingViewModel.dataShipping.observe(this) { results ->
            if (results != null) {
               setData(results)
            }
        }

        shippingViewModel.message.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        shippingViewModel.error.observe(this) { errorMsg ->
            Log.e("ShippingActivity", "Error: $errorMsg")
        }

        // Raja Ongkir Get Provinces
        rajaOngkirViewModel.dataRajaOngkirProvinsi.observe(this){ items ->
            setSpinnerProvince(items)
            spinner_province?.isEnabled = true
        }

        rajaOngkirViewModel.messageProvinces.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        // Raja Ongkir Get Citys
        rajaOngkirViewModel.dataRajaOngkirCity.observe(this){ items ->
            setSpinnerCity(items)
            spinner_city?.isEnabled = true
        }

        rajaOngkirViewModel.messageCity.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        //Raja Ongkir Get District
        rajaOngkirViewModel.dataRajaOngkirDistrict.observe(this){ items ->
            setSpinnerDistrict(items)
            spinner_district?.isEnabled = true
        }

        rajaOngkirViewModel.messageDistrict.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        // Raja Ongkir Calculate Cheapest Cost
        rajaOngkirViewModel.resultShippingCost.observe(this) { dataItem ->
            if (dataItem != null) {
                displayShippingCost(dataItem)
            }
        }
        rajaOngkirViewModel.error.observe(this){
            Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
        }

        // Create Order With Shipping
        shippingViewModel.isOrderWithShippingLoading.observe(this){ isLoading ->
            showLoading(isLoading)
        }

        shippingViewModel.orderGetShipping.observe(this) { isSuccess ->
            if (isSuccess) {
                shippingViewModel.messageGetShipping.value?.let { message ->
                    Toast.makeText(this@ShippingActivity, message, Toast.LENGTH_SHORT).show()
                }
            } else {
                val message = shippingViewModel.messageGetShipping.value
                Log.d("ShippingActivity", "Message: $message, IsSuccess: $isSuccess")

                if (message != null) {
                    val snackbar = Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG)
                        .setDuration(5000)

                    val view = snackbar.view
                    val params = view.layoutParams as FrameLayout.LayoutParams
                    params.gravity = Gravity.CENTER
                    view.layoutParams = params

                    snackbar.show()
                    Log.d("ShippingActivity", "Snackbar shown")
                }

                lifecycleScope.launch {
                    delay(5000)
                    val intent = Intent(this@ShippingActivity, MainActivity::class.java)
                    intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PROFILE)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                }
            }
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


        subTotal = data?.subtotal
        weightInGram = data?.jumlahBerat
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
                province = selectedItemProvince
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
        val adapterCity = ArrayAdapter(
            this@ShippingActivity, R.layout.spinner_item, itemCity
        )
        adapterCity.setDropDownViewResource(R.layout.spinner_item)
        spinner_city?.adapter = adapterCity
        spinner_city?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedItemCity = parent.getItemAtPosition(position).toString()
                city = selectedItemCity
                idCity = items[position]?.id
                Toast.makeText(parent.context, "Selected: $selectedItemCity", Toast.LENGTH_SHORT).show()
                Log.d("ShippingActivity", "IdCity : $idCity")
                getDistrict(RAJA_ONGKIR_API_KEY, idCity!!)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                spinner_kurir?.adapter = null
                spinner_district?.adapter = null
            }
        }
    }

    private fun getDistrict(apiKey: String, idCity : Int){
        rajaOngkirViewModel.getDistrict(apiKey, idCity!!)
    }

    private fun setSpinnerDistrict (items: List<DataItemDistrict?>) {
        val itemDistrict = items.map{"${it?.name}"}
        val adapterDistrict = ArrayAdapter(
            this@ShippingActivity, R.layout.spinner_item, itemDistrict
        )
        adapterDistrict.setDropDownViewResource(R.layout.spinner_item)
        spinner_district?.adapter = adapterDistrict
        spinner_district?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedItemDistrict = parent.getItemAtPosition(position).toString()
                idDistrict = items[position]?.id
                Toast.makeText(parent.context, "Selected: $selectedItemDistrict", Toast.LENGTH_SHORT).show()
                Log.d("ShippingActivity", "IdDistrict : $idDistrict")
                getCourier()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                spinner_kurir?.adapter = null
            }
        }
    }

    private fun getCourier(){
        spinner_kurir?.isEnabled = true
        val adapterCourier = ArrayAdapter.createFromResource(
            this, R.array.data_kurir, R.layout.spinner_item
        )
        adapterCourier.setDropDownViewResource(R.layout.spinner_item)
        spinner_kurir?.adapter = adapterCourier
        spinner_kurir?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedItemCourier = parent.getItemAtPosition(position).toString()
                courier = selectedItemCourier
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }


    private fun calculateCheapestCost() {
       rajaOngkirViewModel.calculateCheapestCost(RAJA_ONGKIR_API_KEY, 5881, idDistrict!!, weightInGram!!, courier!!)
    }

    private fun displayShippingCost(dataItem: DataItem) {
        val costValue = dataItem.cost ?: 0
        binding.tvOngkirIsiBiayaPengiriman.text = getString(
            R.string.keranjang_isi_biaya_pengiriman,
            formatRupiah(costValue)
        )

        totalKeseluruhan = costValue + subTotal!!
        val formattedPriceTotal = binding.root.context.getString(
            R.string.ongkir_harga_total,
            totalKeseluruhan.let { formatRupiah(it!!) }
        )
        binding.tvOngkirHargaTotalPengirimanPaket.text = formattedPriceTotal
        Log.d("ShippingActivity", "Total Keseluruhan : $totalKeseluruhan, Subtotal : $subTotal, Cost : $costValue")
        shippingCost = costValue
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