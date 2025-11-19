package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.cafeapp.firestore.FirestoreRepository
import com.example.cafeapp.models.Order
import com.example.cafeapp.models.OrderItem
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class CartActivity : BaseActivity() {

    private lateinit var row1: LinearLayout
    private lateinit var row2: LinearLayout
    private lateinit var row3: LinearLayout

    private lateinit var qty1: TextView
    private lateinit var qty2: TextView
    private lateinit var qty3: TextView

    private lateinit var txtTotal: TextView
    private lateinit var btnCheckout: MaterialButton

    private lateinit var emptyState: LinearLayout
    private lateinit var btnContinueShopping: MaterialButton

    private fun refresh() {
        qty1.text = CartRepository.qty("cap").toString()
        qty2.text = CartRepository.qty("cake").toString()
        qty3.text = CartRepository.qty("tea").toString()

        row1.visibility = if (CartRepository.qty("cap") > 0) View.VISIBLE else View.GONE
        row2.visibility = if (CartRepository.qty("cake") > 0) View.VISIBLE else View.GONE
        row3.visibility = if (CartRepository.qty("tea") > 0) View.VISIBLE else View.GONE

        txtTotal.text = "£" + String.format(Locale.UK, "%.2f", CartRepository.total())

        val empty = CartRepository.total() <= 0.0
        emptyState.visibility = if (empty) View.VISIBLE else View.GONE
        btnCheckout.isEnabled = !empty
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        row1 = findViewById(R.id.rowItem1)
        row2 = findViewById(R.id.rowItem2)
        row3 = findViewById(R.id.rowItem3)

        qty1 = findViewById(R.id.txtQty1)
        qty2 = findViewById(R.id.txtQty2)
        qty3 = findViewById(R.id.txtQty3)

        txtTotal = findViewById(R.id.txtTotal)
        btnCheckout = findViewById(R.id.btnCheckout)

        emptyState = findViewById(R.id.emptyState)
        btnContinueShopping = findViewById(R.id.btnContinueShopping)

        findViewById<MaterialButton>(R.id.btnPlus1).setOnClickListener {
            CartRepository.add("cap")
            refresh()
        }
        findViewById<MaterialButton>(R.id.btnMinus1).setOnClickListener {
            CartRepository.dec("cap")
            refresh()
        }
        findViewById<TextView>(R.id.remove1).setOnClickListener {
            CartRepository.remove("cap")
            refresh()
        }

        findViewById<MaterialButton>(R.id.btnPlus2).setOnClickListener {
            CartRepository.add("cake")
            refresh()
        }
        findViewById<MaterialButton>(R.id.btnMinus2).setOnClickListener {
            CartRepository.dec("cake")
            refresh()
        }
        findViewById<TextView>(R.id.remove2).setOnClickListener {
            CartRepository.remove("cake")
            refresh()
        }

        findViewById<MaterialButton>(R.id.btnPlus3).setOnClickListener {
            CartRepository.add("tea")
            refresh()
        }
        findViewById<MaterialButton>(R.id.btnMinus3).setOnClickListener {
            CartRepository.dec("tea")
            refresh()
        }
        findViewById<TextView>(R.id.remove3).setOnClickListener {
            CartRepository.remove("tea")
            refresh()
        }

        btnCheckout.setOnClickListener {
            val total = CartRepository.total()
            if (total <= 0.0) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val orderId = System.currentTimeMillis().toString()
            val order = Order(orderId = orderId, total = total)

            val items = CartRepository.snapshot().map {
                OrderItem(
                    itemId = it.item.id,
                    name = it.item.name,
                    price = it.item.price,
                    qty = it.qty
                )
            }

            CoroutineScope(Dispatchers.Main).launch {
                FirestoreRepository.saveOrder(order, items)

                startActivity(
                    Intent(this@CartActivity, OrderConfirmationActivity::class.java).apply {
                        putExtra("orderId", orderId)
                        putExtra("total", total)
                    }
                )

                CartRepository.clear()
            }
        }

        btnContinueShopping.setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }

        refresh()
    }
}
