package com.example.pestcontrolapp.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pestcontrolapp.R
import com.example.pestcontrolapp.databinding.ActivityCustomerDashboardBinding
import com.example.pestcontrolapp.firebase.FirebaseHelper
import com.example.pestcontrolapp.model.Customer

class CustomerDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerDashboardBinding
    private lateinit var adapter: CustomerAdapter
    private var allCustomers: List<Customer> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!FirebaseHelper.isLoggedIn()) {
            navigateToLogin()
            return
        }

        binding = ActivityCustomerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Pest Control Customers"

        adapter = CustomerAdapter(
            onCustomerClick = { customer ->
                val intent = Intent(this@CustomerDashboardActivity, CustomerDetailActivity::class.java)
                intent.putExtra("customer", customer)
                startActivity(intent)
            },
            onDeleteClick = { customer ->
                showDeleteConfirm(customer)
            }
        )

        binding.recyclerCustomers.layoutManager = LinearLayoutManager(this)
        binding.recyclerCustomers.adapter = adapter

        binding.btnAddCustomer.setOnClickListener {
            startActivity(Intent(this, RegisterCustomerActivity::class.java))
        }

        binding.btnRetry.setOnClickListener {
            loadCustomers()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCustomers(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        if (FirebaseHelper.isLoggedIn()) {
            loadCustomers()
        }
    }

    private fun loadCustomers() {
        binding.progressList.visibility = View.VISIBLE
        binding.emptyStateContainer.visibility = View.GONE
        binding.btnRetry.visibility = View.GONE

        FirebaseHelper.getAllCustomers(object : FirebaseHelper.CustomerListListener {
            override fun onSuccess(list: List<Customer>) {
                binding.progressList.visibility = View.GONE
                allCustomers = list
                supportActionBar?.subtitle = if (list.size == 1) "1 customer" else "${list.size} customers"
                filterCustomers(binding.etSearch.text.toString().trim())
            }

            override fun onError(message: String) {
                binding.progressList.visibility = View.GONE
                if (allCustomers.isEmpty()) {
                    binding.emptyStateContainer.visibility = View.VISIBLE
                    binding.btnRetry.visibility = View.VISIBLE
                    binding.tvEmpty.text = "Unable to load customers: $message"
                }
                Toast.makeText(this@CustomerDashboardActivity, message, Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun filterCustomers(query: String) {
        val filtered = if (query.isBlank()) {
            allCustomers
        } else {
            val q = query.lowercase()
            allCustomers.filter { c ->
                c.fullName.lowercase().contains(q) ||
                    c.phone.contains(q) ||
                    c.email.lowercase().contains(q) ||
                    c.city.lowercase().contains(q) ||
                    c.pestType.lowercase().contains(q) ||
                    c.status.lowercase().contains(q)
            }
        }
        adapter.submitList(filtered)

        binding.btnRetry.visibility = View.GONE
        if (filtered.isEmpty()) {
            binding.emptyStateContainer.visibility = View.VISIBLE
            binding.tvEmpty.text = if (query.isBlank()) {
                getString(R.string.empty_no_customers)
            } else {
                getString(R.string.empty_no_match)
            }
        } else {
            binding.emptyStateContainer.visibility = View.GONE
        }
    }

    private fun showDeleteConfirm(customer: Customer) {
        val id = customer.id
        if (id.isNullOrBlank()) {
            Toast.makeText(this, "Invalid customer ID", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_delete_title))
            .setMessage(getString(R.string.dialog_delete_message, customer.fullName))
            .setPositiveButton(getString(R.string.dialog_delete)) { _, _ ->
                binding.progressList.visibility = View.VISIBLE
                FirebaseHelper.deleteCustomer(id, object : FirebaseHelper.CustomerOperationListener {
                    override fun onSuccess(customer: Customer?) {
                        binding.progressList.visibility = View.GONE
                        loadCustomers()
                        Toast.makeText(
                            this@CustomerDashboardActivity,
                            getString(R.string.toast_customer_deleted),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    override fun onError(message: String) {
                        binding.progressList.visibility = View.GONE
                        Toast.makeText(
                            this@CustomerDashboardActivity,
                            "Delete failed: $message",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
            }
            .setNegativeButton(getString(R.string.dialog_cancel), null)
            .show()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_refresh -> {
                loadCustomers()
                true
            }
            R.id.action_logout -> {
                FirebaseHelper.signOut()
                navigateToLogin()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
