package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

import com.google.firebase.ktx.Firebase
// Optional Firestore (uncomment if you enable Firestore and add the dependency)
// import com.google.firebase.firestore.ktx.firestore

class CartActivity : AppCompatActivity() {

    // private val db by lazy { Firebase.firestore }

    private lateinit var qty1: TextView
    private lateinit var qty2: TextView
    private lateinit var qty3: TextView
    private lateinit var totalTxt: TextView

    private fun refresh() {
        qty1.text = CartRepository.qty("cap").toString()
        qty2.text = CartRepository.qty("cake").toString()
        qty3.text = CartRepository.qty("tea").toString()
        totalTxt.text = "£" + String.format("%.2f", CartRepository.total())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        qty1 = findViewById(R.id.txtQty1)
        qty2 = findViewById(R.id.txtQty2)
        qty3 = findViewById(R.id.txtQty3)
        totalTxt = findViewById(R.id.txtTotal)

        findViewById<MaterialButton>(R.id.btnPlus1).setOnClickListener { CartRepository.add("cap"); refresh() }
        findViewById<MaterialButton>(R.id.btnMinus1).setOnClickListener { CartRepository.dec("cap"); refresh() }
        findViewById<TextView>(R.id.remove1).setOnClickListener { CartRepository.remove("cap"); refresh() }

        findViewById<MaterialButton>(R.id.btnPlus2).setOnClickListener { CartRepository.add("cake"); refresh() }
        findViewById<MaterialButton>(R.id.btnMinus2).setOnClickListener { CartRepository.dec("cake"); refresh() }
        findViewById<TextView>(R.id.remove2).setOnClickListener { CartRepository.remove("cake"); refresh() }

        findViewById<MaterialButton>(R.id.btnPlus3).setOnClickListener { CartRepository.add("tea"); refresh() }
        findViewById<MaterialButton>(R.id.btnMinus3).setOnClickListener { CartRepository.dec("tea"); refresh() }
        findViewById<TextView>(R.id.remove3).setOnClickListener { CartRepository.remove("tea"); refresh() }

        findViewById<MaterialButton>(R.id.btnCheckout).setOnClickListener {
            if (CartRepository.total() <= 0.0) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- Optional: Save order to Firestore ---
            // val user = Firebase.auth.currentUser
            // if (user == null) {
            //     Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
            //     startActivity(Intent(this, ProfileActivity::class.java))
            //     return@setOnClickListener
            // }
            // val order = hashMapOf(
            //     "uid" to user.uid,
            //     "lines" to CartRepository.snapshot().map {
            //         mapOf("id" to it.item.id, "name" to it.item.name, "price" to it.item.price, "qty" to it.qty)
            //     },
            //     "total" to CartRepository.total(),
            //     "createdAt" to com.google.firebase.Timestamp.now()
            // )
            // db.collection("orders").add(order)
            //     .addOnFailureListener { e -> Toast.makeText(this, "Failed to save order: ${e.message}", Toast.LENGTH_SHORT).show() }

            startActivity(Intent(this, OrderConfirmationActivity::class.java).apply {
                putExtra("total", CartRepository.total())
            })
        }

        refresh()
    }
}
