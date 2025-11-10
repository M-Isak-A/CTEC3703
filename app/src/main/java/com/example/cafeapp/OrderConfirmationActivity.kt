package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class OrderConfirmationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_confirmation)

        val total = intent.getDoubleExtra("total", 0.0)
        findViewById<TextView>(R.id.txtConfirmTotal).text = "£" + String.format("%.2f", total)

        findViewById<MaterialButton>(R.id.btnReturnToMenu).setOnClickListener {
            CartRepository.clear()
            startActivity(Intent(this, MenuActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            finish()
        }
    }
}
