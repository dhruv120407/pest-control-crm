package com.example.pestcontrolapp.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.pestcontrolapp.R
import com.example.pestcontrolapp.databinding.ActivityCustomerDetailBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper
import com.example.pestcontrolapp.model.Customer
import com.example.pestcontrolapp.utils.FormatUtils
import com.example.pestcontrolapp.utils.ValidationUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CustomerDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerDetailBinding
    private var customer: Customer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.title_customer_details)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        @Suppress("DEPRECATION")
        customer = intent.getSerializableExtra("customer") as? Customer

        setupSpinners()
        setupDatePicker()
        toggleEditMode(false)

        binding.btnEdit.setOnClickListener {
            toggleEditMode(true)
        }

        binding.btnCancelEdit.setOnClickListener {
            clearErrors()
            customer?.let { populateUI(it) }
            toggleEditMode(false)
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
            binding.progressUpdate.visibility = View.VISIBLE
            FirebaseHelper.getCustomer(id, object : FirebaseHelper.CustomerOperationListener {
                override fun onSuccess(customer: Customer?) {
                    binding.progressUpdate.visibility = View.GONE
                    this@CustomerDetailActivity.customer = customer
                    if (customer != null) populateUI(customer)
                }

                override fun onError(message: String) {
                    binding.progressUpdate.visibility = View.GONE
                    Toast.makeText(this@CustomerDetailActivity, "Error: $message", Toast.LENGTH_LONG).show()
                    finish()
                }
            })
        }
    }

    private fun setupSpinners() {
        bindSpinner(binding.spEditPestType, R.array.pest_types)
        bindSpinner(binding.spEditInfestation, R.array.infestation_levels)
        bindSpinner(binding.spStatus, R.array.statuses)
    }

    private fun bindSpinner(spinner: Spinner, arrayResId: Int) {
        ArrayAdapter.createFromResource(
            this, arrayResId, android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }
    }

    private fun selectSpinnerValue(spinner: Spinner, arrayResId: Int, value: String) {
        val items = resources.getStringArray(arrayResId)
        val index = items.indexOfFirst { it.equals(value, ignoreCase = true) }
        if (index >= 0) spinner.setSelection(index)
    }

    private fun setupDatePicker() {
        binding.etEditPreferredDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                R.style.ThemeOverlay_PestControlApp_DatePicker,
                { _, year, month, dayOfMonth ->
                    val selected = Calendar.getInstance()
                    selected.set(year, month, dayOfMonth)
                    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    binding.etEditPreferredDate.setText(sdf.format(selected.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun populateUI(c: Customer) {
        binding.tvName.text = c.fullName
        binding.tvPhone.text = FormatUtils.formatPhone(c.phone)
        binding.tvEmail.text = c.email.ifBlank { "No email provided" }
        binding.tvAddress.text = listOf(c.address, c.city, c.pincode)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifBlank { "No address provided" }
        binding.tvPestType.text = c.pestType
        binding.tvInfestation.text = "Infestation: ${c.infestationLevel}"
        binding.tvPreferredDate.text = "Preferred Date: ${FormatUtils.formatServiceDate(c.preferredDate)}"
        binding.tvNotes.text = "Notes: ${c.notes.ifBlank { "None" }}"
        binding.tvStatus.text = "Status: ${c.status}"
        binding.tvCreated.text = "${getString(R.string.lbl_created)}: ${FormatUtils.formatTimestamp(c.createdAt)}"
        binding.tvUpdated.text = "${getString(R.string.lbl_updated)}: ${FormatUtils.formatTimestamp(c.updatedAt)}"

        selectSpinnerValue(binding.spEditPestType, R.array.pest_types, c.pestType)
        selectSpinnerValue(binding.spEditInfestation, R.array.infestation_levels, c.infestationLevel)
        selectSpinnerValue(binding.spStatus, R.array.statuses, c.status)

        binding.etEditName.setText(c.fullName)
        binding.etEditPhone.setText(c.phone)
        binding.etEditEmail.setText(c.email)
        binding.etEditAddress.setText(c.address)
        binding.etEditCity.setText(c.city)
        binding.etEditPincode.setText(c.pincode)
        binding.etEditPreferredDate.setText(c.preferredDate)
        binding.etEditNotes.setText(c.notes)
    }

    private fun toggleEditMode(edit: Boolean) {
        val editVisibility = if (edit) View.VISIBLE else View.GONE
        val readVisibility = if (edit) View.GONE else View.VISIBLE

        binding.tvName.visibility = readVisibility
        binding.tvPhone.visibility = readVisibility
        binding.tvEmail.visibility = readVisibility
        binding.tvAddress.visibility = readVisibility
        binding.tvPestType.visibility = readVisibility
        binding.tvInfestation.visibility = readVisibility
        binding.tvPreferredDate.visibility = readVisibility
        binding.tvNotes.visibility = readVisibility
        binding.tvStatus.visibility = readVisibility

        binding.etEditNameLayout.visibility = editVisibility
        binding.etEditPhoneLayout.visibility = editVisibility
        binding.etEditEmailLayout.visibility = editVisibility
        binding.etEditAddressLayout.visibility = editVisibility
        binding.etEditCityLayout.visibility = editVisibility
        binding.etEditPincodeLayout.visibility = editVisibility
        binding.lblEditPestType.visibility = editVisibility
        binding.spEditPestType.visibility = editVisibility
        binding.lblEditInfestation.visibility = editVisibility
        binding.spEditInfestation.visibility = editVisibility
        binding.lblEditStatus.visibility = editVisibility
        binding.spStatus.visibility = editVisibility
        binding.etEditPreferredDateLayout.visibility = editVisibility
        binding.etEditNotesLayout.visibility = editVisibility

        binding.btnEdit.visibility = readVisibility
        binding.btnDelete.visibility = readVisibility
        binding.btnUpdate.visibility = editVisibility
        binding.btnCancelEdit.visibility = editVisibility
    }

    private fun clearErrors() {
        binding.etEditNameLayout.error = null
        binding.etEditPhoneLayout.error = null
        binding.etEditEmailLayout.error = null
        binding.etEditAddressLayout.error = null
        binding.etEditCityLayout.error = null
        binding.etEditPincodeLayout.error = null
    }

    private fun updateCustomer() {
        val c = customer ?: return

        if (!ValidationUtils.isNotEmpty(binding.etEditName, binding.etEditNameLayout, "Full name")) return
        if (!ValidationUtils.isNotEmpty(binding.etEditPhone, binding.etEditPhoneLayout, "Phone number")) return
        if (!ValidationUtils.isValidPhone(binding.etEditPhone, binding.etEditPhoneLayout)) return
        if (!ValidationUtils.isNotEmpty(binding.etEditEmail, binding.etEditEmailLayout, "Email")) return
        if (!ValidationUtils.isValidEmail(binding.etEditEmail, binding.etEditEmailLayout)) return
        if (!ValidationUtils.isNotEmpty(binding.etEditAddress, binding.etEditAddressLayout, "Address")) return
        if (!ValidationUtils.isNotEmpty(binding.etEditCity, binding.etEditCityLayout, "City")) return
        if (!ValidationUtils.isNotEmpty(binding.etEditPincode, binding.etEditPincodeLayout, "Pincode")) return
        if (!ValidationUtils.isValidPincode(binding.etEditPincode, binding.etEditPincodeLayout)) return

        val updated = c.copy(
            fullName = binding.etEditName.text.toString().trim(),
            phone = binding.etEditPhone.text.toString().trim(),
            email = binding.etEditEmail.text.toString().trim(),
            address = binding.etEditAddress.text.toString().trim(),
            city = binding.etEditCity.text.toString().trim(),
            pincode = binding.etEditPincode.text.toString().trim(),
            pestType = binding.spEditPestType.selectedItem.toString(),
            infestationLevel = binding.spEditInfestation.selectedItem.toString(),
            preferredDate = binding.etEditPreferredDate.text.toString().trim(),
            notes = binding.etEditNotes.text.toString().trim(),
            status = binding.spStatus.selectedItem.toString()
        )

        binding.progressUpdate.visibility = View.VISIBLE
        binding.btnUpdate.isEnabled = false
        binding.btnCancelEdit.isEnabled = false

        FirebaseHelper.updateCustomer(updated, object : FirebaseHelper.CustomerOperationListener {
            override fun onSuccess(customer: Customer?) {
                binding.progressUpdate.visibility = View.GONE
                binding.btnUpdate.isEnabled = true
                binding.btnCancelEdit.isEnabled = true
                this@CustomerDetailActivity.customer = customer
                customer?.let { populateUI(it) }
                toggleEditMode(false)
                Toast.makeText(this@CustomerDetailActivity, getString(R.string.toast_customer_updated), Toast.LENGTH_SHORT).show()
            }

            override fun onError(message: String) {
                binding.progressUpdate.visibility = View.GONE
                binding.btnUpdate.isEnabled = true
                binding.btnCancelEdit.isEnabled = true
                Toast.makeText(this@CustomerDetailActivity, "Update failed: $message", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun showDeleteConfirm() {
        val id = customer?.id
        if (id.isNullOrBlank()) {
            Toast.makeText(this, "Invalid customer ID", Toast.LENGTH_SHORT).show()
            return
        }
        val name = customer?.fullName ?: "this customer"
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_delete_title))
            .setMessage(getString(R.string.dialog_delete_message, name))
            .setPositiveButton(getString(R.string.dialog_delete)) { _, _ ->
                binding.progressUpdate.visibility = View.VISIBLE
                FirebaseHelper.deleteCustomer(id, object : FirebaseHelper.CustomerOperationListener {
                    override fun onSuccess(customer: Customer?) {
                        binding.progressUpdate.visibility = View.GONE
                        Toast.makeText(this@CustomerDetailActivity, getString(R.string.toast_customer_deleted), Toast.LENGTH_SHORT).show()
                        finish()
                    }

                    override fun onError(message: String) {
                        binding.progressUpdate.visibility = View.GONE
                        Toast.makeText(this@CustomerDetailActivity, "Delete failed: $message", Toast.LENGTH_LONG).show()
                    }
                })
            }
            .setNegativeButton(getString(R.string.dialog_cancel), null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
