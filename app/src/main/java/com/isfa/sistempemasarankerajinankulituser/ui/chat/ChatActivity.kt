package com.isfa.sistempemasarankerajinankulituser.ui.chat

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulituser.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulituser.data.response.MessagesItemGetChat
import com.isfa.sistempemasarankerajinankulituser.data.response.PusherChatData
import com.isfa.sistempemasarankerajinankulituser.databinding.ActivityChatBinding
import com.isfa.sistempemasarankerajinankulituser.ui.ViewModelFactory
import com.isfa.sistempemasarankerajinankulituser.ui.detailproduct.DetailProductViewModel
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var chatViewModel: ChatViewModel
    private lateinit var pusher: Pusher

    private var orderId: Int = 0
    private var currentUserId: Int = 0
    private var token: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        // Setup back button
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Ambil token dari SharedPreferences
        val sharedPrefToken = getSharedPreferences("TokenUserPref", Context.MODE_PRIVATE)
        token = sharedPrefToken.getString("token", null)

        // Ambil user ID dari SharedPreferences
        val sharedPrefUser = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        currentUserId = sharedPrefUser.getInt("user_id", 0)

        // Ambil order ID dari intent
        orderId = intent.getIntExtra(EXTRAIDORDER, 0)

        Log.d(TAG, "======================")
        Log.d(TAG, "Current User ID: $currentUserId")
        Log.d(TAG, "Order ID: $orderId")
        Log.d(TAG, "======================")

        if (token == null) {
            showToast("Token tidak ditemukan")
            finish()
            return
        }

        if (orderId == 0) {
            showToast("Order ID tidak valid")
            finish()
            return
        }

        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupPusher()
        setupSendButton()

        // Load pesan awal
        chatViewModel.loadChatMessages("Bearer $token", orderId)
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        chatViewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(currentUserId)
        binding.rvChatLog.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity)
            adapter = chatAdapter
        }
    }

    private fun setupObservers() {
        // Observe chat messages
        chatViewModel.chatMessages.observe(this) { messages ->
            chatAdapter.setMessages(messages)

            // Scroll ke pesan terakhir
            if (!messages.isNullOrEmpty()) {
                binding.rvChatLog.scrollToPosition(messages.size - 1)
            }
        }

        // Observe loading state
        chatViewModel.loading.observe(this) { isLoading ->
            binding.btnSend.isEnabled = !isLoading
        }

        // Observe error
        chatViewModel.error.observe(this) { errorMessage ->
            errorMessage?.let {
                showToast(it)
                chatViewModel.clearError()
            }
        }

        // Observe send message success
        chatViewModel.sendMessageSuccess.observe(this) { status ->
            status?.let {
                if (it == "message sent" || it.contains("success", ignoreCase = true)) {
                    binding.etMessage.text?.clear()

                    // TAMBAHKAN: Reload chat messages setelah berhasil kirim
                    if (token != null) {
                        chatViewModel.loadChatMessages("Bearer $token", orderId)
                    }

                    Log.d(TAG, "Message sent successfully, reloading chat...")
                } else {
                    showToast("Gagal mengirim pesan: $it")
                }
                chatViewModel.resetSendMessageSuccess()
            }
        }
    }

    private fun setupPusher() {
        val options = PusherOptions()
        options.setCluster("ap1")

        pusher = Pusher("5c6634e7321440ff7208", options)

        // Subscribe ke channel user sendiri untuk terima pesan dari admin
        val channel = pusher.subscribe("chat_channel_$currentUserId")

        // Listen event new_message
        channel.bind("new_message") { event ->
            runOnUiThread {
                try {
                    val gson = Gson()
                    val pusherData = gson.fromJson(event.data, PusherChatData::class.java)

                    // Validasi apakah pesan untuk order ini
                    if (pusherData.orderId == orderId) {
                        // Reload chat messages untuk dapat data lengkap
                        if (token != null) {
                            chatViewModel.loadChatMessages("Bearer $token", orderId)
                        }

                        Log.d(TAG, "Pesan baru dari Pusher: ${pusherData.message}")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing pusher message: ${e.message}")
                }
            }
        }

        pusher.connect()

        Log.d(TAG, "Pusher connected to channel: chat_channel_$currentUserId")
    }

    private fun setupSendButton() {
        binding.btnSend.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()

            if (message.isNotEmpty()) {
                if (token != null) {
                    chatViewModel.sendMessage("Bearer $token", orderId, message)
                } else {
                    showToast("Token tidak ditemukan")
                }
            } else {
                showToast("Pesan tidak boleh kosong")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (::pusher.isInitialized) {
                pusher.disconnect()
                Log.d(TAG, "Pusher disconnected")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error disconnecting Pusher: ${e.message}")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "ChatActivity"
        const val EXTRAIDORDER = "extra_id_order"
    }
}