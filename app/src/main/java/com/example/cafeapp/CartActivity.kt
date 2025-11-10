package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.util.Locale

class CartActivity : AppCompatActivity() {

    // Item rows (cards) so we can hide/show them
    private lateinit var row1: LinearLayout
    private lateinit var row2: LinearLayout
    private lateinit var row3: LinearLayout

    // Qty labels
    private lateinit var qty1: TextView
    private lateinit var qty2: TextView
    private lateinit var qty3: TextView

    // Total + footer checkout
    private lateinit var totalTxt: TextView
    private lateinit var btnCheckout: MaterialButton

    // Empty state
    private lateinit var emptyState: LinearLayout
    private lateinit var btnContinueShopping: MaterialButton

    private fun refresh() {
        // update qty text
        qty1.text = CartRepository.qty("cap").toString()
        qty2.text = CartRepository.qty("cake").toString()
        qty3.text = CartRepository.qty("tea").toString()

        // show/hide each row
        row1.visibility = if (CartRepository.qty("cap") > 0) View.VISIBLE else View.GONE
        row2.visibility = if (CartRepository.qty("cake") > 0) View.VISIBLE else View.GONE
        row3.visibility = if (CartRepository.qty("tea") > 0) View.VISIBLE else View.GONE

        // total
        totalTxt.text = "£" + String.format(Locale.UK, "%.2f", CartRepository.total())

        val isEmpty = CartRepository.total() <= 0.0
        emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        btnCheckout.isEnabled = !isEmpty

        // if user removed the last item while already on cart, return to menu
        if (isEmpty) {
            // show a quick message and go back to products
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        // find views
        row1 = findViewById(R.id.rowItem1)
        row2 = findViewById(R.id.rowItem2)
        row3 = findViewById(R.id.rowItem3)

        qty1 = findViewById(R.id.txtQty1)
        qty2 = findViewById(R.id.txtQty2)
        qty3 = findViewById(R.id.txtQty3)

        totalTxt = findViewById(R.id.txtTotal)
        btnCheckout = findViewById(R.id.btnCheckout)

        emptyState = findViewById(R.id.emptyState)
        btnContinueShopping = findViewById(R.id.btnContinueShopping)

        // item 1 (Cappuccino)
        findViewById<MaterialButton>(R.id.btnPlus1).setOnClickListener { CartRepository.add("cap"); refresh() }
        findViewById<MaterialButton>(R.id.btnMinus1).setOnClickListener { CartRepository.dec("cap"); refresh() }
        findViewById<TextView>(R.id.remove1).setOnClickListener { CartRepository.remove("cap"); refresh() }

        // item 2 (Cake)
        findViewById<MaterialButton>(R.id.btnPlus2).setOnClickListener { CartRepository.add("cake"); refresh() }
        findViewById<MaterialButton>(R.id.btnMinus2).setOnClickListener { CartRepository.dec("cake"); refresh() }
        findViewById<TextView>(R.id.remove2).setOnClickListener { CartRepository.remove("cake"); refresh() }

        // item 3 (Tea)
        findViewById<MaterialButton>(R.id.btnPlus3).setOnClickListener { CartRepository.add("tea"); refresh() }
        findViewById<MaterialButton>(R.id.btnMinus3).setOnClickListener { CartRepository.dec("tea"); refresh() }
        findViewById<TextView>(R.id.remove3).setOnClickListener { CartRepository.remove("tea"); refresh() }

        // checkout
        btnCheckout.setOnClickListener {
            if (CartRepository.total() <= 0.0) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startActivity(Intent(this, OrderConfirmationActivity::class.java).apply {
                putExtra("total", CartRepository.total())
            })
        }

        // empty state button
        btnContinueShopping.setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }

        refresh()
    }
}
