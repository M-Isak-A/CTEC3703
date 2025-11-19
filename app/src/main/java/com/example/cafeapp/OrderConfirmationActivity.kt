package com.example.cafeapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.google.android.material.button.MaterialButton
import com.example.cafeapp.firestore.FirestoreRepository
import kotlinx.coroutines.*

class OrderConfirmationActivity : BaseActivity() {

    private lateinit var txtStatus: TextView
    private lateinit var txtTotal: TextView
    private var orderId: String = ""
    private var lastStatus: String = "Pending"

    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_confirmation)

        orderId = intent.getStringExtra("orderId") ?: ""
        val total = intent.getDoubleExtra("total", 0.0)

        txtStatus = findViewById(R.id.txtConfirmStatus)
        txtTotal = findViewById(R.id.txtConfirmTotal)

        txtStatus.text = "Status: Pending"
        txtTotal.text = "Total: £${String.format("%.2f", total)}"

        // 🔥 REALTIME listener from Firestore
        FirestoreRepository.listenToOrderStatus(orderId) { newStatus ->
            txtStatus.text = "Status: $newStatus"

            if (newStatus != lastStatus) {
                sendNotification(newStatus)
                lastStatus = newStatus
            }
        }

        // 🔥 AUTO-UPDATE AFTER 10 SECONDS (simulate order update)
        scope.launch {
            delay(10_000)
            FirestoreRepository.updateOrderStatus(orderId, "Ready")
        }

        findViewById<MaterialButton>(R.id.btnReturnToMenu).setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }

        findViewById<MaterialButton>(R.id.btnLeaveFeedback).setOnClickListener {
            startActivity(Intent(this, FeedbackActivity::class.java))
        }

        createNotificationChannel()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    // Notification channel setup (required on Android 8+)
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "order_updates",
                "Order Updates",
                NotificationManager.IMPORTANCE_HIGH
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    // Show notification when status changes
    private fun sendNotification(status: String) {
        val notification = NotificationCompat.Builder(this, "order_updates")
            .setContentTitle("Order Updated")
            .setContentText("Your order status is now: $status")
            .setSmallIcon(R.drawable.ic_notification) // make sure you have this icon
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, notification)
    }
}
