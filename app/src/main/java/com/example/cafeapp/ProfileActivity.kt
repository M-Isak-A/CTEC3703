package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val user = Firebase.auth.currentUser
        findViewById<TextView>(R.id.txtName).text = user?.displayName ?: "—"
        findViewById<TextView>(R.id.txtEmail).text = user?.email ?: "—"
    }

    // Bound from XML via android:onClick="onLogoutClicked"
    fun onLogoutClicked(@Suppress("UNUSED_PARAMETER") v: View) {
        Firebase.auth.signOut()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()

        // Return to login and remove this screen from the back stack entirely
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
