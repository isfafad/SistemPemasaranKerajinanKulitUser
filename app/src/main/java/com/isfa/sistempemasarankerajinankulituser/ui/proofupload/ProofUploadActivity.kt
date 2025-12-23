package com.isfa.sistempemasarankerajinankulituser.ui.proofupload

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsProofOfPayment
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityProofUploadBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL

class ProofUploadActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProofUploadBinding
    private lateinit var proofUploadViewModel: ProofUploadViewModel
    private var idOrder: Int? = null
    private var currentImageUri: Uri? = null
    private var isImageAlreadyUploaded = false

    private val launcherGallery = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            currentImageUri = uri
            showImage()
        } else {
            showToast("Tidak ada gambar yang dipilih")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProofUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        setupViewModel()
        getProofUpload()
        observeViewModel()
        setupListeners()
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        proofUploadViewModel = ViewModelProvider(this, factory).get(ProofUploadViewModel::class.java)
    }

    private fun setupListeners() {
        binding.ibProofUpload.setOnClickListener {
            startGallery()
        }

        binding.btnUploadBukti.setOnClickListener {
            uploadProofPayment()
        }
    }

    private fun observeViewModel() {
        proofUploadViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        proofUploadViewModel.data.observe(this) { results ->
            if (results != null) {
                setData(results)
            }
        }

        proofUploadViewModel.message.observe(this) { message ->
            showToast(message)
        }

        proofUploadViewModel.error.observe(this) { errorMsg ->
            Log.e("ProofUploadActivity", "Error: $errorMsg")
        }

        proofUploadViewModel.dataProofUpload.observe(this) { results ->
            if (results != null) {
                displayUploadedImage(results.buktiTransfer)

                showToast("Bukti pembayaran berhasil diupload!")

                // Optional: Kembali ke halaman sebelumnya setelah delay
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 2000)
            }
        }
    }

    private fun getProofUpload() {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)

        val sharedPrefToken = getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            proofUploadViewModel.getProofOfPayment("Bearer $token", idOrder!!)
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }
    }

    private fun setData(data: ResultsProofOfPayment?) {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)
        binding.ivContentBuktiIdPesanan.text = getString(R.string.id_order_default, idOrder.toString())
        binding.ivContentBuktiTanggal.text = data?.tanggal
        binding.ivContentBuktiNamaUser.text = data?.fullname

        val formattedPrice = getString(
            R.string.bukti_string_format_total_harga,
            data?.totalBayar?.let { formatRupiah(it) }
        )
        binding.ivContentBuktiTotalHarga.text = formattedPrice

        if (!data?.buktiTransfer.isNullOrEmpty()) {
            // Sudah ada gambar → tampilkan dari server
            displayUploadedImage(data?.buktiTransfer)
            binding.btnUploadBukti.text = "Ganti Bukti Transfer"
        } else {
            // Belum ada gambar → tampilkan placeholder
            binding.ibProofUpload.setImageResource(R.drawable.default_foto)
            binding.btnUploadBukti.text = "Upload Bukti Transfer"
            binding.btnUploadBukti.isEnabled = false
        }
    }

    private fun startGallery() {
        launcherGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun showImage() {
        currentImageUri?.let { uri ->
            binding.ibProofUpload.setImageURI(uri)
        }
        binding.btnUploadBukti.isEnabled = true
    }

    private fun uploadProofPayment() {
        val uri = currentImageUri
        if (uri == null) {
            showToast("Silakan pilih gambar terlebih dahulu")
            return
        }

        if (!isValidImageExtension(this, uri)) {
            showToast("Format file tidak didukung. Gunakan JPG, JPEG, PNG, atau GIF")
            return
        }

        val sharedPrefToken = getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token == null || idOrder == null || idOrder == 0) {
            showToast("Token atau ID pesanan tidak ditemukan")
            return
        }

        val imageFile = uriToFile(uri, this)
        val extension = getFileExtension(this, uri)
        val mimeType = getMimeType(extension)

        val requestImageFile = imageFile.asRequestBody(mimeType.toMediaType())
        val multipartBody = MultipartBody.Part.createFormData(
            "gambar",
            imageFile.name,
            requestImageFile
        )

        // Panggil ViewModel untuk upload
        proofUploadViewModel.uploadProofOfPayment("Bearer $token", idOrder!!, multipartBody)
    }

    private fun getFileExtension(context: Context, uri: Uri): String {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)

        return when (mimeType) {
            "image/jpeg" -> ".jpg"
            "image/jpg" -> ".jpg"
            "image/png" -> ".png"
            "image/gif" -> ".gif"
            else -> ".jpg"
        }
    }

    private fun getMimeType(extension: String): String {
        return when (extension.lowercase()) {
            ".jpg", ".jpeg" -> "image/jpeg"
            ".png" -> "image/png"
            ".gif" -> "image/gif"
            else -> "image/jpeg"
        }
    }

    private fun createCustomTempFile(context: Context, extension: String = ".jpg"): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val filesDir = context.externalCacheDir
        return File.createTempFile(timeStamp, extension, filesDir)
    }

    private fun uriToFile(imageUri: Uri, context: Context): File {
        val extension = getFileExtension(context, imageUri)
        val myFile = createCustomTempFile(context, extension)
        val inputStream = context.contentResolver.openInputStream(imageUri) as InputStream
        val outputStream = FileOutputStream(myFile)
        val buffer = ByteArray(1024)
        var length: Int
        while (inputStream.read(buffer).also { length = it } > 0) {
            outputStream.write(buffer, 0, length)
        }
        outputStream.close()
        inputStream.close()
        return myFile
    }

    private fun displayUploadedImage(imageUrl: String?) {
        if (imageUrl.isNullOrEmpty()) {
            showToast("URL gambar tidak ditemukan")
            return
        }

        binding.ibProofUpload.load(BASE_URL + "images/" + imageUrl) {
            placeholder(R.drawable.default_foto)
            error(R.drawable.error_image)
            crossfade(true)
        }

        Log.d("ProofUploadActivity", "Image URL: $imageUrl")
    }

    private fun isValidImageExtension(context: Context, uri: Uri): Boolean {
        val allowedExtensions = setOf(".jpg", ".jpeg", ".png", ".gif")
        val extension = getFileExtension(context, uri)
        return allowedExtensions.contains(extension.lowercase())
    }

//    private fun showEmptyState() {
//        binding.ibProofUpload.setImageResource(R.drawable.placeholder)
//        binding.btnUploadBukti.visibility = View.VISIBLE
//        binding.btnUploadBukti.text = "Upload Bukti Transfer"
//        binding.btnUploadBukti.isEnabled = false
//    }

    private fun formatRupiah(harga: Int): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        return formatter.format(harga)
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnUploadBukti.isEnabled = !isLoading
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRAIDORDER = "extra_id_order"
    }
}
