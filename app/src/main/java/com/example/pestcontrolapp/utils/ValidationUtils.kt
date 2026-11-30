package com.example.pestcontrolapp.utils

import android.widget.EditText
import com.google.android.material.textfield.TextInputLayout

object ValidationUtils {

    fun isNotEmpty(view: EditText, layout: TextInputLayout, fieldName: String): Boolean {
        val text = view.text.toString().trim()
        if (text.isBlank()) {
            layout.error = "$fieldName is required"
            view.requestFocus()
            return false
        }
        layout.error = null
        return true
    }

    fun isValidEmail(view: EditText, layout: TextInputLayout): Boolean {
        val email = view.text.toString().trim()
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layout.error = "Enter a valid email address"
            view.requestFocus()
            return false
        }
        layout.error = null
        return true
    }

    fun isValidPhone(view: EditText, layout: TextInputLayout): Boolean {
        val phone = view.text.toString().trim()
        val digits = phone.filter { it.isDigit() }
        val allowedChars = phone.all { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }
        if (!allowedChars || digits.length < 10 || digits.length > 15) {
            layout.error = "Enter a valid phone number (10-15 digits)"
            view.requestFocus()
            return false
        }
        layout.error = null
        return true
    }

    fun isValidPincode(view: EditText, layout: TextInputLayout): Boolean {
        val pincode = view.text.toString().trim()
        if (pincode.length !in 4..10 || !pincode.all { it.isDigit() }) {
            layout.error = "Enter a valid pincode (4-10 digits)"
            view.requestFocus()
            return false
        }
        layout.error = null
        return true
    }

    fun isValidPassword(view: EditText, layout: TextInputLayout): Boolean {
        val pass = view.text.toString()
        if (pass.length < 6) {
            layout.error = "Password must be at least 6 characters"
            view.requestFocus()
            return false
        }
        layout.error = null
        return true
    }

    fun passwordsMatch(pass: EditText, confirm: EditText, layout: TextInputLayout): Boolean {
        if (pass.text.toString() != confirm.text.toString()) {
            layout.error = "Passwords do not match"
            confirm.requestFocus()
            return false
        }
        layout.error = null
        return true
    }
}
