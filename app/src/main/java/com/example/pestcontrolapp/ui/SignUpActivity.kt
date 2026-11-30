package com.example.pestcontrolapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pestcontrolapp.databinding.ActivitySignUpBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper
import com.example.pestcontrolapp.utils.ValidationUtils

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSignUp.setOnClickListener {
            attemptSignUp()
        }

        binding.tvHaveAccount.setOnClickListener {
            finish()
        }
    }

    private fun attemptSignUp() {
        val name = binding.etSignUpName.text.toString().trim()
        val email = binding.etSignUpEmail.text.toString().trim()
        val password = binding.etSignUpPassword.text.toString()
        val confirm = binding.etSignUpConfirmPassword.text.toString()

        if (!ValidationUtils.isNotEmpty(binding.etSignUpName, binding.etSignUpNameLayout, "Full name")) return
        if (!ValidationUtils.isNotEmpty(binding.etSignUpEmail, binding.etSignUpEmailLayout, "Email")) return
        if (!ValidationUtils.isValidEmail(binding.etSignUpEmail, binding.etSignUpEmailLayout)) return
        if (!ValidationUtils.isValidPassword(binding.etSignUpPassword, binding.etSignUpPasswordLayout)) return
        if (!ValidationUtils.passwordsMatch(binding.etSignUpPassword, binding.etSignUpConfirmPassword, binding.etSignUpConfirmPasswordLayout)) return

        binding.progressSignUp.visibility = View.VISIBLE
        binding.btnSignUp.isEnabled = false

        FirebaseHelper.signUp(email, password, object : FirebaseHelper.AuthListener {
            override fun onSuccess(uid: String) {
                binding.progressSignUp.visibility = View.GONE
                binding.btnSignUp.isEnabled = true
                Toast.makeText(this@SignUpActivity, "Account created successfully", Toast.LENGTH_SHORT).show()
                // Optionally store staff profile here.
                navigateToDashboard()
            }

            override fun onError(message: String) {
                binding.progressSignUp.visibility = View.GONE
                binding.btnSignUp.isEnabled = true
                Toast.makeText(this@SignUpActivity, "Sign up failed: $message", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, CustomerDashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
