package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase



class MainActivity : AppCompatActivity() {

    private val auth by lazy { Firebase.auth }
    private lateinit var googleClient: GoogleSignInClient

    private lateinit var btnLogin: MaterialButton
    private lateinit var btnRegister: MaterialButton
    private lateinit var emailInput: TextInputEditText
    private lateinit var passwordInput: TextInputEditText
    private lateinit var regEmail: TextInputEditText
    private lateinit var regPassword: TextInputEditText

    // Launcher for Google sign-in
    private val googleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            auth.signInWithCredential(credential)
                .addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        toast("Logged in with Google as ${auth.currentUser?.email}")
                        goToMenu()
                    } else {
                        toast("Google auth failed: ${authTask.exception?.localizedMessage}")
                        Log.e("AUTH", "Google credential failed", authTask.exception)
                    }
                }
        } catch (e: ApiException) {
            toast("Google sign-in canceled or failed")
            Log.e("AUTH", "Google sign-in error", e)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        regEmail = findViewById(R.id.regEmail)
        regPassword = findViewById(R.id.regPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)

        // Email/password login
        btnLogin.setOnClickListener {
            val email = emailInput.text?.toString()?.trim().orEmpty()
            val password = passwordInput.text?.toString().orEmpty()
            if (email.isEmpty() || password.isEmpty()) {
                toast("Please enter email and password")
                return@setOnClickListener
            }
            toast("Logging in…")
            setLoading(btnLogin, true)
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    setLoading(btnLogin, false)
                    if (task.isSuccessful) {
                        toast("Logged in as ${auth.currentUser?.email}")
                        goToMenu()
                    } else {
                        toast("Login failed: ${task.exception?.localizedMessage ?: "Unknown error"}")
                    }
                }
        }

        // Email/password register
        btnRegister.setOnClickListener {
            val email = regEmail.text?.toString()?.trim().orEmpty()
            val password = regPassword.text?.toString().orEmpty()
            if (email.isEmpty() || password.length < 6) {
                toast("Enter email and 6+ char password")
                return@setOnClickListener
            }
            toast("Registering…")
            setLoading(btnRegister, true)
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    setLoading(btnRegister, false)
                    if (task.isSuccessful) {
                        toast("Registered: ${task.result?.user?.email}")
                    } else {
                        toast("Register failed: ${task.exception?.localizedMessage ?: "Unknown error"}")
                    }
                }
        }

        // Google client (uses string generated from google-services.json)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleClient = GoogleSignIn.getClient(this, gso)
    }

    // Called by android:onClick in XML
    fun onGoogleClicked(@Suppress("UNUSED_PARAMETER") v: View) {
        toast("Opening Google…")
        googleLauncher.launch(googleClient.signInIntent)
    }

    fun onFacebookClicked(@Suppress("UNUSED_PARAMETER") v: View) {
        toast("Facebook sign-in not set up yet")
        // TODO: implement after creating a Facebook developer app and enabling in Firebase
    }

    fun onTwitterClicked(@Suppress("UNUSED_PARAMETER") v: View) {
        toast("Twitter sign-in not set up yet")
        // TODO: implement after creating a Twitter developer app and enabling in Firebase
    }

    override fun onStart() {
        super.onStart()
        Firebase.auth.currentUser?.let { goToMenu() }
    }

    private fun goToMenu() {
        startActivity(Intent(this, MenuActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private fun setLoading(button: MaterialButton, loading: Boolean) {
        button.isEnabled = !loading
        button.alpha = if (loading) 0.6f else 1f
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
