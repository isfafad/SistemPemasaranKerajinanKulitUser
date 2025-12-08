package com.isfa.sistempemasarankerajinankulituser.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.isfa.sistempemasarankerajinankulituser.MainActivity
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.ui.detailproduct.DetailProductActivity

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token: $token")
        // Nanti kirim token ini ke backend
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCM", "Message received from: ${message.from}")
        Log.d("FCM", "Title: ${message.notification?.title}")
        Log.d("FCM", "Body: ${message.notification?.body}")

        // Tampilkan notifikasi
        message.notification?.let {
            showNotification(it.title ?: "", it.body ?: "", message.data)
        }
    }

   private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "product_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Produk Baru",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi untuk produk baru"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Cek apakah user sudah login
        val sharedPrefToken = getSharedPreferences("TokenUserPref", MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        val intent = if (!token.isNullOrEmpty()) {
            // User sudah login, buka DetailProductActivity
            Intent(this, DetailProductActivity::class.java).apply {
                putExtra(DetailProductActivity.EXTRAIDPRODUCT, data["product_id"]?.toIntOrNull() ?: 0)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
        } else {
            // User belum login, buka MainActivity (atau LoginActivity)
            Intent(this, MainActivity::class.java).apply {
                putExtra("from_notification", true)
                putExtra("product_id", data["product_id"]?.toIntOrNull() ?: 0)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(R.drawable.logo_psa)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        Log.d("FCM", "Notification displayed")
    }
}