package com.example.pestcontrolapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pestcontrolapp.databinding.ActivityMainBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper
import com.example.pestcontrolapp.utils.ValidationUtils

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // If already logged in, go straight to dashboard.
        if (FirebaseHelper.isLoggedIn()) {
            navigateToDashboard()
            return
        }

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = binding.etLoginEmail.text.toString().trim()
        val password = binding.etLoginPassword.text.toString()

        if (!ValidationUtils.isNotEmpty(binding.etLoginEmail, binding.etLoginEmailLayout, "Email")) return
        if (!ValidationUtils.isValidEmail(binding.etLoginEmail, binding.etLoginEmailLayout)) return
        if (!ValidationUtils.isNotEmpty(binding.etLoginPassword, binding.etLoginPasswordLayout, "Password")) return

        binding.progressLogin.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        FirebaseHelper.signIn(email, password, object : FirebaseHelper.AuthListener {
            override fun onSuccess(uid: String) {
                binding.progressLogin.visibility = View.GONE
                binding.btnLogin.isEnabled = true
                navigateToDashboard()
            }

            override fun onError(message: String) {
                binding.progressLogin.visibility = View.GONE
                binding.btnLogin.isEnabled = true
                Toast.makeText(this@MainActivity, "Login failed: $message", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun navigateToDashboard() {
        startActivity(Intent(this, CustomerDashboardActivity::class.java))
        finish()
    }
}
