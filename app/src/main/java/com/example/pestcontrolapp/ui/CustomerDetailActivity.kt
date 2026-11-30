package com.example.pestcontrolapp.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pestcontrolapp.R
import com.example.pestcontrolapp.databinding.ActivityCustomerDetailBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper
import com.example.pestcontrolapp.model.Customer

class CustomerDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerDetailBinding
    private var customer: Customer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Customer Details"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        customer = intent.getSerializableExtra("customer") as? Customer

        setupSpinners()

        binding.btnEdit.setOnClickListener {
            toggleEditMode(true)
        }

        binding.btnUpdate.setOnClickListener {
            updateCustomer()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirm()
        }

        if (customer != null) {
            populateUI(customer!!)
        } else {
            val id = intent.getStringExtra("customerId") ?: ""
            FirebaseHelper.getCustomer(id, object : FirebaseHelper.CustomerOperationListener {
                override fun onSuccess(customer: Customer?) {
                    this@CustomerDetailActivity.customer = customer
                    if (customer != null) populateUI(customer)
                }
                override fun onError(message: String) {
                    Toast.makeText(this@CustomerDetailActivity, "Error: $message", Toast.LENGTH_LONG).show()
                    finish()
                }
            })
        }
    }

    private fun setupSpinners() {
        ArrayAdapter.createFromResource(
            this, R.array.statuses, android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spStatus.adapter = adapter
        }
    }

    private fun populateUI(c: Customer) {
        binding.tvName.text = c.fullName
        binding.tvPhone.text = c.phone
        binding.tvEmail.text = c.email
        binding.tvAddress.text = "${c.address}, ${c.city} - ${c.pincode}"
        binding.tvPestType.text = c.pestType
        binding.tvInfestation.text = c.infestationLevel
        binding.tvPreferredDate.text = c.preferredDate
        binding.tvNotes.text = c.notes
        binding.tvStatus.text = c.status
        binding.tvCreated.text = formatDate(c.createdAt)
        binding.tvUpdated.text = formatDate(c.updatedAt)

        // Pre-select current status in the edit spinner.
        val statuses = resources.getStringArray(R.array.statuses)
        for (i in statuses.indices) {
            if (statuses[i] == c.status) {
                binding.spStatus.setSelection(i)
                break
            }
        }

        binding.etEditName.setText(c.fullName)
        binding.etEditPhone.setText(c.phone)
        binding.etEditEmail.setText(c.email)
        binding.etEditAddress.setText(c.address)
        binding.etEditCity.setText(c.city)
        binding.etEditPincode.setText(c.pincode)
        binding.etEditNotes.setText(c.notes)
    }

    private fun formatDate(millis: Long): String {
        val df = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
        return df.format(java.util.Date(millis))
    }

    private fun toggleEditMode(edit: Boolean) {
        val visible = if (edit) View.VISIBLE else View.GONE
        val gone = if (edit) View.GONE else View.VISIBLE

        binding.tvName.visibility = gone
        binding.tvPhone.visibility = gone
        binding.tvEmail.visibility = gone
        binding.tvAddress.visibility = gone
        binding.tvPestType.visibility = gone
        binding.tvInfestation.visibility = gone
        binding.tvPreferredDate.visibility = gone
        binding.tvNotes.visibility = gone
        binding.tvStatus.visibility = gone

        binding.etEditName.visibility = visible
        binding.etEditPhone.visibility = visible
        binding.etEditEmail.visibility = visible
        binding.etEditAddress.visibility = visible
        binding.etEditCity.visibility = visible
        binding.etEditPincode.visibility = visible
        binding.etEditNotes.visibility = visible
        binding.spStatus.visibility = visible

        binding.btnEdit.visibility = gone
        binding.btnUpdate.visibility = visible
        binding.btnCancelEdit.visibility = visible
    }

    private fun updateCustomer() {
        val c = customer ?: return
        val updated = c.copy(
            fullName = binding.etEditName.text.toString().trim(),
            phone = binding.etEditPhone.text.toString().trim(),
            email = binding.etEditEmail.text.toString().trim(),
            address = binding.etEditAddress.text.toString().trim(),
            city = binding.etEditCity.text.toString().trim(),
            pincode = binding.etEditPincode.text.toString().trim(),
            notes = binding.etEditNotes.text.toString().trim(),
            status = binding.spStatus.selectedItem.toString()
        )

        if (updated.fullName.isBlank() || updated.phone.isBlank()) {
            Toast.makeText(this, "Name and phone are required", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressUpdate.visibility = View.VISIBLE
        binding.btnUpdate.isEnabled = false

        FirebaseHelper.updateCustomer(updated, object : FirebaseHelper.CustomerOperationListener {
            override fun onSuccess(customer: Customer?) {
                binding.progressUpdate.visibility = View.GONE
                binding.btnUpdate.isEnabled = true
                this@CustomerDetailActivity.customer = customer
                customer?.let { populateUI(it) }
                toggleEditMode(false)
                Toast.makeText(this@CustomerDetailActivity, "Customer updated", Toast.LENGTH_SHORT).show()
            }
            override fun onError(message: String) {
                binding.progressUpdate.visibility = View.GONE
                binding.btnUpdate.isEnabled = true
                Toast.makeText(this@CustomerDetailActivity, "Update failed: $message", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun showDeleteConfirm() {
        val name = customer?.fullName ?: "this customer"
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Customer")
            .setMessage("Are you sure you want to delete $name? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                binding.progressUpdate.visibility = View.VISIBLE
                val id = customer?.id ?: ""
                FirebaseHelper.deleteCustomer(id, object : FirebaseHelper.CustomerOperationListener {
                    override fun onSuccess(customer: Customer?) {
                        binding.progressUpdate.visibility = View.GONE
                        Toast.makeText(this@CustomerDetailActivity, "Customer deleted", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    override fun onError(message: String) {
                        binding.progressUpdate.visibility = View.GONE
                        Toast.makeText(this@CustomerDetailActivity, "Delete failed: $message", Toast.LENGTH_LONG).show()
                    }
                })
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
