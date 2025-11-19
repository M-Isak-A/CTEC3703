package com.example.cafeapp

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.auth.ktx.auth

class FeedbackActivity : BaseActivity() {

    private lateinit var starButtons: List<ImageButton>
    private lateinit var etFeedback: EditText
    private val db = Firebase.firestore

    private var rating = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feedback)

        etFeedback = findViewById(R.id.etFeedback)

        val star1 = findViewById<ImageButton>(R.id.star1)
        val star2 = findViewById<ImageButton>(R.id.star2)
        val star3 = findViewById<ImageButton>(R.id.star3)
        val star4 = findViewById<ImageButton>(R.id.star4)
        val star5 = findViewById<ImageButton>(R.id.star5)
        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmitFeedback)

        starButtons = listOf(star1, star2, star3, star4, star5)

        star1.setOnClickListener { setRating(1) }
        star2.setOnClickListener { setRating(2) }
        star3.setOnClickListener { setRating(3) }
        star4.setOnClickListener { setRating(4) }
        star5.setOnClickListener { setRating(5) }

        btnSubmit.setOnClickListener {
            val comment = etFeedback.text.toString().trim()

            if (rating == 0 && comment.isEmpty()) {
                Toast.makeText(this, "Please give a rating or comment", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = hashMapOf(
                "userId" to (Firebase.auth.currentUser?.uid ?: "Guest"),
                "rating" to rating,
                "comment" to comment,
                "timestamp" to System.currentTimeMillis()
            )

            db.collection("feedback").add(data)
                .addOnSuccessListener {
                    Toast.makeText(this, "Thank you for your feedback!", Toast.LENGTH_LONG).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to submit", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun setRating(value: Int) {
        rating = value
        val selected = ContextCompat.getColor(this, R.color.star_selected)
        val unselected = ContextCompat.getColor(this, R.color.star_unselected)

        starButtons.forEachIndexed { index, btn ->
            val color = if (index < value) selected else unselected
            ImageViewCompat.setImageTintList(btn, android.content.res.ColorStateList.valueOf(color))
        }
    }
}
