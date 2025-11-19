package com.example.cafeapp.firestore

import com.example.cafeapp.models.Customer
import com.example.cafeapp.models.Order
import com.example.cafeapp.models.OrderItem
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object FirestoreRepository {

    private val uid: String?
        get() = Firebase.auth.currentUser?.uid

    // Firestore instance without static-context warnings
    private val db get() = Firebase.firestore

    // -------- CUSTOMER PROFILE --------

    suspend fun createCustomer(name: String, email: String, phone: String) {
        val userId = uid ?: return
        val customer = Customer(
            uid = userId,
            name = name,
            email = email,
            phone = phone
        )

        db.collection("customers")
            .document(userId)
            .set(customer)
            .await()
    }

    suspend fun loadCustomer(): Customer? {
        val userId = uid ?: return null

        val snap = db.collection("customers")
            .document(userId)
            .get()
            .await()

        return snap.toObject(Customer::class.java)
    }

    suspend fun updateCustomer(name: String, phone: String) {
        val userId = uid ?: return

        val data = mapOf(
            "name" to name,
            "phone" to phone
        )

        db.collection("customers")
            .document(userId)
            .update(data)
            .await()
    }

    // -------- ORDERS --------

    suspend fun saveOrder(order: Order, items: List<OrderItem>) {
        val userId = uid ?: return

        val orderData = mapOf(
            "orderId" to order.orderId,
            "total" to order.total,
            "timestamp" to com.google.firebase.Timestamp.now(),
            "customerId" to userId,
            "status" to order.status
        )

        // Save main order doc
        db.collection("orders")
            .document(order.orderId)
            .set(orderData)
            .await()

        // Save items in subcollection
        val itemsRef = db.collection("orders")
            .document(order.orderId)
            .collection("items")

        for (item in items) {
            itemsRef.document(item.itemId)
                .set(item)
                .await()
        }
    }

    // Realtime listener for order status
    fun listenToOrderStatus(orderId: String, onChange: (String) -> Unit) {
        db.collection("orders")
            .document(orderId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val status = snapshot.getString("status") ?: "Pending"
                    onChange(status)
                }
            }
    }

    // Update status (called after 10 sec OR admin changes)
    suspend fun updateOrderStatus(orderId: String, status: String) {
        db.collection("orders")
            .document(orderId)
            .update("status", status)
            .await()
    }
}
