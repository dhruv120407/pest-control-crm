package com.example.pestcontrolapp.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.pestcontrolapp.databinding.ActivitySplashBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val handler = Handler(Looper.getMainLooper())
    private val routeRunnable = Runnable {
        val target = if (FirebaseHelper.isLoggedIn()) {
            CustomerDashboardActivity::class.java
        } else {
            MainActivity::class.java
        }
        startActivity(Intent(this, target))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        handler.postDelayed(routeRunnable, 650L)
    }

    override fun onDestroy() {
        handler.removeCallbacks(routeRunnable)
        super.onDestroy()
    }
}
