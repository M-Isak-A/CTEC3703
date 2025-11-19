package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cafeapp.firestore.FirestoreRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private val auth by lazy { Firebase.auth }
    private val scope = CoroutineScope(Dispatchers.Main)

    private lateinit var btnLogin: MaterialButton
    private lateinit var btnRegister: MaterialButton

    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText

    private lateinit var regEmail: TextInputEditText
    private lateinit var regPassword: TextInputEditText
    private lateinit var regName: TextInputEditText
    private lateinit var regPhone: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Login inputs
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)

        // Register inputs
        regEmail = findViewById(R.id.regEmail)
        regPassword = findViewById(R.id.regPassword)
        regName = findViewById(R.id.regName)
        regPhone = findViewById(R.id.regPhone)

        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)

        // LOGIN
        btnLogin.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                toast("Enter email & password")
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    toast("Logged in")
                    goToMenu()
                }
                .addOnFailureListener {
                    toast("Login failed: ${it.message}")
                }
        }

        // REGISTER
        btnRegister.setOnClickListener {
            val name = regName.text.toString().trim()
            val email = regEmail.text.toString().trim()
            val phone = regPhone.text.toString().trim()
            val password = regPassword.text.toString()

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.length < 6) {
                toast("Fill all fields (password min 6 chars)")
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    scope.launch {
                        // save customer
                        FirestoreRepository.createCustomer(name, email, phone)

                        toast("Account created!")
                        goToMenu()
                    }
                }
                .addOnFailureListener {
                    toast("Register failed: ${it.message}")
                }
        }
    }

    override fun onStart() {
        super.onStart()
        if (Firebase.auth.currentUser != null)
            goToMenu()
    }

    private fun goToMenu() {
        startActivity(Intent(this, MenuActivity::class.java))
        finish()
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
