package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val btnSelect1 = findViewById<MaterialButton>(R.id.btnSelect1)
        val btnSelect2 = findViewById<MaterialButton>(R.id.btnSelect2)
        val btnSelect3 = findViewById<MaterialButton>(R.id.btnSelect3)

        fun added(name: String) = Toast.makeText(this, "$name added to cart", Toast.LENGTH_SHORT).show()

        btnSelect1.setOnClickListener { CartRepository.add("cap");  added("Cappuccino") }
        btnSelect2.setOnClickListener { CartRepository.add("cake"); added("Chocolate Cake") }
        btnSelect3.setOnClickListener { CartRepository.add("tea");  added("Iced Tea") }

        // Top bar icons
        findViewById<ImageButton>(R.id.btnTopCart).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
        findViewById<ImageButton>(R.id.btnTopAccount).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Bottom nav
        findViewById<ImageButton>(R.id.navHome).setOnClickListener {
            // already here
            Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show()
        }
        findViewById<ImageButton>(R.id.navOrders).setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
        findViewById<ImageButton>(R.id.BottombtnAccount).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
