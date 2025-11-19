package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import com.example.cafeapp.firestore.FirestoreRepository
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.*

class ProfileActivity : BaseActivity() {

    private val scope = CoroutineScope(Dispatchers.Main)

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnLogout: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)

        btnSave = findViewById(R.id.btnSave)
        btnLogout = findViewById(R.id.btnLogout)

        scope.launch {
            loadProfile()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                toast("Fill all fields")
                return@setOnClickListener
            }

            scope.launch {
                FirestoreRepository.updateCustomer(name, phone)
                toast("Profile updated")
            }
        }

        btnLogout.setOnClickListener {
            Firebase.auth.signOut()
            goToLogin()
        }
    }

    private fun goToLogin() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private suspend fun loadProfile() {
        val customer = FirestoreRepository.loadCustomer()
        if (customer != null) {
            etName.setText(customer.name)
            etEmail.setText(customer.email)
            etPhone.setText(customer.phone)
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
