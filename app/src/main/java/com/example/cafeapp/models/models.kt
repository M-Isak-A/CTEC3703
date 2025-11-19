package com.example.cafeapp.models

// Basic customer profile stored in Firestore ("customers" collection)
data class Customer(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = ""
)

// Order summary stored in Firestore ("orders" collection)
data class Order(
    val orderId: String = "",
    val total: Double = 0.0,
    val userId: String = "",
    val status: String = "Pending",
    val timestamp: Long = System.currentTimeMillis()
)

// Each item inside an order ("orders/{orderId}/items" subcollection)
data class OrderItem(
    val itemId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val qty: Int = 0
)

// Feedback document ("feedback" collection)
data class Feedback(
    val rating: Int = 0,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
// UI cart model (not stored in Firestore)
data class CartItem(
    val name: String,
    val price: Double,
    val imageRes: Int,
    var quantity: Int = 0
)
