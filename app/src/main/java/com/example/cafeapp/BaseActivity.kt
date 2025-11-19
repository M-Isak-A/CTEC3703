package com.example.cafeapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

open class BaseActivity : AppCompatActivity() {

    private val TIMEOUT = 600_000L   // 10 minutes

    private val handler = Handler(Looper.getMainLooper())

    private val logoutRunnable = Runnable {
        FirebaseAuth.getInstance().signOut()

        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        resetTimer()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(logoutRunnable)
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        resetTimer()
        return super.dispatchTouchEvent(ev)
    }

    private fun resetTimer() {
        handler.removeCallbacks(logoutRunnable)
        handler.postDelayed(logoutRunnable, TIMEOUT)
    }
}
