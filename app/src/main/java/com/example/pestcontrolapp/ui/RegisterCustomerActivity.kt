package com.example.pestcontrolapp.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pestcontrolapp.R
import com.example.pestcontrolapp.databinding.ActivityRegisterCustomerBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper
import com.example.pestcontrolapp.model.Customer
import com.example.pestcontrolapp.utils.ValidationUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegisterCustomerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterCustomerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterCustomerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Register Customer"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupSpinners()
        setupDatePicker()

        binding.btnSaveCustomer.setOnClickListener {
            saveCustomer()
        }
    }

    private fun setupSpinners() {
        ArrayAdapter.createFromResource(
            this, R.array.pest_types, android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spPestType.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            this, R.array.infestation_levels, android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spInfestation.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            this, R.array.statuses, android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spStatus.adapter = adapter
        }
    }

    private fun setupDatePicker() {
        binding.etPreferredDate.setOnClickListener {
            val calendar = java.util.Calendar.getInstance()
            android.app.DatePickerDialog(
                this,
                R.style.ThemeOverlay_PestControlApp_DatePicker,
                { _, year, month, dayOfMonth ->
                    val selected = java.util.Calendar.getInstance()
                    selected.set(year, month, dayOfMonth)
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    binding.etPreferredDate.setText(sdf.format(selected.time))
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun saveCustomer() {
        // Validate
        if (!ValidationUtils.isNotEmpty(binding.etName, binding.etNameLayout, "Full name")) return
        if (!ValidationUtils.isNotEmpty(binding.etPhone, binding.etPhoneLayout, "Phone number")) return
        if (!ValidationUtils.isValidPhone(binding.etPhone, binding.etPhoneLayout)) return
        if (!ValidationUtils.isNotEmpty(binding.etEmail, binding.etEmailLayout, "Email")) return
        if (!ValidationUtils.isValidEmail(binding.etEmail, binding.etEmailLayout)) return
        if (!ValidationUtils.isNotEmpty(binding.etAddress, binding.etAddressLayout, "Address")) return
        if (!ValidationUtils.isNotEmpty(binding.etCity, binding.etCityLayout, "City")) return
        if (!ValidationUtils.isNotEmpty(binding.etPincode, binding.etPincodeLayout, "Pincode")) return
        if (!ValidationUtils.isValidPincode(binding.etPincode, binding.etPincodeLayout)) return

        val customer = Customer(
            fullName = binding.etName.text.toString().trim(),
            phone = binding.etPhone.text.toString().trim(),
            email = binding.etEmail.text.toString().trim(),
            address = binding.etAddress.text.toString().trim(),
            city = binding.etCity.text.toString().trim(),
            pincode = binding.etPincode.text.toString().trim(),
            pestType = binding.spPestType.selectedItem.toString(),
            infestationLevel = binding.spInfestation.selectedItem.toString(),
            preferredDate = binding.etPreferredDate.text.toString().trim(),
            notes = binding.etNotes.text.toString().trim(),
            status = binding.spStatus.selectedItem.toString()
        )

        if (!customer.hasRequiredFields()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressSave.visibility = View.VISIBLE
        binding.btnSaveCustomer.isEnabled = false

        FirebaseHelper.addCustomer(customer, object : FirebaseHelper.CustomerOperationListener {
            override fun onSuccess(customer: Customer?) {
                binding.progressSave.visibility = View.GONE
                binding.btnSaveCustomer.isEnabled = true
                Toast.makeText(this@RegisterCustomerActivity, "Customer registered successfully", Toast.LENGTH_SHORT).show()
                finish()
            }

            override fun onError(message: String) {
                binding.progressSave.visibility = View.GONE
                binding.btnSaveCustomer.isEnabled = true
                Toast.makeText(this@RegisterCustomerActivity, "Registration failed: $message", Toast.LENGTH_LONG).show()
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
